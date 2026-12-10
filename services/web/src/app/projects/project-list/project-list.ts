import { ChangeDetectionStrategy, Component } from '@angular/core';

import { profile } from '../../profile';

@Component({
  selector: 'app-project-list',
  // TODO(you): add RouterLink and ProjectMeta (../../shared/project-meta) once the template uses them.
  imports: [],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './project-list.html',
  styleUrl: './project-list.css',
})
export class ProjectList {
  protected readonly profile = profile;

  // TODO(you): `protected readonly projects = inject(ProjectManager).projects;`
}
