import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <h1>Page not found</h1>
    <p>There is nothing at this address.</p>
    <a routerLink="/">← All projects</a>
  `,
  styles: `
    :host {
      display: block;
      max-width: var(--wrap);
      margin-inline: auto;
      padding: 4rem var(--gutter);
    }
    h1 {
      margin: 0 0 0.5rem;
      letter-spacing: -0.02em;
    }
    p {
      color: var(--muted);
    }
    a {
      color: var(--accent);
      text-decoration: none;
    }
  `,
})
export class NotFound {}
