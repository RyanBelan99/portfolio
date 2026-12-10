package dev.ryanbelan.portfolio.gateway.manager

import cats.effect.IO
import dev.ryanbelan.portfolio.gateway.client.ProjectServiceClient
import dev.ryanbelan.portfolio.gateway.domain.{Project, ProjectDetail}

/** The public view of projects. Names are checked here, at the edge, before they reach any URL. */
final class ProjectManager(projects: ProjectServiceClient):

  /** TODO(you) */
  def list: IO[List[Project]] = ???

  /** TODO(you): reject names that fail `ProjectName.isValid` without calling the project-service. */
  def find(name: String): IO[Option[ProjectDetail]] = ???
