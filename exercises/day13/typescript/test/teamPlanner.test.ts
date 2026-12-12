import { describe, expect, it } from "vitest";
import type { Reindeer } from "../src/reindeer.ts";
import { TeamPlanner } from "../src/teamPlanner.ts";

const healthyStable = (size: number): Reindeer[] =>
  Array.from({ length: size }, (_, i) => ({ name: `Reindeer ${i + 1}`, healthy: true, flights: [] }));

describe("TeamPlanner", () => {
  const planner = new TeamPlanner();

  it("harnesses nine reindeer", () => {
    expect(planner.harness(healthyStable(10))).toHaveLength(9);
  });

  it("leaves a sick reindeer in the stable", () => {
    const comet = { name: "Comet", healthy: false, flights: [] };
    const team = planner.harness([comet, ...healthyStable(9)]);

    expect(team).not.toContain(comet);
    expect(team).toHaveLength(9);
  });

  it("refuses to leave with fewer than nine", () => {
    expect(() => planner.harness(healthyStable(8))).toThrow();
  });
});
