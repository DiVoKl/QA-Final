# Task assignment

Random, balanced split between the 6 members (drawn 2026-12-25, seed 512456). Replace "Member 1-6" with real names.

## Overview

| Member | Name | Development tasks | Document sections (assignment item) |
|---|---|---|---|
| Member 1 | | T-03, T-08, T-17, T-25 | 7. Metrics; 8. Test levels |
| Member 2 | | T-06, T-09, T-14, T-22 | 2. Test strategy; 5. Test environment |
| Member 3 | | T-01, T-07, T-13, T-16 | 4. Risk management; 12. Test conditions |
| Member 4 | | T-02, T-15, T-18, T-21 | 10. Test types; 18. Conclusions and recommendations |
| Member 5 | | T-04, T-11, T-20, T-23 | 1. Executive summary; 6. Test tools |
| Member 6 | | T-05, T-10, T-12, T-19, T-24 | 3. Test organization; 9. Defect management |

## Test cases (as assigned in Qase)

Project FinalProject-QA, run "Test run 2026/12/25". The numbers are Qase case IDs.

| Name in Qase | Functional test cases | Non-functional test case |
|---|---|---|
| Dima Kornilov | 12, 13, 14, 15, 23 | 34 (server-side authorization) |
| Daniel Landa | 26, 27, 28, 29, 30 | 36 (session timeout) |
| igal chertok | 16, 17, 18, 19, 20 | 31 (account lockout) |
| Shir Yehudai | 4, 21, 22, 24, 25 | 33 (password masking) |
| ניר ארצי ארביב | 1, 2, 3, 5, 11 | 35 (360 px layout) |
| עמית סימנובסקי | 6, 7, 8, 9, 10 | 32 (password hashing) |

This table uses real names. The Member 1-6 numbers in the overview are not linked to these names yet.

## Development tasks in detail

| Task | Description | Owner |
|---|---|---|
| T-01 | Create the user data model, seed six demo accounts and store agent availability. | Member 3 |
| T-02 | Develop the login and logout screens and authentication flow. | Member 4 |
| T-03 | Implement server-side roles, ownership checks, agent account restrictions and secure password storage. | Member 1 |
| T-04 | Create the ticket data model, identifiers, ownership and timestamps. | Member 5 |
| T-05 | Develop the create-ticket form with category and description. | Member 6 |
| T-06 | Implement input validation and distinct required-field and length errors. | Member 2 |
| T-07 | Develop attachment upload and authorized download. | Member 3 |
| T-08 | Validate attachment count, byte size and file type. | Member 1 |
| T-09 | Develop the My Tickets screen, details, status, comments and solution display. | Member 2 |
| T-10 | Implement ticket filters for Reporters, Agents and the Manager. | Member 6 |
| T-11 | Implement the shared comment thread for Reporters and assigned agents. | Member 5 |
| T-12 | Implement in-app notifications for status changes. | Member 6 |
| T-13 | Implement the ticket closing operation. | Member 3 |
| T-14 | Implement reopening with conditional reassignment and retained history. | Member 2 |
| T-15 | Develop the Support Agent workspace and ticket details. | Member 4 |
| T-16 | Implement sorting by priority and creation date. | Member 3 |
| T-17 | Implement allowed status transitions and reject invalid transitions. | Member 1 |
| T-18 | Develop the solution entry form and require a new solution for each resolution cycle. | Member 4 |
| T-19 | Store ticket status history, actor and timestamp. | Member 6 |
| T-20 | Develop the Manager dashboard and read-only ticket details. | Member 5 |
| T-21 | Implement agent activation/deactivation, assignment and reassignment. | Member 4 |
| T-22 | Implement priority management. | Member 2 |
| T-23 | Develop reports by status/category and average resolution time. | Member 5 |
| T-24 | Prepare functional and integration tests with requirement references. | Member 6 |
| T-25 | Implement and verify the six non-functional criteria; prepare evidence for Qase. | Member 1 |

The app itself is built with Claude, as the assignment requires. The owner of a task checks that its part works and matches the requirements.

## Every member also does

- Item 13: own the 5 functional and 1 non-functional test cases assigned to them in Qase, and check that each lists every requirement ID it covers.
- Item 14: use the test case template from workshop 2.
- Items 15-16: run their 5 functional test cases in Qase, in two browsers, with a screenshot of every step.
- Item 17: report 1 bug on the defect form (6 in total; the minimum is 5).

The assignment says the non-functional test case is not executed, while Appendix A.6 of the requirements suggests running it. Running it is optional.

## Shared by the whole team

- Item 11: the 12 user stories are already written; everyone reviews them.
- One member submits the ZIP and the test case PDF by 15/01/2027, 23:59. This is not assigned yet.
