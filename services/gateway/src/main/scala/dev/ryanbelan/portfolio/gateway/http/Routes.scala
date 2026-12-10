package dev.ryanbelan.portfolio.gateway.http

import cats.effect.IO
import dev.ryanbelan.portfolio.gateway.client.UpstreamError
import dev.ryanbelan.portfolio.gateway.manager.{
  LinkManager,
  Page,
  PageManager,
  ProjectManager,
  VisitManager,
  WebhookManager,
  WebhookOutcome
}
import dev.ryanbelan.portfolio.gateway.metrics.Counter
import io.circe.Json
import io.circe.syntax.*
import org.http4s.circe.CirceEntityEncoder.*
import org.http4s.dsl.io.*
import org.http4s.headers.{`Cache-Control`, `Content-Type`}
import org.http4s.{CacheDirective, Charset, EntityEncoder, Header, HttpRoutes, MediaType, Response, Status}
import org.typelevel.ci.CIStringSyntax
import org.typelevel.log4cats.Logger

/** HTTP in, managers out. Every decision lives in a manager; this only maps to and from HTTP. */
object Routes:

  /** GitHub's own limit for webhook payloads is 25 MB; a push to a portfolio repo is a few KB. */
  val MaxWebhookBytes: Int = 1024 * 1024

  /** Same policy as the web service's nginx (services/web/nginx/security-headers.conf). */
  val ContentSecurityPolicy: String =
    "default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' https: data:; " +
      "connect-src 'self'; font-src 'self'; object-src 'none'; base-uri 'self'; form-action 'none'; " +
      "frame-ancestors 'none'"

  def apply(
      projects: ProjectManager,
      pages: PageManager,
      webhooks: Option[WebhookManager],
      links: LinkManager,
      visits: VisitManager,
      counters: List[Counter]
  )(using log: Logger[IO]): HttpRoutes[IO] =
    HttpRoutes.of[IO]:
      case GET -> Root / "healthz" => Ok("ok")

      // Helper: the counters for Prometheus. Inside the cluster only: Traefik never routes /metrics to the
      // gateway, so the public can't read (or spam) it.
      case GET -> Root / "metrics" =>
        Counter
          .renderAll(counters)
          .map(text =>
            Response[IO](Status.Ok)
              .withEntity(text)(using EntityEncoder.stringEncoder)
              .putHeaders(Header.Raw(ci"Content-Type", "text/plain; version=0.0.4; charset=utf-8"))
          )

      // TODO(you): an outbound link. Bind the request (`case request @ GET -> Root / "go" / name`), read
      // its User-Agent (`request.headers.get(ci"User-Agent").map(_.head.value)`) and call
      // `links.click(name, userAgent)`. Some(url) → `Found(Location(url))` (a 302 redirect; `Location` is
      // in org.http4s.headers). None → `NotFound(error(s"No link named $name"))`.
      case GET -> Root / "go" / _ => todo

      // TODO(you): a visit report from the Angular app, a JSON body like {"referrer":"https://..."}.
      // Decode it (`request.as[Json]`, needs `org.http4s.circe.CirceEntityDecoder.*`), read the optional
      // "referrer" field with a cursor, `visits.record(...)` it, and answer `NoContent()` (204).
      // A body that isn't JSON → `BadRequest(error("Expected JSON"))` (hint: `.attempt` or `handleErrorWith`).
      case POST -> Root / "api" / "visits" => todo

      // TODO(you): `projects.list` as JSON (`Ok(list.asJson)`), with
      // `Cache-Control: public, max-age=60` (`CacheDirective.public`, ``CacheDirective.`max-age`(60.seconds)``).
      // Wrap it in `upstream(...)` so a project-service outage is a 502.
      case GET -> Root / "api" / "projects" => todo

      // TODO(you): `projects.find(name)`: the detail as JSON (same cache header), or
      // `NotFound(error(s"No project named $name"))`.
      case GET -> Root / "api" / "projects" / _ => todo

      // TODO(you): `pages.projectPage(name).map(htmlPage)`, inside `upstream`.
      case GET -> Root / "projects" / _ => todo

      // Helper plumbing: reads the body with a size cap and the two GitHub headers. Yours is `respond`.
      case request @ POST -> Root / "webhooks" / "github" =>
        webhooks match
          case None          => NotFound(error("Webhooks are not configured"))
          case Some(manager) =>
            request.body
              .take(MaxWebhookBytes + 1L)
              .compile
              .to(Array)
              .flatMap: body =>
                if body.length > MaxWebhookBytes then PayloadTooLarge(error("Payload too large"))
                else
                  val event = request.headers.get(ci"X-GitHub-Event").map(_.head.value)
                  val signature = request.headers.get(ci"X-Hub-Signature-256").map(_.head.value)
                  upstream:
                    manager
                      .handle(event, signature, body)
                      .flatMap: outcome =>
                        log.info(s"GitHub webhook: $outcome") >> respond(outcome)

  /** TODO(you): each outcome as a response. `Rejected` → 401 (there is no `Unauthorized(...)` helper in the
    * DSL without a challenge, so build `Response[IO](Status.Unauthorized)`), `BadPayload` → 400, the rest →
    * 200 with a small JSON body such as `{"result":"refreshed","repo":"x"}`.
    */
  private def respond(outcome: WebhookOutcome): IO[Response[IO]] = todo

  /** Helper: a page as an HTML response with the security headers.
    *
    * Gotcha: with the circe encoder imported, `withEntity(someString)` would encode the HTML as a JSON
    * string. The explicit `stringEncoder` avoids that.
    */
  private def htmlPage(page: Page): Response[IO] =
    Response[IO](if page.found then Status.Ok else Status.NotFound)
      .withEntity(page.html)(using EntityEncoder.stringEncoder)
      .putHeaders(`Content-Type`(MediaType.text.html, Charset.`UTF-8`))
      .putHeaders(`Cache-Control`(CacheDirective.`no-cache`()))
      .putHeaders(
        Header.Raw(ci"Content-Security-Policy", ContentSecurityPolicy),
        Header.Raw(ci"X-Content-Type-Options", "nosniff"),
        Header.Raw(ci"Referrer-Policy", "strict-origin-when-cross-origin")
      )

  /** Helper: a downstream failure is the gateway's 502, never a 500 with a stack trace. */
  private def upstream(response: IO[Response[IO]])(using log: Logger[IO]): IO[Response[IO]] =
    response.handleErrorWith:
      case e: UpstreamError => log.warn(e.getMessage) >> BadGateway(error("A backend service is unavailable"))
      case e                => IO.raiseError(e)

  /** Helper: the JSON error body every route uses. */
  private def error(message: String): Json = Json.obj("error" -> message.asJson)

  /** Placeholder until a route is implemented. */
  private def todo: IO[Response[IO]] = NotImplemented(error("Not implemented yet"))
