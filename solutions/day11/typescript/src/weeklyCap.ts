import type { Elf } from "./elf";

export const WEEKLY_CAP_HOURS = 48;

export function checkWeeklyCap(elf: Elf): void {
  if (elf.loggedHours > WEEKLY_CAP_HOURS) {
    throw new Error(`Timesheet above weekly cap for ${elf.id}`);
  }
}
