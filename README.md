# Guitar Tutorial Manager

A full-stack web application for managing guitar tutorial videos, tablatures (PDF), and subtitles (SRT). Browse your tutorial library, stream videos with subtitle support, annotate PDFs, leave timestamped comments, and organize songs into playlists.

## Tech Stack

| Layer    | Technology                                              |
|----------|---------------------------------------------------------|
| Backend  | Java 21, Spring Boot 3.3.6, Spring Data JPA, Flyway    |
| Frontend | React 18, TypeScript, Vite, Tailwind CSS, TanStack Query |
| Database | H2 (dev/test), PostgreSQL 16 (production)               |
| Infra    | Docker, docker-compose, GitHub Actions CI               |

## Features

- **Video Streaming** — HTTP Range (206 Partial Content) support for mp4/webm/mkv
- **SRT Subtitles** — parsed and displayed as overlay on the custom video player
- **PDF Tablature Viewer** — page navigation, highlight & note annotations, export
- **Timestamped Comments** — click a timestamp to jump to that point in the video
- **Playlists** — create, reorder, manage ordered song collections
- **User Preferences** — difficulty level, favorites, watch count, custom notes
- **Dark Mode** — Tailwind class-based toggle with persistent theme
- **Filesystem Scanning** — recursively discovers tutorials from a configurable directory
- **Search & Filter** — by title, artist, level, favorites, available resources

## Project Structure

```
├── backend/                  # Spring Boot API
│   ├── src/main/java/...     # Controllers, services, entities, DTOs
│   ├── src/main/resources/   # Config, Flyway migrations
│   ├── src/test/             # Unit tests (Jacoco ≥50%)
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                 # React SPA
│   ├── src/
│   │   ├── components/       # Layout, VideoPlayer, PdfViewer, common
│   │   ├── pages/            # SongLibrary, SongDetail, Playlists, Settings
│   │   ├── hooks/            # TanStack Query hooks
│   │   ├── lib/              # API client, SRT parser
│   │   ├── store/            # Zustand theme store
│   │   └── types/            # TypeScript interfaces
│   ├── Dockerfile
│   └── package.json
├── docker-compose.yml        # Production stack
├── docker-compose.dev.yml    # Development overrides
├── .github/workflows/ci.yml  # CI pipeline
└── docs/                     # Architecture, API, Development, Deployment
```

## Quick Start (Local Development)

### Prerequisites

- Java 21 (e.g., `brew install openjdk@21`)
- Node.js 20 (e.g., `brew install node@20` or use nvm)
- A directory of guitar tutorial files (videos, PDFs, SRTs)

### Backend

```bash
cd backend
export TUTORIALS_PATH=/path/to/your/tutorials
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The API starts at http://localhost:8080. Scan tutorials:

```bash
curl -X POST http://localhost:8080/api/songs/scan
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Opens at http://localhost:5173 with API proxy to :8080.

## Docker Deployment

```bash
cp .env.example .env
# Edit .env — set TUTORIALS_DIR and Postgres credentials
docker compose up -d
```

Frontend at http://localhost:3000, API at http://localhost:8080.

See [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) for Synology NAS instructions.

## API Overview

All responses use a consistent JSON envelope:

```json
{ "data": <T>, "message": "...", "success": true }
```

| Method | Endpoint                          | Description              |
|--------|-----------------------------------|--------------------------|
| GET    | `/api/songs/`                     | List all songs           |
| GET    | `/api/songs/{slug}`               | Get song by slug         |
| GET    | `/api/songs/search?q=`            | Search songs             |
| POST   | `/api/songs/scan`                 | Scan tutorials directory |
| GET    | `/api/songs/{slug}/stream`        | Stream video (Range)     |
| GET    | `/api/songs/{slug}/subtitle`      | Get SRT subtitle         |
| GET    | `/api/songs/{slug}/tablature`     | Get PDF tablature        |
| GET    | `/api/comments/{slug}`            | List comments            |
| POST   | `/api/comments/{slug}`            | Add comment              |
| GET    | `/api/annotations/{slug}`         | List annotations         |
| POST   | `/api/annotations/{slug}`         | Add annotation           |
| GET    | `/api/preferences/{slug}`         | Get preferences          |
| PUT    | `/api/preferences/{slug}`         | Update preferences       |
| GET    | `/api/playlists`                  | List playlists           |
| POST   | `/api/playlists`                  | Create playlist          |
| PUT    | `/api/playlists/{id}`             | Update playlist          |
| DELETE | `/api/playlists/{id}`             | Delete playlist          |

Full API docs: [docs/API.md](docs/API.md)

## Testing

```bash
# Backend (with Jacoco coverage)
cd backend && ./mvnw test

# Frontend
cd frontend && npm run test:run
```

## Tutorial Directory Structure

The scanner supports two layouts:

```
tutorials/
├── Artist - Song Title/          # Per-song subdirectory
│   ├── Artist - Song Title.mp4
│   ├── Artist - Song Title.srt
│   └── Artist - Song Title.pdf
├── another-song.mp4              # Flat structure
├── another-song.srt
└── another-song.pdf
```

Supported video formats: `.mp4`, `.webm`, `.mkv`

## License

MIT
