package a2

import a2.analysis.DatasetRecord.given
import a2.analysis.{Q1, Q2, Q3}
import a2.model.Row

class D2Suite extends munit.FunSuite:

  test("D2: Q1-Q3 generic DatasetRecord[Row] matches direct Analysis.run on Dataset 4") {
    val d4Rows = FixtureSupport.loadDataset4Fixture("/fixtures/dataset4_core.csv")

    val q1D4 = Q1.forDataset[Row].runOn(d4Rows)
    val q2D4 = Q2.forDataset[Row].runOn(d4Rows)
    val q3D4 = Q3.forDataset[Row].runOn(d4Rows)

    assertEquals(FixtureSupport.formatQ1(q1D4), FixtureSupport.formatQ1(Q1.run(d4Rows)))
    assertEquals(FixtureSupport.formatQ2(q2D4), FixtureSupport.formatQ2(Q2.run(d4Rows)))
    assertEquals(FixtureSupport.formatQ3(q3D4), FixtureSupport.formatQ3(Q3.run(d4Rows)))
  }
