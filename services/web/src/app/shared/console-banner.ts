import { profile } from '../profile';

const BANNER = String.raw`
 ____  ____
|  _ \| __ )   PORTAL // ${profile.callsign}
| |_) |  _ \   You opened the console. Here's a secret message for you.
|  _ <| |_) |
|_| \_\____/   ${profile.role}, ${profile.status.toLowerCase()}.
`;

/**
 * A note for whoever opens DevTools: usually an engineer, sometimes a curious recruiter. Either
 * way, the people this site is for.
 */
export function printBanner(log: (...args: unknown[]) => void = console.log): void {
  log(`%c${BANNER}`, 'color: #ffb000; font-family: monospace; line-height: 1.2');
  log(
    `%cHiring? %c${profile.email}%c\nSource: ${profile.sourceUrl}`,
    'color: inherit',
    'color: #ffb000; font-weight: bold',
    'color: inherit',
  );
}
