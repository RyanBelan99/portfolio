import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

import { profile } from './profile';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './app.html',
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      min-height: 100vh;
    }
    .top,
    main,
    footer {
      width: 100%;
      max-width: 60rem;
      margin: 0 auto;
      padding: 0 1.25rem;
    }
    .top {
      padding-top: 1.25rem;
    }
    .home {
      color: var(--text);
      font-weight: 600;
      text-decoration: none;
      letter-spacing: -0.01em;
    }
    main {
      flex: 1;
      padding-bottom: 4rem;
    }
    footer {
      padding-top: 1.5rem;
      padding-bottom: 2rem;
      border-top: 1px solid var(--border);
      color: var(--muted);
      font-size: 0.875rem;
      line-height: 1.6;
    }
    footer a {
      color: inherit;
    }
  `,
})
export class App {
  protected readonly profile = profile;
}
