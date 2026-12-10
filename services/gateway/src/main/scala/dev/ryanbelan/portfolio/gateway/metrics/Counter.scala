package dev.ryanbelan.portfolio.gateway.metrics

import cats.effect.{IO, Ref}
import cats.syntax.all.*

/** Helper: a Prometheus counter with one label, for example `portfolio_link_clicks_total{link="github"} 3`.
  *
  * Prometheus scrapes `/metrics` every few seconds and stores each line over time; Grafana draws it. The
  * count lives in memory, so it restarts at 0 when the gateway restarts. That is normal for counters:
  * Prometheus' `increase()` and `rate()` see the reset and carry on.
  *
  * Keep label values to a small, fixed set (a few link names, a few sources). Every distinct value becomes
  * its own time series, so a label built from free text (a full URL, a user agent) would grow without limit:
  * the "cardinality" problem.
  */
final class Counter private (
    val name: String,
    help: String,
    label: String,
    counts: Ref[IO, Map[String, Long]]
):

  def increment(value: String): IO[Unit] =
    counts.update(_.updatedWith(value)(current => Some(current.getOrElse(0L) + 1)))

  def get(value: String): IO[Long] = counts.get.map(_.getOrElse(value, 0L))

  /** The counter in Prometheus' text format. */
  def render: IO[String] =
    counts.get.map: values =>
      val samples = values.toList
        .sortBy(_._1)
        .map((value, count) => s"""$name{$label="${Counter.escape(value)}"} $count""")
      (s"# HELP $name $help" :: s"# TYPE $name counter" :: samples).mkString("", "\n", "\n")

object Counter:

  def create(name: String, help: String, label: String): IO[Counter] =
    Ref.of[IO, Map[String, Long]](Map.empty).map(Counter(name, help, label, _))

  /** Label values escape backslash, quote and newline (Prometheus' rule). */
  private def escape(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

  /** Every counter, as one `/metrics` page. */
  def renderAll(counters: List[Counter]): IO[String] = counters.traverse(_.render).map(_.mkString)
