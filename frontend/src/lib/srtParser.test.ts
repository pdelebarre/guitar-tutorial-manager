import { describe, it, expect } from 'vitest';
import { parseSrt, formatTime } from './srtParser';

describe('parseSrt', () => {
  it('parses a valid SRT string', () => {
    const srt = `1
00:00:01,000 --> 00:00:04,000
Hello world

2
00:00:05,500 --> 00:00:08,200
Second subtitle`;

    const cues = parseSrt(srt);
    expect(cues).toHaveLength(2);
    expect(cues[0].id).toBe(1);
    expect(cues[0].startTime).toBeCloseTo(1.0);
    expect(cues[0].endTime).toBeCloseTo(4.0);
    expect(cues[0].text).toBe('Hello world');
    expect(cues[1].startTime).toBeCloseTo(5.5);
    expect(cues[1].text).toBe('Second subtitle');
  });

  it('handles empty input', () => {
    expect(parseSrt('')).toHaveLength(0);
  });

  it('handles multi-line subtitles', () => {
    const srt = `1
00:00:01,000 --> 00:00:04,000
Line one
Line two`;

    const cues = parseSrt(srt);
    expect(cues[0].text).toBe('Line one\nLine two');
  });
});

describe('formatTime', () => {
  it('formats seconds correctly', () => {
    expect(formatTime(0)).toBe('0:00');
    expect(formatTime(65)).toBe('1:05');
    expect(formatTime(3661)).toBe('1:01:01');
  });
});
