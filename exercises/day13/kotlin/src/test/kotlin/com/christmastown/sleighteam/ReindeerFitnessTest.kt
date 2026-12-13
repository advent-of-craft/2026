package com.christmastown.sleighteam

import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReindeerFitnessTest {
    private val fitness = ReindeerFitness()

    @Test
    fun `healthy reindeer can fly`() {
        assertTrue(fitness.canFly(Reindeer("Dasher", true, emptyList())))
    }

    @Test
    fun `sick reindeer cannot fly`() {
        assertFalse(fitness.canFly(Reindeer("Comet", false, emptyList())))
    }

    // TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
    @Test
    fun `reindeer cannot fly after 10 hours`() {
        // Given a reindeer that flew 10 hours
        val start = LocalDateTime.now().minusHours(12)
        val dasher = Reindeer("Dasher", true, listOf(Flight(start, start.plusHours(10))))

        // Then it cannot fly
        assertFalse(fitness.canFly(dasher))
    }
}
