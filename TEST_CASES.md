# Student API – Manual Test Case Sheet

Run the application at `http://localhost:8081`. Register and login first, then use `Authorization: Bearer <JWT>` for student endpoints. Record Actual Result and Status during the exercise.

| ID | Scenario | Request / Test Data | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| AUTH-01 | Register valid user | POST `/api/auth/register`; valid username/email/password | 201 Created | | |
| AUTH-02 | Register duplicate username | Register same username again | 409 Conflict | | |
| AUTH-03 | Register invalid email | email=`wrong-email` | 400 Bad Request | | |
| AUTH-04 | Register short password | password=`abc` | 400 Bad Request | | |
| AUTH-05 | Login valid user | POST `/api/auth/login`; correct credentials | 200; JWT returned | | |
| AUTH-06 | Login wrong password | POST `/api/auth/login`; incorrect password | 401 Unauthorized | | |
| SEC-01 | Access students without token | GET `/api/students` | 401 Unauthorized | | |
| SEC-02 | Access students with invalid token | GET `/api/students`; malformed Bearer token | 401 Unauthorized | | |
| SEC-03 | USER accesses ADMIN API | GET `/api/create/hello`; USER JWT | 403 Forbidden | | |
| SEC-04 | ADMIN accesses ADMIN API | GET `/api/create/hello`; ADMIN JWT | 200 OK | | |
| STU-01 | Create valid student | POST `/api/students`; valid fields | 201 Created; ID returned | | |
| STU-02 | Create blank name | POST `/api/students`; name empty | 400; name validation error | | |
| STU-03 | Create invalid email | POST `/api/students`; malformed email | 400 Bad Request | | |
| STU-04 | Create negative age | POST `/api/students`; age=-1 | 400 Bad Request | | |
| STU-05 | Create marks above 100 | POST `/api/students`; marks=101 | 400 Bad Request | | |
| STU-06 | List students | GET `/api/students` | 200; JSON array | | |
| STU-07 | Get existing student | GET `/api/students/{id}` | 200; matching student | | |
| STU-08 | Get missing student | GET `/api/students/999999` | 404 Not Found | | |
| STU-09 | Update existing student | PUT `/api/students/{id}`; valid body | 200; updated fields | | |
| STU-10 | Patch city only | PATCH `/api/students/{id}`; `{"city":"Delhi"}` | 200; other fields unchanged | | |
| STU-11 | Search by name | GET `/api/students?name=rah` | 200; matching records | | |
| STU-12 | Pagination | GET `/api/students?page=0&size=5` | 200; page metadata and up to 5 records | | |
| STU-13 | Invalid pagination | GET `/api/students?page=-1&size=0` | 400 Bad Request | | |
| STU-14 | Delete existing student | DELETE `/api/students/{id}` | 204 No Content | | |
| STU-15 | Verify deleted student | GET same student ID after deletion | 404 Not Found | | |

## Defect reporting template

- Defect ID:
- Related test case ID:
- Environment / browser / API client:
- Steps to reproduce:
- Expected result:
- Actual result:
- Request and response (remove secrets/tokens before sharing):
- Severity / priority:
- Screenshot or log reference:
