import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { Project, ProjectDetail } from './project';

/** The gateway's JSON API. Knows URLs and status codes, nothing about pages. */
@Injectable({ providedIn: 'root' })
export class ProjectApi {
  private readonly http = inject(HttpClient);

  /** TODO(you): GET /api/projects. */
  list(): Observable<Project[]> {
    throw new Error('TODO: ProjectApi.list');
  }

  /**
   * TODO(you): GET /api/projects/{name}. Encode the name (encodeURIComponent), and map a 404 to
   * `null` (catchError + HttpErrorResponse) so pages can tell "not found" from "failed".
   */
  get(name: string): Observable<ProjectDetail | null> {
    throw new Error(`TODO: ProjectApi.get(${name})`);
  }
}
