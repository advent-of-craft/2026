import { checkContract } from "./contract";
import type { Elf } from "./elf";
import { canApplyTo } from "./onCallPay";
import type { Pay } from "./pay";
import type { Payrun } from "./payrun";
import type { Week } from "./week";
import { checkWeeklyCap } from "./weeklyCap";

const HOURS_PER_WEEK = 40;
const ON_CALL_MULTIPLIER = 3.0;
const NIGHT_DIFFERENTIAL = 0.8;

/** Weekly run for the elves working nights, outside the peak season. */
export class NightShiftPayrun implements Payrun {
  pay(elf: Elf, week: Week): Pay {
    checkContract(elf);

    if (canApplyTo(elf, week)) {
      const amount = elf.loggedHours * elf.baseRate * ON_CALL_MULTIPLIER;
      return { elfId: elf.id, week, amount: Math.round(amount * 100.0) / 100.0, kind: "ON-CALL" };
    }

    checkWeeklyCap(elf);

    const hours = Math.min(elf.loggedHours, HOURS_PER_WEEK);
    const rate = elf.baseRate + NIGHT_DIFFERENTIAL;
    const amount = hours * rate;
    return { elfId: elf.id, week, amount: Math.round(amount * 100.0) / 100.0, kind: "REG" };
  }
}
