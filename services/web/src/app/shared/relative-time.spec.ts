import { relativeTime } from './relative-time';

describe('relativeTime', () => {
  const now = new Date('2026-06-15T12:00:00Z');

  it('uses the largest whole unit', () => {
    expect(relativeTime('2026-06-12T12:00:00Z', now)).toBe('3 days ago');
    expect(relativeTime('2026-05-01T12:00:00Z', now)).toBe('last month');
    expect(relativeTime('2024-06-15T12:00:00Z', now)).toBe('2 years ago');
    expect(relativeTime('2026-06-15T09:00:00Z', now)).toBe('3 hours ago');
  });

  it('says "just now" under a minute', () => {
    expect(relativeTime('2026-06-15T11:59:30Z', now)).toBe('just now');
  });
});
