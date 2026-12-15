# DevConnect - Lab 01

Group C

## Setup

Create a Postgres database called `devconnectc` with a user `devconnect_c`, then run:

```bash
export DB_PASSWORD=your-password
sh mvnw spring-boot:run
```

The app starts on port 8080 and creates the tables itself.

## Endpoints

Developers (`/api/v1/developers`)

- `POST /`
- `GET /`
- `GET /{id}`
- `GET /search?skill=Java`
- `PUT /{id}`
- `PATCH /{id}`

Projects (`/api/v1/projects`)

- `POST /`
- `GET /`
- `GET /{projectId}`
- `GET /search?skill=Java`
- `GET /developer/{developerId}`
- `PUT /{projectId}`
- `PATCH /{projectId}`

## Fields

**Developer request:** name, email, phoneNumber, bio and yearsOfExperience are required. city, githubUrl, linkedInUrl and skills (list of names) are optional.

**Developer response:** same fields plus id, createdAt and updatedAt. Each skill has an id, name and category.

**Project request:** projectTitle, projectDescription and ownerId are required. gitHubUrl, skills (names), techStackIds and memberIds are optional.

**Project response:** projectId, projectTitle, projectDescription, gitHubUrl, skills, techStack, owner, members and projectCreatedAt.

PUT replaces everything, so optional fields you leave out get cleared. In PATCH all fields are optional, and anything missing or null stays the same.

## Checks

All requests are in `DevConnect.postman_collection.json`. The full collection was run on a local Postgres database and everything passed. It covers:

- create, list, get, PUT and PATCH for both modules, including that PATCH leaves other fields unchanged
- search with matching and non-matching skills
- projects by developer
- unknown ids (404) and duplicates (409)

Data was also still there after restarting the app.
