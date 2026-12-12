import { describe, expect, it } from "vitest";
import { ReindeerFitness } from "../src/reindeerFitness.ts";
import { StableBoard } from "../src/stableBoard.ts";

describe("StableBoard", () => {
  const board = new StableBoard(new ReindeerFitness(), () => new Date("2026-12-13T18:00:00Z"));

  it("shows who is ready and who is grounded", () => {
    const stable = [
      { name: "Dasher", healthy: true, flights: [] },
      { name: "Comet", healthy: false, flights: [] },
    ];

    expect(board.print(stable)).toBe(
      "Stable board, 2026-12-13 18:00\n" +
        "Dasher   READY\n" +
        "Comet    GROUNDED\n",
    );
  });
});
