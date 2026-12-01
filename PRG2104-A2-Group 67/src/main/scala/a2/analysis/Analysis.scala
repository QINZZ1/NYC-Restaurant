package a2.analysis

import a2.model.Row

/** Common interface for analytical queries executed over accepted dataset rows.
  *
  * Implementations must remain pure and decoupled from I/O and presentation layers.
  *
  * @tparam R result type returned by running this analysis
  */
trait Analysis[R]:
  /** Human-readable name identifying this analysis (e.g., `"Q1"`). */
  def name: String

  /** Executes this analysis against a sequence of validated input rows.
    *
    * @param rows accepted dataset rows
    * @return the computed analysis result
    */
  def run(rows: Seq[Row]): R
