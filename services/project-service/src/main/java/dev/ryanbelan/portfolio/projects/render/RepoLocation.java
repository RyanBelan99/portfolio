package dev.ryanbelan.portfolio.projects.render;

import java.util.Optional;

/**
 * Where a README lives, so relative links in it can point back at GitHub.
 *
 * @param readmePath the README's path in the repo, for example {@code README.md} or {@code docs/README.md}
 */
public record RepoLocation(String owner, String repo, String branch, String readmePath) {

    /**
     * A relative image path as its raw file, so it renders:
     * {@code https://raw.githubusercontent.com/{owner}/{repo}/{branch}/<readme's folder>/<relative>}.
     *
     * <p>TODO(you): resolve {@code relative} against the README's folder (hint: {@code java.net.URI#resolve}).
     * Return empty when it cannot be parsed, or when "../" climbs out of the repo.
     * Tests: {@code MarkdownRendererTest.linksResolveFromTheReadmesOwnFolder}, {@code relativePathsCannotEscapeTheRepo}.
     */
    public Optional<String> imageUrl(String relative) {
        throw new UnsupportedOperationException("TODO: imageUrl");
    }

    /** Like {@link #imageUrl}, but to the file's page: {@code https://github.com/{owner}/{repo}/blob/{branch}/...}. */
    public Optional<String> linkUrl(String relative) {
        throw new UnsupportedOperationException("TODO: linkUrl");
    }

    /**
     * True for links like {@code docs/setup.md} or {@code ./img.png}; false for null, blank,
     * {@code #anchors}, {@code /rooted} paths and anything with a scheme ({@code https:}, {@code mailto:}).
     *
     * <p>TODO(you)
     */
    public static boolean isRelative(String url) {
        throw new UnsupportedOperationException("TODO: isRelative");
    }
}
