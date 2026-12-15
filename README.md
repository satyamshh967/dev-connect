# DevConnect API — Lab 01 (Group B)

Spring Boot REST API for developers and their projects. Lab 01 completes the **Developer** and **Project**
modules end to end: controller → service → repository → PostgreSQL. Request and response DTOs are used at
every API boundary.

- **Group:** B (starter: `github.com/ayushsharmasst/DevConnectGroupB`)
- **Stack:** Java 17+, Spring Boot 4.1.2, Spring Data JPA (Hibernate), PostgreSQL

---

## 1. Setup

### Database

Create a local PostgreSQL database and user (any password you choose):

```sql
CREATE ROLE devconnect_b LOGIN PASSWORD '<your-password>';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

Tables are created automatically on startup (`spring.jpa.hibernate.ddl-auto=update`).

### Credentials (not committed)

`application.properties` reads the connection from environment variables. Only the password is required:

| Variable      | Default                                         |
|---------------|-------------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/devconnectB` |
| `DB_USERNAME` | `devconnect_b`                                  |
| `DB_PASSWORD` | *(none: you must set it)*                       |

### Run

```bash
export DB_PASSWORD='<your-password>'
./mvnw spring-boot:run
```

On Windows PowerShell: `$env:DB_PASSWORD='<your-password>'; .\mvnw spring-boot:run`.
In IntelliJ, add `DB_PASSWORD` under *Run Configuration → Environment variables*.

Health check: `GET http://localhost:8080/health`.

---

## 2. Endpoints

Base URL: `http://localhost:8080/api/v1`

### Developers: `/api/v1/developers`

| Method | Path                     | Body                          | Success          | Errors |
|--------|--------------------------|-------------------------------|------------------|--------|
| POST   | `/developers`            | `CreateDeveloperRequestDTO`   | 201 + `Location` | 400 invalid, 404 unknown skill id, 409 duplicate |
| GET    | `/developers`            | none                          | 200 list (may be `[]`) | |
| GET    | `/developers/{id}`       | none                          | 200              | 404 |
| PUT    | `/developers/{id}`       | `UpdateDeveloperRequestDTO`   | 200              | 400, 404, 409 |
| PATCH  | `/developers/{id}`       | `PatchDeveloperRequestDTO`    | 200              | 400, 404, 409 |
| GET    | `/developers/search?skill=Java` | none                   | 200 list (may be `[]`) | 400 if `skill` missing |

### Projects: `/api/v1/projects`

| Method | Path                                | Body                        | Success          | Errors |
|--------|-------------------------------------|-----------------------------|------------------|--------|
| POST   | `/projects`                         | `CreateProjectRequestDTO`   | 201 + `Location` | 400, 404 unknown owner/member, 409 duplicate |
| GET    | `/projects`                         | none                        | 200 list         | |
| GET    | `/projects/{id}`                    | none                        | 200              | 404 |
| PUT    | `/projects/{id}`                    | `UpdateProjectRequestDTO`   | 200              | 400, 404, 409 |
| PATCH  | `/projects/{id}`                    | `PatchProjectRequestDTO`    | 200              | 400, 404, 409 |
| GET    | `/projects/search?skill=Java`       | none                        | 200 list         | 400 if `skill` missing |
| GET    | `/projects/developers/{developerId}`| none                        | 200 list         | 404 unknown developer |

### Skills (supporting endpoints): `/api/v1/skills`

Developers reference skills **by ID**, so these two endpoints let you create skills and look up their IDs.

| Method | Path      | Body                     | Success | Errors |
|--------|-----------|--------------------------|---------|--------|
| GET    | `/skills` | none                     | 200     | |
| POST   | `/skills` | `{ "name", "category" }` | 201     | 400, 409 duplicate name (case-insensitive) |

### Error responses

Errors use Spring Boot's standard error body. It includes a readable `message`, and validation errors list
the failing fields under `errors`:

```json
{ "timestamp": "...", "status": 404, "error": "Not Found",
  "message": "Developer not found with id 999", "path": "/api/v1/developers/999" }
```

They are produced by three exceptions annotated with `@ResponseStatus`: `ResourceNotFoundException` (404),
`DuplicateResourceException` (409) and `InvalidRequestException` (400). There is no global exception handler;
it is out of scope for this lab.

---

## 3. Request / response contracts

Server-controlled fields are **never accepted** in request bodies: `id`, `createdAt`, `updatedAt` and
`joinedAt`. On PUT and PATCH the ID comes from the path.

### Developer requests

| Field               | Type        | Create (POST) | Full update (PUT) | Partial update (PATCH) | Rules |
|---------------------|-------------|---------------|-------------------|------------------------|-------|
| `name`              | string      | required      | required          | optional               | 2–100 chars, not blank |
| `email`             | string      | required      | required          | optional               | valid email, unique, stored lower-case |
| `phoneNumber`       | string      | required      | required          | optional               | 10–15 digits, optional leading `+`, unique |
| `bio`               | string      | required      | required          | optional               | not blank, max 2000 |
| `city`              | string      | optional      | optional          | optional               | max 100 |
| `yearsOfExperience` | number      | required      | required          | optional               | 0–60 |
| `gitHubUrl`         | string      | optional      | optional          | optional               | `https://github.com/<user>`, unique |
| `linkedInUrl`       | string      | optional      | optional          | optional               | max 255, unique |
| `skillIds`          | number[]    | optional      | optional          | optional               | each ID must exist (else 404) |

Example create body:

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend dev",
  "city": "Pune",
  "yearsOfExperience": 3.5,
  "gitHubUrl": "https://github.com/asha-rao",
  "linkedInUrl": "https://linkedin.com/in/asha",
  "skillIds": [1, 3]
}
```

### DeveloperResponseDTO

`id, name, email, phoneNumber, bio, city, yearsOfExperience, gitHubUrl, linkedInUrl,
skills: [{ id, name, category }], createdAt, updatedAt`

Projects are **not** embedded in a developer. Use `GET /projects/developers/{id}` instead. This keeps the JSON
free of recursive developer ↔ project ↔ member graphs.

### Project requests

| Field         | Type     | Create (POST)          | Full update (PUT) | Partial update (PATCH) | Rules |
|---------------|----------|------------------------|-------------------|------------------------|-------|
| `title`       | string   | required               | required          | optional               | not blank, max 150; unique per owner (case-insensitive) |
| `description` | string   | required               | required          | optional               | not blank, max 2000 |
| `status`      | enum     | optional (default `OPEN`) | **required**   | optional               | `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| `ownerId`     | number   | required               | required          | optional               | existing developer (else 404) |
| `members`     | array    | optional               | optional          | optional               | `[{ "developerId": 2, "role": "MENTOR" }]`; `role` defaults to `CONTRIBUTOR`; one developer at most once |

Example create body:

```json
{
  "title": "DevConnect API",
  "description": "Spring Boot backend",
  "ownerId": 1,
  "members": [ { "developerId": 2, "role": "MENTOR" } ]
}
```

### ProjectResponseDTO

`id, title, description, status, owner: { id, name, email },
members: [{ developerId, name, role, joinedAt }], createdAt, updatedAt`

### Full update (PUT) vs partial update (PATCH)

- **PUT replaces** the editable state. Every required field must be present. Optional fields that are omitted
  or `null` are cleared: for a developer, `city`, `gitHubUrl`, `linkedInUrl` and `skillIds`; for a project,
  `members`. `id` and `createdAt` never change.
- **PATCH changes only what is sent.**
  - **Omitted field or explicit `null`: unchanged.** Jackson cannot tell these apart for a plain field, so
    both mean "not provided".
  - **`""` clears an optional text field** (`city`, `gitHubUrl`, `linkedInUrl`).
  - Required fields cannot be cleared. A blank value such as `"name": ""` is rejected with 400.
  - Lists: `skillIds` / `members` set to `null` or omitted keep the current values, `[]` removes all,
    and a non-empty list replaces them.
- Duplicate rules are checked on create, PUT and PATCH. On updates the record being updated is excluded, so
  re-sending your own email is not a conflict.

### Why separate DTOs

- Create, PUT and PATCH have different contracts, so each gets its own class:
  - **Project:** PUT requires `status` and replaces `members`; create defaults `status`.
  - **PATCH:** all fields are optional and the semantics differ.
- `CreateDeveloperRequestDTO` and `UpdateDeveloperRequestDTO` currently have the same fields but different
  semantics (PUT clears omitted optional fields and checks uniqueness against other developers), so they are
  kept separate.
- `SkillResponseDTO` is reused both as the `/skills` response and as the skill summary inside a developer,
  because those two contracts are identical.

---

## 4. Implementation notes

- **Layers.**
  - Controllers handle only HTTP binding and status codes.
  - Services (`service/Impl`) hold the business rules and run in `@Transactional` methods.
  - Mappers (`mapper/`) convert entities to response DTOs.
  - Repositories work on entities only.
- **Relationships.** `skillIds`, `ownerId` and `members[].developerId` are resolved through `SkillRepository`
  and `DeveloperRepository` before they are assigned. Unknown IDs return 404.
- **Developer skill search** (`DeveloperRepository.findDevelopersBySkill`): JPQL
  `SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)`.
  The match is case-insensitive and exact on the skill name.
- **Project skill search** (`ProjectRepository.findProjectsBySkill`): in the Group B model a `Project` has no
  skill list of its own; skills belong to developers. A project matches when its **owner or any member** has
  the skill. The query uses LEFT JOINs through `owner.skills` and `members.developer.skills`, with `DISTINCT`.
- **Projects by developer** (`ProjectRepository.findProjectsByDeveloperId`): returns projects the developer
  **owns** (`Project.owner`) **or is a member of** (`Project.members`), using `DISTINCT` so a project is
  listed only once.
- **Duplicate / conflict rules (409).**
  - Developer: `email`, `phoneNumber`, `gitHubUrl` and `linkedInUrl` are unique (these are unique columns in
    the entity).
  - Project: one owner cannot have two projects with the same title (case-insensitive).
  - Skill: names are unique (case-insensitive).
- **Membership updates.** Members are matched by `developerId`:
  - Existing rows are kept and only their role is updated.
  - Rows for developers no longer listed are deleted (`orphanRemoval`).
  - New developers are inserted.

  This avoids hitting the `(project_id, developer_id)` unique constraint.
- **Empty results.** List and search endpoints return `200 []`. A request for an unknown resource ID returns
  404.
- **`updatedAt`.** Hibernate's `@PreUpdate` fires only when a column of the entity's own table changes. When
  only the skills or members change (join-table rows), the service sets `updatedAt` explicitly. A PATCH that
  changes nothing leaves `updatedAt` as it was.
- **Ordering.** List endpoints return records ordered by ID.

### Changes made to the starter

- `Developer.setSkills` appended to the existing list instead of replacing it, so a full update could never
  remove a skill. It now replaces the list. `addSkills` no longer sets the list to `null`, and `skills` starts
  as an empty list.
- `Project`: added getters/setters for `projectId`, `title`, `description`, `status` and the timestamps.
  Added `orphanRemoval = true` on `members`.
- `DeveloperRepository`:
  - The skill JPQL compared `LOWER(s)` (the whole entity) instead of `LOWER(s.name)`. Fixed.
  - Replaced the invalid native `SELECT COUNT FROM ...` boolean query with derived `existsBy...` methods.
- `DeveloperServiceImpl`:
  - `addDeveloper` referenced an undefined variable and returned an entity instead of the DTO.
  - `getReferenceById` was used for lookups, which never returns "not found".
  - PUT and PATCH returned `null`.
  - All of these were rewritten.
- `DeveloperController`:
  - It returned entities.
  - PATCH bound `@PathVariable Long developerId` to `{id}` and had no `@RequestBody`.
  - The search had unused `name` / `cpunt` parameters.
  - All of these were fixed.
- `CreateDeveloperRequestDTO`:
  - The phone `@Pattern(regexp = "")` rejected every phone number. It is now 10–15 digits.
  - The GitHub pattern validated a bare username although the field is a URL. It now validates a GitHub
    profile URL.
  - `yearsOfExperience` is now a `Double`, matching the entity.
- `DeveloperResponseDTO` was empty. It is now fully defined.
- New: Project DTOs, service, controller and repository; `SkillRepository`, `SkillService` and
  `SkillController`; mappers; exceptions.
- `application.properties`:
  - The committed DB password was replaced with environment variables.
  - `open-in-view` is disabled because mapping happens inside transactions.
  - Error messages and validation details are included in error responses (`spring.web.error.*`, the
    Boot 4 property names).

---

## 5. Verification performed

All checks were run against a local PostgreSQL 16 database. The collection in
`postman/DevConnect-Lab01.postman_collection.json` was run with Newman on an empty database:
**42 requests and 57 assertions passed, with 0 failures.**

| Check | Result |
|-------|--------|
| Create skill / developer / project → 201, `Location` header, server-generated `id` and `createdAt` | ✅ |
| Retrieve by ID → 200; unknown ID → 404 (developer, project, projects-by-developer, PUT, PATCH) | ✅ |
| List developers / projects → 200 | ✅ |
| PUT developer replaces fields and skills; PUT project replaces status and members | ✅ |
| PATCH changes only the sent fields; untouched fields unchanged; `null` ignored; `""` clears optional text | ✅ |
| Developer skill search: matching (case-insensitive) → results; non-matching → `[]` | ✅ |
| Project skill search: matching → results without duplicates; non-matching → `[]` | ✅ |
| Projects by developer: owned and member projects returned once each | ✅ |
| Conflicts → 409: duplicate email, phone, skill name, owner+title (create / PUT / PATCH) | ✅ |
| Bad input → 400: validation errors, duplicate member, PUT project without status | ✅ |
| Data survives an application restart (re-fetched after restart; rows checked with `psql`) | ✅ |
| Response JSON has no entity graphs, no `ownedProjects` / `enrolledProjects` / `skill.developers` | ✅ |
| `./mvnw test` (context loads against the DB) | ✅ |

### Running the Postman collection

1. Start from an **empty** database so the duplicate checks behave as expected:
   `DROP DATABASE "devconnectB"; CREATE DATABASE "devconnectB" OWNER devconnect_b;`
2. Start the app.
3. Import `postman/DevConnect-Lab01.postman_collection.json` into Postman and run it top to bottom with the
   Collection Runner. IDs from the POST requests are captured into collection variables automatically.
   From the command line: `npx newman run postman/DevConnect-Lab01.postman_collection.json`.

---

## 6. Incomplete work / out of scope

- Nothing required by the lab is incomplete.
- Not implemented, as allowed by the lab: delete endpoints, pagination, authentication and a global exception
  handler.
- Bean Validation is used (the starter already included the dependency and annotations) but is not a
  requirement of the lab.
