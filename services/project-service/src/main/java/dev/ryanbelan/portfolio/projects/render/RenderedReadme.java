package dev.ryanbelan.portfolio.projects.render;

/**
 * A README, rendered and ready for the page.
 *
 * @param html sanitized HTML, safe to put in a page
 * @param summary the first real paragraph as plain text, or {@code null} if there isn't one
 */
public record RenderedReadme(String html, String summary) {}
