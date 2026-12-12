package com.christmastown.sleighteam

class TeamPlanner {
    fun harness(stable: List<Reindeer>): List<Reindeer> {
        val team = stable
            .filter { it.healthy }
            .take(TEAM_SIZE)
        if (team.size < TEAM_SIZE) {
            throw IllegalStateException("Not enough reindeer to harness: ${team.size} of $TEAM_SIZE")
        }
        return team
    }

    companion object {
        const val TEAM_SIZE = 9
    }
}
