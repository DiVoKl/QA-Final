# Used by the .bat files. Finds Java, gets Maven once, then builds or starts the application.
param([ValidateSet("start", "hashes", "reset")][string]$Action = "start")

$ErrorActionPreference = "Stop"
$MavenVersion = "3.9.11"
$App = Split-Path -Parent $PSScriptRoot
$Jar = Join-Path $App "target\helpdesk.jar"
Set-Location $App

# Shows a message and keeps it in launch.log, so that a problem can be looked up later.
function Write-Step([string]$Message, [string]$Color = "Gray") {
    Write-Host $Message -ForegroundColor $Color
    Add-Content -Path (Join-Path $App "launch.log") -Value $Message
}

function Find-Java {
    $candidates = @($env:JAVA_HOME) + @(Get-ChildItem -Directory -ErrorAction SilentlyContinue `
        "$env:USERPROFILE\.jdks\*", "$env:ProgramFiles\Java\*", "$env:ProgramFiles\Eclipse Adoptium\*", "$env:ProgramFiles\Microsoft\jdk*" |
        ForEach-Object { $_.FullName })
    foreach ($folder in $candidates) {
        if (-not $folder) { continue }
        $release = Join-Path $folder "release"
        if ((Test-Path "$folder\bin\javac.exe") -and (Test-Path $release)) {
            $version = Select-String -Path $release -Pattern 'JAVA_VERSION="(\d+)' | Select-Object -First 1
            if ($version -and [int]$version.Matches[0].Groups[1].Value -ge 21) { return $folder }
        }
    }
    Write-Step ("Looked for Java in: " + ($candidates -join "; "))
    throw "Java 21 or newer was not found. Install a JDK (for example from https://adoptium.net) and try again."
}

function Get-Maven {
    $command = Join-Path $App ".tools\apache-maven-$MavenVersion\bin\mvn.cmd"
    if (-not (Test-Path $command)) {
        Write-Step "Downloading Maven $MavenVersion (only the first time)..."
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        $ProgressPreference = "SilentlyContinue"
        New-Item -ItemType Directory -Force ".tools" | Out-Null
        $zip = Join-Path $App ".tools\maven.zip"
        $address = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MavenVersion/apache-maven-$MavenVersion-bin.zip"
        Invoke-WebRequest -UseBasicParsing $address -OutFile $zip
        Expand-Archive $zip (Join-Path $App ".tools") -Force
        Remove-Item $zip
    }
    return $command
}

function Invoke-Build {
    $maven = Get-Maven
    Write-Step "Building the application. The first time takes a few minutes..."
    $log = New-Object System.IO.StreamWriter((Join-Path $App "build.log"), $false)
    $log.AutoFlush = $true
    $ErrorActionPreference = "Continue"
    try {
        & $maven -B -ntp package | ForEach-Object { Write-Host $_; $log.WriteLine($_) }
        $result = $LASTEXITCODE
        $log.WriteLine("EXIT CODE $result")
    } finally {
        $log.Close()
    }
    if ($result -ne 0) { throw "The build failed. The details are in app\build.log." }
}

function Test-BuildNeeded {
    if (-not (Test-Path $Jar)) { return $true }
    $built = (Get-Item $Jar).LastWriteTime
    $files = @(Get-Item "pom.xml") + @(Get-ChildItem -Recurse -File "src")
    return [bool]($files | Where-Object { $_.LastWriteTime -gt $built })
}

try {
    $env:JAVA_HOME = Find-Java
    $java = Join-Path $env:JAVA_HOME "bin\java.exe"
    Write-Step "Using Java in $env:JAVA_HOME (PowerShell $($PSVersionTable.PSVersion))"
    switch ($Action) {
        "start" {
            if (Test-BuildNeeded) { Invoke-Build }
            Write-Step "Starting. When it is ready, open http://localhost:8080 - to stop the application, close this window."
            & $java -jar $Jar --logging.file.name=app.log
        }
        "hashes" {
            $h2 = Get-ChildItem -Recurse -File "$env:USERPROFILE\.m2\repository\com\h2database\h2" -Filter "h2-*.jar" |
                Sort-Object LastWriteTime | Select-Object -Last 1
            if (-not $h2) { throw "Start the application once first." }
            & $java -cp $h2.FullName org.h2.tools.Shell -url "jdbc:h2:file:./data/helpdesk;AUTO_SERVER=TRUE;IFEXISTS=TRUE" `
                -user sa -sql "SELECT email, password_hash FROM users"
        }
        "reset" {
            Remove-Item "data\helpdesk.*" -ErrorAction SilentlyContinue
            if (Test-Path "data\helpdesk.mv.db") { throw "Close the application first, then try again." }
            Write-Host "Done. The six demo accounts are created again at the next start."
        }
    }
} catch {
    Write-Step ($_.Exception.Message + "`r`n" + $_.InvocationInfo.PositionMessage) "Red"
    exit 1
}
