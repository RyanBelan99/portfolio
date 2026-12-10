package dev.ryanbelan.portfolio.gateway.metrics

import munit.CatsEffectSuite

class CounterSuite extends CatsEffectSuite:

  test("counts per label value and renders Prometheus' text format"):
    for
      clicks <- Counter.create("portfolio_link_clicks_total", "Outbound link clicks.", "link")
      _ <- clicks.increment("linkedin")
      _ <- clicks.increment("github")
      _ <- clicks.increment("linkedin")
      text <- clicks.render
    yield assertEquals(
      text,
      """# HELP portfolio_link_clicks_total Outbound link clicks.
        |# TYPE portfolio_link_clicks_total counter
        |portfolio_link_clicks_total{link="github"} 1
        |portfolio_link_clicks_total{link="linkedin"} 2
        |""".stripMargin
    )

  test("escapes quotes and backslashes in label values"):
    for
      counter <- Counter.create("c_total", "Test.", "l")
      _ <- counter.increment("""a"b\c""")
      text <- counter.render
    yield assert(text.contains("""c_total{l="a\"b\\c"} 1"""), text)
