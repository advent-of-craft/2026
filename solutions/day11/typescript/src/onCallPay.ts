import type { Elf } from "./elf";
import type { Week } from "./week";

const MINIMUM_REST_HOURS = 11;

/** Pay regime of the elves on call during Christmas Eve week, whichever run would normally pay them. */
export function canApplyTo(elf: Elf, week: Week): boolean {
  if (!(elf.onCall && week.hasChristmasEve())) {
    return false;
  }
  if (elf.restHours < MINIMUM_REST_HOURS) {
    throw new Error(`Not enough rest for ${elf.id}`);
  }
  return true;
}
