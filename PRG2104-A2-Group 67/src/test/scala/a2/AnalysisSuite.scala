package a2

import a2.analysis.{Helpers, Q1, Q2, Q3, Q4}

class AnalysisSuite extends munit.FunSuite:

  /*
   * Hand-calculated expected values for /fixtures/dataset4_core.csv (11 valid rows, 9 restaurants):
   *
   * Restaurant totals & means:
   *   Alpha   : costs [35.001, 15.000] -> sum = 50.001 (2-dp: 50.00), a1 = 25.0005 (2-dp: 25.00), a2 = (14+14)/2 = 14.0
   *   Beta    : costs [30.004, 20.000] -> sum = 50.004 (2-dp: 50.00), a1 = 25.0020 (2-dp: 25.00), a2 = (16+16)/2 = 16.0
   *   Gamma   : costs [30.000]         -> sum = 30.000,                a1 = 30.00,                 a2 = 20.0
   *   Delta   : costs [22.000]         -> sum = 22.000,                a1 = 22.00,                 a2 = 18.0
   *   Epsilon : costs [18.000]         -> sum = 18.000,                a1 = 18.00,                 a2 = 10.0
   *   Zeta    : costs [17.000]         -> sum = 17.000,                a1 = 17.00,                 a2 = 26.0
   *   Eta     : costs [14.000]         -> sum = 14.000,                a1 = 14.00,                 a2 = 24.0
   *   Theta   : costs [12.000]         -> sum = 12.000,                a1 = 12.00,                 a2 = 28.0
   *   Iota    : costs [10.000]         -> sum = 10.000,                a1 = 10.00,                 a2 = 34.0
   *
   * Q1 (top 5 by sum desc, 2-dp ties broken by restaurant_name asc):
   *   Note: Beta raw sum (50.004) > Alpha raw sum (50.001), but both equal 50.00 at 2-dp,
   *         so Alpha must rank above Beta. Epsilon is 5th; Zeta..Iota are excluded.
   *   1|Alpha|50.00
   *   2|Beta|50.00
   *   3|Gamma|30.00
   *   4|Delta|22.00
   *   5|Epsilon|18.00
   */
  test("Q1 ranks top 5 restaurants descending and breaks 2-dp ties by name ascending") {
    val rows = FixtureSupport.loadDataset4Fixture("/fixtures/dataset4_core.csv")
    val formatted = FixtureSupport.formatQ1(Q1.run(rows))
    assertEquals(
      formatted,
      Seq(
        "1|Alpha|50.00",
        "2|Beta|50.00",
        "3|Gamma|30.00",
        "4|Delta|22.00",
        "5|Epsilon|18.00"
      )
    )
  }

  /*
   * Hand-calculated Q2 expected values for /fixtures/dataset4_core.csv:
   *   Italian  (4 rows, even): sorted [12.00, 20.000, 22.00, 30.004] -> (20.000 + 22.00) / 2 = 21.00
   *   Japanese (4 rows, even): sorted [10.00, 15.000, 17.00, 35.001] -> (15.000 + 17.00) / 2 = 16.00
   *   Mexican  (3 rows, odd) : sorted [14.00, 18.00, 30.00]          -> middle = 18.00
   * Sorted by cuisine_type ascending:
   *   Italian|21.00
   *   Japanese|16.00
   *   Mexican|18.00
   */
  test("Q2 computes median cost per cuisine (even and odd counts) sorted by cuisine ascending") {
    val rows = FixtureSupport.loadDataset4Fixture("/fixtures/dataset4_core.csv")
    val formatted = FixtureSupport.formatQ2(Q2.run(rows))
    assertEquals(
      formatted,
      Seq(
        "Italian|21.00",
        "Japanese|16.00",
        "Mexican|18.00"
      )
    )
  }

  /*
   * Hand-calculated Q3 expected values for /fixtures/dataset4_core.csv:
   *   overallMeanA2 = (20 + 16 + 16 + 14 + 14 + 18 + 10 + 26 + 24 + 28 + 34) / 11 = 220 / 11 = 20.00
   *   Total restaurants = 9 -> k = ceil(0.35 * 9) = ceil(3.15) = 4
   *   Top 4 by a1 desc (2-dp ties by name asc):
   *     1. Gamma (a1=30.00, a2=20.00) -> 20.00 < 20.00 is FALSE (tests strict <) -> excluded
   *     2. Alpha (a1=25.0005 -> 25.00, a2=14.00) -> 14.00 < 20.00 -> KEPT (beats Beta on 2-dp tie)
   *     3. Beta  (a1=25.0020 -> 25.00, a2=16.00) -> 16.00 < 20.00 -> KEPT
   *     4. Delta (a1=22.00, a2=18.00) -> 18.00 < 20.00 -> KEPT (tests ceil -> k=4, not floor=3)
   *   5th restaurant Epsilon has a1=18.00, a2=10.00 < 20.00, but is outside top k=4 -> excluded.
   * Expected output:
   *   Alpha|25.00|14.00
   *   Beta|25.00|16.00
   *   Delta|22.00|18.00
   */
  test("Q3 takes top ceil(0.35 * N) by a1 with 2-dp tie-break and filters strictly a2 < overallMeanA2") {
    val rows = FixtureSupport.loadDataset4Fixture("/fixtures/dataset4_core.csv")
    val formatted = FixtureSupport.formatQ3(Q3.run(rows))
    assertEquals(
      formatted,
      Seq(
        "Alpha|25.00|14.00",
        "Beta|25.00|16.00",
        "Delta|22.00|18.00"
      )
    )
  }

  /*
   * Hand-calculated Q4 expected values for /fixtures/dataset4_core.csv:
   *   Costs: [10.00, 12.00, 14.00, 15.000, 17.00, 18.00, 20.000, 22.00, 30.00, 30.004, 35.001]
   *   min = 10.00, max = 35.001, width = (35.001 - 10.00) / 5.0 = 5.0002
   *   Bucket i = min(floor((v - 10.00) / 5.0002), 4):
   *     0: [10.0000, 15.0002) -> 10.00, 12.00, 14.00, 15.000 -> count = 4
   *     1: [15.0002, 20.0004) -> 17.00, 18.00, 20.000        -> count = 3
   *     2: [20.0004, 25.0006) -> 22.00                        -> count = 1
   *     3: [25.0006, 30.0008) -> 30.00                        -> count = 1
   *     4: [30.0008, 35.0010] -> 30.004, 35.001               -> count = 2
   */
  test("Q4 assigns 5 equal-width buckets and clamps max into bucket 4") {
    val rows = FixtureSupport.loadDataset4Fixture("/fixtures/dataset4_core.csv")
    val formatted = FixtureSupport.formatQ4(Q4.run(rows))
    assertEquals(
      formatted,
      Seq(
        "0|10.00|15.00|4",
        "1|15.00|20.00|3",
        "2|20.00|25.00|1",
        "3|25.00|30.00|1",
        "4|30.00|35.00|2"
      )
    )
  }

  /*
   * Hand-calculated Q4 expected values for /fixtures/dataset4_equal_cost.csv:
   *   3 rows all with cost = 15.00 -> min == max == 15.00, width = 0.0
   *   All 3 rows go to bucket 0; buckets 1..4 have count 0.
   */
  test("Q4 places all rows in bucket 0 and outputs all 5 lines when max == min") {
    val rows = FixtureSupport.loadDataset4Fixture("/fixtures/dataset4_equal_cost.csv")
    val formatted = FixtureSupport.formatQ4(Q4.run(rows))
    assertEquals(
      formatted,
      Seq(
        "0|15.00|15.00|3",
        "1|15.00|15.00|0",
        "2|15.00|15.00|0",
        "3|15.00|15.00|0",
        "4|15.00|15.00|0"
      )
    )
  }

  test("Q1-Q4 and generic Helpers handle empty input safely without throwing") {
    assertEquals(Q1.run(Seq.empty), Seq.empty)
    assertEquals(Q2.run(Seq.empty), Seq.empty)
    assertEquals(Q3.run(Seq.empty), Seq.empty)
    assertEquals(Q4.run(Seq.empty), Seq.empty)
    assertEquals(Helpers.mean(Seq.empty[Double])(identity), None)
    assertEquals(Helpers.median(Seq.empty[Double])(identity), None)
    assertEquals(Helpers.minMax(Seq.empty[Double])(identity), None)
    assertEquals(Helpers.ceilPercent(20, 35), 7)
    assertEquals(Helpers.ceilPercent(9, 35), 4)
  }
