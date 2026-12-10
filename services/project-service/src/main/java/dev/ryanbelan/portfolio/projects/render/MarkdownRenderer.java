package dev.ryanbelan.portfolio.projects.render;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.commonmark.Extension;
import org.commonmark.ext.autolink.AutolinkExtension;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.ext.heading.anchor.HeadingAnchorExtension;
import org.commonmark.node.Code;
import org.commonmark.node.HardLineBreak;
import org.commonmark.node.Image;
import org.commonmark.node.Link;
import org.commonmark.node.Node;
import org.commonmark.node.Paragraph;
import org.commonmark.node.SoftLineBreak;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.AttributeProvider;
import org.commonmark.renderer.html.HtmlRenderer;
import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;
import org.springframework.stereotype.Component;

/**
 * Turns a README's Markdown into HTML that's safe to put in a page, plus a short plain-text
 * summary.
 *
 * <p>Rendering takes three steps: parse GitHub-flavored Markdown, point relative links and images
 * back at the repo on GitHub, then sanitize the HTML against an allowlist. The last step matters
 * because a README can contain any raw HTML, scripts included.
 */
@Component
public class MarkdownRenderer {

    /** The longest a summary can be, in characters, counting the "…" at the end. */
    static final int SUMMARY_MAX_CHARS = 220;

    /**
     * The shortest paragraph that counts as a summary. Anything shorter is usually a tagline
     * fragment or a badge caption, not a description.
     */
    static final int SUMMARY_MIN_CHARS = 30;

    /** GitHub's additions to standard Markdown, which most READMEs rely on. */
    private static final List<Extension> EXTENSIONS =
            List.of(
                    TablesExtension.create(),
                    StrikethroughExtension.create(),
                    AutolinkExtension.create(),
                    HeadingAnchorExtension.create());

    // Arrays are mutable, so Google style names these like variables, not CONSTANTS.

    /** Headings, which keep their {@code id} too, for in-page links such as {@code #install}. */
    private static final String[] headings = {"h1", "h2", "h3", "h4", "h5", "h6"};

    /** The other tags a README can use: blocks, lists, inline text, tables, links, and images. */
    private static final String[] elements = {
        "p", "div", "br", "hr", "blockquote", "pre", "details", "summary",
        "ul", "ol", "li", "dl", "dt", "dd",
        "span", "em", "strong", "b", "i", "u", "s", "del", "ins", "sub", "sup", "small",
        "code", "kbd",
        "table", "thead", "tbody", "tfoot", "tr", "th", "td", "caption",
        "a", "img",
    };

    /** A small whole number, for image sizes, table spans, and list starts. */
    private static final Pattern NUMBER = Pattern.compile("\\d{1,4}");

    /** A heading's anchor, such as {@code getting-started}. */
    private static final Pattern ANCHOR = Pattern.compile("[\\w-]{1,120}");

    /** A code block's language, such as {@code language-java}, for syntax highlighting. */
    private static final Pattern LANGUAGE = Pattern.compile("language-[\\w+#.-]{1,40}");

    /**
     * The HTML a README can keep. Everything else, such as scripts, styles, and {@code onclick}
     * handlers, is removed.
     */
    static final PolicyFactory POLICY =
            new HtmlPolicyBuilder()
                    .allowElements(headings)
                    .allowElements(elements)
                    // Web and email URLs only, so no javascript: or data: links.
                    .allowUrlProtocols("https", "http", "mailto")
                    // Links can open a new tab, and "noopener noreferrer" stops that tab from
                    // reaching back into this page.
                    .allowAttributes("href", "title").onElements("a")
                    .allowAttributes("target").matching(true, "_blank").onElements("a")
                    .requireRelsOnLinks("noopener", "noreferrer")
                    .allowAttributes("src", "alt", "title").onElements("img")
                    .allowAttributes("width", "height").matching(NUMBER).onElements("img")
                    .allowAttributes("id").matching(ANCHOR).onElements(headings)
                    .allowAttributes("class").matching(LANGUAGE).onElements("code")
                    // Layout READMEs often use, such as centered logos and merged table cells.
                    .allowAttributes("align").matching(true, "left", "center", "right")
                            .onElements("p", "div", "img", "th", "td", "h1", "h2", "h3")
                    .allowAttributes("colspan", "rowspan").matching(NUMBER).onElements("th", "td")
                    .allowAttributes("start").matching(NUMBER).onElements("ol")
                    .allowAttributes("open").onElements("details")
                    .toFactory();

    /** The Markdown parser, shared by every request because parsing is thread-safe. */
    private final Parser parser = Parser.builder().extensions(EXTENSIONS).build();

    /** Renders the README as safe HTML and pulls its summary from the same parse. */
    public RenderedReadme render(String markdown, RepoLocation location) {
        Node document = parser.parse(markdown);

        // Built per README, because where relative links point depends on the repo.
        HtmlRenderer htmlRenderer =
                HtmlRenderer.builder()
                        .extensions(EXTENSIONS)
                        .attributeProviderFactory(_ -> new GitHubLinks(location))
                        .build();

        // Always sanitize. A README can contain raw HTML, and the page inserts this HTML as is.
        String html = POLICY.sanitize(htmlRenderer.render(document));

        return new RenderedReadme(html, summarize(document));
    }

    /**
     * Returns the README's first real paragraph as plain text, shortened to fit.
     *
     * <p>It reads only top-level paragraphs and skips images, so a row of badges is never the
     * summary. Returns {@code null} if no paragraph is long enough.
     */
    static String summarize(Node document) {
        for (Node block = document.getFirstChild(); block != null; block = block.getNext()) {
            if (block instanceof Paragraph paragraph) {
                StringBuilder text = new StringBuilder();
                appendText(paragraph, text);
                // Line breaks and runs of spaces become single spaces.
                String summary = text.toString().replaceAll("\\s+", " ").strip();
                if (summary.length() >= SUMMARY_MIN_CHARS) {
                    return truncate(summary);
                }
            }
        }
        return null;
    }

    /** Appends the text inside {@code node} to {@code out}, leaving out images. */
    private static void appendText(Node node, StringBuilder out) {
        switch (node) {
            case Text text -> out.append(text.getLiteral());
            case Code code -> out.append(code.getLiteral());
            case SoftLineBreak _, HardLineBreak _ -> out.append(' ');
            // Badges are images, so skipping images keeps them out of the summary.
            case Image _ -> {}
            // Anything else, such as a link or bold text, can hold more nodes. Look inside it.
            default -> {
                for (Node child = node.getFirstChild(); child != null; child = child.getNext()) {
                    appendText(child, out);
                }
            }
        }
    }

    /**
     * Returns {@code text} cut to at most {@link #SUMMARY_MAX_CHARS} characters, ending in "…".
     * The cut falls at the last space that fits, so words stay whole. Text that already fits comes
     * back unchanged.
     */
    static String truncate(String text) {
        if (text.length() <= SUMMARY_MAX_CHARS) {
            return text;
        }
        // Leave room for the "…".
        int end = text.lastIndexOf(' ', SUMMARY_MAX_CHARS - 1);
        if (end == -1) {
            // One very long word, such as a URL. Cut through it, but never through a surrogate
            // pair, which would leave half a character.
            end = SUMMARY_MAX_CHARS - 1;
            if (Character.isHighSurrogate(text.charAt(end - 1))) {
                end--;
            }
        }
        return text.substring(0, end) + "…";
    }

    /**
     * Points a README's relative links and images at the repo on GitHub, because they're relative
     * to the repo, not to this site. Links that leave the page open in a new tab.
     */
    private record GitHubLinks(RepoLocation location) implements AttributeProvider {

        @Override
        public void setAttributes(Node node, String tagName, Map<String, String> attributes) {
            switch (node) {
                case Image image -> {
                    String src = image.getDestination();
                    if (RepoLocation.isRelative(src)) {
                        // Load it from GitHub, or drop it if it can't be resolved.
                        attributes.remove("src");
                        location.imageUrl(src).ifPresent(url -> attributes.put("src", url));
                    }
                }
                case Link link -> {
                    String href = link.getDestination();
                    if (RepoLocation.isRelative(href)) {
                        // Point it at GitHub, or drop it if it can't be resolved.
                        attributes.remove("href");
                        location.linkUrl(href).ifPresent(url -> attributes.put("href", url));
                    }
                    // In-page links, such as "#install", stay in this tab, and so do dropped ones.
                    if (!href.startsWith("#") && attributes.containsKey("href")) {
                        attributes.put("target", "_blank");
                    }
                }
                default -> {}
            }
        }
    }
}
