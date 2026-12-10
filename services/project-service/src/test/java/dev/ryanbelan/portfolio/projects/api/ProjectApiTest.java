package dev.ryanbelan.portfolio.projects.api;

import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static dev.ryanbelan.portfolio.projects.FakeGitHub.hasReadme;
import static dev.ryanbelan.portfolio.projects.FakeGitHub.hasRepos;
import static dev.ryanbelan.portfolio.projects.FakeGitHub.reposRequest;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.MethodMode;
import org.springframework.web.client.RestClient;

import com.github.tomakehurst.wiremock.WireMockServer;

import dev.ryanbelan.portfolio.projects.FakeGitHub;
import dev.ryanbelan.portfolio.projects.FakeGitHub.Repo;

/** The service as the gateway sees it: real HTTP in, a fake GitHub out. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "logging.structured.format.console=") // plain-text logs in test output
class ProjectApiTest {

    private static final WireMockServer GITHUB = new WireMockServer(wireMockConfig().dynamicPort());

    static {
        GITHUB.start();
    }

    @DynamicPropertySource
    static void gitHub(DynamicPropertyRegistry registry) {
        registry.add("github.user", () -> FakeGitHub.USER);
        registry.add("github.api-url", GITHUB::baseUrl);
        // No caching between tests: each one sets up GitHub its own way.
        registry.add("github.cache-ttl", () -> "0s");
    }

    @LocalServerPort
    int port;

    @AfterAll
    static void stopGitHub() {
        GITHUB.stop();
    }

    @BeforeEach
    void reset() {
        GITHUB.resetAll();
    }

    private RestClient api() {
        return RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultStatusHandler(status -> true, (request, response) -> { })
                .build();
    }

    @Test
    void listsProjectsAsJson() {
        hasRepos(GITHUB, Repo.tagged("demo", "2026-01-01T00:00:00Z"));

        var body = api().get().uri("/projects").retrieve().body(String.class);

        assertThat(body)
                .contains("\"name\":\"demo\"")
                .contains("\"pushedAt\":\"2026-01-01T00:00:00Z\"")
                .contains("\"topics\":[\"java\"]");
    }

    @Test
    void returnsOneProjectWithItsReadme() {
        hasRepos(GITHUB, Repo.tagged("demo", "2026-01-01T00:00:00Z"));
        hasReadme(GITHUB, "demo", "Hello from the demo readme, long enough to summarize.", "\"v1\"");

        var body = api().get().uri("/projects/demo").retrieve().body(String.class);

        assertThat(body).contains("\"summary\":\"Hello from the demo readme, long enough to summarize.\"");
    }

    @Test
    void unknownProjectIsAProblem404() {
        hasRepos(GITHUB);

        var response = api().get().uri("/projects/nope").retrieve().toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getHeaders().getContentType()).hasToString("application/problem+json");
    }

    @Test
    void refreshAnswers204ForAProjectAnd404Otherwise() {
        hasRepos(GITHUB, Repo.tagged("demo", "2026-01-01T00:00:00Z"));

        assertThat(api().post().uri("/projects/demo/refresh").retrieve().toBodilessEntity().getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(api().post().uri("/projects/other/refresh").retrieve().toBodilessEntity().getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DirtiesContext(methodMode = MethodMode.BEFORE_METHOD) // a fresh service has nothing cached
    void gitHubDownWithNothingCachedIs502() {
        GITHUB.stubFor(reposRequest().willReturn(serverError()));

        var response = api().get().uri("/projects").retrieve().toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).contains("GitHub is unavailable");
    }

    @Test
    void exposesKubernetesProbes() {
        var response = api().get().uri("/actuator/health/readiness").retrieve().toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UP");
    }

    @Test
    void exposesPrometheusMetrics() {
        var response = api().get().uri("/actuator/prometheus").retrieve().toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("jvm_memory_used_bytes");
    }
}
