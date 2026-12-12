package com.christmastown.sleighteam;

import org.junit.jupiter.api.Test;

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
}
