# Planted bugs, one per teammate

Each bug is on its own branch, made from `main`. `main` itself has none of these five bugs (but see the real bug at the end).
Every bug was checked in Chrome 159 and Firefox 162 on 25/12/2026: the step fails on the bug branch and passes on `main`.
The screenshots are in the folder named after each person.

To see a bug: switch to its branch, run `app/reset-demo-data.bat`, then `app/start-app.bat`, and run the case at http://localhost:8080.

| Who | Case | Requirement | Branch | Title for the defect | Severity |
|---|---|---|---|---|---|
| ניר | 2 (TR-1.2) | REQ-03 | `bug/nir-inactive-login` | Login reveals that an account is inactive | Major |
| Amit | 9 (TR-2.4) | REQ-12 | `bug/amit-min-description` | A 9-character description is accepted | Normal |
| igal | 16 (TR-5.1) | REQ-23 | `bug/igal-comment-on-closed` | A Closed ticket still accepts comments | Major |
| Shir | 22 (TR-8.2) | REQ-30 | `bug/shir-priority-order` | Sorting by priority lists Low first and Urgent last | Normal |
| Daniel | 27 (TR-10.3) | REQ-40 | `bug/daniel-inactive-agent` | A ticket can be assigned to an inactive agent | Major |

The severities are suggestions.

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

## igal: a Closed ticket still accepts comments

- **Fails at:** case 16, steps 3 and 4.
- **Steps:** log in as Reporter 1; open a Resolved ticket; click Close ticket; write a comment; click Add comment.
- **Expected:** the comment box is gone once the ticket is Closed.
- **Actual:** the comment box is still there, for the reporter and the agent, and the reporter's comment is saved.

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

## Also: a real bug, not planted

igal's case 31 (TR-NF.1, REQ-45) fails on `main` itself. Each wrong password is counted twice, so an account locks after 3 wrong passwords instead of 5.
Checked on 25/12/2026: after 2 wrong passwords the correct one still works; after 3 it is refused.
