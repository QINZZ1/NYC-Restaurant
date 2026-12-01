package a2.io

import scala.io.Source
import scala.util.Using
import scala.util.Try

/** Loads CSV data from a file. */
object CsvLoader {
  def readFile(path: String): Try[String] = {
    Using(Source.fromFile(path)) { source =>
      source.mkString
    }
  }
}