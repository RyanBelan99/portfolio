package dev.ryanbelan.portfolio.gateway.manager

import java.nio.charset.StandardCharsets.UTF_8
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

import cats.effect.IO
import dev.ryanbelan.portfolio.gateway.client.ProjectServiceClient

/** What happened to one webhook delivery. */
enum WebhookOutcome:
  /** The signature was missing or wrong: not from GitHub, or not for this secret. */
  case Rejected

  /** GitHub's test delivery when the hook is created. */
  case Pong
  case Refreshed(repo: String)

  /** A valid delivery about a repo that is not (or no longer) a portfolio project. */
  case NotAProject(repo: String)
  case Ignored(event: String)
  case BadPayload

/** Turns GitHub webhook deliveries into README refreshes, so a push shows up without waiting for a cache. */
final class WebhookManager(secret: String, projects: ProjectServiceClient):

  private val key = SecretKeySpec(secret.getBytes(UTF_8), "HmacSHA256")

  /** Handle one delivery.
    *
    * TODO(you):
    *   1. Verify first, before reading anything else: the `signature` header is "sha256=<hex>", the hex of
    *      `sign(body)`. Compare the bytes with `java.security.MessageDigest.isEqual` (constant time) rather
    *      than `==` on strings. Why does that matter for an attacker guessing signatures?
    *   2. "ping" → `Pong`. "push" or "repository" → parse `repository.name` from the JSON body
    *      (`io.circe.parser.parse`, then a cursor), check it with `ProjectName.isValid`, and call
    *      `projects.refresh`. Any other event → `Ignored`.
    *
    * Tests: `WebhookManagerSuite`, which includes GitHub's published test vector.
    */
  def handle(event: Option[String], signature: Option[String], body: Array[Byte]): IO[WebhookOutcome] = ???

  /** Helper: the HMAC-SHA256 of the body with the webhook secret, as GitHub computes it. */
  private[gateway] def sign(body: Array[Byte]): Array[Byte] =
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(key)
    mac.doFinal(body)
