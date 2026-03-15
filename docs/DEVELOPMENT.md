# Development Guide

## Prerequisites

- **Java 21** — `brew install openjdk@21` (Mac) or [Adoptium](https://adoptium.net/)
- **Node.js 20** — `brew install node@20` or use [nvm](https://github.com/nvm-sh/nvm)
- **Git**

## Local Setup (Mac)

### 1. Clone the Repository

```bash
git clone https://github.com/pdelebarre/guitar-tutorial-manager.git
cd guitar-tutorial-manager
```

### 2. Start the Backend

```bash
cd backend

# Set your tutorials directory
export TUTORIALS_PATH=/path/to/your/tutorials

# Run with local profile (H2 in-memory database)
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The backend starts at http://localhost:8080.

### 3. Scan Your Tutorials

```bash
curl -X POST http://localhost:8080/api/songs/scan
```

### 4. Start the Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend starts at http://localhost:5173 and proxies `/api/` requests to the backend.

### 5. Open in Browser

Navigate to http://localhost:5173.

## Tutorial Directory Setup

Create a directory with your guitar tutorial files:

```
~/guitar-tutorials/
├── John Mayer - Gravity/
│   ├── John Mayer - Gravity.mp4
│   ├── John Mayer - Gravity.srt
│   └── John Mayer - Gravity.pdf
├── Eric Clapton - Wonderful Tonight.mp4
├── Eric Clapton - Wonderful Tonight.srt
└── fingerpicking-exercise.webm
```

The scanner finds video files (`.mp4`, `.webm`, `.mkv`) and automatically associates `.srt` and `.pdf` files with matching names.

## Running Tests

### Backend

```bash
cd backend
./mvnw test
```

Jacoco coverage report: `backend/target/site/jacoco/index.html`

Minimum coverage: 50% line coverage (enforced by build).

### Frontend

```bash
cd frontend
npm run test:run    # Single run
npm run test        # Watch mode
```

## Docker Development

Use the development compose file for hot-reload:

```bash
cp .env.example .env
# Edit .env with your settings
docker compose -f docker-compose.yml -f docker-compose.dev.yml up
```

## Project Conventions

- **Backend**: Lombok annotations (`@Data`, `@Builder`, `@Slf4j`, `@RequiredArgsConstructor`)
- **API responses**: Always wrapped in `ApiResponse<T>` with `{data, message, success}`
- **Frontend state**: TanStack Query for server state, Zustand for UI state
- **Styling**: Tailwind CSS with dark mode via class strategy
- **Database migrations**: Flyway in `backend/src/main/resources/db/migration/`

## Spring Initializr Selections

If recreating the project from [start.spring.io](https://start.spring.io):

| Setting       | Value                       |
|---------------|-----------------------------|
| Project       | Maven                       |
| Language      | Java                        |
| Spring Boot   | 3.3.6                       |
| Group         | com.pdelebarre               |
| Artifact      | guitar-tutorial              |
| Name          | GuitarTutorial               |
| Package name  | com.pdelebarre.guitartutorial |
| Packaging     | Jar                         |
| Java          | 21                          |

**Dependencies to add:**
- Spring Web
- Spring Data JPA
- Spring Boot DevTools
- Spring Boot Actuator
- Validation
- Flyway Migration
- PostgreSQL Driver
- H2 Database
- Lombok
