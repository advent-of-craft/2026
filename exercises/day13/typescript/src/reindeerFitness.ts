import type { Reindeer } from "./reindeer.ts";

export class ReindeerFitness {
  canFly(r: Reindeer): boolean {
    return r.healthy;
  }
}
