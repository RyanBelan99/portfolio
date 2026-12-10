import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { project } from '../testing';
import { ProjectList } from './project-list';

describe('ProjectList', () => {
  let http: HttpTestingController;

  function render() {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(ProjectList);
    // Render and start the request; whenStable() would wait for the request to be answered.
    TestBed.tick();
    return fixture;
  }

  afterEach(() => http.verify());

  it('shows a card per project, linking to its page', async () => {
    const fixture = render();
    http
      .expectOne('/api/projects')
      .flush([project('homelab'), project('connect-four', { topics: [] })]);
    await fixture.whenStable();

    const cards = fixture.nativeElement.querySelectorAll('a.card') as NodeListOf<HTMLAnchorElement>;
    expect(cards.length).toBe(2);
    expect(cards[0].getAttribute('href')).toBe('/projects/homelab');
    expect(cards[0].textContent).toContain('About homelab');
    expect(cards[0].querySelectorAll('.topics li').length).toBe(2);
    expect(cards[1].querySelector('.topics')).toBeNull();
  });

  it('says so when there are no projects', async () => {
    const fixture = render();
    http.expectOne('/api/projects').flush([]);
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('No projects yet.');
  });

  it('offers a retry when loading fails, and the retry works', async () => {
    const fixture = render();
    http
      .expectOne('/api/projects')
      .flush({ error: 'down' }, { status: 502, statusText: 'Bad Gateway' });
    await fixture.whenStable();

    const alert = fixture.nativeElement.querySelector('[role=alert]') as HTMLElement;
    expect(alert.textContent).toContain('could not be loaded');

    alert.querySelector('button')!.click();
    TestBed.tick();
    http.expectOne('/api/projects').flush([project('homelab')]);
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelectorAll('a.card').length).toBe(1);
  });
});
