package dev.ryanbelan.portfolio.gateway.client

import cats.effect.IO
import dev.ryanbelan.portfolio.gateway.domain.{Project, ProjectDetail}
import org.http4s.client.Client
import org.http4s.Uri

/** The Java project-service, as seen from here. */
trait ProjectServiceClient:
  def listProjects: IO[List[Project]]
  def findProject(name: String): IO[Option[ProjectDetail]]

  /** @return whether the repo is a portfolio project */
  def refresh(name: String): IO[Boolean]

/** The project-service answered with an error, or could not be reached. */
final case class UpstreamError(message: String) extends RuntimeException(message)

object ProjectServiceClient:

  /** The real client over HTTP.
    *
    * TODO(you), for each method:
    *   - Build the request: `Request[IO](GET, baseUrl / "projects" / name)`.
    *   - `client.run(request).use { response => ... }`: `use` guarantees the connection is released.
    *   - Match on `response.status`: decode the body (`response.as[ProjectDetail]`, needs
    *     `import org.http4s.circe.CirceEntityDecoder.*`), map 404 to `None` / `false`, and turn anything else
    *     into an `UpstreamError`.
    *   - Connection failures must become `UpstreamError` too (hint: `.adaptError`), so Routes can answer 502.
    */
  def http(client: Client[IO], baseUrl: Uri): ProjectServiceClient = new:
    def listProjects: IO[List[Project]] = ???
    def findProject(name: String): IO[Option[ProjectDetail]] = ???
    def refresh(name: String): IO[Boolean] = ???
