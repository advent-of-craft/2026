import type { Reindeer } from "./reindeer.ts";

// Maximum number of flight hours allowed
const MAX_FLIGHT_HOURS = 8;

export class ReindeerFitness {
  canFly(reindeer: Reindeer): boolean {
    // Calculate the total flight hours in the last 24 hours
    // IMPROVE: StableBoard already takes a clock. What if this rule used it too, instead of Date.now()? It could then be tested at a fixed time.
    let hours = 0;
    for (const flight of reindeer.flights) {
      // TOFIX: flight time is lost twice: Math.floor drops the minutes of each flight (7h50 + 0h50 counts 7), and a flight that started before the window counts zero, even its hours inside the last 24.
      if (flight.start > new Date(Date.now() - 24 * 60 * 60 * 1000)) {
        hours += Math.floor((flight.end.getTime() - flight.start.getTime()) / (60 * 60 * 1000));
      }
    }
    // Check if the reindeer is healthy and has not exceeded the max flight hours
    // TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
    return reindeer.healthy && hours < MAX_FLIGHT_HOURS;
  }
}
