package com.christmastown.sleighteam

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class TeamPlannerTest {
    private val planner = TeamPlanner()

    @Test
    fun `harnesses nine reindeer`() {
        assertEquals(9, planner.harness(healthyStable(10)).size)
    }

    @Test
    fun `leaves a sick reindeer in the stable`() {
        val comet = Reindeer("Comet", false, emptyList())
        val team = planner.harness(listOf(comet) + healthyStable(9))

        assertFalse(comet in team)
        assertEquals(9, team.size)
    }

    @Test
    fun `refuses to leave with fewer than nine`() {
        assertFailsWith<IllegalStateException> { planner.harness(healthyStable(8)) }
    }

    private fun healthyStable(size: Int) = (1..size).map { Reindeer("Reindeer $it", true, emptyList()) }
}
