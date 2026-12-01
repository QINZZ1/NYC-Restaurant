package a2.analysis

import a2.model.Row

/** Result row for Q3 representing an entity's mean primary metric (`a1`)
  * and mean secondary metric (`a2`).
  */
final case class EntityMeans(name: String, a1: Double, a2: Double)

/** Q3: Compute mean `cost_of_the_order` (`a1`) and mean `delivery_time` (`a2`)
  * per `restaurant_name`, sort by `a1` descending (2-dp ties by name ascending),
  * take top `k = ceil(0.35 * total restaurants)`, keep those with `a2 < overallMeanA2`,
  * and output `name|a1|a2` in that order.
  */
object Q3 extends Analysis[Seq[EntityMeans]]:
  private val TopPercent = 35

  override val name: String = "Q3"

  override def run(rows: Seq[Row]): Seq[EntityMeans] =
    runGeneric(rows)

  /** Generic Q3 execution running unchanged on any dataset with a [[DatasetRecord]] instance. */
  def runGeneric[A: DatasetRecord](rows: Seq[A]): Seq[EntityMeans] =
    val schema = summon[DatasetRecord[A]]
    Helpers.mean(rows)(schema.metric2) match
      case None => Seq.empty
      case Some(overallMeanA2) =>
        val perEntity = Helpers
          .groupAndCollect(rows)(schema.entity) { group =>
            for
              a1 <- Helpers.mean(group)(schema.metric1)
              a2 <- Helpers.mean(group)(schema.metric2)
            yield (a1, a2)
          }
          .map { case (entityName, (a1, a2)) =>
            EntityMeans(name = entityName, a1 = a1, a2 = a2)
          }
        val k = Helpers.ceilPercent(perEntity.size, TopPercent)
        val topK = Helpers.topByMetric2DpDesc(perEntity, k)(_.a1)(_.name)
        topK.collect { case entry if entry.a2 < overallMeanA2 => entry }

  /** Creates a [[GenericAnalysis]] view of Q3 for any record type `A` with a [[DatasetRecord]]. */
  def forDataset[A: DatasetRecord]: GenericAnalysis[A, Seq[EntityMeans]] =
    new GenericAnalysis[A, Seq[EntityMeans]]:
      override val name: String = Q3.name
      override def runOn(rows: Seq[A]): Seq[EntityMeans] = runGeneric(rows)
