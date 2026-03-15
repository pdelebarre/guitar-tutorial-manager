import { describe, it, expect, vi, beforeEach } from 'vitest';
import { songApi, commentApi, playlistApi } from './api';

const mockFetch = vi.fn();
global.fetch = mockFetch;

describe('API Client', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('songApi', () => {
    it('getAll calls the correct endpoint', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve({ data: [], success: true }),
      });
      const result = await songApi.getAll();
      expect(mockFetch).toHaveBeenCalledWith(
        '/api/songs/',
        expect.objectContaining({
          headers: expect.objectContaining({ 'Content-Type': 'application/json' }),
        })
      );
      expect(result.success).toBe(true);
    });

    it('getBySlug calls the correct endpoint', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve({ data: { slug: 'test' }, success: true }),
      });
      await songApi.getBySlug('test');
      expect(mockFetch).toHaveBeenCalledWith(
        '/api/songs/test',
        expect.any(Object)
      );
    });

    it('search encodes query parameter', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve({ data: [], success: true }),
      });
      await songApi.search('hotel california');
      expect(mockFetch).toHaveBeenCalledWith(
        '/api/songs/search?q=hotel%20california',
        expect.any(Object)
      );
    });

    it('scan uses POST method', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve({ data: 5, success: true }),
      });
      await songApi.scan();
      expect(mockFetch).toHaveBeenCalledWith(
        '/api/songs/scan',
        expect.objectContaining({ method: 'POST' })
      );
    });

    it('getStreamUrl returns correct URL', () => {
      expect(songApi.getStreamUrl('test')).toBe('/api/songs/test/stream');
    });

    it('getSubtitleUrl returns correct URL', () => {
      expect(songApi.getSubtitleUrl('test')).toBe('/api/songs/test/subtitle');
    });
  });

  describe('commentApi', () => {
    it('add sends POST with body', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve({ data: { id: 1 }, success: true }),
      });
      await commentApi.add('test-song', { content: 'Great song!' });
      expect(mockFetch).toHaveBeenCalledWith(
        '/api/comments/test-song',
        expect.objectContaining({
          method: 'POST',
          body: JSON.stringify({ content: 'Great song!' }),
        })
      );
    });

    it('delete sends DELETE', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve({ success: true }),
      });
      await commentApi.delete(1);
      expect(mockFetch).toHaveBeenCalledWith(
        '/api/comments/1',
        expect.objectContaining({ method: 'DELETE' })
      );
    });
  });

  describe('error handling', () => {
    it('throws on non-ok response', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 404,
        json: () => Promise.resolve({ message: 'Not found' }),
      });
      await expect(songApi.getBySlug('nonexistent')).rejects.toThrow('Not found');
    });
  });
});
