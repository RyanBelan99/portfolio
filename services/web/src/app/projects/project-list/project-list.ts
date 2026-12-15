import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ProjectMeta } from '../../shared/project-meta';
import { MOCK_PROJECTS } from '../mock-projects';

/** The project index on the home page: one line per repo, each opening its README page. */
@Component({
  selector: 'app-project-list',
  imports: [RouterLink, ProjectMeta],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './project-list.html',
  styleUrl: './project-list.css',
})
export class ProjectList {
  // TODO(you), Piece 3: replace the mock with the real list,
  // `protected readonly projects = inject(ProjectManager).projects;` (a resource), then delete
  // ../mock-projects.ts. The template reads `projects` as a plain array today; with a resource it
  // reads `projects.value()`, and gains the error, empty and loading states (see the template).
  protected readonly projects = MOCK_PROJECTS;
}
