# Deployment Guide

## Docker Compose (Generic)

### 1. Prepare Environment

```bash
cp .env.example .env
```

Edit `.env`:
```
TUTORIALS_DIR=/path/to/your/tutorials
POSTGRES_DB=guitartutorial
POSTGRES_USER=guitar
POSTGRES_PASSWORD=your-secure-password
```

### 2. Build and Start

```bash
docker compose up -d --build
```

### 3. Verify

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/actuator/health
- Scan tutorials: `curl -X POST http://localhost:8080/api/songs/scan`

---

## Synology DS918+ Deployment

### Prerequisites

- DSM 7.x with Container Manager (Docker) installed
- SSH access enabled (Control Panel → Terminal & SNMP)
- A shared folder for your guitar tutorials (e.g., `/volume1/music/guitar-tutorials`)

### Option A: Using Container Manager UI

#### 1. Upload Project Files

Copy the project to your Synology via File Station or SCP:

```bash
scp -r guitar-tutorial-manager admin@synology:/volume1/docker/guitar-tutorial-manager
```

#### 2. Create the .env File

SSH into the Synology:

```bash
ssh admin@synology
cd /volume1/docker/guitar-tutorial-manager
cp .env.example .env
nano .env
```

Set the values:
```
TUTORIALS_DIR=/tutorials
POSTGRES_DB=guitartutorial
POSTGRES_USER=guitar
POSTGRES_PASSWORD=your-secure-password
```

#### 3. Build and Run

```bash
cd /volume1/docker/guitar-tutorial-manager
sudo docker compose up -d --build
```

#### 4. Map the Tutorials Volume

In `docker-compose.yml`, the backend mounts `${TUTORIALS_DIR}:/tutorials`. Update `TUTORIALS_DIR` in `.env` to point to your Synology shared folder:

```
TUTORIALS_DIR=/volume1/music/guitar-tutorials
```

### Option B: Using Portainer (if installed)

1. Open Portainer at `http://synology:9000`
2. Go to Stacks → Add Stack
3. Upload the `docker-compose.yml` and set environment variables
4. Deploy the stack

### Network Configuration

#### Reverse Proxy (recommended)

In DSM, go to Control Panel → Login Portal → Advanced → Reverse Proxy:

| Rule Name         | Source               | Destination              |
|-------------------|----------------------|--------------------------|
| Guitar Tutorial   | HTTPS :443 /guitar   | HTTP localhost:3000      |

This gives you `https://synology.local/guitar`.

#### Direct Port Access

Or access directly:
- Frontend: `http://synology:3000`
- API: `http://synology:8080`

### Persistent Storage

The `docker-compose.yml` uses a named volume `pgdata` for PostgreSQL. Data survives container restarts and rebuilds.

To back up the database:

```bash
docker exec guitar-tutorial-manager-db-1 pg_dump -U guitar guitartutorial > backup.sql
```

### Performance Notes

The DS918+ has a Celeron J3455 quad-core CPU and typically 4-8GB RAM. This application is lightweight:

- Backend: ~256MB heap
- Frontend: nginx serves static files, minimal resources
- PostgreSQL: ~128MB for this use case

### Updating

```bash
cd /volume1/docker/guitar-tutorial-manager
git pull
sudo docker compose up -d --build
```

### Troubleshooting

**Container won't start**: Check logs with `docker compose logs backend` or `docker compose logs frontend`.

**Can't access tutorials**: Verify the volume mount path. On Synology, shared folders are at `/volume1/<folder-name>`.

**Database connection errors**: Ensure the `db` container is healthy: `docker compose ps`. PostgreSQL needs to be ready before the backend starts (handled by `depends_on` + healthcheck).

**Port conflicts**: If ports 3000 or 8080 are in use, change them in `docker-compose.yml` under the service's `ports` mapping.
