import type { ApiResponse, Song, Comment, PdfAnnotation, UserPreference, Playlist, PlaylistItem } from '../types';

const API_BASE = '/api';

async function fetchApi<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${url}`, {
    headers: { 'Content-Type': 'application/json', ...options?.headers },
    ...options,
  });
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: 'Request failed' }));
    throw new Error(error.message || `HTTP ${response.status}`);
  }
  return response.json();
}

// Songs
export const songApi = {
  getAll: () => fetchApi<ApiResponse<Song[]>>('/songs/'),
  getBySlug: (slug: string) => fetchApi<ApiResponse<Song>>(`/songs/${slug}`),
  search: (query: string) => fetchApi<ApiResponse<Song[]>>(`/songs/search?q=${encodeURIComponent(query)}`),
  scan: () => fetchApi<ApiResponse<number>>('/songs/scan', { method: 'POST' }),
  getStreamUrl: (slug: string) => `${API_BASE}/songs/${slug}/stream`,
  getSubtitleUrl: (slug: string) => `${API_BASE}/songs/${slug}/subtitle`,
  getTablatureUrl: (slug: string) => `${API_BASE}/songs/${slug}/tablature`,
};

// Comments
export const commentApi = {
  getBySong: (slug: string) => fetchApi<ApiResponse<Comment[]>>(`/comments/${slug}`),
  add: (slug: string, comment: Partial<Comment>) =>
    fetchApi<ApiResponse<Comment>>(`/comments/${slug}`, {
      method: 'POST',
      body: JSON.stringify(comment),
    }),
  update: (id: number, comment: Partial<Comment>) =>
    fetchApi<ApiResponse<Comment>>(`/comments/${id}`, {
      method: 'PUT',
      body: JSON.stringify(comment),
    }),
  delete: (id: number) =>
    fetchApi<ApiResponse<void>>(`/comments/${id}`, { method: 'DELETE' }),
};

// Annotations
export const annotationApi = {
  getBySong: (slug: string) => fetchApi<ApiResponse<PdfAnnotation[]>>(`/annotations/${slug}`),
  add: (slug: string, annotation: Partial<PdfAnnotation>) =>
    fetchApi<ApiResponse<PdfAnnotation>>(`/annotations/${slug}`, {
      method: 'POST',
      body: JSON.stringify(annotation),
    }),
  update: (id: number, annotation: Partial<PdfAnnotation>) =>
    fetchApi<ApiResponse<PdfAnnotation>>(`/annotations/${id}`, {
      method: 'PUT',
      body: JSON.stringify(annotation),
    }),
  delete: (id: number) =>
    fetchApi<ApiResponse<void>>(`/annotations/${id}`, { method: 'DELETE' }),
  export: (slug: string) => fetchApi<ApiResponse<PdfAnnotation[]>>(`/annotations/${slug}/export`),
};

// Preferences
export const preferenceApi = {
  getAll: () => fetchApi<ApiResponse<UserPreference[]>>('/preferences'),
  getBySlug: (slug: string) => fetchApi<ApiResponse<UserPreference>>(`/preferences/${slug}`),
  upsert: (slug: string, preference: Partial<UserPreference>) =>
    fetchApi<ApiResponse<UserPreference>>(`/preferences/${slug}`, {
      method: 'PUT',
      body: JSON.stringify(preference),
    }),
};

// Playlists
export const playlistApi = {
  getAll: () => fetchApi<ApiResponse<Playlist[]>>('/playlists'),
  getById: (id: number) => fetchApi<ApiResponse<Playlist>>(`/playlists/${id}`),
  create: (playlist: Partial<Playlist>) =>
    fetchApi<ApiResponse<Playlist>>('/playlists', {
      method: 'POST',
      body: JSON.stringify(playlist),
    }),
  update: (id: number, playlist: Partial<Playlist>) =>
    fetchApi<ApiResponse<Playlist>>(`/playlists/${id}`, {
      method: 'PUT',
      body: JSON.stringify(playlist),
    }),
  delete: (id: number) =>
    fetchApi<ApiResponse<void>>(`/playlists/${id}`, { method: 'DELETE' }),
  addItem: (playlistId: number, songSlug: string) =>
    fetchApi<ApiResponse<PlaylistItem>>(`/playlists/${playlistId}/items`, {
      method: 'POST',
      body: JSON.stringify({ songSlug }),
    }),
  removeItem: (playlistId: number, itemId: number) =>
    fetchApi<ApiResponse<void>>(`/playlists/${playlistId}/items/${itemId}`, { method: 'DELETE' }),
  reorder: (playlistId: number, itemIds: number[]) =>
    fetchApi<ApiResponse<void>>(`/playlists/${playlistId}/items/reorder`, {
      method: 'PUT',
      body: JSON.stringify(itemIds),
    }),
};
