package a2.io

import scala.io.Source
import scala.util.Using
import scala.util
import a2.model.ParseError
import a2.model.WrongColumnCount

/** Loads CSV data from a file. */
object CsvLoader {
  def readFile(path: String): Try[String] = {
    Using(Source.fromFile(path)) { source =>
      source.mkString
    }
  }

  /** Retrieves the CSV header. */
  def getHeader(records: List[String]): List[String] = {
    records.headOption match{
      case Some(header) => CsvParser.splitLine(header)
      case None => List.empty[String]
    }
  }

  /** Maps column names to their corresponding indexes. */
  def getColumnIndexes(header: List[String]): Map[String, Int] = {
    header.zipWithIndex.toMap
  }

  /** Returns all data records, excluding the header. */
  def getDataRecords(records: List[String]): List[String] = {
    records.drop(1)
  }

  def validateColumnCount(
                           fields: List[String],
                           header: List[String]
                         ): Either[ParseError, List[String]]
}