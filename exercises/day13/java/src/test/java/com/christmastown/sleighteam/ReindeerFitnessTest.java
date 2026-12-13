package com.christmastown.sleighteam;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReindeerFitnessTest {
    private final ReindeerFitness fitness = new ReindeerFitness();

    @Test
    void healthy_reindeer_can_fly() {
        assertThat(fitness.canFly(new Reindeer("Dasher", true, List.of()))).isTrue();
    }

    @Test
    void sick_reindeer_cannot_fly() {
        assertThat(fitness.canFly(new Reindeer("Comet", false, List.of()))).isFalse();
    }

    @Test
    // TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
    void reindeer_cannot_fly_after_10_hours() {
        // Given a reindeer that flew 10 hours
        LocalDateTime start = LocalDateTime.now().minusHours(12);
        Reindeer dasher = new Reindeer("Dasher", true, List.of(new Flight(start, start.plusHours(10))));

        // Then it cannot fly
        assertThat(fitness.canFly(dasher)).isFalse();
    }
}
