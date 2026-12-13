import type { Reindeer } from "./reindeer.ts";

export const TEAM_SIZE = 9;

export class TeamPlanner {
  harness(stable: Reindeer[]): Reindeer[] {
    const team = stable
      // TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls canFly: Dasher is still harnessed tonight.
      .filter((reindeer) => reindeer.healthy)
      .slice(0, TEAM_SIZE);
    if (team.length < TEAM_SIZE) {
      throw new Error(`Not enough reindeer to harness: ${team.length} of ${TEAM_SIZE}`);
    }
    return team;
  }
}
