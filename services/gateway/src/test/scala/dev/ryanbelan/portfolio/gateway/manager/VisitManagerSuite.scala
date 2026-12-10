package dev.ryanbelan.portfolio.gateway.manager

import dev.ryanbelan.portfolio.gateway.metrics.Counter
import munit.CatsEffectSuite

class VisitManagerSuite extends CatsEffectSuite:

  private val own = "portfolio.example.org"
  private def source(referrer: String) = VisitManager.source(Some(referrer), own)

  test("known sites get their label, subdomains included"):
    assertEquals(source("https://news.ycombinator.com/item?id=1"), Some("hackernews"))
    assertEquals(source("https://www.linkedin.com/feed/"), Some("linkedin"))
    assertEquals(source("https://lnkd.in/abc"), Some("linkedin"))
    assertEquals(source("https://github.com/octo"), Some("github"))
    assertEquals(source("https://t.co/xyz"), Some("x"))

  test("no referrer is a direct visit"):
    assertEquals(VisitManager.source(None, own), Some("direct"))
    assertEquals(VisitManager.source(Some("  "), own), Some("direct"))

  test("unknown or unparseable sources are 'other', never their own label"):
    assertEquals(source("https://some-blog.dev/post"), Some("other"))
    assertEquals(source("https://notgithub.com/"), Some("other"))
    assertEquals(source("::not a url::"), Some("other"))

  test("moving between pages of this site is not a visit"):
    assertEquals(source(s"https://$own/projects/demo"), None)

  test("record counts by source and skips this site's own pages"):
    for
      visits <- Counter.create("portfolio_visits_total", "Visits by source.", "source")
      manager = VisitManager(own, visits)
      _ <- manager.record(Some("https://news.ycombinator.com/"))
      _ <- manager.record(Some("https://news.ycombinator.com/item?id=2"))
      _ <- manager.record(Some(s"https://$own/"))
      _ <- manager.record(None)
      hn <- visits.get("hackernews")
      direct <- visits.get("direct")
      text <- visits.render
    yield
      assertEquals(hn, 2L)
      assertEquals(direct, 1L)
      assert(!text.contains(own), text)
