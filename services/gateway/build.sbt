ThisBuild / scalaVersion := "3.10.1"
ThisBuild / organization := "dev.ryanbelan.portfolio"

val http4sVersion = "0.23.39"
val circeVersion = "0.14.17"

lazy val gateway = (project in file("."))
  .settings(
    name := "gateway",
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-effect" % "3.7.1",
      "org.http4s" %% "http4s-ember-server" % http4sVersion,
      "org.http4s" %% "http4s-ember-client" % http4sVersion,
      "org.http4s" %% "http4s-dsl" % http4sVersion,
      "org.http4s" %% "http4s-circe" % http4sVersion,
      "io.circe" %% "circe-generic" % circeVersion,
      "io.circe" %% "circe-parser" % circeVersion,
      "org.typelevel" %% "log4cats-slf4j" % "2.8.0",
      "ch.qos.logback" % "logback-classic" % "1.6.8" % Runtime,
      "net.logstash.logback" % "logstash-logback-encoder" % "9.0" % Runtime,
      "org.scalameta" %% "munit" % "1.3.6" % Test,
      "org.typelevel" %% "munit-cats-effect" % "2.2.1" % Test
    ),
    // While the TODO stubs are in place their parameters are unused, so params and privates are not
    // checked yet. Once everything is implemented, switch to "-Wunused:all".
    scalacOptions ++= Seq("-deprecation", "-feature", "-unchecked", "-Werror", "-Wunused:imports,locals"),
    Compile / run / fork := true,
    assembly / assemblyJarName := "gateway.jar",
    assembly / assemblyOutputPath := baseDirectory.value / "target" / "gateway.jar",
    assembly / mainClass := Some("dev.ryanbelan.portfolio.gateway.Main"),
    assembly / assemblyMergeStrategy := {
      case "module-info.class"                           => MergeStrategy.discard
      case PathList("META-INF", "versions", _, "module-info.class") => MergeStrategy.discard
      case other => (assembly / assemblyMergeStrategy).value(other)
    }
  )
