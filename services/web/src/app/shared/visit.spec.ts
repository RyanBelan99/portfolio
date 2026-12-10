import { reportVisit } from './visit';

describe('reportVisit', () => {
  it('sends the referrer to /api/visits as JSON', async () => {
    const beacon = vi.fn((_url: string, _body: Blob) => true);

    reportVisit(beacon, 'https://news.ycombinator.com/');

    const [url, body] = beacon.mock.calls[0];
    expect(url).toBe('/api/visits');
    expect(body.type).toBe('application/json');
    expect(JSON.parse(await body.text())).toEqual({ referrer: 'https://news.ycombinator.com/' });
  });

  it('reports a direct visit as a null referrer', async () => {
    const beacon = vi.fn((_url: string, _body: Blob) => true);

    reportVisit(beacon, '');

    expect(JSON.parse(await beacon.mock.calls[0][1].text())).toEqual({ referrer: null });
  });

  it('never throws, with no beacon or a failing one', () => {
    expect(() => reportVisit(undefined, 'x')).not.toThrow();
    expect(() =>
      reportVisit(() => {
        throw new Error('blocked');
      }, 'x'),
    ).not.toThrow();
  });
});
