package dev.ryanbelan.portfolio.gateway.domain

import java.time.Instant

import io.circe.Codec

/** A project in a list. Mirrors the project-service's JSON; also the public API's shape. */
final case class Project(
    name: String,
    description: Option[String],
    url: String,
    homepage: Option[String],
    language: Option[String],
    stars: Int,
    topics: List[String],
    pushedAt: Option[Instant]
) derives Codec.AsObject

/** A project with its README rendered to sanitized HTML (by the project-service). */
final case class ProjectDetail(
    project: Project,
    summary: Option[String],
    readmeHtml: Option[String]
) derives Codec.AsObject

object ProjectName:
  /** GitHub's own rule for repo names; anything else is rejected before it reaches a URL. */
  private val Valid = "[A-Za-z0-9._-]{1,100}".r

  def isValid(name: String): Boolean = Valid.matches(name)
