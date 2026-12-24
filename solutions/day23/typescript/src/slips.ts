import type { Catalog } from "./catalog.ts";
import { key } from "./names.ts";
import type { Print } from "./output.ts";
import type { RunFolder } from "./runFolder.ts";
import type { Signatures } from "./signatures.ts";
import { Slip } from "./slip.ts";
import type { Workshops } from "./workshops.ts";

export class Slips {
  private readonly run: RunFolder;
  private readonly catalog: Catalog;
  private readonly workshops: Workshops;
  private readonly signatures: Signatures;

  constructor(run: RunFolder, catalog: Catalog, workshops: Workshops, signatures: Signatures) {
    this.run = run;
    this.catalog = catalog;
    this.workshops = workshops;
    this.signatures = signatures;
  }

  stamp(child: string, town: string, gift: string, workshop: string, out: Print, err: Print): number {
    const refuse = (reason: string) => {
      err(`Refused: ${reason}`);
      return 5;
    };
    const receipt = this.run.read(this.run.receipts, key(child, town));
    if (receipt === undefined) {
      return refuse(`no Register receipt for ${child} (${town}). Run: post register lookup --name "${child}" --town "${town}"`);
    }
    const toy = this.catalog.find(gift);
    if (toy === undefined) {
      return refuse(`${gift} is not in the catalog.`);
    }
    const builder = this.workshops.find(workshop);
    if (builder === undefined) {
      return refuse(`there is no workshop called ${workshop}.`);
    }

    const recipient = {
      name: receipt.get("name")!,
      town: receipt.get("town")!,
      age: Number(receipt.get("age")),
      status: receipt.get("status")!,
    };
    const slip = new Slip(recipient, toy, builder);
    const refusal = slip.refusal() ?? this.unsigned(slip);
    return refusal === undefined ? this.write(slip, out) : refuse(refusal);
  }

  private unsigned({ child, toy, key: childKey, needsASignature }: Slip): string | undefined {
    if (!needsASignature || this.signatures.signed(childKey, toy.name)) {
      return undefined;
    }
    return `${toy.name} costs ${toy.price} snow-coins: an elf signs first. Ask a human to run: post sign --child "${child.name}" --town "${child.town}" --gift "${toy.name}"`;
  }

  private write({ child, toy, workshop, key: childKey }: Slip, out: Print): number {
    this.run.write(this.run.slips, childKey,
      `child=${child.name}\ntown=${child.town}\ngift=${toy.name}\nworkshop=${workshop.name}\n`);

    out(`Stamped: ${toy.name} for ${child.name} (${child.town}), built by ${workshop.name}. ${toy.price} snow-coins.`);
    return 0;
  }
}
