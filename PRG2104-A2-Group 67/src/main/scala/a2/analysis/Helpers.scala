package a2.analysis

/** Reusable generic analytical helpers built strictly on immutable collections. */
object Helpers:

  /** Rounds a finite [[Double]] to 2 decimal places using half-up rounding.
    * Non-finite inputs safely yield `BigDecimal(0)`.
    */
  def round2(value: Double): BigDecimal =
    if value.isNaN || value.isInfinite then BigDecimal(0)
    else BigDecimal.valueOf(value).setScale(2, BigDecimal.RoundingMode.HALF_UP)

  /** Groups items by `keyFn` and sums extracted numeric values using `groupMapReduce`.
    *
    * @tparam A element type
    * @tparam K grouping key type
    * @tparam V numeric value type with an implicit [[Numeric]] instance
    */
  def groupSum[A, K, V: Numeric](items: Seq[A])(keyFn: A => K)(valFn: A => V): Map[K, V] =
    val num = summon[Numeric[V]]
    items.groupMapReduce(keyFn)(valFn)(num.plus)

  /** Groups items by `keyFn` and counts occurrences per key. */
  def groupCount[A, K](items: Seq[A])(keyFn: A => K): Map[K, Int] =
    groupSum(items)(keyFn)(_ => 1)

  /** Computes the arithmetic mean of `valFn(item)` across `items` using `foldLeft`.
    * Returns `None` when `items` is empty.
    *
    * @tparam A element type
    * @tparam V fractional value type with an implicit [[Fractional]] instance
    */
  def mean[A, V: Fractional](items: Seq[A])(valFn: A => V): Option[V] =
    if items.isEmpty then None
    else
      val frac = summon[Fractional[V]]
      val (sum, count) = items.foldLeft((frac.zero, 0)) { case ((acc, n), item) =>
        (frac.plus(acc, valFn(item)), n + 1)
      }
      Some(frac.div(sum, frac.fromInt(count)))

  /** Computes the median of `valFn(item)` across `items` using `sortBy`.
    * For even-sized inputs, returns the arithmetic mean of the two middle values.
    * Returns `None` when `items` is empty.
    *
    * @tparam A element type
    * @tparam V fractional value type with an implicit [[Fractional]] instance
    */
  def median[A, V: Fractional](items: Seq[A])(valFn: A => V): Option[V] =
    if items.isEmpty then None
    else
      val frac = summon[Fractional[V]]
      val sorted = items.map(valFn).sortBy(identity)(using frac)
      val n = sorted.size
      if n % 2 == 1 then sorted.lift(n / 2)
      else
        for
          lo <- sorted.lift(n / 2 - 1)
          hi <- sorted.lift(n / 2)
          avg <- mean(Seq(lo, hi))(identity)
        yield avg

  /** Computes `(min, max)` of `valFn(item)` in a single `foldLeft` pass.
    * Returns `None` when `items` is empty.
    *
    * @tparam A element type
    * @tparam V ordered value type with an implicit [[Ordering]] instance
    */
  def minMax[A, V: Ordering](items: Seq[A])(valFn: A => V): Option[(V, V)] =
    val ord = summon[Ordering[V]]
    items.headOption.map { first =>
      val firstVal = valFn(first)
      items.drop(1).foldLeft((firstVal, firstVal)) { case ((curMin, curMax), item) =>
        val v = valFn(item)
        (ord.min(curMin, v), ord.max(curMax, v))
      }
    }

  /** Groups items by `keyFn`, applies a fallible summary function per group,
    * and keeps only defined results via `collect`.
    *
    * @tparam A element type
    * @tparam K grouping key type
    * @tparam V summary result type
    */
  def groupAndCollect[A, K, V](items: Seq[A])(keyFn: A => K)(
      summarize: Seq[A] => Option[V]
  ): Seq[(K, V)] =
    items
      .groupBy(keyFn)
      .toSeq
      .map { case (key, group) => summarize(group).map(key -> _) }
      .collect { case Some(pair) => pair }

  /** Sorts items descending by `metric` rounded to 2 decimal places, breaking
    * 2-dp ties by `tieKey` ascending, and takes up to `limit` items.
    *
    * @tparam A item type
    * @tparam K tie-breaker key type with an implicit [[Ordering]] instance
    */
  def topByMetric2DpDesc[A, K: Ordering](items: Seq[A], limit: Int)(
      metric: A => Double
  )(tieKey: A => K): Seq[A] =
    items
      .sortBy(item => (-round2(metric(item)), tieKey(item)))
      .take(math.max(0, limit))

  /** Computes `ceil(percent / 100.0 * total)` using exact integer arithmetic. */
  def ceilPercent(total: Int, percent: Int): Int =
    if total <= 0 || percent <= 0 then 0
    else ((total.toLong * percent.toLong + 99L) / 100L).toInt
