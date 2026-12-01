package a2

import a2.analysis.{EntityMeans, GroupMetric, HistogramBucket, RankedTotal, RetailOrder}
import a2.io.CsvParser
import a2.model.Row
import scala.io.{Codec, Source}
import scala.util.Using

/** Test-only CSV fixture loader and output formatter so tests in `src/test/scala/a2/`
  * do not depend on unimplemented `a2.io` loader or `a2.report` formatter modules.
  */
object FixtureSupport:

  def fmt2(value: Double): String =
    BigDecimal.valueOf(value).setScale(2, BigDecimal.RoundingMode.HALF_UP).underlying.toPlainString

  def formatQ1(results: Seq[RankedTotal]): Seq[String] =
    results.map(r => s"${r.rank}|${r.name}|${fmt2(r.value)}")

  def formatQ2(results: Seq[GroupMetric]): Seq[String] =
    results.map(r => s"${r.key}|${fmt2(r.value)}")

  def formatQ3(results: Seq[EntityMeans]): Seq[String] =
    results.map(r => s"${r.name}|${fmt2(r.a1)}|${fmt2(r.a2)}")

  def formatQ4(buckets: Seq[HistogramBucket]): Seq[String] =
    buckets.map(b => s"${b.index}|${fmt2(b.lower)}|${fmt2(b.upper)}|${b.count}")

  def loadDataset4Fixture(resourcePath: String): Seq[Row] =
    readResourceLines(resourcePath).drop(1).map { line =>
      CsvParser.splitLine(line) match
        case List(orderId, customerId, rest, cuisine, cost, day, rating, prep, deliv) =>
          Row(
            orderId = orderId.trim,
            customerId = customerId.trim,
            restaurantName = rest.trim,
            cuisineType = cuisine.trim,
            costOfTheOrder = cost.trim.toDouble,
            dayOfTheWeek = day.trim,
            rating = rating.trim,
            foodPreparationTime = prep.trim.toDouble,
            deliveryTime = deliv.trim.toDouble
          )
        case other =>
          throw IllegalArgumentException(s"Expected 9 columns in $resourcePath, got ${other.size}")
    }

  def loadDataset2Fixture(resourcePath: String): Seq[RetailOrder] =
    readResourceLines(resourcePath).drop(1).map { line =>
      CsvParser.splitLine(line) match
        case List(orderId, store, dept, total, minutes) =>
          RetailOrder(
            orderId = orderId.trim,
            storeName = store.trim,
            department = dept.trim,
            orderTotal = total.trim.toDouble,
            fulfillmentMinutes = minutes.trim.toDouble
          )
        case other =>
          throw IllegalArgumentException(s"Expected 5 columns in $resourcePath, got ${other.size}")
    }

  private def readResourceLines(resourcePath: String): Seq[String] =
    val stream = Option(getClass.getResourceAsStream(resourcePath))
      .getOrElse(throw IllegalArgumentException(s"Missing fixture: $resourcePath"))
    Using.resource(Source.fromInputStream(stream)(using Codec.UTF8))(_.getLines().toVector)
