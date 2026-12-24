import { key } from "./names.ts";
import type { Print } from "./output.ts";
import type { RunFolder } from "./runFolder.ts";

export class ElfPile {
  private readonly run: RunFolder;

  constructor(run: RunFolder) {
    this.run = run;
  }

  put(child: string, town: string, reason: string, out: Print): number {
    this.run.write(this.run.elfPile, key(child, town), `child=${child}\ntown=${town}\nreason=${reason}\n`);
    out(`On the "for an elf" pile: ${child} (${town})`);
    return 0;
  }
}
