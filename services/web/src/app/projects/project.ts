/** A project in a list, as the gateway's /api/projects returns it. */
export interface Project {
  name: string;
  description: string | null;
  url: string;
  homepage: string | null;
  language: string | null;
  stars: number;
  topics: string[];
  pushedAt: string | null;
}

/** A project with its README, already rendered and sanitized by the project-service. */
export interface ProjectDetail {
  project: Project;
  summary: string | null;
  readmeHtml: string | null;
}
