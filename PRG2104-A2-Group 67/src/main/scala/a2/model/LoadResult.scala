package a2.model

/** Represents the result of loading and validating a CSV dataset. */
case class LoadResult(
                       rows: List[Row],
                       errors: List[ParseError]
                     ) {

  /** Returns the number of accepted records. */
  def accepted: Int = rows.size

  /** Returns the number of rejected records. */
  def rejected: Int = errors.size

  /** Returns the total number of processed records. */
  def read: Int = accepted + rejected
}