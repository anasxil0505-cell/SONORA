-- SONORA local-first Room schema reference (SQLite).
-- These tables are a design artifact; wire them through Room entities/migrations
-- before enabling persistence. stream_reference must be supplied by an authorized provider.

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS tracks (
  id TEXT PRIMARY KEY NOT NULL,
  provider TEXT NOT NULL,
  provider_track_id TEXT NOT NULL,
  title TEXT NOT NULL,
  artist_name TEXT NOT NULL,
  album_name TEXT NOT NULL DEFAULT '',
  artwork_url TEXT NOT NULL DEFAULT '',
  duration_ms INTEGER NOT NULL DEFAULT 0 CHECK (duration_ms >= 0),
  preview_url TEXT NOT NULL DEFAULT '',
  stream_reference TEXT,
  availability TEXT NOT NULL DEFAULT 'unknown'
    CHECK (availability IN ('unknown','available','unavailable','restricted')),
  UNIQUE(provider, provider_track_id)
);

CREATE TABLE IF NOT EXISTS playlists (
  id TEXT PRIMARY KEY NOT NULL,
  name TEXT NOT NULL CHECK (length(trim(name)) BETWEEN 1 AND 80),
  description TEXT NOT NULL DEFAULT '',
  artwork_uri TEXT,
  created_at INTEGER NOT NULL,
  updated_at INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS playlist_tracks (
  playlist_id TEXT NOT NULL REFERENCES playlists(id) ON DELETE CASCADE,
  track_id TEXT NOT NULL REFERENCES tracks(id) ON DELETE RESTRICT,
  position INTEGER NOT NULL CHECK (position >= 0),
  added_at INTEGER NOT NULL,
  PRIMARY KEY (playlist_id, track_id),
  UNIQUE (playlist_id, position)
);
CREATE INDEX IF NOT EXISTS idx_playlist_tracks_track ON playlist_tracks(track_id);

CREATE TABLE IF NOT EXISTS library_entries (
  id TEXT PRIMARY KEY NOT NULL,
  item_type TEXT NOT NULL CHECK (item_type IN ('track','album','artist','playlist')),
  content_id TEXT NOT NULL,
  saved_at INTEGER NOT NULL,
  UNIQUE(item_type, content_id)
);
CREATE INDEX IF NOT EXISTS idx_library_saved_at ON library_entries(saved_at DESC);

CREATE TABLE IF NOT EXISTS play_history (
  id TEXT PRIMARY KEY NOT NULL,
  track_id TEXT NOT NULL REFERENCES tracks(id) ON DELETE CASCADE,
  played_at INTEGER NOT NULL,
  position_ms INTEGER NOT NULL DEFAULT 0 CHECK (position_ms >= 0)
);
CREATE INDEX IF NOT EXISTS idx_history_played_at ON play_history(played_at DESC);

CREATE TABLE IF NOT EXISTS queue_entries (
  id TEXT PRIMARY KEY NOT NULL,
  track_id TEXT NOT NULL REFERENCES tracks(id) ON DELETE CASCADE,
  position INTEGER NOT NULL CHECK (position >= 0),
  added_at INTEGER NOT NULL,
  UNIQUE(position)
);

-- Downloads are only valid when the content provider's written terms permit
-- local offline storage. Do not populate this table for preview-only URLs.
CREATE TABLE IF NOT EXISTS downloads (
  id TEXT PRIMARY KEY NOT NULL,
  track_id TEXT NOT NULL REFERENCES tracks(id) ON DELETE CASCADE,
  local_uri TEXT,
  state TEXT NOT NULL CHECK (state IN ('queued','downloading','complete','failed','expired')),
  bytes_written INTEGER NOT NULL DEFAULT 0 CHECK (bytes_written >= 0),
  licence_expiry INTEGER
);
CREATE INDEX IF NOT EXISTS idx_download_state ON downloads(state);
