package dev.ryanbelan.portfolio.projects.config;

import java.net.URI;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Everything this service needs to know about GitHub, read from the environment (see application.yaml).
 *
 * @param user     the account whose public repos are shown
 * @param topic    only repos tagged with this topic are shown
 * @param token    optional token; raises the API rate limit from 60 to 5000 requests an hour
 * @param apiUrl   the GitHub REST API base URL (a fake one in tests)
 * @param cacheTtl how long a repo list or README is served before it is checked with GitHub again
 */
@ConfigurationProperties("github")
public record GitHubProperties(String user, String topic, String token, URI apiUrl, Duration cacheTtl) {

    public GitHubProperties {
        if (user == null || user.isBlank()) {
            throw new IllegalArgumentException("GITHUB_USER must be set");
        }
        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("PORTFOLIO_TOPIC must not be blank");
        }
        if (cacheTtl == null || cacheTtl.isNegative()) {
            throw new IllegalArgumentException("CACHE_TTL must be zero or more");
        }
    }

    public boolean hasToken() {
        return token != null && !token.isBlank();
    }
}
