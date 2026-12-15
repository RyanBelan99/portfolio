import { ChangeDetectionStrategy, Component } from '@angular/core';

/**
 * A pixel-art San Francisco skyline in one SVG. Its only motion is CSS: flickering windows,
 * blinking beacons, and drifting fog.
 */
@Component({
  selector: 'app-skyline',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <svg viewBox="0 0 320 48" shape-rendering="crispEdges" aria-hidden="true" focusable="false">
      <defs>
        <pattern id="stipple" width="2" height="2" patternUnits="userSpaceOnUse">
          <rect class="dot" width="1" height="1" />
        </pattern>
        <pattern id="stipple-sparse" width="4" height="2" patternUnits="userSpaceOnUse">
          <rect class="dot" width="1" height="1" />
        </pattern>
      </defs>

      <!-- A glow over downtown, hidden behind the buildings by the city's fill. -->
      <ellipse cx="236" cy="44" rx="84" ry="34" fill="url(#stipple-sparse)" />
      <ellipse cx="236" cy="44" rx="50" ry="22" fill="url(#stipple)" />

      <path
        class="city"
        d="M-1 49V38H8V36H14V40H20V35H26V39H32V37H40V41H46V38H54V42H60L64 40L68 39L72 38L76 37H79V28
           H81V37H84L88 38L92 39L96 40L100 42H104V34H110V36H116V31H122V35H128V30H134V33H142V29H148V32
           H156V28H164V31H172V26H180V29H188V24H196V27H198V30L203 8V3H204V8L209 30V22H214V18H218V12
           H223V20H228V16H232V6L233 4L234 3H238L239 4L240 6V9H242V5H243V9H247V16H253V22H259V28H266
           V38H321V49Z"
      />

      <path class="cable" d="M262 38L284 20Q295 50 306 20L321 31" />
      <rect class="tower" x="284" y="20" width="2" height="24" />
      <rect class="tower" x="306" y="20" width="2" height="24" />

      <rect class="window" x="130" y="32" width="1" height="1" />
      <rect class="window" x="170" y="30" width="1" height="1" />
      <rect class="window lit" x="190" y="28" width="1" height="1" style="animation-delay: 0s" />
      <rect class="window" x="212" y="20" width="1" height="1" />
      <rect class="window lit" x="220" y="15" width="1" height="1" style="animation-delay: -6.6s" />
      <rect class="window" x="225" y="23" width="1" height="1" />
      <rect class="window lit" x="235" y="9" width="1" height="1" style="animation-delay: -8.8s" />
      <rect class="window" x="236" y="14" width="1" height="1" />
      <rect class="window lit" x="237" y="20" width="1" height="1" style="animation-delay: -2.2s" />
      <rect class="window" x="250" y="18" width="1" height="1" />
      <rect class="window lit" x="256" y="25" width="1" height="1" style="animation-delay: -4.4s" />

      <rect class="beacon" x="203" y="2" width="1" height="1" />
      <rect class="beacon" x="235" y="2" width="2" height="1" />

      <g class="fog"><rect x="-320" y="34" width="960" height="7" fill="url(#stipple-sparse)" /></g>

      <rect y="44" width="320" height="2" fill="url(#stipple)" opacity="0.5" />
      <rect y="46" width="320" height="2" fill="url(#stipple-sparse)" opacity="0.4" />
    </svg>
  `,
  styles: `
    :host,
    svg {
      display: block;
      width: 100%;
    }
    .dot {
      fill: var(--faint);
    }
    /* The path closes below the view, so only the skyline is outlined. */
    .city {
      fill: var(--bg);
      stroke: var(--muted);
      stroke-width: 0.5;
    }
    .cable {
      fill: none;
      stroke: var(--faint);
      stroke-width: 0.5;
    }
    .tower {
      fill: var(--muted);
    }
    .window {
      fill: var(--faint);
    }
    /* Each lit window has its own delay, so they don't flicker in sync. */
    .lit {
      fill: var(--signal);
      animation: flicker 11s steps(1) infinite;
    }
    .beacon {
      fill: var(--signal);
      animation: blink 3.2s steps(1) infinite;
    }
    .fog {
      opacity: 0.6;
      animation: drift 180s linear infinite;
    }
    /* With steps(1), list both states, or the "on" state never shows. */
    @keyframes flicker {
      0%,
      65% {
        opacity: 0;
      }
      66%,
      100% {
        opacity: 1;
      }
    }
    @keyframes blink {
      0%,
      85% {
        opacity: 0;
      }
      86%,
      100% {
        opacity: 1;
      }
    }
    /* 320 is a multiple of the pattern's width, so the loop is seamless. */
    @keyframes drift {
      to {
        transform: translateX(320px);
      }
    }
    @media (prefers-reduced-motion: reduce) {
      .lit,
      .beacon,
      .fog {
        animation: none;
      }
    }
  `,
})
export class Skyline {}
