package com.christmastown.sleighteam;

import java.time.Duration;
import java.time.LocalDateTime;

public class ReindeerFitness {

    // Maximum number of flight hours allowed
    private static final int MAX_FLIGHT_HOURS = 8;

    public boolean canFly(Reindeer reindeer) {
        // Calculate the total flight hours in the last 24 hours
        long hours = 0;
        for (Flight flight : reindeer.flights()) {
            if (flight.start().isAfter(LocalDateTime.now().minusHours(24))) {
                hours += Duration.between(flight.start(), flight.end()).toHours();
            }
        }
        // Check if the reindeer is healthy and has not exceeded the max flight hours
        return reindeer.healthy() && hours < MAX_FLIGHT_HOURS;
    }
}
