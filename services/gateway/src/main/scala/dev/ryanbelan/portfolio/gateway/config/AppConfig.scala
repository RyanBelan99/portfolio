package dev.ryanbelan.portfolio.gateway.config

import cats.data.ValidatedNel
import cats.syntax.all.*
import com.comcast.ip4s.Port
import org.http4s.Uri

/** Twelve-factor config: everything that differs between environments comes from env vars.
  *
  * @param projectServiceUrl
  *   base URL of the Java project-service
  * @param webUrl
  *   base URL of the web service that serves the Angular build (its index.html is the page shell)
  * @param publicUrl
  *   the site's public address, for absolute links in link previews
  * @param webhookSecret
  *   the GitHub webhook secret; without one the webhook endpoint is off
  * @param links
  *   outbound links served at /go/<name>, from OUTBOUND_LINKS ("github=https://...,linkedin=https://...")
  */
final case class AppConfig(
    port: Port,
    projectServiceUrl: Uri,
    webUrl: Uri,
    publicUrl: Uri,
    webhookSecret: Option[String],
    links: Map[String, Uri]
)

object AppConfig:

  private val LinkName = "[a-z0-9-]{1,30}".r

  def load(env: Map[String, String]): ValidatedNel[String, AppConfig] =
    def optional(name: String) = env.get(name).map(_.trim).filter(_.nonEmpty)
    def required(name: String) = optional(name).toValidNel(s"$name must be set")
    def url(name: String) = required(name).andThen(value =>
      Uri.fromString(value.stripSuffix("/")).leftMap(_ => s"$name is not a URL: $value").toValidatedNel
    )
    val port = optional("PORT")
      .getOrElse("8080")
      .pipe(value => Port.fromString(value).toValidNel(s"PORT is not a port: $value"))

    (
      port,
      url("PROJECT_SERVICE_URL"),
      url("WEB_URL"),
      url("PUBLIC_URL"),
      optional("GITHUB_WEBHOOK_SECRET").validNel,
      links(optional("OUTBOUND_LINKS"))
    )
      .mapN(AppConfig.apply)

  /** "name=url,name=url". Only absolute http(s) URLs: /go/<name> must never redirect somewhere a visitor
    * could choose (an "open redirect").
    */
  private def links(raw: Option[String]): ValidatedNel[String, Map[String, Uri]] =
    raw
      .fold(List.empty[String])(_.split(',').toList.map(_.trim).filter(_.nonEmpty))
      .traverse: entry =>
        entry.split("=", 2) match
          case Array(name, target) if LinkName.matches(name.trim) =>
            Uri
              .fromString(target.trim)
              .toOption
              .filter(uri => uri.scheme.exists(s => s.value == "https" || s.value == "http"))
              .map(name.trim -> _)
              .toValidNel(s"OUTBOUND_LINKS: $name needs an absolute http(s) URL")
          case _ => s"OUTBOUND_LINKS: '$entry' is not name=url (name: a-z, 0-9, -)".invalidNel
      .map(_.toMap)

  extension [A](a: A) private def pipe[B](f: A => B): B = f(a)
