import { rows } from "./csv.ts";
import { same } from "./names.ts";
import type { Print } from "./output.ts";
import type { RunFolder } from "./runFolder.ts";

export type Child = {
  name: string;
  town: string;
  age: number;
  status: string;
};

export class Register {
  private readonly children: Child[];
  private readonly run: RunFolder;

  private constructor(children: Child[], run: RunFolder) {
    this.children = children;
    this.run = run;
  }

  static load(file: string, run: RunFolder): Register {
    return new Register(rows(file).map(([name, town, age, status]) => ({ name, town, age: Number(age), status })), run);
  }

  lookup(name: string, town: string | undefined, out: Print, err: Print): number {
    const matches = this.findAll(name, town);
    if (matches.length === 0) {
      err(`Not in the Register: ${name}${town ? ` (${town})` : ""}`);
      return 3;
    }
    if (matches.length > 1) {
      err(`Several children are called ${name}: ${matches.map((match) => match.town).join(", ")}. Look up again with --town.`);
      return 4;
    }
    const [child] = matches;
    const receipt = this.run.writeReceipt(child);
    out(`${child.name} (${child.town}, ${child.age}): ${child.status}`);
    out(`receipt: ${this.run.relative(receipt)}`);
    return 0;
  }

  private findAll(name: string, town: string | undefined): Child[] {
    return this.children.filter((child) => same(child.name, name) && (town === undefined || same(child.town, town)));
  }
}
