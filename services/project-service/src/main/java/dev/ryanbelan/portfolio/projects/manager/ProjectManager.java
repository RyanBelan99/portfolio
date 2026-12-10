package dev.ryanbelan.portfolio.projects.manager;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import dev.ryanbelan.portfolio.projects.client.GitHubClient;
import dev.ryanbelan.portfolio.projects.config.GitHubProperties;
import dev.ryanbelan.portfolio.projects.domain.Project;
import dev.ryanbelan.portfolio.projects.domain.ProjectDetail;

/**
 * Owns which repos are portfolio projects: public, tagged with the portfolio topic, newest push
 * first. The repo list is cached for the TTL; a failed refresh keeps serving the last good list.
 */
@Component
public class ProjectManager {

    private final GitHubClient github;
    private final ReadmeManager readmes;
    private final GitHubProperties properties;
    /** Use this, never {@code Instant.now()}: tests move time with it. */
    private final Clock clock;

    public ProjectManager(GitHubClient github, ReadmeManager readmes, GitHubProperties properties, Clock clock) {
        this.github = github;
        this.readmes = readmes;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * TODO(you): the portfolio repos as {@link Project}s.
     * <ul>
     *   <li>Keep repos that are public and carry {@code properties.topic()}; newest {@code pushedAt} first.
     *   <li>Cache the filtered list with the time you fetched it; refetch after the TTL.
     *   <li>Many requests can find the cache stale at once. Make only one of them call GitHub
     *       (hint: a lock and a second freshness check inside it, "double-checked").
     *   <li>GitHub down: return the last good list if there is one; otherwise rethrow.
     * </ul>
     */
    public List<Project> listProjects() {
        throw new UnsupportedOperationException("TODO: listProjects");
    }

    /**
     * TODO(you): the project named {@code name} (case-insensitive) with its README from
     * {@link ReadmeManager}. The summary is the README's, else the repo description.
     */
    public Optional<ProjectDetail> findProject(String name) {
        throw new UnsupportedOperationException("TODO: findProject");
    }

    /**
     * TODO(you): drop what is cached about a repo (a push may change its README or its topics),
     * then report whether it is a portfolio project.
     */
    public boolean refresh(String name) {
        throw new UnsupportedOperationException("TODO: refresh");
    }
}
