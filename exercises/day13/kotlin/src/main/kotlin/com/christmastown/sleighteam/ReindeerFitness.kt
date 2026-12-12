package com.christmastown.sleighteam

import java.time.Duration
import java.time.LocalDateTime

class ReindeerFitness {

    fun canFly(reindeer: Reindeer): Boolean {
        var hours = 0L
        for (flight in reindeer.flights) {
            if (flight.start.isAfter(LocalDateTime.now().minusHours(24))) {
                hours += Duration.between(flight.start, flight.end).toHours()
            }
        }
        return reindeer.healthy && hours < MAX_FLIGHT_HOURS
    }

    companion object {
        private const val MAX_FLIGHT_HOURS = 8
    }
}
