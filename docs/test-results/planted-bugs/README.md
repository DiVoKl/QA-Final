# All six bugs

All the bugs are together in one version of the app, on the branch `bug/all-planted`.
Five are planted. igal's is real, so it is in `main` too; the planted ones are not.
Every bug was checked on that branch in Chrome 159 and Firefox 162 on 25/12/2026.
The screenshots are in the folder named after each person.

To see them: switch to `bug/all-planted`, run `app/reset-demo-data.bat`, then `app/start-app.bat`, and run the case at http://localhost:8080.
Use `main` for the cases that are not in this table.

| Who | Case | Requirement | Title for the defect | Severity |
|---|---|---|---|---|
| Dima | 12 | REQ-15 | Attachment of exactly 10,000,000 bytes is rejected (filed as D-1) | Major |
| ניר | 2 (TR-1.2) | REQ-03 | Login reveals that an account is inactive | Major |
| Amit | 9 (TR-2.4) | REQ-12 | A 9-character description is accepted | Normal |
| Shir | 22 (TR-8.2) | REQ-30 | Sorting by priority lists Low first and Urgent last | Normal |
| Daniel | 27 (TR-10.3) | REQ-40 | A ticket can be assigned to an inactive agent | Major |
| igal | 31 (TR-NF.1) | REQ-45 | An account locks after 3 wrong passwords instead of 5 (real bug) | Major |

The severities are suggestions, except for D-1.

## Dima: an attachment of exactly 10,000,000 bytes is rejected

- **Fails at:** case 12, step 2.
- **Steps:** log in as Reporter 1; open New Ticket; enter a valid description; attach a PDF of exactly 10,000,000 bytes; click Create ticket.
- **Expected:** the ticket is created with the attachment.
- **Actual:** rejected with "The attachment must not exceed 10,000,000 bytes (10 MB)."

## ניר: login reveals that an account is inactive

- **Fails at:** case 2, step 3.
- **Steps:** open the login page; enter `agent3@campus.test` and the correct demo password; click Log in.
- **Expected:** "Invalid email or password.", the same message as for an unknown email or a wrong password.
- **Actual:** "This account is inactive."

## Amit: a 9-character description is accepted

- **Fails at:** case 9, step 2.
- **Steps:** log in as Reporter 1; open New Ticket; choose a category; enter `ABCDEFGHI` with spaces before and after; click Create ticket.
- **Expected:** rejected with "Description must be at least 10 characters."
- **Actual:** the ticket is created.

## Shir: sorting by priority is upside down

- **Fails at:** case 22, steps 1 and 3.
- **Steps:** log in as Agent 1 with Urgent, High, Normal and Low tickets assigned; open Assigned Tickets; sort by Priority.
- **Expected:** Urgent, High, Normal, Low.
- **Actual:** Low, Normal, High, Urgent. The default order is wrong in the same way.

## Daniel: a ticket can be assigned to an inactive agent

- **Fails at:** case 27, step 1.
- **Steps:** log in as Manager 1; check on the Agents page that Agent 3 is Inactive; open a New ticket; choose Agent 3; click Assign.
- **Expected:** Agent 3 is not in the list and cannot be assigned.
- **Actual:** Agent 3 is in the list, and the ticket is assigned to Agent 3.

## igal: an account locks after 3 wrong passwords (real bug)

- **Fails at:** case 31, step 5.
- **Steps:** enter a wrong password for Reporter 2 four times; then log in with the correct password.
- **Expected:** login succeeds, because the account locks only after 5 wrong passwords.
- **Actual:** login is refused with "Invalid email or password." Each wrong password is counted twice, so 3 are enough to lock the account.
