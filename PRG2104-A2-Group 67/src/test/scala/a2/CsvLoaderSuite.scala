package a2

import munit.FunSuite
import a2.io.CsvLoader
import a2.io.CsvParser
import a2.model.*
import scala.util.{Success, Failure}



class CsvLoaderSuite extends FunSuite {

  private val requiredColumns = List(
    "restaurant_name",
    "cuisine_type",
    "cost_of_the_order",
    "food_preparation_time",
    "delivery_time"
  )

  private val numericColumns = List(
    "cost_of_the_order",
    "food_preparation_time",
    "delivery_time"
  )

  // ==========================================
  // Test 1: Valid CSV records
  // ==========================================

  test("CsvLoader accepts valid CSV records") {
    // Load valid CSV fixture
    // Check accepted records
    // Check rejected records
  }

  // ==========================================
  // Test 2: Wrong column count
  // ==========================================

  test("CsvLoader rejects incorrect column counts") {
    // Load a record with missing columns
    // Check WrongColumnCount error
  }

  // ==========================================
  // Test 3: Missing required field
  // ==========================================

  test("CsvLoader rejects missing required fields") {
    // Load a record with an empty restaurant name
    // Check MissingField error
  }

  // ==========================================
  // Test 4: Invalid numeric value
  // ==========================================

  test("CsvLoader rejects invalid numeric values") {
    // Load a record containing abc as cost
    // Check InvalidNumber error
  }

  // ==========================================
  // Test 5: Duplicate records
  // ==========================================

  test("CsvLoader rejects duplicate records") {
    // Load identical records
    // Check DuplicateRecord error
  }

  // ==========================================
  // Test 6: NaN
  // ==========================================

  test("CsvLoader rejects NaN numeric values") {
    // Load a record containing NaN
    // Check InvalidNumber error
  }

  // ==========================================
  // Test 7: Infinity
  // ==========================================

  test("CsvLoader rejects infinite numeric values") {
    // Load a record containing Infinity
    // Check InvalidNumber error
  }

  // ==========================================
  // Test 8: Quoted commas
  // ==========================================

  test("CsvParser handles quoted commas") {
    // Parse a restaurant name containing a comma
    // Check that it remains a single field
  }

  // ==========================================
  // Test 9: Escaped quotation marks
  // ==========================================

  test("CsvParser handles escaped quotation marks") {
    // Parse a field containing escaped quotes
    // Check the resulting field content
  }

  // ==========================================
  // Test 10: Multiline fields
  // ==========================================

  test("CsvParser handles multiline quoted fields") {
    // Parse a quoted field containing a newline
    // Check that it remains one record
  }

  // ==========================================
  // Test 11: Blank lines
  // ==========================================

  test("CsvLoader ignores blank lines") {
    // Load a CSV containing blank lines
    // Check the number of processed records
  }

  // ==========================================
  // Test 12: Missing rating
  // ==========================================

  test("CsvLoader accepts Not given ratings") {
    // Load a record with Not given rating
    // Check that the record is accepted
  }

  // ==========================================
  // Test 13: Data quality consistency
  // ==========================================

  test("Read count equals accepted plus rejected") {
    // Load a mixture of valid and invalid records
    // Check data quality consistency
  }

  // ==========================================
  // Test 14: Missing CSV file
  // ==========================================

  test("CsvLoader handles missing CSV files safely") {
    // Attempt to load a nonexistent file
    // Check that a Failure is returned
  }
}