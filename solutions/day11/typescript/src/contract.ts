import type { Elf } from "./elf";

export function checkContract(elf: Elf): void {
  if (elf.baseRate <= 0) {
    throw new Error(`No valid contract for ${elf.id}`);
  }
}
