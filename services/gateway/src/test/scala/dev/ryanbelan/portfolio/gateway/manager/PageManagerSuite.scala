package dev.ryanbelan.portfolio.gateway.manager

import dev.ryanbelan.portfolio.gateway.Stubs
import dev.ryanbelan.portfolio.gateway.Stubs.given
import munit.CatsEffectSuite
import org.http4s.implicits.uri

class PageManagerSuite extends CatsEffectSuite:

  private val publicUrl = uri"https://portfolio.example.org"

  private def pages(web: Stubs.Web) =
    PageManager.create(web, ProjectManager(Stubs.Projects(Set("demo"))), publicUrl)

  test("a project page carries the project's title, summary, URL and preview image"):
    for
      manager <- pages(Stubs.Web())
      page <- manager.projectPage("demo")
    yield
      assert(page.found)
      assert(page.html.contains("<title>demo · Ryan Belan</title>"), page.html)
      assert(page.html.contains("""<meta name="description" content="demo does useful things.">"""))
      assert(
        page.html.contains(
          """<meta property="og:url" content="https://portfolio.example.org/projects/demo">"""
        )
      )
      assert(
        page.html.contains(
          """<meta property="og:image" content="https://opengraph.githubassets.com/1/octo/demo">"""
        )
      )
      assert(page.html.contains("<app-root></app-root>"), "the app still boots")

  test("the shell's default tags are replaced, not duplicated"):
    pages(Stubs.Web())
      .flatMap(_.projectPage("demo"))
      .map: page =>
        assertEquals("""<meta name="description"""".r.findAllIn(page.html).size, 1)
        assertEquals("""property="og:title"""".r.findAllIn(page.html).size, 1)
        assert(!page.html.contains("Default description"))

  test("an unknown project gets the plain shell, marked not found"):
    pages(Stubs.Web())
      .flatMap(_.projectPage("nope"))
      .map: page =>
        assert(!page.found)
        assert(page.html.contains("<title>Ryan Belan</title>"))

  test("text from a README cannot break out of the tags"):
    val meta = PageMeta("""a "quoted" <b>title</b>""", "x' onload='steal()", "https://e.org/p?a=1&b=2", None)
    val html = PageManager.withMeta(Stubs.Shell, meta)
    assert(html.contains("<title>a &quot;quoted&quot; &lt;b&gt;title&lt;/b&gt;</title>"), html)
    assert(html.contains("""content="x&#39; onload=&#39;steal()""""), html)
    assert(html.contains("https://e.org/p?a=1&amp;b=2"))
    assert(html.contains("""<meta name="twitter:card" content="summary">"""))

  test("works on a shell with no title"):
    val html = PageManager.withMeta(
      "<html><head></head><body></body></html>",
      PageMeta("T", "D", "https://e.org", None)
    )
    val head = html.substring(0, html.indexOf("</head>"))
    assert(head.contains("<title>T</title>"), html)
    assert(head.contains("""<meta property="og:url" content="https://e.org">"""), html)

  test("the shell is revalidated by ETag, not refetched, and survives web going down"):
    val web = Stubs.Web()
    for
      manager <- pages(web)
      _ <- manager.projectPage("demo")
      _ <- manager.projectPage("demo")
      _ = web.down = true
      whileDown <- manager.projectPage("demo")
      fetches <- web.fullFetches.get
    yield
      assertEquals(fetches, 1)
      assert(whileDown.html.contains("<app-root>"))

  test("only GitHub repo URLs get a preview image"):
    assertEquals(
      PageManager.socialImage("https://github.com/a/b.c"),
      Some("https://opengraph.githubassets.com/1/a/b.c")
    )
    assertEquals(PageManager.socialImage("https://gitlab.com/a/b"), None)
