package a2.report

import a2.analysis.RankedTotal
import a2.analysis.GroupMetric
import a2.analysis.EntityMeans
import a2.analysis.HistogramBucket
import a2.analysis.Helpers

/** Formats analytical results for Q1 to Q4. */
object AnalysisReport {

  /** Formats a numeric value to two decimal places. */
  private def formatNumber(value: Double): String = {
    Helpers.round2(value).underlying.toPlainString
  }

  /** Formats Q1 ranked results. */
  def formatQ1(results: Seq[RankedTotal]): String = {
    val lines = results.map { result =>
      s"${result.rank}|${result.name}|${formatNumber(result.value)}"
    }

    (Seq("== Q1 ==") ++ lines).mkString("\n")
  }

  /** Formats Q2 grouped results. */
  def formatQ2(results: Seq[GroupMetric]): String = {
    val lines = results.map { result =>
      s"${result.key}|${formatNumber(result.value)}"
    }

    (Seq("== Q2 ==") ++ lines).mkString("\n")
  }

  /** Formats Q3 entity mean results. */
  def formatQ3(results: Seq[EntityMeans]): String = {
    val lines = results.map { result =>
      s"${result.name}|${formatNumber(result.a1)}|${formatNumber(result.a2)}"
    }

    (Seq("== Q3 ==") ++ lines).mkString("\n")
  }

  /** Formats Q4 histogram bucket results. */
  def formatQ4(results: Seq[HistogramBucket]): String = {
    val lines = results.map { result =>
      s"${result.index}|${formatNumber(result.lower)}|${formatNumber(result.upper)}|${result.count}"
    }

    (Seq("== Q4 ==") ++ lines).mkString("\n")
  }
}