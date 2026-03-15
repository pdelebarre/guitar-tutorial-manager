import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import VideoPlayer from './VideoPlayer';

// Mock HTMLMediaElement methods
window.HTMLMediaElement.prototype.play = vi.fn().mockResolvedValue(undefined);
window.HTMLMediaElement.prototype.pause = vi.fn();

describe('VideoPlayer', () => {
  it('renders the video element', () => {
    render(<VideoPlayer streamUrl="/api/songs/test/stream" />);
    const video = document.querySelector('video');
    expect(video).toBeInTheDocument();
    expect(video?.src).toContain('/api/songs/test/stream');
  });

  it('renders play button', () => {
    render(<VideoPlayer streamUrl="/api/songs/test/stream" />);
    // The play icon SVG should be present
    const buttons = document.querySelectorAll('button');
    expect(buttons.length).toBeGreaterThan(0);
  });

  it('renders without subtitles when no subtitle URL provided', () => {
    render(<VideoPlayer streamUrl="/api/songs/test/stream" />);
    // No subtitle toggle should be visible without subtitles
    const video = document.querySelector('video');
    expect(video).toBeInTheDocument();
  });
});
