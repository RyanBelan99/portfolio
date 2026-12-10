package dev.ryanbelan.portfolio.projects.manager;

import java.time.Clock;
import java.util.Optional;

import org.springframework.stereotype.Component;

import dev.ryanbelan.portfolio.projects.client.GitHubClient;
import dev.ryanbelan.portfolio.projects.client.GitHubRepo;
import dev.ryanbelan.portfolio.projects.config.GitHubProperties;
import dev.ryanbelan.portfolio.projects.render.MarkdownRenderer;
import dev.ryanbelan.portfolio.projects.render.RenderedReadme;

/**
 * Owns rendered READMEs: serves them from memory, rechecks with GitHub after the cache TTL using
 * the ETag, and keeps serving the last good copy while GitHub is down. The cache is only an
 * optimization (twelve-factor VI): a restart just fetches again.
 */
@Component
public class ReadmeManager {

    private final GitHubClient github;
    private final MarkdownRenderer renderer;
    private final GitHubProperties properties;
    /** Use this, never {@code Instant.now()}: tests move time with it. */
    private final Clock clock;

    public ReadmeManager(GitHubClient github, MarkdownRenderer renderer, GitHubProperties properties, Clock clock) {
        this.github = github;
        this.renderer = renderer;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * The repo's rendered README, or empty when it has none.
     *
     * <p>TODO(you). Design questions to answer in code:
     * <ul>
     *   <li>What do you cache per repo? (You will need the ETag, the rendered README or "none",
     *       and when you last checked.) Which map type is safe under concurrent requests?
     *   <li>Fresh (checked within {@code properties.cacheTtl()}): return it without calling GitHub.
     *   <li>Stale: call {@code github.fetchReadme} with the cached ETag, then handle each
     *       {@code ReadmeResult} case (a {@code switch} over the sealed interface).
     *   <li>GitHub down: serve the stale copy if you have one; otherwise rethrow.
     *   <li>Repo names are case-insensitive on GitHub, so pick a cache key accordingly.
     * </ul>
     */
    public Optional<RenderedReadme> readmeFor(GitHubRepo repo) {
        throw new UnsupportedOperationException("TODO: readmeFor");
    }

    /** Forget a README so the next request fetches it again in full. TODO(you) */
    public void evict(String repoName) {
        throw new UnsupportedOperationException("TODO: evict");
    }
}
