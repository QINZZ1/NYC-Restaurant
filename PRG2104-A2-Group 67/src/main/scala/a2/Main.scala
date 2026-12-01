package a2

import a2.io.CsvLoader
import a2.analysis.{Q1, Q2, Q3, Q4}
import a2.report.{DataQualityReport, AnalysisReport}
import scala.util.{Success, Failure}

/** Entry point for the restaurant data analysis program.
 * Prints only the five required sections to standard output.
 */
@main def analyse(args: String*): Unit = {

  val path = args.headOption.getOrElse("data/dataset.csv")

  Console.err.println(s"Reading $path")

  val requiredColumns = List(
    "restaurant_name",
    "cuisine_type",
    "cost_of_the_order",
    "food_preparation_time",
    "delivery_time"
  )

  val numericColumns = List(
    "cost_of_the_order",
    "food_preparation_time",
    "delivery_time"
  )

  CsvLoader.load(path, requiredColumns, numericColumns) match {

    case Success(result) =>

      println(
        DataQualityReport.format(
          result.read,
          result.accepted,
          result.rejected
        )
      )

      println(AnalysisReport.formatQ1(Q1.run(result.rows)))
      println(AnalysisReport.formatQ2(Q2.run(result.rows)))
      println(AnalysisReport.formatQ3(Q3.run(result.rows)))
      println(AnalysisReport.formatQ4(Q4.run(result.rows)))

    case Failure(error) =>

      Console.err.println(
        s"Failed to load CSV file: ${error.getMessage}"
      )
  }
}