package a2.io

/** Provides CSV record splitting utilities. */
object CsvParser {

  /** Splits a CSV record while respecting quoted fields. */
  // ai-assisted: #3 (B)
  def splitLine(line: String): List[String] = {
    val current = new StringBuilder
    var fields = List.empty[String]
    var inQuotes = false
    var i = 0

    while (i < line.length) {
      val ch = line.charAt(i)

      if (ch == '"') {
        if (inQuotes &&
          i + 1 < line.length &&
          line.charAt(i + 1) == '"') {

          current.append('"')
          i += 1
        } else {
          inQuotes = !inQuotes
        }
      } else if (ch == ',' && !inQuotes) {
        fields = current.toString :: fields
        current.clear()
      } else {
        current.append(ch)
      }

      i += 1
    }

    (current.toString :: fields).reverse
  }
}