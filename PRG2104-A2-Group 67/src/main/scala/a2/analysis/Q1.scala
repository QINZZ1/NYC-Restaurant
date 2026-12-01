package a2.analysis

import a2.model.Row

/** Result row for Q1 representing a 1-based rank, entity name, and total value. */
final case class RankedTotal(rank: Int, name: String, value: Double)

/** Q1: Group accepted rows by `restaurant_name`, sum `cost_of_the_order`,
  * sort descending (breaking ties equal at 2 decimal places by `restaurant_name` ascending),
  * and take the top 5 (`rank|name|value`).
  */
object Q1 extends Analysis[Seq[RankedTotal]]:
  private val TopN = 5

  override val name: String = "Q1"

  override def run(rows: Seq[Row]): Seq[RankedTotal] =
    runGeneric(rows)

  /** Generic Q1 execution running unchanged on any dataset with a [[DatasetRecord]] instance. */
  def runGeneric[A: DatasetRecord](rows: Seq[A]): Seq[RankedTotal] =
    val schema = summon[DatasetRecord[A]]
    val totalsByEntity = Helpers.groupSum(rows)(schema.entity)(schema.metric1).toSeq
    val top = Helpers.topByMetric2DpDesc(totalsByEntity, TopN)(_._2)(_._1)
    top.zipWithIndex.map { case ((entityName, total), idx) =>
      RankedTotal(rank = idx + 1, name = entityName, value = total)
    }

  /** Creates a [[GenericAnalysis]] view of Q1 for any record type `A` with a [[DatasetRecord]]. */
  def forDataset[A: DatasetRecord]: GenericAnalysis[A, Seq[RankedTotal]] =
    new GenericAnalysis[A, Seq[RankedTotal]]:
      override val name: String = Q1.name
      override def runOn(rows: Seq[A]): Seq[RankedTotal] = runGeneric(rows)
