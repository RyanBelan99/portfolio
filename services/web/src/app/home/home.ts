import { ChangeDetectionStrategy, Component } from '@angular/core';

import { profile } from '../profile';
import { ProjectList } from '../projects/project-list/project-list';
import { segments } from '../shared/highlight';
import { TrackedSection } from '../shared/active-section';
import { Skyline } from '../shared/skyline';

/** The home page: hero, dossier, service record, projects, and contact. */
@Component({
  selector: 'app-home',
  imports: [ProjectList, TrackedSection, Skyline],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './home.html',
  styleUrls: ['./home.css', './route.css'],
})
export class Home {
  protected readonly profile = profile;
  /** Experience points, split into highlight parts once instead of on every render. */
  protected readonly experience = profile.experience.map((role) => ({
    ...role,
    points: role.points.map(segments),
  }));
  protected readonly lastPost = profile.experience[0];
}
