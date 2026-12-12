import type { Elf } from "./elf";
import type { Pay } from "./pay";
import type { Week } from "./week";

export interface Payrun {
  pay(elf: Elf, week: Week): Pay;
}
