import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { profile } from '../profile';
import { Home } from './home';

describe('Home', () => {
  async function render(): Promise<HTMLElement> {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(Home);
    await fixture.whenStable();
    return fixture.nativeElement;
  }

  it('leads with the name and the role, as real text', async () => {
    const page = await render();

    expect(page.querySelector('h1')?.textContent).toBe(profile.name);
    // The typewriter effect is CSS only: the text is in the page from the start.
    expect(page.querySelector('.role .typed')?.textContent).toBe(profile.role);
  });

  it('has the four sections the nav jumps to, in order', async () => {
    const page = await render();

    const ids = [...page.querySelectorAll('section[id]')].map((section) => section.id);
    expect(ids).toEqual(['top', 'dossier', 'record', 'ops', 'contact']);
  });

  it('lists every role, with its key results highlighted', async () => {
    const page = await render();

    expect(page.querySelectorAll('.entry').length).toBe(profile.experience.length);
    const highlights = [...page.querySelectorAll('.entry mark')].map((mark) => mark.textContent);
    expect(highlights).toContain('weeks to days');
    expect(page.textContent).not.toContain('[[');
  });

  it('links each project to its README page', async () => {
    const page = await render();

    const first = page.querySelector('#ops a.card');
    expect(first?.getAttribute('href')).toBe('/projects/portfolio');
  });

  it('offers email and the outbound links, without a phone number', async () => {
    const page = await render();

    const links = [...page.querySelectorAll('#contact a')].map((a) => a.getAttribute('href'));
    expect(links).toEqual([`mailto:${profile.email}`, '/go/github', '/go/linkedin']);
    expect(page.textContent).not.toMatch(/\d{3}[.\s-]\d{3}[.\s-]\d{4}/);
  });
});
