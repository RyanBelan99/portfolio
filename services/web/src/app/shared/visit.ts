/**
 * Helper: report where this visit came from, once per page load. The gateway counts it by source
 * (`portfolio_visits_total`), without cookies or anything that identifies the visitor.
 *
 * `sendBeacon` is made for this: the browser sends it in the background, it can't slow the page,
 * and it isn't cancelled if the visitor leaves right away. Analytics must never break the page, so
 * every failure is swallowed.
 */
export function reportVisit(
  beacon: ((url: string, body: Blob) => boolean) | undefined = navigator.sendBeacon?.bind(
    navigator,
  ),
  referrer: string = document.referrer,
): void {
  try {
    const body = JSON.stringify({ referrer: referrer || null });
    beacon?.('/api/visits', new Blob([body], { type: 'application/json' }));
  } catch {
    // Deliberately ignored.
  }
}
