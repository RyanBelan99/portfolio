package dev.ryanbelan.portfolio.projects.render;

import java.net.URI;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Where a README lives on GitHub, so its relative links and images can become full GitHub URLs.
 *
 * @param readmePath the README's path in the repo, such as {@code docs/README.md}
 */
public record RepoLocation(String owner, String repo, String branch, String readmePath) {

    /** A scheme at the start of a URL, such as {@code https:} or {@code mailto:}. */
    private static final Pattern SCHEME = Pattern.compile("[a-zA-Z][a-zA-Z0-9+.-]*:");

    /**
     * Returns the raw file URL for an image path relative to the README, so the image loads
     * straight from GitHub. Returns empty if the path is invalid or leads outside this branch.
     */
    public Optional<String> imageUrl(String relative) {
        String root = "https://raw.githubusercontent.com/%s/%s/%s/".formatted(owner, repo, branch);
        return resolve(root, relative);
    }

    /**
     * Returns the GitHub page URL for a link relative to the README. Returns empty if the path is
     * invalid or leads outside this branch.
     */
    public Optional<String> linkUrl(String relative) {
        String root = "https://github.com/%s/%s/blob/%s/".formatted(owner, repo, branch);
        return resolve(root, relative);
    }

    /**
     * Returns whether {@code url} is a path relative to the README, such as {@code ./logo.png}.
     *
     * <p>Returns false for null or blank URLs, in-page anchors ({@code #install}), absolute paths
     * ({@code /about}), and URLs with a scheme ({@code https:}, {@code mailto:}).
     */
    public static boolean isRelative(String url) {
        if (url == null || url.isBlank() || url.startsWith("#") || url.startsWith("/")) {
            return false;
        }
        return !SCHEME.matcher(url).lookingAt();
    }

    /**
     * Resolves {@code relative} against the README's URL under {@code root}, the way a browser
     * would, so {@code ./} and {@code ../} work. Returns empty if {@code relative} isn't a valid
     * URL, or if the result isn't under {@code root}.
     */
    private Optional<String> resolve(String root, String relative) {
        try {
            String url = URI.create(root + readmePath).resolve(relative).toString();
            // Stops "../" from climbing out of the repo, or over into another branch.
            return url.startsWith(root) ? Optional.of(url) : Optional.empty();
        } catch (IllegalArgumentException _) {
            // Not a valid URL, such as one with a space in it.
            return Optional.empty();
        }
    }
}
