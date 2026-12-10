import { ChangeDetectionStrategy, Component, input } from '@angular/core';

@Component({
  selector: 'app-project-detail',
  // TODO(you): add RouterLink and ProjectMeta once the template uses them.
  imports: [],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './project-detail.html',
  styleUrl: './project-detail.css',
})
export class ProjectDetailPage {
  /** From the route, /projects/:name (withComponentInputBinding in app.config.ts). */
  readonly name = input.required<string>();

  // TODO(you):
  //  1. `detail = inject(ProjectManager).detail(() => this.name())`.
  //  2. The README HTML is already sanitized by the project-service, but Angular's [innerHTML]
  //     sanitizer would strip heading ids (breaking "#section" links). Expose it as SafeHtml via
  //     DomSanitizer.bypassSecurityTrustHtml. The CSP in nginx is the second layer. Is that tradeoff
  //     sound? Write down why in a comment.
  //  3. Title: "<name> · Ryan Belan", or "Not found · Ryan Belan" (Title service, in an effect()).
  //  4. A click handler on the README: a link to "#heading" should scroll to that id on this page
  //     (preventDefault + scrollIntoView). With <base href="/"> it would otherwise go to the home page.
  //  5. Diagrams: once the README is in the page, call `renderDiagrams(articleElement)` from
  //     ../../shared/mermaid (write that one first). Hint: `viewChild<ElementRef>('readme')` to reach
  //     the <article #readme>, and `afterRenderEffect(...)` so it runs after Angular has put the HTML
  //     in, and again whenever the README changes.
}
