package com.christmastown.sleighteam;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeamPlannerTest {
    private final TeamPlanner planner = new TeamPlanner();

    @Test
    void harnesses_nine_reindeer() {
        assertThat(planner.harness(healthyStable(10))).hasSize(9);
    }

    @Test
    void leaves_a_sick_reindeer_in_the_stable() {
        var stable = new ArrayList<>(healthyStable(9));
        var comet = new Reindeer("Comet", false, List.of());
        stable.addFirst(comet);

        assertThat(planner.harness(stable)).doesNotContain(comet).hasSize(9);
    }

    @Test
    void refuses_to_leave_with_fewer_than_nine() {
        assertThatThrownBy(() -> planner.harness(healthyStable(8)))
                .isInstanceOf(IllegalStateException.class);
    }

    private static List<Reindeer> healthyStable(int size) {
        var stable = new ArrayList<Reindeer>();
        for (int i = 1; i <= size; i++) {
            stable.add(new Reindeer("Reindeer " + i, true, List.of()));
        }
        return stable;
    }
}
