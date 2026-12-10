package dev.ryanbelan.portfolio.projects.client;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Talks to the GitHub REST API. Knows HTTP and GitHub's formats, nothing about the portfolio. */
@Component
public class GitHubClient {

    private final RestClient rest;

    public GitHubClient(RestClient gitHubRestClient) {
        // Already configured in GitHubClientConfig: base URL, JSON Accept header, token, timeouts.
        this.rest = gitHubRestClient;
    }

    /**
     * Every public repo the user owns.
     *
     * <p>TODO(you):
     * <ol>
     *   <li>GET {@code /users/{user}/repos?type=owner&per_page=100&page={n}} with {@code rest.get()}.
     *   <li>Read the body as a {@code List<GitHubRepo>} (hint: {@code ParameterizedTypeReference}).
     *   <li>GitHub pages results: keep asking for the next page until one comes back short.
     *       Cap the number of pages so a bug can never loop forever.
     *   <li>Wrap each request in {@link #call} so failures become {@link GitHubUnavailableException}.
     * </ol>
     * Test: {@code ProjectManagerTest.followsPagesOfRepos}.
     */
    public List<GitHubRepo> listPublicRepos(String user) {
        throw new UnsupportedOperationException("TODO: listPublicRepos");
    }

    /**
     * The repo's README, fetched conditionally.
     *
     * <p>TODO(you):
     * <ol>
     *   <li>GET {@code /repos/{owner}/{repo}/readme}. When {@code etag} is not null, send it as
     *       {@code If-None-Match}: GitHub then answers 304 if nothing changed, and a 304 does not
     *       count against the rate limit.
     *   <li>Use {@code .exchange(...)} rather than {@code .retrieve()}, so you can map each status
     *       yourself: 304 → {@link ReadmeResult.NotModified}, 404 → {@link ReadmeResult.Missing},
     *       200 → {@link ReadmeResult.Fetched} (body as {@link ReadmeContent}, plus the response's
     *       {@code ETag} header), anything else → throw.
     *   <li>Wrap it in {@link #call}.
     * </ol>
     * Tests: {@code ProjectManagerTest.revalidatesTheReadmeWithItsEtagAfterTheTtl} and friends.
     */
    public ReadmeResult fetchReadme(String owner, String repo, String etag) {
        throw new UnsupportedOperationException("TODO: fetchReadme");
    }

    /** Helper: run a request, turning any client failure into {@link GitHubUnavailableException}. */
    private static <T> T call(String what, Supplier<T> request) {
        try {
            return request.get();
        } catch (RestClientException e) {
            throw new GitHubUnavailableException("Could not " + what, e);
        }
    }

    /** Helper: GitHub's README object. {@code content} is base64, wrapped in lines. */
    record ReadmeContent(String path, String content, String encoding) {

        String decode() {
            if (!"base64".equals(encoding)) {
                throw new RestClientException("Unexpected README encoding " + encoding);
            }
            return new String(Base64.getMimeDecoder().decode(content), StandardCharsets.UTF_8);
        }
    }
}
