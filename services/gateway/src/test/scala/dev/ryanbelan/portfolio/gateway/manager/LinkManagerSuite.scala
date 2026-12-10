package dev.ryanbelan.portfolio.gateway.manager

import dev.ryanbelan.portfolio.gateway.metrics.Counter
import munit.CatsEffectSuite
import org.http4s.implicits.uri

class LinkManagerSuite extends CatsEffectSuite:

  private val browser = Some(
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 15_6) AppleWebKit/605.1.15 Safari/605.1.15"
  )
  private val links =
    Map("github" -> uri"https://github.com/octo", "linkedin" -> uri"https://www.linkedin.com/in/octo")

  private def setup() =
    Counter
      .create("portfolio_link_clicks_total", "Outbound link clicks.", "link")
      .map(c => (c, LinkManager(links, c)))

  test("a known link redirects to its URL and counts the click"):
    for
      (clicks, manager) <- setup()
      target <- manager.click("github", browser)
      _ <- manager.click("github", browser)
      count <- clicks.get("github")
    yield
      assertEquals(target, Some(uri"https://github.com/octo"))
      assertEquals(count, 2L)

  test("an unknown link is not found and counts nothing"):
    for
      (clicks, manager) <- setup()
      target <- manager.click("evil", browser)
      text <- clicks.render
    yield
      assertEquals(target, None)
      assert(!text.contains("evil"), text)

  test("bots are redirected but not counted"):
    for
      (clicks, manager) <- setup()
      target <- manager.click("linkedin", Some("LinkedInBot/1.0 (compatible; Mozilla/5.0)"))
      count <- clicks.get("linkedin")
    yield
      assertEquals(target, Some(uri"https://www.linkedin.com/in/octo"))
      assertEquals(count, 0L)

  test("recognizes common bots, and treats a missing user agent as one"):
    val bots = List("Slackbot-LinkExpanding 1.0", "Googlebot/2.1", "facebookexternalhit/1.1", "curl/8.7.1")
    bots.foreach(agent => assert(LinkManager.isBot(Some(agent)), agent))
    assert(LinkManager.isBot(None))
    assert(!LinkManager.isBot(browser))
