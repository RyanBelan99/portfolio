package dev.ryanbelan.portfolio.projects.client;

/** GitHub could not be reached or answered with an error, and there was nothing cached to fall back on. */
public class GitHubUnavailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public GitHubUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
