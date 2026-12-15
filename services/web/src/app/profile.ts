/**
 * Who the site is about: the one place to edit name, story, experience and links.
 *
 * `links` go through the gateway's /go/<name>, which counts the click and redirects. Each name must
 * also be in the gateway's OUTBOUND_LINKS setting (for example `linkedin=https://www.linkedin.com/in/...`),
 * or the link answers 404.
 *
 * In experience points, [[double brackets]] mark a result worth highlighting (see shared/highlight.ts).
 * Keep every claim traceable to the resume: recruiters will ask about each number.
 */
export interface Role {
  title: string;
  org: string;
  place: string;
  /** "YYYY-MM", shown as is: the console look reads dates like log timestamps. */
  start: string;
  end: string;
  points: readonly string[];
}

/** Newest first. Word for word from the resume; [[brackets]] only mark the results to highlight. */
const experience: readonly Role[] = [
  {
    title: 'Software Development in Test - Integration & Solutions',
    org: 'Zact',
    place: 'San Francisco, CA',
    start: '2025-11',
    end: '2026-06',
    points: [
      "Test Automation: Cut test preparation from [[weeks to days]] by building a pytest automation framework for backend validation, seeding Zact's first test automation stack.",
      'LLM Debugging: [[Halved backend debugging time]] by integrating a multi-agent AI (Claude) into end-to-end workflow testing, cross-referencing test automation commands and internal documentation against system logs to produce timestamped observed-vs-expected system traces.',
      'System Design: Architected a six-layer processor file simulation framework that removed dependence on live bank test data, cutting test data setup by [[~70% (days to hours)]] across 4 bank processors.',
      'Integration Delivery: Onboarded and validated First Vision and DXC processor integrations, end-to-end across 3 environments, coordinating builds and dependencies to keep internal and external teams unblocked.',
      'Won [[VP sponsorship]] for an end-to-end test automation strategy during a live Playwright and Pytest demo, establishing a blueprint for broader engineering integration.',
    ],
  },
  {
    title: 'QA Engineer',
    org: 'Zact',
    place: 'San Francisco, CA',
    start: '2024-08',
    end: '2025-11',
    points: [
      'Launch Readiness: Built the backend QA function [[from scratch]] as the founding member on the BTA product line, validating implementation against partner specs and acceptance criteria across product, engineering, and integration partners.',
      'Troubleshooting: Diagnosed and root-caused production issues across 4 bank processors by tracing failures through backend logs, APIs, pinpointing the exact method or service.',
      'Cut test execution time [[~20% in 4 months]] by refactoring internal tooling into a central command interface chaining Kafka mock orchestration, processor file generation, and database automation.',
      'Orchestrated end-to-end integration and backend validation testing uncovering [[10+ critical edge-case risks]] with in-depth technical reports before customer trials and releases.',
      'Signed off [[5+ production releases]] as the final quality gate, performing post-deployment smoke testing and sprint regression across products and platforms, coordinating release risk with Product, DevOps, and Implementation stakeholders.',
    ],
  },
  {
    title: 'Business Operations Contractor',
    org: 'Zact',
    place: 'San Francisco, CA',
    start: '2024-06',
    end: '2024-08',
    points: [
      'Identified mid-market banking prospects for the VP of Banking Sales by cross-referencing Mastercard transaction volume data against The Nilson Report.',
    ],
  },
];

export const profile = {
  name: 'Ryan Belan',
  /** The file number on this "portal". Pure decoration. */
  callsign: 'RB-001',
  role: 'SDET & Integration Engineer',
  headline:
    "I pull apart complicated systems, figure out what's actually happening, and build a better way to handle it.",
  status: 'Available now',
  seeking: 'SDET, Integration, and Forward Deployed Roles',
  location: 'San Francisco, CA',
  base: 'San Francisco, Bay Area native',
  offDuty: 'Rock climbing',
  toolkit: 'Python · pytest · Playwright · Kafka · SQL / BigQuery · Docker / k3s · Claude Code',
  focus:
    'Backend Test Automation, Distributed Systems Validation, Integration Testing, AI-Assisted Tooling',
  email: 'ryanbelan1@gmail.com',

  /**
   * The dossier follows the "Tell Me About Yourself" order in the Career Narrative (Notion):
   * 1. the through-line, 2. where and with whom, 3. three projects with one result each,
   * 4. why this work next, 5. hand it back. No chronological walk through past jobs: the coaching
   * notes dropped it, and the service record covers it.
   */
  throughLine:
    "I'm a project leader in the technical space, across QA, integrations, and backend work. I lead projects whether they're already established or have to be built from scratch, and I do it by building trust across technical and non-technical teams.",
  partners:
    "I spent two years at Zact, a Series C fintech, working on bank processor integrations. I worked with the VP of Implementation, the VP of Architecture, PMs, DevOps, developers, and our bank partners' teams, so I'm used to explaining technical work to non-technical people.",
  headlines: [
    "I built the backend QA function from scratch, as Zact's first backend QA hire.",
    "I built the company's first test automation stack, cutting test prep from weeks to days.",
    'I halved backend debugging time with a multi-agent Claude pipeline.',
  ],
  why: 'Building things from scratch and working with both technical and non-technical teams is what I kept doing at Zact. Next, I want the same work, closer to the customer.',
  handBack:
    "I'd love to dig into any of these. Which one should I go deeper on? Email me and pick one.",
  close: 'Hiring for an SDET, integration, or forward deployed role? Email reaches me fastest.',

  experience,

  education: 'B.S. Computer Science, University of Rochester, 2022',

  links: [
    { label: 'GitHub', url: '/go/github', shown: 'github.com/RyanBelan99' },
    { label: 'LinkedIn', url: '/go/linkedin', shown: 'linkedin.com/in/ryanbelan' },
  ],
  sourceUrl: 'https://github.com/RyanBelan99/portfolio',
  homelabUrl: 'https://github.com/RyanBelan99/homelab',
} as const;
