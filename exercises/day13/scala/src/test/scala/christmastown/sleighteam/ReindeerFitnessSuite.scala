package christmastown.sleighteam

class ReindeerFitnessSuite extends munit.FunSuite:
  private val fitness = ReindeerFitness()

  test("a healthy reindeer can fly"):
    assert(fitness.canFly(Reindeer("Dasher", healthy = true)))

  test("a sick reindeer cannot fly"):
    assert(!fitness.canFly(Reindeer("Comet", healthy = false)))
