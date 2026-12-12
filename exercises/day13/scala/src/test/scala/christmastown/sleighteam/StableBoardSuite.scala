package christmastown.sleighteam

import java.time.{Clock, Instant, ZoneOffset}

class StableBoardSuite extends munit.FunSuite:
  private val clock = Clock.fixed(Instant.parse("2026-12-13T18:00:00Z"), ZoneOffset.UTC)
  private val board = StableBoard(ReindeerFitness(), clock)

  test("shows who is ready and who is grounded"):
    val stable = List(Reindeer("Dasher", healthy = true), Reindeer("Comet", healthy = false))

    assertEquals(
      board.print(stable),
      "Stable board, 2026-12-13 18:00\n" +
        "Dasher   READY\n" +
        "Comet    GROUNDED\n"
    )
