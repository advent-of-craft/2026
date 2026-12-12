import type { Reindeer } from "./reindeer.ts";

const MAX_FLIGHT_HOURS = 8;

export class ReindeerFitness {
  canFly(reindeer: Reindeer): boolean {
    let hours = 0;
    for (const flight of reindeer.flights) {
      if (flight.start > new Date(Date.now() - 24 * 60 * 60 * 1000)) {
        hours += Math.floor((flight.end.getTime() - flight.start.getTime()) / (60 * 60 * 1000));
      }
    }
    return reindeer.healthy && hours < MAX_FLIGHT_HOURS;
  }
}
