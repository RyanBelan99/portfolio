package dev.ryanbelan.portfolio.projects.manager;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.notFound;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.status;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static dev.ryanbelan.portfolio.projects.FakeGitHub.USER;
import static dev.ryanbelan.portfolio.projects.FakeGitHub.hasReadme;
import static dev.ryanbelan.portfolio.projects.FakeGitHub.hasRepos;
import static dev.ryanbelan.portfolio.projects.FakeGitHub.readmeRequest;
import static dev.ryanbelan.portfolio.projects.FakeGitHub.reposRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;

import dev.ryanbelan.portfolio.projects.FakeGitHub.Repo;
import dev.ryanbelan.portfolio.projects.client.GitHubClient;
import dev.ryanbelan.portfolio.projects.client.GitHubUnavailableException;
import dev.ryanbelan.portfolio.projects.config.GitHubClientConfig;
import dev.ryanbelan.portfolio.projects.config.GitHubProperties;
import dev.ryanbelan.portfolio.projects.domain.Project;
import dev.ryanbelan.portfolio.projects.render.MarkdownRenderer;

/** The managers against a fake GitHub: real HTTP, real JSON, controllable time. */
class ProjectManagerTest {

    private static final Duration TTL = Duration.ofMinutes(10);

    private final WireMockServer github = new WireMockServer(wireMockConfig().dynamicPort());
    private final MutableClock clock = new MutableClock(Instant.parse("2026-06-01T12:00:00Z"));
    private ProjectManager projects;

    @BeforeEach
    void start() {
        github.start();
        var properties = new GitHubProperties(USER, "portfolio", "", URI.create(github.baseUrl()), TTL);
        var client = new GitHubClient(new GitHubClientConfig().gitHubRestClient(RestClient.builder(), properties));
        var readmes = new ReadmeManager(client, new MarkdownRenderer(), properties, clock);
        projects = new ProjectManager(client, readmes, properties, clock);
    }

    @AfterEach
    void stop() {
        github.stop();
    }

    @Test
    void listsOnlyPublicTaggedReposNewestFirst() {
        hasRepos(github,
                Repo.tagged("older", "2026-01-01T00:00:00Z"),
                Repo.untagged("not-tagged"),
                new Repo("secret", java.util.List.of("portfolio"), "2026-05-01T00:00:00Z", true),
                Repo.tagged("newer", "2026-03-01T00:00:00Z"));

        var list = projects.listProjects();

        assertThat(list).extracting(Project::name).containsExactly("newer", "older");
        assertThat(list.getFirst().topics()).containsExactly("java");
        assertThat(list.getFirst().homepage()).isNull();
    }

    @Test
    void followsPagesOfRepos() {
        var fullPage = IntStream.rangeClosed(1, 100)
                .mapToObj(i -> Repo.untagged("filler-" + i))
                .map(r -> r.json())
                .collect(Collectors.joining(",", "[", "]"));
        github.stubFor(reposRequest().withQueryParam("page", equalTo("1")).willReturn(okJson(fullPage)));
        github.stubFor(reposRequest().withQueryParam("page", equalTo("2"))
                .willReturn(okJson("[" + Repo.tagged("on-page-two", "2026-01-01T00:00:00Z").json() + "]")));

        assertThat(projects.listProjects()).extracting(Project::name).containsExactly("on-page-two");
    }

    @Test
    void cachesTheListForTheTtl() {
        hasRepos(github, Repo.tagged("demo", "2026-01-01T00:00:00Z"));

        projects.listProjects();
        clock.advance(TTL.minusSeconds(1));
        projects.listProjects();
        github.verify(1, getRequestedFor(urlPathEqualTo("/users/" + USER + "/repos")));

        clock.advance(Duration.ofSeconds(1));
        projects.listProjects();
        github.verify(2, getRequestedFor(urlPathEqualTo("/users/" + USER + "/repos")));
    }

    @Test
    void servesTheLastGoodListWhileGitHubIsDown() {
        hasRepos(github, Repo.tagged("demo", "2026-01-01T00:00:00Z"));
        projects.listProjects();

        github.stubFor(reposRequest().willReturn(serverError()));
        clock.advance(TTL);

        assertThat(projects.listProjects()).extracting(Project::name).containsExactly("demo");
    }

    @Test
    void failsWhenGitHubIsDownAndNothingIsCached() {
        github.stubFor(reposRequest().willReturn(serverError()));

        assertThatThrownBy(projects::listProjects).isInstanceOf(GitHubUnavailableException.class);
    }

    @Test
    void detailHasTheRenderedReadmeAndItsSummary() {
        hasRepos(github, Repo.tagged("demo", "2026-01-01T00:00:00Z"));
        hasReadme(github, "demo", "# Demo\n\nA small demo project that proves the whole pipeline works.", "\"v1\"");

        var detail = projects.findProject("DEMO").orElseThrow();

        assertThat(detail.project().name()).isEqualTo("demo");
        assertThat(detail.summary()).isEqualTo("A small demo project that proves the whole pipeline works.");
        assertThat(detail.readmeHtml()).contains("<h1 id=\"demo\">Demo</h1>");
    }

    @Test
    void unknownOrUntaggedReposAreNotFound() {
        hasRepos(github, Repo.untagged("plain"));

        assertThat(projects.findProject("plain")).isEmpty();
        assertThat(projects.findProject("nope")).isEmpty();
    }

    @Test
    void aRepoWithoutReadmeFallsBackToItsDescription() {
        hasRepos(github, Repo.tagged("bare", "2026-01-01T00:00:00Z"));
        github.stubFor(readmeRequest("bare").willReturn(notFound()));

        var detail = projects.findProject("bare").orElseThrow();

        assertThat(detail.readmeHtml()).isNull();
        assertThat(detail.summary()).isEqualTo("About bare");
    }

    @Test
    void revalidatesTheReadmeWithItsEtagAfterTheTtl() {
        hasRepos(github, Repo.tagged("demo", "2026-01-01T00:00:00Z"));
        hasReadme(github, "demo", "Original text that is long enough to be a summary.", "\"v1\"");
        projects.findProject("demo");

        github.stubFor(readmeRequest("demo").withHeader("If-None-Match", equalTo("\"v1\"")).willReturn(status(304)));
        clock.advance(TTL);
        var detail = projects.findProject("demo").orElseThrow();

        assertThat(detail.readmeHtml()).contains("Original text");
        github.verify(1, getRequestedFor(urlPathEqualTo("/repos/" + USER + "/demo/readme"))
                .withHeader("If-None-Match", WireMock.equalTo("\"v1\"")));
    }

    @Test
    void refreshDropsTheCachedReadme() {
        hasRepos(github, Repo.tagged("demo", "2026-01-01T00:00:00Z"));
        hasReadme(github, "demo", "Version one of the readme, long enough to count.", "\"v1\"");
        projects.findProject("demo");

        hasReadme(github, "demo", "Version two of the readme, long enough to count.", "\"v2\"");
        assertThat(projects.refresh("demo")).isTrue();

        assertThat(projects.findProject("demo").orElseThrow().readmeHtml()).contains("Version two");
        assertThat(projects.refresh("not-a-project")).isFalse();
    }

    @Test
    void servesTheCachedReadmeWhileGitHubIsDown() {
        hasRepos(github, Repo.tagged("demo", "2026-01-01T00:00:00Z"));
        hasReadme(github, "demo", "Cached text that is long enough to be a summary.", "\"v1\"");
        projects.findProject("demo");

        github.stubFor(readmeRequest("demo").willReturn(serverError()));
        clock.advance(TTL);

        assertThat(projects.findProject("demo").orElseThrow().readmeHtml()).contains("Cached text");
    }

    /** A clock tests can move forward. */
    static final class MutableClock extends Clock {

        private Instant now;

        MutableClock(Instant start) {
            this.now = start;
        }

        void advance(Duration by) {
            now = now.plus(by);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
