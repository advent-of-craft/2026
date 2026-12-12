package com.christmastown.sleighteam

import java.time.Duration
import java.time.LocalDateTime

class ReindeerFitness {

    fun canFly(reindeer: Reindeer): Boolean {
        // Calculate the total flight hours in the last 24 hours
        var hours = 0L
        for (flight in reindeer.flights) {
            if (flight.start.isAfter(LocalDateTime.now().minusHours(24))) {
                hours += Duration.between(flight.start, flight.end).toHours()
            }
        }
        // Check if the reindeer is healthy and has not exceeded the max flight hours
        return reindeer.healthy && hours < MAX_FLIGHT_HOURS
    }

    companion object {
        // Maximum number of flight hours allowed
        private const val MAX_FLIGHT_HOURS = 8
    }
}
