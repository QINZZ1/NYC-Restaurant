package a2

import a2.analysis.DatasetRecord.given
import a2.analysis.{Q1, Q2, Q3, RetailOrder}
import a2.model.Row

class D2Suite extends munit.FunSuite:

  /*
   * Hand-calculated expected values for /fixtures/dataset2_retail.csv (8 rows, 4 stores, 3 departments):
   *
   * Store metrics (order_total, fulfillment_minutes):
   *   North : [50.000/30, 30.000/30] -> sum = 80.000,                a1 = 40.000,                 a2 = 30.0
   *   East  : [45.001/10, 15.000/18] -> sum = 60.001 (2-dp: 60.00),  a1 = 30.0005 (2-dp: 30.00),  a2 = 14.0
   *   South : [40.004/12, 20.000/16] -> sum = 60.004 (2-dp: 60.00),  a1 = 30.0020 (2-dp: 30.00),  a2 = 14.0
   *   West  : [10.000/14, 10.000/14] -> sum = 20.000,                a1 = 10.000,                 a2 = 14.0
   *
   * Q1 (top 5 desc, 2-dp ties broken by store_name asc -> East precedes South):
   *   1|North|80.00
   *   2|East|60.00
   *   3|South|60.00
   *   4|West|20.00
   *
   * Q2 (median order_total per department sorted asc):
   *   Electronics (2 rows, even): [40.004, 45.001]       -> (40.004 + 45.001) / 2 = 42.5025 -> 42.50
   *   Grocery     (3 rows, odd) : [10.00, 20.00, 30.00]  -> 20.00
   *   Home        (3 rows, odd) : [10.00, 15.00, 50.00]  -> 15.00
   *
   * Q3 (overallMeanA2 = (12+16+10+18+30+30+14+14)/8 = 144/8 = 18.0; k = ceil(0.35 * 4) = 2):
   *   Top 2 by a1 desc (2-dp ties by name asc): North (40.00, a2=30.0), East (30.00, a2=14.0)
   *   Keep a2 < 18.0:
   *   East|30.00|14.00
   */
  test("D2: Q1-Q3 run unchanged via DatasetRecord type class on Dataset 4 and Dataset 2 and print both outputs") {
    val d4Rows = FixtureSupport.loadDataset4Fixture("/fixtures/dataset4_core.csv")
    val d2Rows = FixtureSupport.loadDataset2Fixture("/fixtures/dataset2_retail.csv")

    val q1D4 = Q1.forDataset[Row].runOn(d4Rows)
    val q2D4 = Q2.forDataset[Row].runOn(d4Rows)
    val q3D4 = Q3.forDataset[Row].runOn(d4Rows)

    assertEquals(FixtureSupport.formatQ1(q1D4), FixtureSupport.formatQ1(Q1.run(d4Rows)))
    assertEquals(FixtureSupport.formatQ2(q2D4), FixtureSupport.formatQ2(Q2.run(d4Rows)))
    assertEquals(FixtureSupport.formatQ3(q3D4), FixtureSupport.formatQ3(Q3.run(d4Rows)))

    val q1D2 = Q1.forDataset[RetailOrder].runOn(d2Rows)
    val q2D2 = Q2.forDataset[RetailOrder].runOn(d2Rows)
    val q3D2 = Q3.forDataset[RetailOrder].runOn(d2Rows)

    assertEquals(
      FixtureSupport.formatQ1(q1D2),
      Seq(
        "1|North|80.00",
        "2|East|60.00",
        "3|South|60.00",
        "4|West|20.00"
      )
    )
    assertEquals(
      FixtureSupport.formatQ2(q2D2),
      Seq(
        "Electronics|42.50",
        "Grocery|20.00",
        "Home|15.00"
      )
    )
    assertEquals(
      FixtureSupport.formatQ3(q3D2),
      Seq("East|30.00|14.00")
    )

    println("=== D2 Output: Dataset 4 (NYC Restaurants Fixture) ===")
    println("== Q1 ==")
    FixtureSupport.formatQ1(q1D4).foreach(println)
    println("== Q2 ==")
    FixtureSupport.formatQ2(q2D4).foreach(println)
    println("== Q3 ==")
    FixtureSupport.formatQ3(q3D4).foreach(println)

    println("=== D2 Output: Dataset 2 (Retail Orders Fixture) ===")
    println("== Q1 ==")
    FixtureSupport.formatQ1(q1D2).foreach(println)
    println("== Q2 ==")
    FixtureSupport.formatQ2(q2D2).foreach(println)
    println("== Q3 ==")
    FixtureSupport.formatQ3(q3D2).foreach(println)
  }
