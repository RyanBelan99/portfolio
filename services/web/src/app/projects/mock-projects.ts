import { Project } from './project';

/**
 * TEMPORARY: stand-in data for the home page mock, until skeleton pieces 1-3 load the real list
 * from /api/projects. Delete this file then.
 *
 * Names, languages and dates are the real repos (gh api, 2026-12-14). Only portfolio has a GitHub
 * "About" description; the others are blank on GitHub, so these use each README's first sentence.
 * Fill in the About field on GitHub, or the real list will show no one-liners for them.
 */
export const MOCK_PROJECTS: Project[] = [
  {
    name: 'portfolio',
    description:
      'My portfolio: GitHub READMEs as pages. Angular, a Scala gateway and a Java service, on my k3s homelab.',
    url: 'https://github.com/RyanBelan99/portfolio',
    homepage: null,
    language: 'Scala',
    stars: 0,
    topics: ['angular', 'homelab', 'java', 'scala'],
    pushedAt: '2026-12-10T21:54:27Z',
  },
  {
    name: 'homelab',
    description:
      'A two-node k3s cluster at home, run entirely as code: a Raspberry Pi 4 and a MacBook Pro, deployed from one Helm chart.',
    url: 'https://github.com/RyanBelan99/homelab',
    homepage: null,
    language: 'Shell',
    stars: 0,
    topics: [],
    pushedAt: '2026-12-04T19:01:42Z',
  },
  {
    name: 'earthquake-classifier',
    description:
      'Classifiers built from scratch that tell earthquakes apart from underground nuclear explosions, from two seismic measurements.',
    url: 'https://github.com/RyanBelan99/earthquake-classifier',
    homepage: null,
    language: 'Python',
    stars: 0,
    topics: [],
    pushedAt: '2026-10-01T17:12:41Z',
  },
  {
    name: 'connect-four-minimax',
    description:
      'A terminal Connect Four game where you play against an AI opponent driven by the minimax algorithm.',
    url: 'https://github.com/RyanBelan99/connect-four-minimax',
    homepage: null,
    language: 'Python',
    stars: 0,
    topics: [],
    pushedAt: '2026-09-30T00:37:30Z',
  },
  {
    name: 'bayesian-network-inference',
    description:
      'Exact and approximate inference on discrete Bayesian networks, implemented from scratch in Python.',
    url: 'https://github.com/RyanBelan99/bayesian-network-inference',
    homepage: null,
    language: 'Python',
    stars: 0,
    topics: [],
    pushedAt: '2026-09-30T00:37:29Z',
  },
];
