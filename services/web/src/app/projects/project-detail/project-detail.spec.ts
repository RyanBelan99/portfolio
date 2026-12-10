import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Title } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';

import { detail } from '../testing';
import { ProjectDetailPage } from './project-detail';

describe('ProjectDetailPage', () => {
  let http: HttpTestingController;

  function render(name: string) {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(ProjectDetailPage);
    fixture.componentRef.setInput('name', name);
    // Render and start the request; whenStable() would wait for the request to be answered.
    TestBed.tick();
    return fixture;
  }

  afterEach(() => http.verify());

  it('renders the README with heading ids intact, and titles the page', async () => {
    const fixture = render('homelab');
    http
      .expectOne('/api/projects/homelab')
      .flush(detail('homelab', '<h2 id="setup">Setup</h2><p><a href="#setup">jump</a></p>'));
    await fixture.whenStable();

    const readme = fixture.nativeElement.querySelector('article.readme') as HTMLElement;
    expect(readme.querySelector('h2#setup')?.textContent).toBe('Setup');
    expect(fixture.nativeElement.querySelector('h1').textContent).toBe('homelab');
    expect(TestBed.inject(Title).getTitle()).toBe('homelab · Ryan Belan');
  });

  it('keeps in-page README links on this page', async () => {
    const fixture = render('homelab');
    http
      .expectOne('/api/projects/homelab')
      .flush(detail('homelab', '<h2 id="setup">Setup</h2><a id="jump" href="#setup">jump</a>'));
    await fixture.whenStable();

    const heading = fixture.nativeElement.querySelector('#setup') as HTMLElement;
    heading.scrollIntoView = vi.fn();
    const click = new MouseEvent('click', { bubbles: true, cancelable: true });
    fixture.nativeElement.querySelector('#jump').dispatchEvent(click);

    expect(click.defaultPrevented).toBe(true);
    expect(heading.scrollIntoView).toHaveBeenCalled();
  });

  it('says when a project has no README', async () => {
    const fixture = render('bare');
    http.expectOne('/api/projects/bare').flush(detail('bare', null));
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('This project has no README yet.');
  });

  it('shows not found for an unknown project', async () => {
    const fixture = render('nope');
    http
      .expectOne('/api/projects/nope')
      .flush({ error: 'x' }, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('h1').textContent).toBe('Project not found');
    expect(TestBed.inject(Title).getTitle()).toBe('Not found · Ryan Belan');
  });

  it('encodes the name in the API URL', () => {
    render('a b');
    http.expectOne('/api/projects/a%20b').flush(null, { status: 404, statusText: 'Not Found' });
  });
});
