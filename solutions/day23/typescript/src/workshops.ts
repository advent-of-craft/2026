import { rows } from "./csv.ts";
import { same } from "./names.ts";
import type { Print } from "./output.ts";

export type Workshop = {
  name: string;
  builds: string[];
  freeSlots: number;
};

export function canBuild(workshop: Workshop, toy: string): boolean {
  return workshop.builds.some((built) => same(built, toy));
}

export class Workshops {
  private readonly workshops: Workshop[];

  private constructor(workshops: Workshop[]) {
    this.workshops = workshops;
  }

  static load(file: string): Workshops {
    return new Workshops(rows(file).map(([name, builds, freeSlots]) => ({ name, builds: builds.split("|"), freeSlots: Number(freeSlots) })));
  }

  find(name: string): Workshop | undefined {
    return this.workshops.find((workshop) => same(workshop.name, name));
  }

  builders(toy: string): Workshop[] {
    return this.workshops.filter((workshop) => canBuild(workshop, toy));
  }

  print(out: Print): number {
    for (const w of this.workshops) {
      out(`${w.name.padEnd(14)} ${String(w.freeSlots).padStart(2)} free slots  builds: ${w.builds.join(", ")}`);
    }
    return 0;
  }

  printBuilders(toy: string, out: Print, err: Print): number {
    const builders = this.builders(toy);
    if (builders.length === 0) {
      err(`No workshop builds: ${toy}`);
      return 3;
    }
    for (const w of builders) {
      out(`${w.name.padEnd(14)} ${String(w.freeSlots).padStart(2)} free slots`);
    }
    return 0;
  }
}
