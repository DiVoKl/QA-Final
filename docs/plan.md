# Build plan — Campus Help Desk (Java)

Source of truth for behaviour: `docs/requirments-gpt.docx` (REQ-01 to REQ-50).

## Tech stack
| Part | Choice | Covers |
|---|---|---|
| Language / build | Java 21+ (built with JDK 26), Maven wrapper (`mvnw`) | — |
| Framework | Spring Boot (web) | all |
| Pages | Thymeleaf templates rendered on the server + plain CSS | UI, REQ-49 |
| Database | H2 stored in a local file, Spring Data JPA | data model, REQ-46 evidence (H2 console) |
| Security | Spring Security, BCrypt | REQ-01–07, 45, 46, 48, 50 |
| Validation | Jakarta Bean Validation | REQ-09–16 |
| Test automation | Selenium (Java) + JUnit 5, Chrome and Firefox | assignment items 15–16 |

Folder: `app/` (Maven project). Demo account logins go in `app/README.md`.

## Build order
1. **Project setup** — Spring Boot project, entities (User, Ticket, Comment, Attachment, StatusHistory, Notification), seeding of the 6 demo accounts. (T-01, T-04)
2. **Login and roles** — login/logout, generic login error, role-based menus, protected routes, BCrypt hashing, lockout after 5 failed attempts for 2 min (REQ-45), 2-min idle session timeout that background polling doesn't reset (REQ-50), deactivating an agent ends their existing session (REQ-05). (T-02, T-03)
3. **Ticket creation** — form with category, description (10–1,000 characters after trimming, separate required/too-short/too-long errors), optional single attachment ≤ 10,000,000 bytes, PDF/PNG/JPG checked by extension and content. (T-05–T-08)
4. **Reporter screens** — My Tickets list + status filter, details, comments (blocked when Closed), close/reopen, notifications with unread/read state. (T-09, T-11–T-14)
5. **Agent workspace** — assigned tickets only, filter and sort (priority Urgent→Low, newest first), Assigned → In Progress, solution required for each resolution cycle, In Progress → Resolved, attachment download. (T-15–T-18)
6. **Lifecycle and history** — one service for all allowed transitions; anything else is rejected; reopening goes back to the previous agent if active, otherwise New; full status history records actor and time. (T-17, T-19)
7. **Manager** — all tickets read-only, filters, assign/reassign only to active agents, priorities, activate/deactivate agents, reports (counts by status and category, average resolution time or N/A). (T-20–T-23)
8. **Layout** — usable at 360 px width without the whole page scrolling sideways; wide tables scroll inside their own box. (REQ-49)
9. **Check it** — run the app and click through Reporter, Agent and Manager in the browser.
10. **Part B support (later)** — Selenium tests that save screenshots in Chrome and Firefox; 5 deliberate bugs on a separate branch, documented for the bug reports.

## Ground rules
- Every check is enforced on the server, not only in the UI (REQ-48).
- The 2-minute values come from settings, so they're easy to demonstrate.
- Test data can be reset by deleting the H2 database file; the seed runs again on the next start.

## Estimate
About 2–3 hours of Claude working time for steps 1–9, plus team review.
