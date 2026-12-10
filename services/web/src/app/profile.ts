/**
 * Who the site is about. The one place to edit name, tagline and links.
 *
 * `links` go through the gateway's /go/<name>, which counts the click and redirects. Each name must
 * also be in the gateway's OUTBOUND_LINKS setting (for example `linkedin=https://www.linkedin.com/in/...`),
 * or the link answers 404.
 */
export const profile = {
  name: 'Ryan Belan',
  tagline:
    'Software engineer. These are projects I have built, straight from their GitHub READMEs.',
  links: [{ label: 'GitHub', url: '/go/github' }],
  sourceUrl: 'https://github.com/RyanBelan99/portfolio',
  homelabUrl: 'https://github.com/RyanBelan99/homelab',
} as const;
