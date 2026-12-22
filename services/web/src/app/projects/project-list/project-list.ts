import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ProjectMeta } from '../../shared/project-meta';
import { MOCK_PROJECTS } from '../mock-projects';

/** The home page's project list. Each row links to the project's README page. */
@Component({
  selector: 'app-project-list',
  imports: [RouterLink, ProjectMeta],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './project-list.html',
  styleUrl: './project-list.css',
})
export class ProjectList {
  // TODO(you), Piece 3: use `inject(ProjectManager).projects` instead, read it as
  // `projects.value()` in the template, add the states listed there, and delete the mock.
  protected readonly projects = MOCK_PROJECTS;
}
