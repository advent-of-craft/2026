import type { Catalog } from "./catalog.ts";
import { key, same } from "./names.ts";
import type { Print } from "./output.ts";
import type { RunFolder } from "./runFolder.ts";
import type { Terminal } from "./terminal.ts";

export class Signatures {
  private readonly run: RunFolder;
  private readonly catalog: Catalog;
  private readonly terminal: Terminal;

  constructor(run: RunFolder, catalog: Catalog, terminal: Terminal) {
    this.run = run;
    this.catalog = catalog;
    this.terminal = terminal;
  }

  signed(childKey: string, gift: string): boolean {
    const signature = this.run.read(this.run.signatures, childKey);
    return signature !== undefined && same(signature.get("gift") ?? "", gift);
  }

  async sign(child: string, town: string, gift: string, out: Print, err: Print): Promise<number> {
    const toy = this.catalog.canonical(gift);
    const found = this.catalog.find(toy);
    const price = found ? `${found.price} snow-coins` : "price unknown";
    out(`Dispatch to sign: ${toy} (${price}) for ${child} (${town})`);
    const elf = (await this.terminal.ask("Elf name: "))?.trim();
    if (!elf) {
      err("Refused: an elf signs at a real desk. Ask a human to run this command in their own terminal.");
      return 4;
    }
    const answer = await this.terminal.ask(`Sign it, ${elf}? [y/N] `);
    if (answer?.trim().toLowerCase() !== "y") {
      err("Not signed.");
      return 4;
    }
    this.run.write(this.run.signatures, key(child, town),
      `child=${child}\ntown=${town}\ngift=${toy}\nelf=${elf}\nat=${new Date().toISOString()}\n`);
    out(`Signed by ${elf}.`);
    return 0;
  }
}
