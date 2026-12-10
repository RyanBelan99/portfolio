package dev.ryanbelan.portfolio.gateway.client

import cats.effect.IO
import org.http4s.client.Client
import org.http4s.{EntityTag, Uri}

/** The web service's index.html: the Angular app's shell. */
trait WebClient:
  /** Fetch index.html, or confirm the copy with this ETag is still current. */
  def index(etag: Option[EntityTag]): IO[WebClient.IndexResult]

object WebClient:

  enum IndexResult:
    case Fetched(html: String, etag: Option[EntityTag])
    case NotModified

  /** TODO(you): GET `baseUrl / "index.html"`, adding an `If-None-Match` header when you have an ETag
    * (`org.http4s.headers.`If-None-Match``). 200 → `Fetched` with the body and the response's `ETag` header;
    * 304 → `NotModified`; anything else → `UpstreamError`.
    */
  def http(client: Client[IO], baseUrl: Uri): WebClient = new:
    def index(etag: Option[EntityTag]): IO[IndexResult] = ???
