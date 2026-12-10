package dev.ryanbelan.portfolio.gateway.http

import java.nio.charset.StandardCharsets.UTF_8
import java.util.HexFormat

import cats.effect.IO
import dev.ryanbelan.portfolio.gateway.Stubs
import dev.ryanbelan.portfolio.gateway.Stubs.given
import dev.ryanbelan.portfolio.gateway.manager.{
  LinkManager,
  PageManager,
  ProjectManager,
  VisitManager,
  WebhookManager
}
import dev.ryanbelan.portfolio.gateway.metrics.Counter
import munit.CatsEffectSuite
import org.http4s.Method.{GET, POST}
import org.http4s.implicits.uri
import org.http4s.{Header, HttpApp, Request, Status, Uri}
import org.typelevel.ci.CIStringSyntax

class RoutesSuite extends CatsEffectSuite:

  private def app(
      projects: Stubs.Projects = Stubs.Projects(Set("demo")),
      secret: Option[String] = Some("s3cret")
  ) =
    val manager = ProjectManager(projects)
    for
      pages <- PageManager.create(Stubs.Web(), manager, uri"https://portfolio.example.org")
      clicks <- Counter.create("portfolio_link_clicks_total", "Outbound link clicks.", "link")
      visitCount <- Counter.create("portfolio_visits_total", "Visits by source.", "source")
      links = LinkManager(Map("github" -> uri"https://github.com/octo"), clicks)
      visits = VisitManager("portfolio.example.org", visitCount)
    yield Routes(
      manager,
      pages,
      secret.map(WebhookManager(_, projects)),
      links,
      visits,
      List(clicks, visitCount)
    ).orNotFound

  private def get(app: HttpApp[IO], path: Uri) = app.run(Request[IO](GET, path))

  test("lists projects as JSON with a short public cache"):
    for
      app <- app()
      response <- get(app, uri"/api/projects")
      body <- response.as[String]
    yield
      assertEquals(response.status, Status.Ok)
      assert(body.contains(""""name":"demo""""), body)
      assert(response.headers.get(ci"Cache-Control").exists(_.head.value.contains("max-age=60")))

  test("one project, or a JSON 404"):
    for
      app <- app()
      found <- get(app, uri"/api/projects/demo")
      missing <- get(app, uri"/api/projects/nope")
      invalid <- get(app, uri"/api/projects/..%2F..%2Fadmin")
      missingBody <- missing.as[String]
    yield
      assertEquals(found.status, Status.Ok)
      assertEquals(missing.status, Status.NotFound)
      assertEquals(invalid.status, Status.NotFound)
      assertEquals(missingBody, """{"error":"No project named nope"}""")

  test("a project-service outage is a 502 with no internals"):
    for
      app <- app(Stubs.Projects(Set("demo"), down = true))
      response <- get(app, uri"/api/projects")
      body <- response.as[String]
    yield
      assertEquals(response.status, Status.BadGateway)
      assertEquals(body, """{"error":"A backend service is unavailable"}""")

  test("project pages are HTML, 404 for unknown projects"):
    for
      app <- app()
      page <- get(app, uri"/projects/demo")
      html <- page.as[String]
      missing <- get(app, uri"/projects/nope")
    yield
      assert(html.startsWith("<!doctype html>"), html)
      assert(html.contains("""<meta property="og:title" content="demo · Ryan Belan">"""), html)
      assertEquals(page.status, Status.Ok)
      assertEquals(missing.status, Status.NotFound)
      assert(page.headers.get(ci"Content-Type").exists(_.head.value.startsWith("text/html")))
      assert(page.headers.get(ci"Content-Security-Policy").exists(_.head.value.contains("script-src 'self'")))

  test("webhooks: signed deliveries refresh, unsigned ones are 401"):
    val body = """{"repository":{"name":"demo"}}""".getBytes(UTF_8)
    val manager = WebhookManager("s3cret", Stubs.Projects(Set.empty))
    val signature = "sha256=" + HexFormat.of().formatHex(manager.sign(body))
    def delivery(sig: String) = Request[IO](POST, uri"/webhooks/github")
      .withEntity(body)
      .putHeaders(Header.Raw(ci"X-GitHub-Event", "push"), Header.Raw(ci"X-Hub-Signature-256", sig))
    for
      app <- app()
      ok <- app.run(delivery(signature))
      bad <- app.run(delivery("sha256=00"))
    yield
      assertEquals(ok.status, Status.Ok)
      assertEquals(bad.status, Status.Unauthorized)

  test("oversized webhook bodies are refused before any work"):
    val huge = Array.fill(Routes.MaxWebhookBytes + 1)('a'.toByte)
    for
      app <- app()
      response <- app.run(Request[IO](POST, uri"/webhooks/github").withEntity(huge))
    yield assertEquals(response.status, Status.PayloadTooLarge)

  test("without a secret the webhook endpoint does not exist"):
    for
      app <- app(secret = None)
      response <- app.run(Request[IO](POST, uri"/webhooks/github"))
    yield assertEquals(response.status, Status.NotFound)

  test("health check"):
    app().flatMap(get(_, uri"/healthz")).map(r => assertEquals(r.status, Status.Ok))

  private val browser = Header.Raw(ci"User-Agent", "Mozilla/5.0 (Macintosh) Safari/605.1.15")

  test("/go/<name> redirects known links and counts them; unknown ones are 404"):
    for
      app <- app()
      found <- app.run(Request[IO](GET, uri"/go/github").putHeaders(browser))
      missing <- app.run(Request[IO](GET, uri"/go/evil").putHeaders(browser))
      metrics <- get(app, uri"/metrics").flatMap(_.as[String])
    yield
      assertEquals(found.status, Status.Found)
      assertEquals(found.headers.get(ci"Location").map(_.head.value), Some("https://github.com/octo"))
      assertEquals(missing.status, Status.NotFound)
      assert(metrics.contains("""portfolio_link_clicks_total{link="github"} 1"""), metrics)

  test("visit reports are counted by source; bad bodies are 400"):
    def visit(body: String) = Request[IO](POST, uri"/api/visits")
      .withEntity(body)
      .putHeaders(Header.Raw(ci"Content-Type", "application/json"))
    for
      app <- app()
      ok <- app.run(visit("""{"referrer":"https://news.ycombinator.com/item?id=1"}"""))
      direct <- app.run(visit("""{"referrer":null}"""))
      bad <- app.run(visit("not json"))
      metrics <- get(app, uri"/metrics").flatMap(_.as[String])
    yield
      assertEquals(ok.status, Status.NoContent)
      assertEquals(direct.status, Status.NoContent)
      assertEquals(bad.status, Status.BadRequest)
      assert(metrics.contains("""portfolio_visits_total{source="hackernews"} 1"""), metrics)
      assert(metrics.contains("""portfolio_visits_total{source="direct"} 1"""), metrics)

  test("/metrics is in Prometheus' text format"):
    for
      app <- app()
      response <- get(app, uri"/metrics")
      text <- response.as[String]
    yield
      assertEquals(response.status, Status.Ok)
      assert(
        response.headers.get(ci"Content-Type").exists(_.head.value.startsWith("text/plain; version=0.0.4"))
      )
      assert(text.contains("# TYPE portfolio_link_clicks_total counter"), text)
