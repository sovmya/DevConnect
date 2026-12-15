# DevConnect API - Lab 01 (Group C)

Student: Soumya Thakur (GitHub: sovmya) | Group: C
Starter: https://github.com/ayushsharmasst/DevConnectGroupC | Submission repo: https://github.com/sovmya/DevConnect

Spring Boot 4 / Java 17 / PostgreSQL / Spring Data JPA. Both **Developer** and **Project** modules are complete
(controller -> service -> repository, DTOs at the API boundary, no entities exposed).

## Setup
1. Create a PostgreSQL database and user (defaults used by the app):
   - database `devconnectc`, user `devconnect_c`
   - Override with env vars `DB_URL`, `DB_USERNAME` if yours differ.
2. Set the password as an environment variable (it is NOT stored in the repo):
   ```powershell
   $env:DB_PASSWORD = "your_password"
   ```
3. Run from the same terminal:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   Tables are created automatically (`spring.jpa.hibernate.ddl-auto=update`). App runs on http://localhost:8080.

## Endpoints

### Developers - `/api/v1/developers`
| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/` | CreateDeveloperRequest | 201 DeveloperResponse | 400 invalid body, 409 duplicate email/phone |
| GET | `/` | - | 200 list of DeveloperResponse (`[]` if none) | - |
| GET | `/{id}` | - | 200 DeveloperResponse | 404 |
| PUT | `/{id}` | UpdateDeveloperRequest | 200 DeveloperResponse | 400, 404, 409 |
| PATCH | `/{id}` | PatchDeveloperRequest | 200 DeveloperResponse | 400, 404, 409 |
| GET | `/search?skill=java` | - | 200 list (case-insensitive, `[]` if no match) | - |

### Projects - `/api/v1/projects`
| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/` | CreateProjectRequest | 201 ProjectResponse | 400, 404 unknown ownerId, 409 duplicate title for owner |
| GET | `/` | - | 200 list of ProjectResponse (`[]` if none) | - |
| GET | `/{projectId}` | - | 200 ProjectResponse | 404 |
| PUT | `/{projectId}` | UpdateProjectRequest | 200 ProjectResponse | 400, 404, 409 |
| PATCH | `/{projectId}` | PatchProjectRequest | 200 ProjectResponse | 400, 404, 409 |
| GET | `/search?skill=java` | - | 200 list (case-insensitive, `[]` if no match) | - |
| GET | `/developer/{developerId}` | - | 200 list of projects the developer owns or is a member of (`[]` if none) | 404 unknown developer |

## DTO fields

**CreateDeveloperRequest / UpdateDeveloperRequest (PUT)** - same required fields:
`name`, `email`, `phoneNumber` (format `+91-9876543210`), `bio` (max 1000), `yearsOfExperience` (0-60) are required;
`city`, `githubUrl`, `linkedInUrl`, `skills` (list of skill names) are optional.

**PatchDeveloperRequest (PATCH)** - all fields optional, same names as above.

**DeveloperResponse**: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`,
`linkedInUrl`, `skills` (list of names), `createdAt`, `updatedAt`.

**CreateProjectRequest / UpdateProjectRequest (PUT)**: `projectTitle`, `projectDescription`, `ownerId` required;
`skills` (list of strings), `gitHubUrl` optional.

**PatchProjectRequest (PATCH)**: all fields optional, same names as above.

**ProjectResponse**: `projectId`, `projectTitle`, `projectDescription`, `skills`, `gitHubUrl`, `ownerId`,
`memberIds` (developer IDs from ProjectMember), `createdAt`.

Server-controlled (never accepted from the client): `id`/`projectId`, `createdAt`, `updatedAt`, `memberIds`.

## Behaviour decisions
- **PUT** replaces the whole resource. Optional fields that are omitted or null are cleared (skills become empty).
- **PATCH**: omitted fields stay unchanged. An explicit `null` is treated the same as omitted (field unchanged);
  fields cannot be cleared through PATCH. If `skills` is sent (even `[]`) the list is replaced.
- Skills on a developer are resolved by name (case-insensitive) through `SkillRepository`; unknown names are created.
- Duplicate rules: developer `email` and `phoneNumber` are unique (409); a project title is unique per owner,
  ignoring case (409).
- Missing resources return 404 (including an unknown `ownerId` on project create/update and unknown developer on
  projects-by-developer). Empty lists/search results return 200 with `[]`.
- Skill searches and projects-by-developer use JPQL with bound parameters and `DISTINCT`, so no duplicates appear.
- Projects-by-developer uses both model relationships: `Project.projectOwner` and `ProjectMember.developer`.
- Mapping lives in `mapper/DeveloperMapper` and `mapper/ProjectMapper`; controllers only handle HTTP.
- 404/409 use small exceptions annotated with `@ResponseStatus` (no global handler).
- Model fix: removed the redundant `Project.memberIds` mapping (it clashed with the `project_members` table of the
  `ProjectMember` entity); member IDs are derived from `members`. Added `Skill` getters/setters and fixed
  `Developer.setSkills`.

## Checks performed (tested with `requests.http` in VS Code REST Client)
- [✓] Create + retrieve a developer and a project
- [✓] List developers and projects
- [✓] Full update (PUT) for both
- [✓] Partial update (PATCH) - untouched fields unchanged (also with explicit null)
- [✓] Skill search with a matching and a non-matching skill (both modules)
- [✓] Projects by developer ID (developer with and without projects)
- [✓] Unknown IDs -> 404
- [✓] Duplicate email/phone (developer) and duplicate title (project) -> 409
- [✓] Data persisted in PostgreSQL and still present after restarting the application
- [✓] Responses contain only DTO fields (no nested entities / recursion)

## Request checklist
All requests, with expected status codes, are in [`requests.http`](requests.http).

## Incomplete work / limitations
- None of the required endpoints are left incomplete.
- Out of scope per the lab: authentication, pagination, global exception handling.
- There is no endpoint to add project members, so `memberIds` is read-only; `Project.techStack` is not exposed.