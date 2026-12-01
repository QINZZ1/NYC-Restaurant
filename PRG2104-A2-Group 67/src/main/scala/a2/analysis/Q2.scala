package a2.analysis

import a2.model.Row

/** Result row for Q2 representing a grouping key and its aggregated metric value. */
final case class GroupMetric(key: String, value: Double)

/** Q2: Group accepted rows by `cuisine_type`, compute the median of `cost_of_the_order`
  * for each cuisine (average of the two middle values when the count is even),
  * and sort by cuisine name ascending (`key|value`).
  */
object Q2 extends Analysis[Seq[GroupMetric]]:
  override val name: String = "Q2"

  override def run(rows: Seq[Row]): Seq[GroupMetric] =
    runGeneric(rows)

  /** Generic Q2 execution running unchanged on any dataset with a [[DatasetRecord]] instance. */
  def runGeneric[A: DatasetRecord](rows: Seq[A]): Seq[GroupMetric] =
    val schema = summon[DatasetRecord[A]]
    Helpers
      .groupAndCollect(rows)(schema.category)(group => Helpers.median(group)(schema.metric1))
      .sortBy(_._1)
      .map { case (key, med) => GroupMetric(key = key, value = med) }

  /** Creates a [[GenericAnalysis]] view of Q2 for any record type `A` with a [[DatasetRecord]]. */
  def forDataset[A: DatasetRecord]: GenericAnalysis[A, Seq[GroupMetric]] =
    new GenericAnalysis[A, Seq[GroupMetric]]:
      override val name: String = Q2.name
      override def runOn(rows: Seq[A]): Seq[GroupMetric] = runGeneric(rows)
