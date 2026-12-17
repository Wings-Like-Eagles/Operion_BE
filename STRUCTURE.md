# Operion backend

Spring Boot starts at `src/main/java/com/example/operion/OperionApplication.java`. Keep feature packages beneath that root so Spring can discover their components. Mirror each package in `src/test/java/com/example/operion/` for its tests.

## Authentication API

The Angular development proxy forwards `/api/**` to this application on port 8080. Keep the session cookie between requests. Before each POST, call `GET /api/auth/csrf` and send its `token` in the `X-CSRF-TOKEN` header. Sign-in and sign-out rotate the session state.

| Method and path | Request | Success |
| --- | --- | --- |
| GET `/api/auth/csrf` | No body | 200 with token and header name |
| POST `/api/auth/register` | JSON with `firstName`, `lastName`, `email`, `password` | 201 and a signed-in session |
| POST `/api/auth/login` | JSON or URL-encoded form with `email` and `password` | 204 and a signed-in session |
| GET `/api/auth/session` | Current session cookie | 200 with first name, last name and email |
| POST `/api/auth/logout` | No body required | 204 and session invalidated |

Use `AuthController` for registration, login and profile requests. Spring Security handles logout. Invalid input returns 400, incorrect credentials or an absent session return 401, an invalid CSRF token returns 403 and a duplicate registration returns 409.

`AccountService` normalises email addresses and hashes passwords with the configured Spring password encoder. The Java field `passwordHash` maps to the existing `operion.users.password` column. Registration accepts passwords of 12–128 characters. Keep confirmation on the client and send credentials only in the request body over HTTPS outside local development.

## Feature modules

| Package | Responsibility |
| --- | --- |
| `identity` | Login accounts and user records |
| `organisation`, `employee` | Company memberships and staff profiles |
| `client`, `asset` | Customer accounts, service sites and equipment |
| `maintenance` | Recurring service plans and inspection records |
| `workorder` | Requests, assignments, visits and job completion |
| `billing` | Customer evidence requirements, finance review and invoices |
| `inventory`, `timesheet` | Stock movements and recorded labour |
| `calendar`, `notification`, `reporting` | Appointments, reminders and reports |
| `shared` | Configuration, security, exception handling, auditing and validation used across features |

## Inside a module

Use the existing `identity` classes as a starting point. Add subpackages to the future modules as they acquire behaviour.

| Subpackage | Responsibility | Example |
| --- | --- | --- |
| `api` | Controllers and request and response types | `identity/api/AuthController.java` |
| `application` | Use cases and transaction boundaries | Assign a technician to a visit |
| `domain` | Entities, value types and business rules | `identity/domain/User.java` |
| `infrastructure` | Persistence and external adapters | `identity/infrastructure/UserRepository.java` |

Keep a visit's completion in `workorder` and its invoice readiness in `billing`. A finished visit can still lack a signed document. Coordinate between modules through application services.

`src/main/resources/db/migration/` is reserved for future SQL migrations. The scaffold does not enable Flyway or change database settings. Remove a directory's `.gitkeep` when adding its first tracked file.
