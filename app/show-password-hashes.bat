@echo off
echo %date% %time% %~nx0> "%~dp0launch.log"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\helpdesk.ps1" hashes
pause
