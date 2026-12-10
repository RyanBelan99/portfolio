package dev.ryanbelan.portfolio.projects.client;

/** What GitHub answered when asked for a README, possibly conditionally on an ETag. */
public sealed interface ReadmeResult {

    /** The README changed (or was fetched for the first time). {@code path} is where it sits in the repo. */
    record Fetched(String markdown, String path, String etag) implements ReadmeResult {}

    /** The README still matches the ETag that was sent. */
    record NotModified() implements ReadmeResult {}

    /** The repo has no README. */
    record Missing() implements ReadmeResult {}
}
