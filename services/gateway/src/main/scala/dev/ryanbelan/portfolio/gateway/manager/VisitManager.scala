package dev.ryanbelan.portfolio.gateway.manager

import cats.effect.IO
import dev.ryanbelan.portfolio.gateway.metrics.Counter

/** Where visitors come from. The Angular app reports `document.referrer` once per page load (see
  * services/web/src/app/shared/visit.ts), and this counts it by source.
  *
  * @param ownHost
  *   this site's host name: a referrer from here is a click inside the site, not a new visit
  * @param visits
  *   `portfolio_visits_total{source="..."}`
  */
final class VisitManager(ownHost: String, visits: Counter):

  /** TODO(you): `VisitManager.source(referrer, ownHost)`, and if it gives a source, `visits.increment` it.
    * Tests: `VisitManagerSuite`.
    */
  def record(referrer: Option[String]): IO[Unit] = ???

object VisitManager:

  /** Helper: known sites and their label. A host matches if it is the domain or one of its subdomains
    * (`www.linkedin.com` matches `linkedin.com`).
    */
  val KnownSources: List[(String, String)] = List(
    "news.ycombinator.com" -> "hackernews",
    "linkedin.com" -> "linkedin",
    "lnkd.in" -> "linkedin",
    "github.com" -> "github",
    "google.com" -> "google",
    "bing.com" -> "bing",
    "duckduckgo.com" -> "duckduckgo",
    "x.com" -> "x",
    "t.co" -> "x",
    "twitter.com" -> "x",
    "reddit.com" -> "reddit"
  )

  /** The source label for a visit.
    *
    * TODO(you):
    *   - No referrer, or a blank one → `Some("direct")` (typed in, a bookmark, or a privacy setting).
    *   - Take the host from the referrer URL (`org.http4s.Uri.fromString(...)`, then `.host`). Can't parse it
    *     → `Some("other")`.
    *   - The host is `ownHost` → `None`: moving between pages is not a new visit.
    *   - The host equals a known domain, or ends with "." + that domain → `Some(its label)`.
    *   - Anything else → `Some("other")`. Never use the host itself as the label: anyone could send any host,
    *     and each one would become a new time series.
    */
  def source(referrer: Option[String], ownHost: String): Option[String] = ???
