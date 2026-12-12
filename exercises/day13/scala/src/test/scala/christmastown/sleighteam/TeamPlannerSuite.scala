package christmastown.sleighteam

class TeamPlannerSuite extends munit.FunSuite:
  private val planner = TeamPlanner()

  private def healthyStable(size: Int) = (1 to size).map(i => Reindeer(s"Reindeer $i", healthy = true)).toList

  test("harnesses nine reindeer"):
    assertEquals(planner.harness(healthyStable(10)).size, 9)

  test("leaves a sick reindeer in the stable"):
    val comet = Reindeer("Comet", healthy = false)
    val team = planner.harness(comet :: healthyStable(9))

    assert(!team.contains(comet))
    assertEquals(team.size, 9)

  test("refuses to leave with fewer than nine"):
    intercept[IllegalStateException](planner.harness(healthyStable(8)))
