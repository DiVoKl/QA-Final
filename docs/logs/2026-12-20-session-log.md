# Session log — 2026-12-20

## Project
- QA final project (course: Quality and Testing in Software Engineering). Assignment: `docs/פרויקט גמר- בדיקות.pdf`.
- **Due: 15/01/2027, 23:59.** Submitted in English, as one ZIP from one team member (project folder + PDF of test cases).
- Team: **6 members**.
- Application: **Campus Help Desk**, a ticketing web app for campus students and staff. Requirements: `docs/requirments-gpt.docx` (written with ChatGPT).

## What the assignment asks for
- **Preliminary stage:** pick an app (needs lecturer approval), write about 50 requirements with ChatGPT, build the app with Claude, then test it.
- **Part A (items 1–10):** a test plan following the course template (executive summary, strategy, organization, risks, environment, tools, metrics, test levels, defect management, test types).
- **Part B (items 11–18):** user stories, test conditions, test cases with full requirement coverage, run in **Qase** with screenshots of every step, run in **two browsers (Chrome + Firefox)**, **at least 5 bugs** (artificial bugs are allowed), conclusions.
- **Per member:** 5 functional test cases + 1 non-functional test case, so **36 in total** (30 + 6).

## Requirements review
- Overall quality is good: 12 user stories, 25 tasks, exactly 50 requirements (44 functional, 6 non-functional), all traceable to stories and testable. Appendix A already drafts test designs (boundary values, equivalence classes, state transitions, decision table).
- The 6 non-functional requirements (REQ-45–50) match the 6 members, one each.

## Requirement gaps fixed (branch `docs/requirements-gap-fixes`, not committed yet)
1. REQ-32: attachment download is allowed only for the ticket owner, the active assigned agent and the Manager. A matching check was added to A.4.
2. REQ-16: file type is checked by extension (.pdf/.png/.jpg/.jpeg) and by actual content. A test row was added to A.2: an EXE renamed to .png is rejected.
3. REQ-24: owners are notified only of status changes they didn't make; each notification has an unread/read state.
4. REQ-13: a maximum-length error message is now specified.
5. REQ-30: sort order is defined (Urgent→Low, newest first; default is priority, then newest).
6. "Enabled" is now defined; REQ-03 gives one generic error for every kind of failed login.
7. REQ-05, 27, 36, 45, 50 are split into lettered parts (a/b/c), so tests can reference e.g. REQ-36b. The total is still 50.
8. A.1: added a 1-character boundary row (minimum-length error).
- Word isn't installed on this PC, so the edited file wasn't opened in Word. **Open it once and check the layout.**

## Decisions
- The app will be built in **Java**: Spring Boot + Thymeleaf + Spring Security + H2 (file database) + JPA; Selenium (Java) for Chrome/Firefox test runs. See `docs/plan.md`.
- Environment: JDK 26 at `C:\Users\Dima\.jdks\openjdk-26.0.1` (the PATH `java` is only Java 8). Maven runs through the Maven wrapper (`mvnw`).

## Installed / ready
- Maven 3.10.2 (through the wrapper) and all libraries are cached in `C:\Users\Dima\.m2` (about 370 MB): Spring Boot 4.2.1 (web, Thymeleaf, security, JPA, H2, validation, devtools) and Selenium (Java). A Spring Boot test build with JDK 26 passed.
- Browsers: Chrome 159 and Edge 159 are installed. **Firefox is not installed.** The assignment gives Chrome + Firefox only as an example; decide whether to use Edge or install Firefox.

## Still to do / needs the team
- Lecturer approval of the app (if not done yet).
- Upload the **test plan template** and the **test case template** (lecture 2) to `docs/`; the PDF refers to them but they aren't in the folder.
- A Qase account and project, where the team records the test runs.
- Commit the requirements fixes.
