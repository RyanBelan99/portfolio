package dev.ryanbelan.portfolio.projects.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MarkdownRendererTest {

    private final MarkdownRenderer renderer = new MarkdownRenderer();
    private final RepoLocation root = new RepoLocation("octo", "demo", "main", "README.md");

    @Test
    void relativeImagesAndLinksPointAtTheRepo() {
        var html = renderer.render("![arch](docs/arch.png) and [setup](./docs/setup.md)", root).html();

        assertThat(html)
                .contains("src=\"https://raw.githubusercontent.com/octo/demo/main/docs/arch.png\"")
                .contains("href=\"https://github.com/octo/demo/blob/main/docs/setup.md\"");
    }

    @Test
    void linksResolveFromTheReadmesOwnFolder() {
        var nested = new RepoLocation("octo", "demo", "main", "docs/README.md");

        var html = renderer.render("![a](img/a.png) [up](../LICENSE)", nested).html();

        assertThat(html)
                .contains("https://raw.githubusercontent.com/octo/demo/main/docs/img/a.png")
                .contains("https://github.com/octo/demo/blob/main/LICENSE");
    }

    @Test
    void relativePathsCannotEscapeTheRepo() {
        var html = renderer.render("[other](../../../evil/repo) ![x](../../../../x.png)", root).html();

        assertThat(html).doesNotContain("evil").doesNotContain("x.png");
    }

    @Test
    void externalLinksOpenInANewTabWithoutReferrer() {
        var html = renderer.render("[site](https://example.com) [jump](#install)", root).html();

        assertThat(html)
                .contains("<a href=\"https://example.com\" target=\"_blank\" rel=\"noopener noreferrer\">")
                .contains("<a href=\"#install\" rel=\"noopener noreferrer\">jump</a>");
    }

    @Test
    void rawHtmlIsSanitized() {
        var markdown = """
                <script>alert(1)</script>
                <p align="center" onclick="steal()"><img src="https://x.test/logo.png" onerror="steal()"></p>

                [click](javascript:alert(1))
                """;

        var html = renderer.render(markdown, root).html();

        assertThat(html)
                .doesNotContain("script")
                .doesNotContain("onclick")
                .doesNotContain("onerror")
                .doesNotContain("javascript:")
                .contains("<p align=\"center\">")
                .contains("<img src=\"https://x.test/logo.png\"");
    }

    @Test
    void keepsWhatAReadmeNeeds() {
        var markdown = """
                ## Getting started

                ```java
                var x = 1;
                ```

                | a | b |
                |---|---|
                | 1 | ~~2~~ |
                """;

        var html = renderer.render(markdown, root).html();

        assertThat(html)
                .contains("<h2 id=\"getting-started\">")
                .contains("<code class=\"language-java\">")
                .contains("<table>")
                .contains("<del>2</del>");
    }

    @Test
    void summaryIsTheFirstProseParagraphSkippingBadges() {
        var markdown = """
                # Demo

                [![build](https://img.test/b.svg)](https://ci.test) ![license](https://img.test/l.svg)

                A two-node cluster run **entirely** as code, with `helm` and one values file.

                Second paragraph.
                """;

        var summary = renderer.render(markdown, root).summary();

        assertThat(summary).isEqualTo("A two-node cluster run entirely as code, with helm and one values file.");
    }

    @Test
    void longSummariesAreCutAtAWord() {
        var summary = MarkdownRenderer.truncate("word ".repeat(100).strip());

        assertThat(summary).endsWith("word…").hasSizeLessThanOrEqualTo(MarkdownRenderer.SUMMARY_MAX_CHARS);
    }

    @Test
    void noProseMeansNoSummary() {
        assertThat(renderer.render("# Title\n\n![logo](logo.png)", root).summary()).isNull();
    }
}
