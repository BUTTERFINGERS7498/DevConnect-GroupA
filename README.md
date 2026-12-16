# DevConnect API — Lab 01, Group A

Starter: [ayushsharmasst/DevConnect-2](https://github.com/ayushsharmasst/DevConnect-2)

Developer and Project both run from the HTTP request through JPA and back. Controllers accept and return DTOs. Generated ids and `createdAt` stay server-controlled.

## Setup

Requirements: JDK 17 and PostgreSQL.

The Group A starter database settings are in `src/main/resources/application.properties`:

- URL: `jdbc:postgresql://localhost:5432/devconnecta`
- User: `devconnect_a`
- Password: the value already in that file (`scaler123`)
- Port: `8080`
- Schema: `spring.jpa.hibernate.ddl-auto=update` creates missing tables and keeps rows across restarts

Create the local database once:

```sql
CREATE USER devconnect_a WITH PASSWORD 'scaler123';
CREATE DATABASE devconnecta OWNER devconnect_a;
```

Or with Docker:

```powershell
docker run -d --name devconnect-pg -e POSTGRES_USER=devconnect_a -e POSTGRES_PASSWORD=scaler123 -e POSTGRES_DB=devconnecta -p 5432:5432 postgres:16
```

Run the API:

```powershell
.\mvnw.cmd spring-boot:run
```

Health check: `GET http://localhost:8080/health`

Tests use an in-memory H2 database and do not need PostgreSQL:

```powershell
.\mvnw.cmd test
```

These credentials are the local lab database from the starter. Do not reuse them outside this machine.

## HTTP behavior

| Status | When |
| --- | --- |
| 200 | Read, full update, or partial update succeeded. |
| 201 | Developer or project created. |
| 400 | Validation failed, a required PATCH field was sent as JSON null, or `skill` / `count` is invalid. |
| 404 | Unknown id, or a list/search that returned no rows (same empty-list handling as the starter controllers). `GET /api/v1/projects/developers/{id}` is also 404 when the developer does not exist. |
| 409 | Email or phone number already belongs to another developer. |

Skill search is an exact, case-insensitive match on the skill name through the entity relationship (`Developer.skills` or `Project.techStack`). A skill name that does not exist yet is created with category `General` when a create or update request includes it.

`GET /api/v1/developers/search` also accepts optional `name` (case-insensitive contains) and `count` (default 10, minimum 1). `count` limits the rows returned after the skill query.

## Developer — `/api/v1/developers`

| Method | Path | Body |
| --- | --- | --- |
| GET | `/api/v1/developers` | none |
| GET | `/api/v1/developers/{id}` | none |
| GET | `/api/v1/developers/search?skill=&name=&count=` | none |
| POST | `/api/v1/developers` | create request |
| PUT | `/api/v1/developers/{id}` | full replacement |
| PATCH | `/api/v1/developers/{id}` | partial update |

Create and PUT fields:

| Field | Rule |
| --- | --- |
| `name` | Required, 2–100 characters |
| `email` | Required, stored lowercase. Duplicate → 409 |
| `phoneNumber` | Required, E.164, for example `+919876543210`. Duplicate → 409 |
| `bio` | Required, max 2000 characters |
| `githubUrl` | Optional http(s) URL. Null clears it |
| `linkedInUrl` | Optional http(s) URL. Null clears it |
| `yearsOfExperience` | Required, 0–60 |
| `skills` | Skill names. Omitted on create means none. Required on PUT; `[]` clears them |

Response fields: `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (names only), `activeProjectCount` (projects this developer owns), `createdAt`, `updatedAt`.

PATCH: a missing property stays unchanged. JSON `null` clears `githubUrl` and `linkedInUrl`. JSON `null` on `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, or `skills` is 400. Send `skills: []` to clear skills.

`id`, `createdAt`, and `updatedAt` are never taken from the client. `updatedAt` changes when the row is updated.

## Project — `/api/v1/projects`

| Method | Path | Body |
| --- | --- | --- |
| GET | `/api/v1/projects` | none |
| GET | `/api/v1/projects/{id}` | none |
| GET | `/api/v1/projects/search?skill=` | none |
| GET | `/api/v1/projects/developers/{id}` | none. Projects that developer owns or is a member of |
| POST | `/api/v1/projects` | create request |
| PUT | `/api/v1/projects/{id}` | full replacement |
| PATCH | `/api/v1/projects/{id}` | partial update |

Create and PUT fields:

| Field | Rule |
| --- | --- |
| `projectTitle` | Required, max 200 characters |
| `description` | Required, max 4000 characters |
| `githubUrl` | Optional http(s) URL. Null clears it |
| `ownerId` | Required developer id. Unknown id → 404 |
| `techStack` | Skill names. Omitted on create means none. Required on PUT; `[]` clears it |
| `memberIds` | Extra developer ids, stored as `CONTRIBUTOR`. The owner is always stored as `OWNER`. Unknown id → 404. Required on PUT; `[]` keeps only the owner |

Response fields: `id`, `projectTitle`, `description`, `githubUrl`, `ownerId`, `ownerName`, `techStack` (names only), `members` (`developerId`, `name`, `role`), `createdAt`.

The response does not embed Developer or Project entities.

PATCH: a missing property stays unchanged. JSON `null` clears `githubUrl`. JSON `null` on `projectTitle`, `description`, `ownerId`, `techStack`, or `memberIds` is 400. Send an empty list to clear `techStack` or to drop every member except the owner.

`id` and `createdAt` are never taken from the client and do not change on update.

## Checks performed

`.\mvnw.cmd test` passed against H2:

- Create a developer and read it back, including generated id and `createdAt`
- Duplicate email/phone returns 409
- Invalid create body returns 400
- Unknown developer id returns 404
- List returns the saved developer
- Skill search matches `spring` case-insensitively and returns 404 for `cobol` before that skill exists
- PUT replaces the developer and keeps `id` and `createdAt`
- PATCH of `bio` leaves `name` unchanged
- PATCH `githubUrl: null` clears the URL and leaves `bio` unchanged
- PATCH `name: null` returns 400
- Create a project for that owner with a second developer as a member
- Unknown project id returns 404
- Project skill search matches and a nonmatching skill returns 404
- Projects-by-developer returns the project for both the owner and the member
- Unknown developer on that route returns 404
- Owner `activeProjectCount` becomes 1
- PATCH of `description` leaves title, GitHub URL, and `createdAt` unchanged
- PUT replaces the project, moves the owner, and keeps `id` and `createdAt`
- Unknown `ownerId` returns 404

PostgreSQL was not running on this machine, so the restart check was not executed against `devconnecta`. With `ddl-auto=update`, rows survive a restart once that database is up. Run the Docker command above, create a developer, stop the app, start it again, and `GET` the same id.

## Starter mapping fixes

These were required for JPA to persist the Group A model:

- `ProjectMember.developer` and `ProjectMember.project` are `@ManyToOne`. The starter marked them `@ManyToMany` while also using `@JoinColumn`, which is not a valid mapping for one membership row.
- `Project.members` uses `orphanRemoval` so a removed member is deleted instead of leaving a duplicate `(developer_id, project_id)` row.
- `Developer.developerId` is a normal identity column. `insertable = false` prevented Hibernate from reading the generated key.
- Skill JPQL filters on `s.name`. The starter compared the whole `Skill` entity with `LOWER(s)`.
- The unused native query that selected `COUNT(*)` into `Optional<Developer>` was removed. Email and phone checks use derived queries.

## Submission

Push this directory to your own GitHub repository and submit that URL in the lab form: https://forms.gle/q7ZYxrNwAwsBNYpT9

Do not submit the instructor starter link. This folder has not been pushed.
