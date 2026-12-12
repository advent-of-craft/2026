package com.christmastown.sleighteam

import java.time.Clock
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class StableBoard(private val fitness: ReindeerFitness, private val clock: Clock) {
    fun print(stable: List<Reindeer>): String = buildString {
        append("Stable board, ${LocalDateTime.now(clock).format(STAMP)}\n")
        for (reindeer in stable) {
            append("%-8s %s\n".format(reindeer.name, if (fitness.canFly(reindeer)) "READY" else "GROUNDED"))
        }
    }

    private companion object {
        val STAMP: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    }
}
