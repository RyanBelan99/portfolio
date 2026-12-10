import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { Project } from '../projects/project';
import { relativeTime } from './relative-time';

/** GitHub's colors for the languages likely to show up here; anything else gets a neutral dot. */
const LANGUAGE_COLORS: Record<string, string> = {
  Java: '#b07219',
  Scala: '#c22d40',
  Python: '#3572a5',
  Swift: '#f05138',
  TypeScript: '#3178c6',
  JavaScript: '#f1e05a',
  Rust: '#dea584',
  Go: '#00add8',
  Shell: '#89e051',
  Kotlin: '#a97bff',
  HTML: '#e34c26',
};

/** Language, stars and last push, in one quiet line. */
@Component({
  selector: 'app-project-meta',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (project().language; as language) {
      <span class="item">
        <span class="dot" [style.background]="color()" aria-hidden="true"></span>{{ language }}
      </span>
    }
    @if (project().stars > 0) {
      <span class="item" [attr.aria-label]="project().stars + ' stars'"
        >★ {{ project().stars }}</span
      >
    }
    @if (updated(); as updated) {
      <span class="item">Updated {{ updated }}</span>
    }
  `,
  styles: `
    :host {
      display: flex;
      flex-wrap: wrap;
      gap: 0.25rem 1rem;
      color: var(--muted);
      font-size: 0.875rem;
    }
    .item {
      display: inline-flex;
      align-items: center;
      gap: 0.375rem;
    }
    .dot {
      width: 0.625rem;
      height: 0.625rem;
      border-radius: 50%;
    }
  `,
})
export class ProjectMeta {
  readonly project = input.required<Project>();

  protected readonly color = computed(
    () => LANGUAGE_COLORS[this.project().language ?? ''] ?? 'var(--muted)',
  );
  protected readonly updated = computed(() => {
    const pushed = this.project().pushedAt;
    return pushed ? relativeTime(pushed) : null;
  });
}
