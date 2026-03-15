# API Reference

Base URL: `http://localhost:8080`

All responses use the envelope format:

```json
{
  "data": <T>,
  "message": "optional message",
  "success": true
}
```

Error responses:

```json
{
  "data": null,
  "message": "Error description",
  "success": false
}
```

---

## Songs

### GET /api/songs/

List all songs.

**Response**: `ApiResponse<SongDto[]>`

### GET /api/songs/{slug}

Get a single song by slug.

**Response**: `ApiResponse<SongDto>`

**404**: Song not found.

### GET /api/songs/search?q={query}

Search songs by title or artist (case-insensitive).

**Parameters**:
- `q` (required): Search query string

**Response**: `ApiResponse<SongDto[]>`

### POST /api/songs/scan

Scan the tutorials directory for new/updated songs.

**Response**: `ApiResponse<Integer>` — number of songs found.

### GET /api/songs/{slug}/stream

Stream video file with HTTP Range support.

**Headers**:
- `Range: bytes=0-` (optional, for partial content)

**Response**: `206 Partial Content` with `ResourceRegion` body.

**Content-Type**: `video/mp4`, `video/webm`, or `video/x-matroska` based on file extension.

### GET /api/songs/{slug}/subtitle

Get the SRT subtitle file for a song.

**Response**: `text/plain` SRT content.

**404**: Song not found or no SRT file.

### GET /api/songs/{slug}/tablature

Get the PDF tablature file for a song.

**Response**: `application/pdf` content.

**404**: Song not found or no PDF file.

---

## Comments

### GET /api/comments/{slug}

List comments for a song, ordered by creation date descending.

**Response**: `ApiResponse<CommentDto[]>`

### POST /api/comments/{slug}

Add a comment to a song.

**Request Body**:
```json
{
  "content": "Great tutorial!",
  "timestampSeconds": 42
}
```

- `content` (required): Comment text
- `timestampSeconds` (optional): Video timestamp in seconds

**Response**: `ApiResponse<CommentDto>`

### DELETE /api/comments/{id}

Delete a comment by ID.

**Response**: `204 No Content`

---

## PDF Annotations

### GET /api/annotations/{slug}

List annotations for a song's PDF.

**Response**: `ApiResponse<PdfAnnotationDto[]>`

### POST /api/annotations/{slug}

Add an annotation to a song's PDF.

**Request Body**:
```json
{
  "pageNumber": 1,
  "x": 100.0,
  "y": 200.0,
  "width": 150.0,
  "height": 30.0,
  "type": "highlight",
  "content": "Important section",
  "color": "#fbbf24"
}
```

**Response**: `ApiResponse<PdfAnnotationDto>`

### DELETE /api/annotations/{id}

Delete an annotation by ID.

**Response**: `204 No Content`

### GET /api/annotations/{slug}/export

Export all annotations for a song as JSON.

**Response**: `ApiResponse<PdfAnnotationDto[]>`

---

## User Preferences

### GET /api/preferences/{slug}

Get user preferences for a song.

**Response**: `ApiResponse<UserPreference>`

**404**: No preferences set (returns default).

### PUT /api/preferences/{slug}

Create or update preferences for a song.

**Request Body**:
```json
{
  "level": "intermediate",
  "favorite": true,
  "customTitle": "My Custom Name",
  "notes": "Practice the bridge section"
}
```

**Response**: `ApiResponse<UserPreference>`

---

## Playlists

### GET /api/playlists

List all playlists.

**Response**: `ApiResponse<PlaylistDto[]>`

### GET /api/playlists/{id}

Get a playlist by ID with its items.

**Response**: `ApiResponse<PlaylistDto>`

### POST /api/playlists

Create a new playlist.

**Request Body**:
```json
{
  "name": "Practice Set",
  "description": "Songs to practice this week"
}
```

**Response**: `ApiResponse<Playlist>`

### PUT /api/playlists/{id}

Update a playlist's name and description.

**Request Body**:
```json
{
  "name": "Updated Name",
  "description": "Updated description"
}
```

**Response**: `ApiResponse<Playlist>`

### DELETE /api/playlists/{id}

Delete a playlist and all its items.

**Response**: `204 No Content`

### POST /api/playlists/{id}/items

Add a song to a playlist (appended at the end).

**Parameters**:
- `songSlug` (required): The slug of the song to add

**Response**: `ApiResponse<PlaylistItem>`

### DELETE /api/playlists/{playlistId}/items/{itemId}

Remove an item from a playlist.

**Response**: `204 No Content`

### PUT /api/playlists/{id}/reorder

Reorder items in a playlist.

**Request Body**: `[3, 1, 2]` — array of item IDs in desired order.

**Response**: `204 No Content`

---

## DTOs

### SongDto

```json
{
  "id": 1,
  "slug": "artist-song-title",
  "title": "Song Title",
  "artist": "Artist",
  "genre": null,
  "durationSeconds": null,
  "hasSrt": true,
  "hasPdf": true,
  "preference": { ... },
  "createdAt": "2024-01-01T00:00:00"
}
```

### PlaylistDto

```json
{
  "id": 1,
  "name": "Practice Set",
  "description": "...",
  "items": [
    {
      "id": 1,
      "songSlug": "artist-song-title",
      "songTitle": "Song Title",
      "position": 0
    }
  ],
  "createdAt": "2024-01-01T00:00:00"
}
```
