package dev.ryanbelan.portfolio.gateway

import cats.data.Validated
import cats.effect.{ExitCode, IO, IOApp, Resource}
import com.comcast.ip4s.ipv4
import dev.ryanbelan.portfolio.gateway.client.{ProjectServiceClient, WebClient}
import dev.ryanbelan.portfolio.gateway.config.AppConfig
import dev.ryanbelan.portfolio.gateway.http.Routes
import dev.ryanbelan.portfolio.gateway.manager.{
  LinkManager,
  PageManager,
  ProjectManager,
  VisitManager,
  WebhookManager
}
import dev.ryanbelan.portfolio.gateway.metrics.Counter
import org.http4s.ember.client.EmberClientBuilder
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.server.Server
import org.http4s.server.middleware.DefaultHead
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger

import scala.concurrent.duration.*

/** The public edge: the JSON API, GitHub webhooks, and project pages with link previews. */
object Main extends IOApp:

  given log: Logger[IO] = Slf4jLogger.getLoggerFromName[IO]("gateway")

  def run(args: List[String]): IO[ExitCode] =
    AppConfig.load(sys.env) match
      case Validated.Invalid(errors) =>
        log.error(s"Bad configuration: ${errors.toList.mkString("; ")}").as(ExitCode.Error)
      case Validated.Valid(config) =>
        server(config).use: server =>
          log.info(s"Listening on ${server.address}") >> IO.never

  private def server(config: AppConfig): Resource[IO, Server] =
    for
      client <- EmberClientBuilder.default[IO].withTimeout(10.seconds).build
      projects = ProjectManager(ProjectServiceClient.http(client, config.projectServiceUrl))
      pages <- Resource.eval(
        PageManager.create(WebClient.http(client, config.webUrl), projects, config.publicUrl)
      )
      webhooks = config.webhookSecret.map(
        WebhookManager(_, ProjectServiceClient.http(client, config.projectServiceUrl))
      )
      _ <- Resource.eval(
        webhooks.fold(log.warn("GITHUB_WEBHOOK_SECRET unset: the webhook endpoint is off"))(_ => IO.unit)
      )
      clicks <- Resource.eval(
        Counter.create("portfolio_link_clicks_total", "Clicks on outbound links, by link.", "link")
      )
      visitCount <- Resource.eval(
        Counter.create("portfolio_visits_total", "Visits to the site, by where they came from.", "source")
      )
      links = LinkManager(config.links, clicks)
      visits = VisitManager(config.publicUrl.host.fold("")(_.value), visitCount)
      server <- EmberServerBuilder
        .default[IO]
        .withHost(ipv4"0.0.0.0")
        .withPort(config.port)
        // HEAD answered from the GET routes: some link-preview crawlers check with HEAD first.
        .withHttpApp(
          DefaultHead(Routes(projects, pages, webhooks, links, visits, List(clicks, visitCount))).orNotFound
        )
        // SIGTERM: stop accepting, let in-flight requests finish (Kubernetes waits 30 s by default).
        .withShutdownTimeout(20.seconds)
        .build
    yield server
