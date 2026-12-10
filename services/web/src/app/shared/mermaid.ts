/** Renders one diagram's source to SVG markup. `id` must be unique on the page. */
export type DiagramRenderer = (id: string, source: string) => Promise<string>;

let mermaidReady: Promise<typeof import('mermaid').default> | undefined;

/**
 * Helper: the real renderer. Mermaid is large, so it is loaded with a dynamic `import()` on first
 * use: Angular puts it in its own file, and pages without diagrams never download it. It is
 * bundled with the app (served from this site), so the `script-src 'self'` policy allows it.
 * `securityLevel: 'strict'` makes Mermaid sanitize labels itself. `useMaxWidth: false` draws each
 * diagram at its natural size (wide ones scroll sideways) instead of shrinking labels until unreadable.
 */
export const mermaidRenderer: DiagramRenderer = async (id, source) => {
  mermaidReady ??= import('mermaid').then(({ default: mermaid }) => {
    mermaid.initialize({
      startOnLoad: false,
      securityLevel: 'strict',
      theme: matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'default',
      flowchart: { useMaxWidth: false },
      sequence: { useMaxWidth: false },
      state: { useMaxWidth: false },
      class: { useMaxWidth: false },
      er: { useMaxWidth: false },
    });
    return mermaid;
  });
  const mermaid = await mermaidReady;
  const { svg } = await mermaid.render(id, source);
  return svg;
};

/**
 * Turn every Mermaid code block inside `container` into a diagram, the way GitHub does.
 *
 * The project-service leaves a README's ```mermaid blocks as
 * `<pre><code class="language-mermaid">…source…</code></pre>`.
 *
 * TODO(you):
 *  1. Find the blocks: `container.querySelectorAll('pre > code.language-mermaid')`. None? Return 0
 *     right away, without calling `render` (so Mermaid is never downloaded).
 *  2. For each one, the diagram's source is the code element's `textContent` (not `innerHTML`:
 *     the server escaped `>` as `&gt;`, and textContent turns it back).
 *  3. `await render(id, source)` with a unique id per diagram, then build a
 *     `<div class="mermaid-diagram">` holding the SVG, and put it where the whole `<pre>` was
 *     (`pre.replaceWith(div)`).
 *  4. Render one at a time (a `for...of` loop with `await`): Mermaid isn't safe to run in parallel.
 *  5. If one diagram fails (a typo in a README), leave its code block in place, and still render
 *     the others: try/catch around each one.
 *
 * Tests: `mermaid.spec.ts`. They pass a fake `render`, so no real Mermaid is needed to test this.
 *
 * @returns how many diagrams were rendered
 */
export async function renderDiagrams(
  container: HTMLElement,
  render: DiagramRenderer = mermaidRenderer,
): Promise<number> {
  throw new Error('TODO: renderDiagrams');
}
