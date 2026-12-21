# Campus Help Desk

A ticketing web application for campus students and staff. Requirements: `docs/requirments-gpt.docx`.

## Start

You need Windows and a JDK, version 21 or newer. Double-click a file in this folder:

| File | What it does |
|---|---|
| `start-app.bat` | Builds the application when something has changed, then starts it at http://localhost:8080 |
| `show-password-hashes.bat` | Lists the stored password hashes (REQ-46) |
| `reset-demo-data.bat` | Deletes all tickets and restores the demo accounts. Close the application first |

## Demo accounts

Click an account under **Demo accounts** on the login page to log in without typing. All accounts use the password `Demo1234!`. They exist only in the local demo database.

| Email | Role | At first |
|---|---|---|
| reporter1@campus.test, reporter2@campus.test | Reporter | Enabled |
| agent1@campus.test, agent2@campus.test | Support Agent | Active |
| agent3@campus.test | Support Agent | Inactive |
| manager1@campus.test | Manager | Enabled |

To use two accounts at the same time, open the second one in another browser or a private window.

## Code

| Package | Responsibility |
|---|---|
| `web` | Controllers: read the request, call a service, choose a page |
| `service` | Business rules, access checks and transactions |
| `security` | Login, lockout, session timeout and page permissions |
| `repo`, `model` | Database access and entities |

- `TicketService.changeStatus` is the only place where a status changes. It also writes the history and the notifications.
- `TicketAccess` decides who may see or change a ticket. The pages only hide actions; the server checks each one again.
- The lockout and session times, and the one-click demo logins, are settings in `application.properties`.
