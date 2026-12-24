import { mkdtempSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { PostOffice } from "../src/postOffice.ts";
import type { Terminal } from "../src/terminal.ts";

export class PostOfficeFixture {
  readonly run = mkdtempSync(join(tmpdir(), "post-office-test-"));
  out = "";
  err = "";
  private readonly answers: string[] = [];
  private atADesk = false;

  elfAtTheDesk(...answers: string[]): this {
    this.atADesk = true;
    this.answers.push(...answers);
    return this;
  }

  async post(...args: string[]): Promise<number> {
    this.out = "";
    this.err = "";
    const terminal: Terminal = { ask: async () => (this.atADesk ? this.answers.shift() : undefined) };
    const postOffice = new PostOffice(".", this.run, terminal,
      (line) => { this.out += `${line}\n`; }, (line) => { this.err += `${line}\n`; });
    return postOffice.run(...args);
  }

  inRun(path: string): string {
    return join(this.run, path);
  }

  dispose(): void {
    rmSync(this.run, { recursive: true, force: true });
  }
}
