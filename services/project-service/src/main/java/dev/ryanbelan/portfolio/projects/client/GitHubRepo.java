package dev.ryanbelan.portfolio.projects.client;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/** The fields this service reads from GitHub's repository object. */
public record GitHubRepo(
        String name,
        String description,
        @JsonProperty("html_url") String htmlUrl,
        String homepage,
        String language,
        @JsonProperty("stargazers_count") int stars,
        List<String> topics,
        boolean fork,
        boolean archived,
        @JsonProperty("private") boolean isPrivate,
        @JsonProperty("pushed_at") Instant pushedAt,
        @JsonProperty("default_branch") String defaultBranch) {

    public GitHubRepo {
        topics = topics == null ? List.of() : List.copyOf(topics);
    }
}
