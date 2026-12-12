import { checkContract } from "./contract";
import type { Elf } from "./elf";
import { canApplyTo } from "./onCallPay";
import type { Pay } from "./pay";
import type { Payrun } from "./payrun";
import type { Week } from "./week";

const DAY_ON_CALL_MULTIPLIER = 2.0;
const NIGHT_ON_CALL_MULTIPLIER = 3.0;
const DAY_MULTIPLIER = 1.5;
const NIGHT_MULTIPLIER = 2.0;

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
export class OvertimePayrun implements Payrun {
  pay(elf: Elf, week: Week): Pay {
    checkContract(elf);

    if (canApplyTo(elf, week)) {
      const multiplier = elf.worksNights ? NIGHT_ON_CALL_MULTIPLIER : DAY_ON_CALL_MULTIPLIER;
      const amount = elf.loggedHours * elf.baseRate * multiplier;
      return { elfId: elf.id, week, amount: Math.round(amount * 100.0) / 100.0, kind: "ON-CALL" };
    }

    const rate = elf.baseRate * (elf.worksNights ? NIGHT_MULTIPLIER : DAY_MULTIPLIER);
    const amount = elf.loggedHours * rate;
    return { elfId: elf.id, week, amount: Math.round(amount * 100.0) / 100.0, kind: "OT" };
  }
}
