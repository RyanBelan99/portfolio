import { ChangeDetectionStrategy, Component } from '@angular/core';

import { profile } from '../profile';
import { ProjectList } from '../projects/project-list/project-list';
import { segments } from '../shared/highlight';
import { SpySection } from '../shared/section-spy';
import { Skyline } from '../shared/skyline';

/**
 * The home page, read top to bottom like a file being opened: who this is, the story, the record,
 * the work, then how to get in touch. The nav (in app.html) jumps between the sections by id.
 */
@Component({
  selector: 'app-home',
  imports: [ProjectList, SpySection, Skyline],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './home.html',
  styleUrls: ['./home.css', './route.css'],
})
export class Home {
  protected readonly profile = profile;
  /** Each point pre-split into plain and highlighted parts, once, instead of on every render. */
  protected readonly experience = profile.experience.map((role) => ({
    ...role,
    points: role.points.map(segments),
  }));
  protected readonly lastPost = profile.experience[0];
}
