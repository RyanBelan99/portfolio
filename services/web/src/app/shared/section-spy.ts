import {
  DestroyRef,
  Directive,
  ElementRef,
  Injectable,
  afterNextRender,
  inject,
  signal,
} from '@angular/core';

/** Which page section is in the middle of the screen, so the nav can highlight it. */
@Injectable({ providedIn: 'root' })
export class SectionSpy {
  /** The section's `id`, or null when none is (at the very top, or on another page). */
  readonly active = signal<string | null>(null);
}

/** Put on a section with an `id`; it reports itself to {@link SectionSpy} while it's in view. */
@Directive({ selector: '[appSpySection]' })
export class SpySection {
  constructor() {
    const element = inject<ElementRef<HTMLElement>>(ElementRef).nativeElement;
    const spy = inject(SectionSpy);
    const destroyRef = inject(DestroyRef);

    afterNextRender(() => {
      if (typeof IntersectionObserver === 'undefined') {
        return;
      }
      const observer = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (entry.isIntersecting) {
              spy.active.set(element.id);
            } else if (spy.active() === element.id) {
              spy.active.set(null);
            }
          }
        },
        // A thin band across the middle of the screen: one section at a time can be in it.
        { rootMargin: '-45% 0px -50% 0px' },
      );
      observer.observe(element);
      destroyRef.onDestroy(() => {
        observer.disconnect();
        if (spy.active() === element.id) {
          spy.active.set(null);
        }
      });
    });
  }
}
