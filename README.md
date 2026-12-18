# Peer Tutoring Exchange

Spring Boot 3 / Java 21 REST API for tutor discovery, published time slots and session requests.

**Status:** structure scaffold. All five controllers are complete. DTOs are empty placeholders, service implementations are not written yet (only `SessionRequestServiceImpl` exists, as a skeleton), and JWT security is still to do.

## Layout

```
src/main/java/com/example/peertutoring
├── PeerTutoringApplication.java
├── controller/   SessionRequest, Auth, Tutor, TimeSlot, Notification (all COMPLETE)
├── service/      interfaces for all five areas (COMPLETE), SessionRequestServiceImpl (skeleton + plan)
├── repository/   SessionRequestRepository, TimeSlotRepository (slot row lock)
├── domain/       Account, TutorProfile, Subject, TimeSlot, SessionRequest, Notification, Role, RequestStatus
├── dto/          empty placeholders with planned fields in comments
├── security/     AuthenticatedUser (JWT filter + SecurityConfig still to do)
└── exception/    ApiException, GlobalExceptionHandler (RFC 7807 errors)
```

## Session request endpoints

| Method | Path | Role | Notes |
|---|---|---|---|
| POST | `/api/session-requests` | LEARNER | request a future slot, 201 + Location |
| GET | `/api/session-requests` | LEARNER, TUTOR | own history / tutor inbox, `?status=`, paged |
| GET | `/api/session-requests/{id}` | participant | |
| POST | `/api/session-requests/{id}/accept` | TUTOR (owner) | slot lock + confirm in one transaction |
| POST | `/api/session-requests/{id}/decline` | TUTOR (owner) | notifies learner |
| POST | `/api/session-requests/{id}/cancel` | participant | before start; frees the slot |
| POST | `/api/session-requests/{id}/complete` | TUTOR (owner) | CONFIRMED to COMPLETED |

## Other endpoints

| Method | Path | Role | Notes |
|---|---|---|---|
| POST | `/api/auth/register` | public | 201, returns JWT |
| POST | `/api/auth/login` | public | returns JWT |
| GET | `/api/tutors?subject=&availableOnly=` | LEARNER, TUTOR | directory search, paged |
| GET | `/api/tutors/{id}` | LEARNER, TUTOR | profile |
| PUT | `/api/tutors/me` | TUTOR | create/update own profile and subjects |
| POST | `/api/slots` | TUTOR | publish slot, 409 on overlap |
| GET | `/api/slots/mine` | TUTOR | own slots |
| GET | `/api/slots?tutorId=&openOnly=` | LEARNER, TUTOR | browse a tutor's slots |
| DELETE | `/api/slots/{id}` | TUTOR (owner) | 409 if a confirmed session exists |
| GET | `/api/notifications?unreadOnly=` | LEARNER, TUTOR | own, newest first |
| GET | `/api/notifications/unread-count` | LEARNER, TUTOR | |
| POST | `/api/notifications/{id}/read` | owner | |
| POST | `/api/notifications/read-all` | LEARNER, TUTOR | |

## Status rules

`PENDING` to `CONFIRMED | DECLINED | CANCELLED`; `CONFIRMED` to `CANCELLED | COMPLETED`. See `RequestStatus`.

## Conflict protection design

`accept` runs in one `@Transactional` method that first takes `SELECT ... FOR UPDATE` on the slot (`TimeSlotRepository.findByIdForUpdate`). Concurrent accepts for the same slot queue on that lock; the second sees a CONFIRMED request and gets 409. `@Version` on `SessionRequest` is a backstop, and learner-overlap is checked inside the same transaction.

## Run locally

```
mvn spring-boot:run          # H2 in-memory by default
mvn verify                   # tests
docker build -t peer-tutoring . && docker run -p 8080:8080 peer-tutoring
```

Swagger UI: http://localhost:8080/swagger-ui.html

## Next steps

1. `SecurityConfig` + JWT filter + `AuthController`
2. Implement `SessionRequestServiceImpl` following the TODO plan
3. Tutor directory and slot controllers (non-overlap check)
4. Notifications, sample data, Postman collection
5. Fill in `SessionRequestConcurrencyIT`
