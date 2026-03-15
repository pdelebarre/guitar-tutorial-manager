import type { SrtCue } from '../types';

function parseTimestamp(timestamp: string): number {
  const parts = timestamp.trim().split(':');
  const [hours, minutes] = parts.map(Number);
  const [seconds, millis] = parts[2].split(',').map(Number);
  return hours * 3600 + minutes * 60 + seconds + millis / 1000;
}

export function parseSrt(srtContent: string): SrtCue[] {
  const cues: SrtCue[] = [];
  const blocks = srtContent.trim().split(/\n\s*\n/);

  for (const block of blocks) {
    const lines = block.trim().split('\n');
    if (lines.length < 3) continue;

    const id = parseInt(lines[0], 10);
    const timeParts = lines[1].split(' --> ');
    if (timeParts.length !== 2) continue;

    const startTime = parseTimestamp(timeParts[0]);
    const endTime = parseTimestamp(timeParts[1]);
    const text = lines.slice(2).join('\n');

    cues.push({ id, startTime, endTime, text });
  }

  return cues;
}

export function formatTime(seconds: number): string {
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = Math.floor(seconds % 60);
  if (h > 0) return `${h}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;
  return `${m}:${s.toString().padStart(2, '0')}`;
}
