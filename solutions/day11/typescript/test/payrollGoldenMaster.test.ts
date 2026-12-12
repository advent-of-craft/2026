import { existsSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { expect, it } from "vitest";
import type { Elf } from "../src/elf";
import { NightShiftPayrun } from "../src/nightShiftPayrun";
import { OvertimePayrun } from "../src/overtimePayrun";
import { PeakSeasonPayrun } from "../src/peakSeasonPayrun";
import type { Payrun } from "../src/payrun";
import { StandardPayrun } from "../src/standardPayrun";
import type { Week } from "../src/week";
import { CHRISTMAS_WEEK, DAY_ELVES, HEAVY_TIMESHEETS, NIGHT_ELVES, PEAK_WEEK } from "./roster";

function allRuns(week: Week): string {
  return (
    section("standard", new StandardPayrun(), DAY_ELVES, week) +
    section("night shift", new NightShiftPayrun(), NIGHT_ELVES, week) +
    section("peak season", new PeakSeasonPayrun(), DAY_ELVES, week) +
    section("peak season, night elves", new PeakSeasonPayrun(), NIGHT_ELVES, week) +
    section("overtime", new OvertimePayrun(), HEAVY_TIMESHEETS, week)
  );
}

function section(title: string, payrun: Payrun, elves: Elf[], week: Week): string {
  const lines = elves.map((elf) => `${elf.id} ${render(payrun, elf, week)}\n`);
  return `# ${title}\n${lines.join("")}`;
}

function render(payrun: Payrun, elf: Elf, week: Week): string {
  try {
    const pay = payrun.pay(elf, week);
    return `${pay.kind} ${pay.amount.toFixed(2)}`;
  } catch (refused) {
    return `REFUSED ${(refused as Error).message}`;
  }
}

function verify(name: string, actual: string): void {
  const approvedFile = `test/${name}.approved.txt`;
  const receivedFile = `test/${name}.received.txt`;
  if (!existsSync(approvedFile)) {
    writeFileSync(receivedFile, actual);
    throw new Error(`No approved file yet. Review ${receivedFile} and rename it to ${approvedFile}`);
  }
  const approved = readFileSync(approvedFile, "utf8").replace(/\r\n/g, "\n");
  if (approved !== actual) {
    writeFileSync(receivedFile, actual);
  } else {
    rmSync(receivedFile, { force: true });
  }
  expect(actual).toBe(approved);
}

it("payruns keep paying the same way", () => {
  verify("payroll", allRuns(PEAK_WEEK));
});

it("christmas eve week", () => {
  verify("christmas-week", allRuns(CHRISTMAS_WEEK));
});
