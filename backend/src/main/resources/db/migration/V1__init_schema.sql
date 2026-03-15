CREATE TABLE songs (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug            VARCHAR(255) NOT NULL,
    title           VARCHAR(255),
    artist          VARCHAR(255),
    video_path      VARCHAR(1024),
    srt_path        VARCHAR(1024),
    pdf_path        VARCHAR(1024),
    genre           VARCHAR(255),
    duration_seconds INTEGER,
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    CONSTRAINT uq_songs_slug UNIQUE (slug)
);

CREATE TABLE user_preferences (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    song_slug    VARCHAR(255),
    level        INTEGER,
    favorite     BOOLEAN,
    custom_title VARCHAR(255),
    last_watched TIMESTAMP,
    watch_count  INTEGER,
    notes        TEXT
);

CREATE TABLE comments (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    song_slug         VARCHAR(255),
    content           TEXT NOT NULL,
    timestamp_seconds INTEGER,
    created_at        TIMESTAMP,
    updated_at        TIMESTAMP
);

CREATE TABLE pdf_annotations (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    song_slug   VARCHAR(255),
    page_number INTEGER,
    x           FLOAT,
    y           FLOAT,
    width       FLOAT,
    height      FLOAT,
    type        VARCHAR(255),
    content     TEXT,
    color       VARCHAR(50),
    created_at  TIMESTAMP
);

CREATE TABLE playlists (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);

CREATE TABLE playlist_items (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    playlist_id BIGINT,
    song_slug   VARCHAR(255),
    position    INTEGER,
    CONSTRAINT fk_playlist_items_playlist FOREIGN KEY (playlist_id) REFERENCES playlists (id) ON DELETE CASCADE
);
