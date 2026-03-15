import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import SongLibrary from './SongLibrary';

// Mock the useSongs hooks
vi.mock('../hooks/useSongs', () => ({
  useSongs: vi.fn(() => ({
    data: [
      {
        id: 1,
        slug: 'wonderwall',
        title: 'Wonderwall',
        artist: 'Oasis',
        hasSrt: true,
        hasPdf: true,
        genre: 'Rock',
        preference: { level: 3, favorite: true },
        createdAt: '2024-01-01T00:00:00',
      },
      {
        id: 2,
        slug: 'hotel-california',
        title: 'Hotel California',
        artist: 'Eagles',
        hasSrt: false,
        hasPdf: true,
        genre: 'Rock',
        preference: null,
        createdAt: '2024-01-02T00:00:00',
      },
    ],
    isLoading: false,
  })),
  useScanSongs: vi.fn(() => ({
    mutate: vi.fn(),
    isPending: false,
  })),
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

describe('SongLibrary', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('renders the song library page', () => {
    renderWithProviders(<SongLibrary />);
    expect(screen.getByText('Wonderwall')).toBeInTheDocument();
    expect(screen.getByText('Hotel California')).toBeInTheDocument();
  });

  it('renders search input', () => {
    renderWithProviders(<SongLibrary />);
    expect(screen.getByPlaceholderText(/search/i)).toBeInTheDocument();
  });

  it('shows song artist names', () => {
    renderWithProviders(<SongLibrary />);
    expect(screen.getByText('Oasis')).toBeInTheDocument();
    expect(screen.getByText('Eagles')).toBeInTheDocument();
  });
});
