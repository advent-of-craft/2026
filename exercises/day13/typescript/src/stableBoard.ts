import type { Reindeer } from "./reindeer.ts";
import type { ReindeerFitness } from "./reindeerFitness.ts";

export class StableBoard {
  private readonly fitness: ReindeerFitness;
  private readonly clock: () => Date;

  constructor(fitness: ReindeerFitness, clock: () => Date) {
    this.fitness = fitness;
    this.clock = clock;
  }

  print(stable: Reindeer[]): string {
    const stamp = this.clock().toISOString().slice(0, 16).replace("T", " ");
    let board = `Stable board, ${stamp}\n`;
    for (const reindeer of stable) {
      board += `${reindeer.name.padEnd(8)} ${this.fitness.canFly(reindeer) ? "READY" : "GROUNDED"}\n`;
    }
    return board;
  }
}
