import { createInterface } from "node:readline/promises";

export interface Terminal {
  ask(question: string): Promise<string | undefined>;
}

export const systemTerminal: Terminal = {
  async ask(question: string): Promise<string | undefined> {
    if (!process.stdin.isTTY || !process.stdout.isTTY) {
      return undefined;
    }
    const prompt = createInterface({ input: process.stdin, output: process.stdout });
    try {
      return await prompt.question(question);
    } finally {
      prompt.close();
    }
  },
};
