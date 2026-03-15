import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';

// Mock react-pdf
vi.mock('react-pdf', () => ({
  Document: ({ children }: any) => <div data-testid="pdf-document">{children}</div>,
  Page: () => <div data-testid="pdf-page">PDF Page</div>,
  pdfjs: { GlobalWorkerOptions: { workerSrc: '' }, version: '3.11.174' },
}));

// Mock hooks
vi.mock('../../hooks/useSongs', () => ({
  useAnnotations: vi.fn(() => ({
    data: [
      {
        id: 1,
        songSlug: 'test-song',
        pageNumber: 1,
        x: 10,
        y: 20,
        width: 20,
        height: 2,
        type: 'highlight',
        content: null,
        color: '#fbbf24',
        createdAt: '2024-01-01T00:00:00',
      },
    ],
  })),
  useAddAnnotation: vi.fn(() => ({ mutate: vi.fn() })),
  useDeleteAnnotation: vi.fn(() => ({ mutate: vi.fn() })),
}));

import PdfViewer from './PdfViewer';

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: false } },
});

describe('PdfViewer', () => {
  it('renders PDF viewer with toolbar', () => {
    render(
      <QueryClientProvider client={queryClient}>
        <PdfViewer pdfUrl="/api/songs/test/tablature" slug="test-song" />
      </QueryClientProvider>
    );
    expect(screen.getByText('Highlight')).toBeInTheDocument();
    expect(screen.getByText('Note')).toBeInTheDocument();
    expect(screen.getByText('Export')).toBeInTheDocument();
  });

  it('renders PDF document', () => {
    render(
      <QueryClientProvider client={queryClient}>
        <PdfViewer pdfUrl="/api/songs/test/tablature" slug="test-song" />
      </QueryClientProvider>
    );
    expect(screen.getByTestId('pdf-document')).toBeInTheDocument();
  });
});
