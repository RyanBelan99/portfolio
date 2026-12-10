package dev.ryanbelan.portfolio.projects.domain;

import java.time.Instant;
import java.util.List;

import dev.ryanbelan.portfolio.projects.client.GitHubRepo;

/** A project as the portfolio shows it in a list. */
public record Project(
        String name,
        String description,
        String url,
        String homepage,
        String language,
        int stars,
        List<String> topics,
        Instant pushedAt) {

    public Project {
        topics = List.copyOf(topics);
    }

    /**
     * TODO(you): map GitHub's repo to a Project. Drop the selection topic itself from
     * {@code topics} (it is noise on the page), and turn a blank homepage into null.
     */
    public static Project from(GitHubRepo repo, String selectionTopic) {
        throw new UnsupportedOperationException("TODO: Project.from");
    }
}
