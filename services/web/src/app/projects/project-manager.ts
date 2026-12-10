import { Injectable, ResourceRef, inject } from '@angular/core';

import { Project, ProjectDetail } from './project';
import { ProjectApi } from './project-api';

/** Owns project state for the pages: what is loaded, loading, or failed, as signals. */
@Injectable({ providedIn: 'root' })
export class ProjectManager {
  private readonly api = inject(ProjectApi);

  /**
   * TODO(you): every project, as a resource (`rxResource({ stream: () => this.api.list() })` from
   * '@angular/core/rxjs-interop'). A resource gives the template `value()`, `hasValue()`, `error()`,
   * `isLoading()` and `reload()` as signals.
   *
   * Think about: a project page should not fetch the whole list, yet going back to the list should be
   * instant. (Hint: create it lazily on first use, in the root injector via `runInInjectionContext`.)
   */
  get projects(): ResourceRef<Project[] | undefined> {
    throw new Error('TODO: ProjectManager.projects');
  }

  /**
   * TODO(you): one project, reloading when `name()` changes
   * (`rxResource({ params: () => name(), stream: ({ params }) => ... })`).
   * Call it from a component's injection context (a field initializer).
   */
  detail(name: () => string): ResourceRef<ProjectDetail | null | undefined> {
    throw new Error(`TODO: ProjectManager.detail(${name()})`);
  }
}
