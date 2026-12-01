package a2.report

/** Formats the CSV data-quality report. */
object DataQualityReport {

  /** Returns the formatted data-quality summary. */
  def format(
              read: Int,
              accepted: Int,
              rejected: Int
            ): String = {
    s"== DATA QUALITY ==\n" +
      s"read|$read\n" +
      s"accepted|$accepted\n" +
      s"rejected|$rejected"
  }
}