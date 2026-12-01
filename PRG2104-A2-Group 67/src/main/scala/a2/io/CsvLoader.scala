package a2.io

import scala.io.Source
import scala.util.Using
import scala.util.Try
import a2.model.ParseError
import a2.model.WrongColumnCount
import a2.model.MissingField
import a2.model.InvalidNumber
import a2.model.Row
import a2.model.DuplicateRecord
import a2.model.LoadResult

/** Loads CSV data from a file. */
object CsvLoader {

  /** Reads the contents of a CSV file. */
  def readFile(path: String): Try[String] = {
    Using(Source.fromFile(path)) { source =>
      source.mkString
    }
  }

  /** Retrieves the CSV header. */
  def getHeader(records: List[String]): List[String] = {
    records.headOption match {
      case Some(header) => CsvParser.splitLine(header)
      case None => List.empty[String]
    }
  }

  /** Maps column names to their corresponding indexes. */
  def getColumnIndexes(
                        header: List[String]
                      ): Map[String, Int] = {
    header.zipWithIndex.toMap
  }

  /** Returns all data records, excluding the header. */
  def getDataRecords(records: List[String]): List[String] = {
    records.drop(1)
  }

  /** Checks whether a record has the correct number of columns. */
  def validateColumnCount(
                           fields: List[String],
                           header: List[String]
                         ): Either[ParseError, List[String]] = {

    if (fields.length == header.length) {
      Right(fields)
    } else {
      Left(WrongColumnCount(header.length, fields.length))
    }
  }

  /** Checks whether required CSV fields are missing. */
  def validateMissingFields(
                             fields: List[String],
                             columnIndexes: Map[String, Int],
                             requiredColumns: List[String]
                           ): Either[ParseError, List[String]] = {

    val missingColumn = requiredColumns.find { column =>
      columnIndexes.get(column)
        .flatMap(index => fields.lift(index))
        .forall(value => value.trim.isEmpty)
    }

    missingColumn match {
      case Some(column) => Left(MissingField(column))
      case None => Right(fields)
    }
  }

  /** Checks whether required numeric fields contain valid numbers. */
  def validateNumericFields(
                             fields: List[String],
                             columnIndexes: Map[String, Int],
                             numericColumns: List[String]
                           ): Either[ParseError, List[String]] = {

    val invalidColumn = numericColumns.find { column =>
      !columnIndexes.get(column)
        .flatMap(index => fields.lift(index))
        .flatMap(value => value.trim.toDoubleOption)
        .exists(number => number.isFinite)
    }

    invalidColumn match {

      case Some(column) =>

        val value = columnIndexes.get(column)
          .flatMap(index => fields.lift(index))
          .getOrElse("")

        Left(InvalidNumber(column, value))

      case None =>
        Right(fields)
    }
  }

  /** Validates a CSV record and converts it into a Row. */
  def parseRow(
                record: String,
                header: List[String],
                columnIndexes: Map[String, Int],
                requiredColumns: List[String],
                numericColumns: List[String]
              ): Either[ParseError, Row] = {

    val fields = CsvParser.splitLine(record)

    def getValue(column: String): String = {
      columnIndexes.get(column)
        .flatMap(index => fields.lift(index))
        .getOrElse("")
    }

    def getNumber(
                   column: String
                 ): Either[ParseError, Double] = {

      val value = getValue(column)

      value.trim.toDoubleOption
        .filter(_.isFinite)
        .toRight(InvalidNumber(column, value))
    }

    for {

      _ <- validateColumnCount(fields, header)

      _ <- validateMissingFields(
        fields,
        columnIndexes,
        requiredColumns
      )

      _ <- validateNumericFields(
        fields,
        columnIndexes,
        numericColumns
      )

      cost <- getNumber("cost_of_the_order")

      preparation <- getNumber("food_preparation_time")

      delivery <- getNumber("delivery_time")

    } yield Row(
      orderId = getValue("order_id"),
      customerId = getValue("customer_id"),
      restaurantName = getValue("restaurant_name"),
      cuisineType = getValue("cuisine_type"),
      costOfTheOrder = cost,
      dayOfTheWeek = getValue("day_of_the_week"),
      rating = getValue("rating"),
      foodPreparationTime = preparation,
      deliveryTime = delivery
    )
  }

  /** Checks whether a record has already been accepted. */
  def validateDuplicate(
                         record: String,
                         seen: Set[String]
                       ): Either[ParseError, String] = {

    if (seen.contains(record)) {
      Left(DuplicateRecord(record))
    } else {
      Right(record)
    }

  } // End of validateDuplicate

  /** Loads and validates all records in a CSV dataset. */
  def load(
            path: String,
            requiredColumns: List[String],
            numericColumns: List[String]
          ): Try[LoadResult] = {

    readFile(path).map { content =>

      val records = CsvParser.splitRecords(content)
      val header = getHeader(records)
      val columnIndexes = getColumnIndexes(header)
      val dataRecords = getDataRecords(records)

      val initial = (
        List.empty[Row],
        List.empty[ParseError],
        Set.empty[String]
      )

      val (rows, errors, _) = dataRecords.foldLeft(initial) {

        case ((accepted, rejected, seen), record) =>

          val result = for {

            _ <- validateDuplicate(record, seen)

            row <- parseRow(
              record,
              header,
              columnIndexes,
              requiredColumns,
              numericColumns
            )

          } yield row

          result match {

            case Right(row) =>
              (
                row :: accepted,
                rejected,
                seen + record
              )

            case Left(error) =>
              (
                accepted,
                error :: rejected,
                seen
              )
          }
      }

      LoadResult(rows.reverse, errors.reverse)
    }
  }
 }