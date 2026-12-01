package a2.analysis

import a2.model.Row

/** Result row for Q4 representing one equal-width histogram bucket. */
final case class HistogramBucket(index: Int, lower: Double, upper: Double, count: Int)

/** Q4: Across accepted rows' `cost_of_the_order`, compute `width = (max - min) / 5.0`,
  * assign bucket `i = min(floor((v - min) / width), 4)` (all in bucket `0` if `max == min`),
  * and output all 5 lines (`i|lower|upper|count`).
  */
object Q4 extends Analysis[Seq[HistogramBucket]]:
  private val BucketCount = 5

  override val name: String = "Q4"

  override def run(rows: Seq[Row]): Seq[HistogramBucket] =
    Helpers.minMax(rows)(_.costOfTheOrder) match
      case None => Seq.empty
      case Some((minVal, maxVal)) =>
        val width = (maxVal - minVal) / BucketCount.toDouble
        def bucketFor(value: Double): Int =
          if maxVal == minVal || width <= 0.0 then 0
          else
            val raw = math.floor((value - minVal) / width).toInt
            math.max(0, math.min(raw, BucketCount - 1))

        val counts = Helpers.groupCount(rows)(row => bucketFor(row.costOfTheOrder))
        (0 until BucketCount).map { i =>
          val lower = minVal + i * width
          val upper = if i == BucketCount - 1 then maxVal else minVal + (i + 1) * width
          HistogramBucket(
            index = i,
            lower = lower,
            upper = upper,
            count = counts.getOrElse(i, 0)
          )
        }
