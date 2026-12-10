import { DiagramRenderer, renderDiagrams } from './mermaid';

/** A README as the project-service sends it, inside an <article>. */
function readme(html: string): HTMLElement {
  const article = document.createElement('article');
  article.innerHTML = html;
  return article;
}

/** Stands in for Mermaid: returns an SVG that records what it was asked to draw. */
const fakeRender: DiagramRenderer = async (id, source) =>
  `<svg data-id="${id}"><desc>${source}</desc></svg>`;

const diagram = (source: string) => `<pre><code class="language-mermaid">${source}</code></pre>`;

describe('renderDiagrams', () => {
  it('replaces each Mermaid block with its diagram, leaving the rest of the README alone', async () => {
    const article = readme(diagram('flowchart LR') + '<p>Between</p>' + diagram('pie'));

    expect(await renderDiagrams(article, fakeRender)).toBe(2);

    const diagrams = article.querySelectorAll('div.mermaid-diagram > svg');
    expect(diagrams.length).toBe(2);
    expect(diagrams[0].textContent).toBe('flowchart LR');
    expect(article.querySelector('pre')).toBeNull();
    expect(article.querySelector('p')?.textContent).toBe('Between');
  });

  it('passes the source as text, with HTML escapes turned back', async () => {
    const render = vi.fn(fakeRender);

    await renderDiagrams(readme(diagram('flowchart LR\n  a --&gt; b')), render);

    expect(render).toHaveBeenCalledWith(expect.any(String), 'flowchart LR\n  a --> b');
  });

  it('gives every diagram its own id', async () => {
    const render = vi.fn(fakeRender);

    await renderDiagrams(readme(diagram('a') + diagram('b') + diagram('c')), render);

    const ids = render.mock.calls.map(([id]) => id);
    expect(new Set(ids).size).toBe(3);
  });

  it('leaves other code blocks alone, and never loads Mermaid without diagrams', async () => {
    const render = vi.fn(fakeRender);
    const article = readme('<pre><code class="language-java">var x = 1;</code></pre>');

    expect(await renderDiagrams(article, render)).toBe(0);

    expect(render).not.toHaveBeenCalled();
    expect(article.querySelector('code.language-java')?.textContent).toBe('var x = 1;');
  });

  it('keeps a broken diagram as code and still renders the others', async () => {
    const render: DiagramRenderer = async (id, source) => {
      if (source === 'broken') throw new Error('Parse error');
      return fakeRender(id, source);
    };
    const article = readme(diagram('broken') + diagram('pie'));

    expect(await renderDiagrams(article, render)).toBe(1);

    expect(article.querySelector('code.language-mermaid')?.textContent).toBe('broken');
    expect(article.querySelectorAll('div.mermaid-diagram').length).toBe(1);
  });
});
