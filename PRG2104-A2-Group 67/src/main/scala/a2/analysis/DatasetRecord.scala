package a2.analysis

import a2.model.Row

/** Second shortlist dataset record (Retail Orders) used for Distinction Challenge D2. */
final case class RetailOrder(
    orderId: String,
    storeName: String,
    department: String,
    orderTotal: Double,
    fulfillmentMinutes: Double
)

/** Type class abstracting the domain fields required by Q1–Q3 across datasets
  * for Distinction Challenge D2.
  *
  * @tparam A concrete record type of a dataset
  */
trait DatasetRecord[A]:
  /** Primary entity key used for grouping in Q1 and Q3 (e.g., restaurant or store name). */
  def entity(record: A): String

  /** Categorical group key used in Q2 (e.g., cuisine type or retail department). */
  def category(record: A): String

  /** Primary numeric metric used in Q1, Q2, and Q3 (`a1`). */
  def metric1(record: A): Double

  /** Secondary numeric metric used in Q3 (`a2`). */
  def metric2(record: A): Double

/** Generic analysis interface parameterized by dataset record type `A` and result `R`. */
trait GenericAnalysis[A, R]:
  /** Human-readable analysis identifier. */
  def name: String

  /** Executes the analysis over accepted records of type `A`. */
  def runOn(rows: Seq[A]): R

/** Companion providing `given` instances of [[DatasetRecord]] for Dataset 4 (`Row`)
  * and the second shortlist dataset (`RetailOrder`).
  */
object DatasetRecord:
  /** Dataset 4 (NYC Restaurants) adapter. */
  given DatasetRecord[Row] with
    def entity(record: Row): String = record.restaurantName
    def category(record: Row): String = record.cuisineType
    def metric1(record: Row): Double = record.costOfTheOrder
    def metric2(record: Row): Double = record.deliveryTime

  /** Second shortlist dataset (Retail Orders) adapter. */
  given DatasetRecord[RetailOrder] with
    def entity(record: RetailOrder): String = record.storeName
    def category(record: RetailOrder): String = record.department
    def metric1(record: RetailOrder): Double = record.orderTotal
    def metric2(record: RetailOrder): Double = record.fulfillmentMinutes
