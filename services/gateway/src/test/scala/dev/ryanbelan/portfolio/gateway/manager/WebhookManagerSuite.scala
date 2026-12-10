package dev.ryanbelan.portfolio.gateway.manager

import java.nio.charset.StandardCharsets.UTF_8
import java.util.HexFormat

import dev.ryanbelan.portfolio.gateway.Stubs
import munit.CatsEffectSuite

class WebhookManagerSuite extends CatsEffectSuite:

  private val payload =
    """{"ref":"refs/heads/main","repository":{"name":"demo","full_name":"octo/demo"}}""".getBytes(UTF_8)

  private def setup() =
    val projects = Stubs.Projects(Set("demo"))
    val manager = WebhookManager("s3cret", projects)
    (projects, manager)

  private def signed(manager: WebhookManager, body: Array[Byte]) =
    Some("sha256=" + HexFormat.of().formatHex(manager.sign(body)))

  test("a signed push refreshes the repo"):
    val (projects, manager) = setup()
    for
      outcome <- manager.handle(Some("push"), signed(manager, payload), payload)
      refreshed <- projects.refreshed.get
    yield
      assertEquals(outcome, WebhookOutcome.Refreshed("demo"))
      assertEquals(refreshed, List("demo"))

  test("GitHub's known test vector verifies"):
    // From GitHub's docs: secret "It's a Secret to Everybody", body "Hello, World!".
    val manager = WebhookManager("It's a Secret to Everybody", Stubs.Projects(Set.empty))
    val signature = "sha256=757107ea0eb2509fc211221cce984b8a37570b6d7586c22c46f4379c8b043e17"
    manager
      .handle(Some("ping"), Some(signature), "Hello, World!".getBytes(UTF_8))
      .assertEquals(WebhookOutcome.Pong)

  test("a wrong, malformed or missing signature is rejected and changes nothing"):
    val (projects, manager) = setup()
    val other = WebhookManager("not-the-secret", projects)
    for
      wrong <- manager.handle(Some("push"), signed(other, payload), payload)
      notHex <- manager.handle(Some("push"), Some("sha256=zz"), payload)
      noPrefix <- manager.handle(Some("push"), Some(HexFormat.of().formatHex(manager.sign(payload))), payload)
      missing <- manager.handle(Some("push"), None, payload)
      refreshed <- projects.refreshed.get
    yield
      assertEquals(List(wrong, notHex, noPrefix, missing), List.fill(4)(WebhookOutcome.Rejected))
      assertEquals(refreshed, Nil)

  test("a tampered body no longer matches its signature"):
    val (_, manager) = setup()
    val tampered = payload.updated(payload.length - 3, 'X'.toByte)
    manager.handle(Some("push"), signed(manager, payload), tampered).assertEquals(WebhookOutcome.Rejected)

  test("a repo that is not a portfolio project is reported as such"):
    val (_, manager) = setup()
    val body = """{"repository":{"name":"other"}}""".getBytes(UTF_8)
    manager
      .handle(Some("push"), signed(manager, body), body)
      .assertEquals(WebhookOutcome.NotAProject("other"))

  test("other events are ignored, and a push without a usable repo name is a bad payload"):
    val (_, manager) = setup()
    val noRepo = """{"zen":"hi"}""".getBytes(UTF_8)
    val badName = """{"repository":{"name":"../../etc"}}""".getBytes(UTF_8)
    for
      issues <- manager.handle(Some("issues"), signed(manager, payload), payload)
      missing <- manager.handle(Some("push"), signed(manager, noRepo), noRepo)
      unsafe <- manager.handle(Some("push"), signed(manager, badName), badName)
    yield
      assertEquals(issues, WebhookOutcome.Ignored("issues"))
      assertEquals(missing, WebhookOutcome.BadPayload)
      assertEquals(unsafe, WebhookOutcome.BadPayload)
