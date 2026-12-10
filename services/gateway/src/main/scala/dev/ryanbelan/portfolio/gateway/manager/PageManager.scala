package dev.ryanbelan.portfolio.gateway.manager

import cats.effect.{IO, Ref}
import dev.ryanbelan.portfolio.gateway.client.WebClient
import org.http4s.{EntityTag, Uri}
import org.typelevel.log4cats.Logger

/** What a link preview shows. */
final case class PageMeta(title: String, description: String, url: String, image: Option[String])

/** A page: its HTML and whether the project exists (the Angular app renders "not found" itself). */
final case class Page(html: String, found: Boolean)

/** Serves project pages with link-preview tags filled in.
  *
  * The page is the Angular app's index.html with the project's title, summary and image in the head, because
  * link-preview crawlers (LinkedIn, Slack) read the HTML and run no JavaScript.
  */
final class PageManager private (
    web: WebClient,
    projects: ProjectManager,
    publicUrl: Uri,
    /** The last index.html and its ETag. A `Ref` is a thread-safe mutable cell inside `IO`. */
    shellCache: Ref[IO, Option[(String, Option[EntityTag])]]
)(using log: Logger[IO]):

  /** TODO(you):
    *   - Get the shell: call `web.index` with the cached ETag on every request (a cheap 304 inside the
    *     cluster, and a new deploy of web shows up at once). On `Fetched`, update the cache. If web is down,
    *     log a warning and serve the cached copy; with no copy, fail.
    *   - Look up the project with `projects.find`. Hint: the two calls are independent, so `(a, b).parTupled`
    *     (from `cats.syntax.all.*`) runs them at the same time.
    *   - Found: `withMeta` with title "<name> · Ryan Belan", the summary (else the description),
    *     `publicUrl / "projects" / name`, and `socialImage(project.url)`. Not found: the plain shell.
    */
  def projectPage(name: String): IO[Page] = ???

object PageManager:

  def create(web: WebClient, projects: ProjectManager, publicUrl: Uri)(using Logger[IO]): IO[PageManager] =
    Ref.of[IO, Option[(String, Option[EntityTag])]](None).map(PageManager(web, projects, publicUrl, _))

  /** GitHub renders a preview card for every repo: `https://opengraph.githubassets.com/1/{owner}/{repo}`.
    *
    * TODO(you): only for `https://github.com/{owner}/{repo}` URLs (a regex with two groups); else None.
    */
  def socialImage(repoUrl: String): Option[String] = ???

  /** Replace the shell's title, description, canonical link and og:/twitter: tags with the page's own.
    *
    * TODO(you): remove the existing description, `og:*`, `twitter:*` and canonical tags, then put the new
    * ones where `<title>` was (or before `</head>` if there is no title). Every value goes through `escape`:
    * README text is untrusted, and a `"` must not end the attribute.
    *
    * Tags: `<title>`, `meta name="description"`, `link rel="canonical"`, `og:type` "article", `og:title`,
    * `og:description`, `og:url`, `twitter:card` ("summary_large_image" with an image, else "summary"), and
    * `og:image` when there is one.
    *
    * Tests: `PageManagerSuite`. A pure function, so it is the easiest one to start with.
    */
  def withMeta(html: String, meta: PageMeta): String = ???

  /** Helper: escape text for an HTML attribute or element. */
  def escape(text: String): String =
    text.flatMap:
      case '&'  => "&amp;"
      case '<'  => "&lt;"
      case '>'  => "&gt;"
      case '"'  => "&quot;"
      case '\'' => "&#39;"
      case c    => c.toString
