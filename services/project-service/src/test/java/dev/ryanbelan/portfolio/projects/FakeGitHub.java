package dev.ryanbelan.portfolio.projects;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.MappingBuilder;

/** Builds GitHub API responses for WireMock, so tests read as "GitHub has these repos". */
public final class FakeGitHub {

    public static final String USER = "octo";

    private FakeGitHub() {}

    public record Repo(String name, List<String> topics, String pushedAt, boolean isPrivate) {

        public static Repo tagged(String name, String pushedAt) {
            return new Repo(name, List.of("portfolio", "java"), pushedAt, false);
        }

        public static Repo untagged(String name) {
            return new Repo(name, List.of("java"), "2026-01-01T00:00:00Z", false);
        }

        public String json() {
            return """
                    {"name":"%s","description":"About %s","html_url":"https://github.com/%s/%s",
                     "homepage":"","language":"Java","stargazers_count":3,"topics":[%s],
                     "fork":false,"archived":false,"private":%s,"pushed_at":"%s","default_branch":"main"}"""
                    .formatted(name, name, USER, name,
                            topics.stream().map(t -> "\"" + t + "\"").collect(Collectors.joining(",")),
                            isPrivate, pushedAt);
        }
    }

    public static void hasRepos(WireMockServer github, Repo... repos) {
        var json = "[" + List.of(repos).stream().map(Repo::json).collect(Collectors.joining(",")) + "]";
        github.stubFor(reposRequest().willReturn(okJson(json)));
    }

    public static MappingBuilder reposRequest() {
        return get(urlPathEqualTo("/users/" + USER + "/repos"));
    }

    public static MappingBuilder readmeRequest(String repo) {
        return get(urlPathEqualTo("/repos/" + USER + "/" + repo + "/readme"));
    }

    public static void hasReadme(WireMockServer github, String repo, String markdown, String etag) {
        github.stubFor(readmeRequest(repo).willReturn(aResponse()
                .withHeader("Content-Type", "application/json")
                .withHeader("ETag", etag)
                .withBody(readmeJson(markdown))));
    }

    public static String readmeJson(String markdown) {
        // GitHub wraps the base64 at 60 characters, so the decoder must accept line breaks.
        var encoded = Base64.getMimeEncoder(60, "\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(markdown.getBytes(StandardCharsets.UTF_8))
                .replace("\n", "\\n");
        return """
                {"path":"README.md","encoding":"base64","content":"%s"}""".formatted(encoded);
    }
}
