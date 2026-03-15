import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import PlaylistManager from './PlaylistManager';

vi.mock('../hooks/useSongs', () => ({
  usePlaylists: vi.fn(() => ({
    data: [
      {
        id: 1,
        name: 'Rock Classics',
        description: 'Best rock songs to learn',
        items: [
          { id: 1, songSlug: 'wonderwall', songTitle: 'Wonderwall', position: 0 },
        ],
        createdAt: '2024-01-01T00:00:00',
      },
    ],
    isLoading: false,
  })),
  useCreatePlaylist: vi.fn(() => ({ mutate: vi.fn(), isPending: false })),
  useDeletePlaylist: vi.fn(() => ({ mutate: vi.fn() })),
}));

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: false } },
});

function renderWithProviders(ui: React.ReactElement) {
  return render(
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>{ui}</BrowserRouter>
    </QueryClientProvider>
  );
}

describe('PlaylistManager', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('renders the playlist manager page', () => {
    renderWithProviders(<PlaylistManager />);
    expect(screen.getByText('Playlists')).toBeInTheDocument();
  });

  it('displays playlist names', () => {
    renderWithProviders(<PlaylistManager />);
    expect(screen.getByText('Rock Classics')).toBeInTheDocument();
  });

  it('shows new playlist button', () => {
    renderWithProviders(<PlaylistManager />);
    expect(screen.getByText(/new playlist/i)).toBeInTheDocument();
  });
});
