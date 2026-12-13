package christmastown.sleighteam

import java.time.LocalDateTime

class ReindeerFitnessSuite extends munit.FunSuite:
  private val fitness = ReindeerFitness()

  test("a healthy reindeer can fly"):
    assert(fitness.canFly(Reindeer("Dasher", healthy = true)))

  test("a sick reindeer cannot fly"):
    assert(!fitness.canFly(Reindeer("Comet", healthy = false)))

  // TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
  test("a reindeer cannot fly after 10 hours"):
    // Given a reindeer that flew 10 hours
    val start = LocalDateTime.now().minusHours(12)
    val dasher = Reindeer("Dasher", healthy = true, List(Flight(start, start.plusHours(10))))

    // Then it cannot fly
    assert(!fitness.canFly(dasher))
