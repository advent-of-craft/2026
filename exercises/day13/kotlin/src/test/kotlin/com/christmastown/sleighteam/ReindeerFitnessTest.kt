package com.christmastown.sleighteam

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
}
