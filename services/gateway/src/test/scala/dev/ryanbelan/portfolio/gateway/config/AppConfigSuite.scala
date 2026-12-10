package dev.ryanbelan.portfolio.gateway.config

import cats.data.Validated
import com.comcast.ip4s.port

class AppConfigSuite extends munit.FunSuite:

  private val minimal = Map(
    "PROJECT_SERVICE_URL" -> "http://project-service:8081",
    "WEB_URL" -> "http://web:8080/",
    "PUBLIC_URL" -> "https://portfolio.example.org"
  )

  test("reads the environment, with defaults for the optional values"):
    val config = AppConfig.load(minimal).toOption.get
    assertEquals(config.port, port"8080")
    assertEquals(config.webUrl.renderString, "http://web:8080")
    assertEquals(config.webhookSecret, None)

  test("a blank webhook secret means no secret"):
    val config = AppConfig.load(minimal + ("GITHUB_WEBHOOK_SECRET" -> "  ")).toOption.get
    assertEquals(config.webhookSecret, None)

  test("reports every problem at once, not just the first"):
    AppConfig.load(Map("PORT" -> "http")) match
      case Validated.Invalid(errors) =>
        assertEquals(
          errors.toList,
          List(
            "PORT is not a port: http",
            "PROJECT_SERVICE_URL must be set",
            "WEB_URL must be set",
            "PUBLIC_URL must be set"
          )
        )
      case valid => fail(s"expected errors, got $valid")

  test("reads outbound links, and none is fine"):
    val links = "github=https://github.com/octo, linkedin=https://www.linkedin.com/in/octo"
    val config = AppConfig.load(minimal + ("OUTBOUND_LINKS" -> links)).toOption.get
    assertEquals(config.links.keySet, Set("github", "linkedin"))
    assertEquals(config.links("github").renderString, "https://github.com/octo")
    assertEquals(AppConfig.load(minimal).toOption.get.links, Map.empty)

  test("outbound links must be absolute http(s) URLs with simple names"):
    val bad = "evil=javascript:alert(1),Bad Name=https://x.org,relative=/path"
    AppConfig.load(minimal + ("OUTBOUND_LINKS" -> bad)) match
      case Validated.Invalid(errors) => assertEquals(errors.length, 3, errors.toList.mkString("\n"))
      case valid                     => fail(s"expected errors, got $valid")
