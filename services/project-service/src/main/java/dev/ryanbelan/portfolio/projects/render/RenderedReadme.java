package dev.ryanbelan.portfolio.projects.render;

/**
 * @param html    sanitized HTML, safe to put in a page
 * @param summary the first paragraph of prose as plain text, or null if there is none
 */
public record RenderedReadme(String html, String summary) {}
