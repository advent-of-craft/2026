import { describe, expect, it } from "vitest";
import { ReindeerFitness } from "../src/reindeerFitness.ts";

describe("ReindeerFitness", () => {
  const fitness = new ReindeerFitness();

  it("lets a healthy reindeer fly", () => {
    expect(fitness.canFly({ name: "Dasher", healthy: true, flights: [] })).toBe(true);
  });

  it("grounds a sick reindeer", () => {
    expect(fitness.canFly({ name: "Comet", healthy: false, flights: [] })).toBe(false);
  });
});
