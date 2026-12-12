import type { Reindeer } from "./reindeer.ts";

// Maximum number of flight hours allowed
const MAX_FLIGHT_HOURS = 8;

export class ReindeerFitness {
  canFly(reindeer: Reindeer): boolean {
    // Calculate the total flight hours in the last 24 hours
    let hours = 0;
    for (const flight of reindeer.flights) {
      if (flight.start > new Date(Date.now() - 24 * 60 * 60 * 1000)) {
        hours += Math.floor((flight.end.getTime() - flight.start.getTime()) / (60 * 60 * 1000));
      }
    }
    // Check if the reindeer is healthy and has not exceeded the max flight hours
    return reindeer.healthy && hours < MAX_FLIGHT_HOURS;
  }
}
