import {
  DestroyRef,
  Directive,
  ElementRef,
  Injectable,
  afterNextRender,
  inject,
  signal,
} from '@angular/core';

/** Tracks which page section is in view, so the nav can highlight its link. */
@Injectable({ providedIn: 'root' })
export class ActiveSectionTracker {
  /** The `id` of the section in view, or null when none is. */
  readonly activeId = signal<string | null>(null);
}

/** Marks a section for {@link ActiveSectionTracker}. The section needs an `id`. */
@Directive({ selector: '[appTrackedSection]' })
export class TrackedSection {
  constructor() {
    const section = inject<ElementRef<HTMLElement>>(ElementRef).nativeElement;
    const tracker = inject(ActiveSectionTracker);
    const destroyRef = inject(DestroyRef);
    const deactivate = () => {
      if (tracker.activeId() === section.id) {
        tracker.activeId.set(null);
      }
    };

    afterNextRender(() => {
      if (typeof IntersectionObserver === 'undefined') {
        return;
      }
      // Only a thin band mid-viewport counts, so one section is active at a time.
      const observer = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (entry.isIntersecting) {
              tracker.activeId.set(section.id);
            } else {
              deactivate();
            }
          }
        },
        { rootMargin: '-45% 0px -50% 0px' },
      );
      observer.observe(section);
      destroyRef.onDestroy(() => {
        observer.disconnect();
        deactivate();
      });
    });
  }
}
