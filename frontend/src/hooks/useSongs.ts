import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { songApi, commentApi, annotationApi, preferenceApi, playlistApi } from '../lib/api';

export function useSongs() {
  return useQuery({
    queryKey: ['songs'],
    queryFn: async () => {
      const res = await songApi.getAll();
      return res.data;
    },
  });
}

export function useSong(slug: string) {
  return useQuery({
    queryKey: ['songs', slug],
    queryFn: async () => {
      const res = await songApi.getBySlug(slug);
      return res.data;
    },
    enabled: !!slug,
  });
}

export function useSearchSongs(query: string) {
  return useQuery({
    queryKey: ['songs', 'search', query],
    queryFn: async () => {
      const res = await songApi.search(query);
      return res.data;
    },
    enabled: query.length > 0,
  });
}

export function useScanSongs() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: songApi.scan,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['songs'] });
    },
  });
}

export function useComments(slug: string) {
  return useQuery({
    queryKey: ['comments', slug],
    queryFn: async () => {
      const res = await commentApi.getBySong(slug);
      return res.data;
    },
    enabled: !!slug,
  });
}

export function useAddComment(slug: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (comment: { content: string; timestampSeconds?: number }) =>
      commentApi.add(slug, comment),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['comments', slug] });
    },
  });
}

export function useDeleteComment(slug: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => commentApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['comments', slug] });
    },
  });
}

export function useAnnotations(slug: string) {
  return useQuery({
    queryKey: ['annotations', slug],
    queryFn: async () => {
      const res = await annotationApi.getBySong(slug);
      return res.data;
    },
    enabled: !!slug,
  });
}

export function useAddAnnotation(slug: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (annotation: Partial<import('../types').PdfAnnotation>) =>
      annotationApi.add(slug, annotation),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['annotations', slug] });
    },
  });
}

export function useDeleteAnnotation(slug: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => annotationApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['annotations', slug] });
    },
  });
}

export function usePreference(slug: string) {
  return useQuery({
    queryKey: ['preferences', slug],
    queryFn: async () => {
      const res = await preferenceApi.getBySlug(slug);
      return res.data;
    },
    enabled: !!slug,
  });
}

export function useUpdatePreference(slug: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (pref: Partial<import('../types').UserPreference>) =>
      preferenceApi.upsert(slug, pref),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['preferences', slug] });
      queryClient.invalidateQueries({ queryKey: ['songs'] });
    },
  });
}

export function usePlaylists() {
  return useQuery({
    queryKey: ['playlists'],
    queryFn: async () => {
      const res = await playlistApi.getAll();
      return res.data;
    },
  });
}

export function usePlaylist(id: number) {
  return useQuery({
    queryKey: ['playlists', id],
    queryFn: async () => {
      const res = await playlistApi.getById(id);
      return res.data;
    },
    enabled: !!id,
  });
}

export function useCreatePlaylist() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (playlist: { name: string; description?: string }) =>
      playlistApi.create(playlist),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['playlists'] });
    },
  });
}

export function useDeletePlaylist() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => playlistApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['playlists'] });
    },
  });
}

export function useAddPlaylistItem(playlistId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (songSlug: string) => playlistApi.addItem(playlistId, songSlug),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['playlists', playlistId] });
    },
  });
}

export function useRemovePlaylistItem(playlistId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (itemId: number) => playlistApi.removeItem(playlistId, itemId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['playlists', playlistId] });
    },
  });
}
