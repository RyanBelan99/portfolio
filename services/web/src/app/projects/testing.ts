import { Project, ProjectDetail } from './project';

export function project(name: string, overrides: Partial<Project> = {}): Project {
  return {
    name,
    description: `About ${name}`,
    url: `https://github.com/octo/${name}`,
    homepage: null,
    language: 'Java',
    stars: 3,
    topics: ['java', 'spring'],
    pushedAt: '2026-01-01T00:00:00Z',
    ...overrides,
  };
}

export function detail(name: string, readmeHtml: string | null): ProjectDetail {
  return { project: project(name), summary: `${name} summary`, readmeHtml };
}
