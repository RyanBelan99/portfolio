package dev.ryanbelan.portfolio.projects.domain;

/**
 * A project with its README.
 *
 * @param summary    one plain-text paragraph for previews, from the README or else the repo description
 * @param readmeHtml the README as sanitized HTML, or null when the repo has none
 */
public record ProjectDetail(Project project, String summary, String readmeHtml) {}
