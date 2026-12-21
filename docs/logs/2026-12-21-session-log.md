# Session log — 2026-12-21

Continues `2026-12-20-session-log.md`. Assignment summary, requirement decisions and the due date (15/01/2027, 23:59) are there.

## State
- **App:** built in `app/`, compiles and runs at http://localhost:8080. Covers REQ-01 to REQ-50.
- **Test cases:** 36 written (30 functional + 6 non-functional, 5 + 1 per member), all 50 requirements covered. They are in Qase and in `docs/test-cases.xlsx`. The two are not linked: change both.
- **Not committed yet:** `app/`, `docs/test-cases.xlsx`, this log.

## App
- Java 21+ (built with JDK 26), Spring Boot 4.2.1, Thymeleaf, Spring Security, JPA, H2.
- Start: `app/start-app.bat`. It finds a JDK in `%USERPROFILE%\.jdks`, downloads Maven 3.9.11 into `app/.tools` once, builds only if something changed, then starts. Close the window to stop; the jar is locked while the app runs, so stop it before a rebuild.
- Logs for troubleshooting: `launch.log`, `build.log`, `app.log` in `app/` (ignored by Git).
- Accounts and passwords: `app/README.md`.
- Database: `app/data/helpdesk.mv.db`, local to each PC and ignored by Git. `reset-demo-data.bat` clears it (stop the app first).

### Design rules to keep
- Layers: `web` → `service` → `repo`/`model`; `security` is separate.
- `TicketService.changeStatus` is the only place that changes a status. It also writes history and notifications.
- `TicketAccess` decides who may see or change a ticket. Pages only hide actions; the server checks each one.
- `SessionGuardFilter` handles the 2-minute idle timeout and deactivated agents. Only `/notifications/poll` does not count as activity.
- Lockout, timeout and demo logins are settings in `application.properties`.
- Page names, buttons and error messages match the Qase cases. Change them together.

## Decisions
- **No automated tests in the project.** Removed on request, so the Selenium/JUnit parts of `docs/plan.md` no longer apply. Testing is manual, in Qase.
- Qase results are entered by hand; no reporter integration.
- GitHub Desktop opens projects in VS Code.

## Qase
- Project **FinalProject-QA** (code `FPQA`): 13 suites, one per user story plus "Non-functional requirements".
- Tags: `REQ-xx` for coverage, `member-1` to `member-6` for the owner.
- The Teams trial ends around 01/01/2027. Finish the runs and screenshots before that.

## Checked / not checked
- Checked in the running app: login by role, ticket validation, attachments, full lifecycle, history, notifications, access denial, reports.
- **Not checked:** one-click demo logins (written after the last build, never compiled), 2-minute lockout, 2-minute session timeout, `show-password-hashes.bat`, `reset-demo-data.bat`.

## Next
1. Restart the app, check the one-click logins, then commit and push.
2. Each member reviews their 6 cases. Ask the lecturer whether AI-written test cases are allowed.
3. Plant at least 5 bugs on a separate branch and document them.
4. Run the 30 functional cases in two browsers, with a screenshot of every step. Reset the data first where a case needs its own starting state. The 6 non-functional cases are written only, not run.
5. Test plan (Part A): the course template is still missing from `docs/`.
6. Lecturer approval of the app, if not done.
