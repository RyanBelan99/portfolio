package dev.ryanbelan.portfolio.gateway

import java.time.Instant

import cats.effect.{IO, Ref}
import dev.ryanbelan.portfolio.gateway.client.WebClient.IndexResult
import dev.ryanbelan.portfolio.gateway.client.{ProjectServiceClient, UpstreamError, WebClient}
import dev.ryanbelan.portfolio.gateway.domain.{Project, ProjectDetail}
import org.http4s.EntityTag
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.noop.NoOpLogger

/** In-memory stand-ins for the services the gateway calls. */
object Stubs:

  given Logger[IO] = NoOpLogger[IO]

  def project(name: String): Project =
    Project(
      name = name,
      description = Some(s"About $name"),
      url = s"https://github.com/octo/$name",
      homepage = None,
      language = Some("Java"),
      stars = 3,
      topics = List("java"),
      pushedAt = Some(Instant.parse("2026-01-01T00:00:00Z"))
    )

  def detail(name: String): ProjectDetail =
    ProjectDetail(project(name), Some(s"$name does useful things."), Some(s"<h1>$name</h1>"))

  /** A project-service with these projects; records refreshes. */
  final class Projects(names: Set[String], down: Boolean = false) extends ProjectServiceClient:
    val refreshed: Ref[IO, List[String]] = Ref.unsafe(Nil)

    private def available[A](a: => A): IO[A] =
      if down then IO.raiseError(UpstreamError("project-service is down")) else IO(a)

    def listProjects: IO[List[Project]] = available(names.toList.sorted.map(project))
    def findProject(name: String): IO[Option[ProjectDetail]] = available(
      Option.when(names(name))(detail(name))
    )
    def refresh(name: String): IO[Boolean] = available(names(name)).flatTap(_ => refreshed.update(name :: _))

  val Shell: String =
    """<!doctype html>
      |<html lang="en">
      |  <head>
      |    <meta charset="utf-8">
      |    <title>Ryan Belan</title>
      |    <meta name="description" content="Default description">
      |    <meta property="og:title" content="Default">
      |  </head>
      |  <body><app-root></app-root></body>
      |</html>""".stripMargin

  /** A web service whose index.html is `html`, answering 304 to its ETag; counts full fetches. */
  final class Web(html: String = Shell, var down: Boolean = false) extends WebClient:
    val fullFetches: Ref[IO, Int] = Ref.unsafe(0)
    private val tag = EntityTag("v1")

    def index(etag: Option[EntityTag]): IO[IndexResult] =
      if down then IO.raiseError(UpstreamError("web is down"))
      else if etag.contains(tag) then IO.pure(IndexResult.NotModified)
      else fullFetches.update(_ + 1).as(IndexResult.Fetched(html, Some(tag)))
