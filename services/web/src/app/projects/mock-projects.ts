import { Project } from './project';

/**
 * Temporary stand-in for /api/projects. Delete it when skeleton pieces 1 to 3 are done.
 * Four repos have no GitHub "About" text, so their descriptions come from their READMEs.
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
