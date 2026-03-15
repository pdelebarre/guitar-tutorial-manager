export interface Song {
  id: number;
  slug: string;
  title: string;
  artist: string | null;
  videoPath: string;
  hasSrt: boolean;
  hasPdf: boolean;
  genre: string | null;
  durationSeconds: number | null;
  preference: UserPreference | null;
  createdAt: string;
}

export interface UserPreference {
  id: number | null;
  songSlug: string;
  level: number | null;
  favorite: boolean;
  customTitle: string | null;
  lastWatched: string | null;
  watchCount: number | null;
  notes: string | null;
}

export interface Comment {
  id: number;
  songSlug: string;
  content: string;
  timestampSeconds: number | null;
  createdAt: string;
  updatedAt: string;
}

export interface PdfAnnotation {
  id: number;
  songSlug: string;
  pageNumber: number;
  x: number;
  y: number;
  width: number;
  height: number;
  type: 'highlight' | 'note' | 'freehand';
  content: string | null;
  color: string;
  createdAt: string;
}

export interface Playlist {
  id: number;
  name: string;
  description: string | null;
  items: PlaylistItem[];
  createdAt: string;
}

export interface PlaylistItem {
  id: number;
  songSlug: string;
  songTitle: string;
  position: number;
}

export interface ApiResponse<T> {
  data: T;
  message: string | null;
  success: boolean;
}

export interface SrtCue {
  id: number;
  startTime: number;
  endTime: number;
  text: string;
}
