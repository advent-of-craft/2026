package com.christmastown.sleighteam

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals

class StableBoardTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-13T18:00:00Z"), ZoneOffset.UTC)
    private val board = StableBoard(ReindeerFitness(), clock)

    @Test
    fun `shows who is ready and who is grounded`() {
        val stable = listOf(Reindeer("Dasher", true, emptyList()), Reindeer("Comet", false, emptyList()))

        assertEquals(
            "Stable board, 2026-12-13 18:00\n" +
                "Dasher   READY\n" +
                "Comet    GROUNDED\n",
            board.print(stable),
        )
    }
}
