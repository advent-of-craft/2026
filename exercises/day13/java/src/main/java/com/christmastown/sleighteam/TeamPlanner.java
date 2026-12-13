package com.christmastown.sleighteam;

import java.util.List;

public class TeamPlanner {
    static final int TEAM_SIZE = 9;

    public List<Reindeer> harness(List<Reindeer> stable) {
        List<Reindeer> team = stable.stream()
                // TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls canFly: Dasher is still harnessed tonight.
                .filter(Reindeer::healthy)
                .limit(TEAM_SIZE)
                .toList();
        if (team.size() < TEAM_SIZE) {
            throw new IllegalStateException("Not enough reindeer to harness: " + team.size() + " of " + TEAM_SIZE);
        }
        return team;
    }
}
