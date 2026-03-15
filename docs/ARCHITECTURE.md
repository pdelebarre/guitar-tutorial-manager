# Architecture

## Overview

Guitar Tutorial Manager is a full-stack application with a Spring Boot REST API backend and a React SPA frontend. It manages guitar tutorial media files (videos, PDFs, subtitles) stored on the filesystem and provides streaming, annotation, and playlist features.

## System Architecture

```
┌─────────────┐    ┌─────────────┐    ┌──────────────┐
│   Browser    │───▶│  Frontend   │───▶│   Backend    │
│  (React SPA) │    │  (nginx)    │    │ (Spring Boot)│
└─────────────┘    └─────────────┘    └──────┬───────┘
                                             │
                                    ┌────────┴────────┐
                                    │                 │
                              ┌─────▼─────┐   ┌──────▼──────┐
                              │ Database  │   │ Filesystem  │
                              │ (H2/PG)   │   │ (tutorials) │
                              └───────────┘   └─────────────┘
```

## Backend Architecture

### Layer Structure

```
controller/     → REST endpoints, request/response mapping
service/        → Business logic, filesystem scanning
repository/     → Spring Data JPA interfaces
entity/         → JPA entities mapped to database tables
dto/            → Data transfer objects (API contracts)
config/         → CORS, tutorials path configuration
exception/      → Custom exceptions and global error handler
```

### Key Design Decisions

**Slug-based identification**: Songs are identified by slugs (e.g., `artist-song-title`) derived from filenames, making URLs human-readable and filesystem-friendly.

**Filesystem scanning**: The `SongService.scanTutorialsDirectory()` method uses `Files.walk()` to discover video files recursively, then looks for sibling `.srt` and `.pdf` files. This supports both per-song subdirectories and flat layouts.

**HTTP Range streaming**: `VideoStreamingService` returns `ResourceRegion` objects for 206 Partial Content responses, enabling seek and progressive loading in the video player.

**Consistent API envelope**: All responses use `ApiResponse<T>` with `data`, `message`, and `success` fields.

**Database migration**: Flyway manages schema evolution. The initial migration (`V1__init_schema.sql`) creates all tables with `BIGINT GENERATED ALWAYS AS IDENTITY` for cross-database compatibility (H2 + PostgreSQL).

### Entity Relationships

```
Song (slug PK-like, unique)
  ├── UserPreference (1:1 via songSlug)
  ├── Comment (1:N via songSlug)
  └── PdfAnnotation (1:N via songSlug)

Playlist
  └── PlaylistItem (1:N, cascade ALL, orphanRemoval)
        └── songSlug → references Song
```

Relationships use `songSlug` (string) rather than foreign keys to Song's ID, keeping the playlist/comment system decoupled from the scanning lifecycle.

## Frontend Architecture

### State Management

- **Server state**: TanStack Query v5 manages all API data with automatic caching, refetching, and cache invalidation.
- **UI state**: Zustand store for theme (dark/light mode) with localStorage persistence.
- **No global app state**: Component-local state for filters, modals, and form inputs.

### Component Hierarchy

```
App
  └── Layout (sidebar + content area)
        ├── SongLibrary (grid/list, search, filters)
        ├── SongDetail
        │     ├── VideoPlayer (custom HTML5 + SRT overlay)
        │     ├── PdfViewer (react-pdf + annotations)
        │     └── Comments (timestamped)
        ├── PlaylistManager → PlaylistDetail
        └── Settings (theme, stats)
```

### API Layer

`src/lib/api.ts` provides typed fetch wrappers organized by domain: `songApi`, `commentApi`, `annotationApi`, `preferenceApi`, `playlistApi`. All use the `/api/` prefix which Vite proxies to the backend in dev and nginx proxies in production.

## Database

### Development/Test: H2

In-memory database with Flyway migrations. No installation required.

### Production: PostgreSQL 16

Runs as a Docker container alongside the application. Data persisted via Docker volume.

## Docker Architecture

### Production (`docker-compose.yml`)

```
services:
  db        → postgres:16-alpine (port 5432, healthcheck)
  backend   → Spring Boot JAR (port 8080, depends_on db)
  frontend  → nginx serving static + proxying /api/ (port 3000)
```

### Multi-stage Builds

- **Backend**: `maven:3.9-eclipse-temurin-21` → `eclipse-temurin:21-jre` (smaller runtime image)
- **Frontend**: `node:20-alpine` → `nginx:alpine` (static files only)
