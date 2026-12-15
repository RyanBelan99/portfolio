import { ViewportScroller } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef, inject, viewChild } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

import { profile } from './profile';
import { SectionSpy } from './shared/section-spy';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './app.html',
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      min-height: 100svh;
    }
    .bar {
      position: sticky;
      top: 0;
      z-index: 10;
      height: var(--nav-h);
      border-bottom: 1px solid var(--border);
      background: color-mix(in oklch, var(--bg) 82%, transparent);
      backdrop-filter: blur(10px);
    }
    .bar-inner {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 1rem;
      height: 100%;
    }
    .mark {
      color: var(--bright);
      font-weight: 700;
      letter-spacing: 0.08em;
      text-decoration: none;
    }
    nav {
      display: flex;
      gap: 0.25rem;
    }
    nav a {
      display: inline-flex;
      gap: 1ch;
      padding: 0.375rem 0.5rem;
      color: var(--muted);
      font-size: var(--step--1);
      letter-spacing: 0.08em;
      text-decoration: none;
      text-transform: uppercase;
      white-space: nowrap;
    }
    nav a:hover {
      color: var(--text);
    }
    nav a.active {
      color: var(--bright);
    }
    nav a.active .num {
      color: var(--signal);
    }
    /* On phones, just the numbers: the full labels would push the nav off screen. */
    @media (max-width: 44rem) {
      nav .text {
        display: none;
      }
    }
    main {
      flex: 1;
    }
    footer {
      padding-block: 2rem 2.5rem;
      border-top: 1px solid var(--border);
      color: var(--muted);
      font-size: var(--step--1);
      line-height: 1.7;
    }
    footer p {
      margin: 0;
    }
    footer .eot {
      margin-bottom: 0.5rem;
      letter-spacing: 0.08em;
      text-transform: uppercase;
    }
    footer a {
      color: inherit;
    }
  `,
})
export class App {
  protected readonly profile = profile;
  protected readonly spy = inject(SectionSpy);
  protected readonly sections = [
    { id: 'dossier', num: '01', label: 'Dossier' },
    { id: 'record', num: '02', label: 'Record' },
    { id: 'ops', num: '03', label: 'Ops' },
    { id: 'contact', num: '04', label: 'Contact' },
  ];

  private readonly bar = viewChild.required<ElementRef<HTMLElement>>('bar');

  constructor() {
    // Jumping to a section stops just below the sticky nav instead of hiding the heading under it.
    inject(ViewportScroller).setOffset(() => [0, this.bar().nativeElement.offsetHeight]);
  }
}
