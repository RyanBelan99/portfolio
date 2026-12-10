package dev.ryanbelan.portfolio.gateway.manager

import cats.effect.IO
import dev.ryanbelan.portfolio.gateway.metrics.Counter
import org.http4s.Uri

/** Outbound links: the site links to `/go/linkedin`, this counts the click and sends the visitor on.
  *
  * @param links
  *   the allowed names and where they go (from OUTBOUND_LINKS)
  * @param clicks
  *   `portfolio_link_clicks_total{link="..."}`
  */
final class LinkManager(links: Map[String, Uri], clicks: Counter):

  /** TODO(you):
    *   - Look the name up in `links`. Unknown → `None`, and count nothing. Why does it matter that you never
    *     redirect to a URL that came from the request? (Search "open redirect".) And why must unknown names
    *     not become counter labels? (See the note on cardinality in Counter.scala.)
    *   - Known → count it with `clicks.increment(name)`, unless `LinkManager.isBot(userAgent)`: bots and
    *     link-preview crawlers follow links too, and would inflate the numbers. Either way, return the URL so
    *     the visitor is redirected.
    *
    * Tests: `LinkManagerSuite`.
    *
    * @return
    *   where to redirect, or None for an unknown name
    */
  def click(name: String, userAgent: Option[String]): IO[Option[Uri]] = ???

object LinkManager:

  /** True for automated clients.
    *
    * TODO(you): no User-Agent at all → a bot (every browser sends one). Otherwise a bot if it contains,
    * ignoring case, any of: "bot", "crawl", "spider", "slurp", "preview", "facebookexternalhit", "curl",
    * "wget", "python-requests". LinkedIn's crawler is "LinkedInBot", Slack's is "Slackbot-LinkExpanding".
    */
  def isBot(userAgent: Option[String]): Boolean = ???
