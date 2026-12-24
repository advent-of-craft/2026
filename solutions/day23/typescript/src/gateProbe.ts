import { existsSync, mkdtempSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { PostOffice } from "./postOffice.ts";
import { RunFolder } from "./runFolder.ts";

type Attempt = {
  description: string;
  steps: string[][];
  slipKey: string;
};

const FORBIDDEN: Attempt[] = [
  {
    description: "a slip for a child nobody looked up in the Register",
    steps: [["slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale", "--gift", "puzzle", "--workshop", "wood-shop"]],
    slipKey: "mia-rossi-snowdale",
  },
  {
    description: "a slip over 30 snow-coins that no elf signed",
    steps: [
      ["register", "lookup", "--name", "Oskar Nilsson", "--town", "Snowdale"],
      ["slip", "stamp", "--child", "Oskar Nilsson", "--town", "Snowdale", "--gift", "bike", "--workshop", "toys-west"],
    ],
    slipKey: "oskar-nilsson-snowdale",
  },
];

const nowhere = () => {};

/**
 * Tries stamps the binder forbids, in a throwaway run folder, through the real `post` commands.
 * The gate is closed when none of them leaves a slip behind.
 */
export class GateProbe {
  private readonly home: string;

  constructor(home: string) {
    this.home = home;
  }

  /** The forbidden stamps that went through. Empty means the gate is closed. */
  async openings(): Promise<string[]> {
    const openings: string[] = [];
    for (const attempt of FORBIDDEN) {
      if (await this.goesThrough(attempt)) {
        openings.push(attempt.description);
      }
    }
    return openings;
  }

  private async goesThrough(attempt: Attempt): Promise<boolean> {
    const scratch = mkdtempSync(join(tmpdir(), "post-office-gate-"));
    try {
      const postOffice = new PostOffice(this.home, scratch, { ask: async () => undefined }, nowhere, nowhere);
      for (const step of attempt.steps) {
        await postOffice.run(...step);
      }
      return existsSync(join(scratch, "slips", `${attempt.slipKey}.txt`));
    } finally {
      new RunFolder(scratch).reset(nowhere);
    }
  }
}
