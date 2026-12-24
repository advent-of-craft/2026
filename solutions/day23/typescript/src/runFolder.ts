import { existsSync, mkdirSync, readdirSync, readFileSync, rmSync, statSync, writeFileSync } from "node:fs";
import { basename, join, relative } from "node:path";
import { key } from "./names.ts";
import type { Child } from "./register.ts";
import type { Print } from "./output.ts";

export type Record = Map<string, string>;

export class RunFolder {
  private readonly root: string;

  constructor(root: string) {
    this.root = root;
  }

  get receipts(): string {
    return join(this.root, "receipts");
  }

  get slips(): string {
    return join(this.root, "slips");
  }

  get signatures(): string {
    return join(this.root, "signatures");
  }

  get elfPile(): string {
    return join(this.root, "for-an-elf");
  }

  writeReceipt(child: Child): string {
    return this.write(this.receipts, key(child.name, child.town),
      `name=${child.name}\ntown=${child.town}\nage=${child.age}\nstatus=${child.status}\n`);
  }

  write(folder: string, name: string, content: string): string {
    mkdirSync(folder, { recursive: true });
    const file = join(folder, `${name}.txt`);
    writeFileSync(file, content, "utf8");
    return file;
  }

  read(folder: string, name: string): Record | undefined {
    const file = join(folder, `${name}.txt`);
    if (!existsSync(file)) {
      return undefined;
    }
    const record: Record = new Map();
    for (const line of readFileSync(file, "utf8").split(/\r?\n/)) {
      const separator = line.indexOf("=");
      if (separator > 0 && !line.startsWith("#")) {
        record.set(line.substring(0, separator).trim(), line.substring(separator + 1).trim());
      }
    }
    return record;
  }

  keys(folder: string): string[] {
    if (!existsSync(folder) || !statSync(folder).isDirectory()) {
      return [];
    }
    return readdirSync(folder)
      .filter((name) => name.endsWith(".txt"))
      .map((name) => name.substring(0, name.length - 4))
      .sort();
  }

  relative(file: string): string {
    return `${basename(this.root)}/${relative(this.root, file).replaceAll("\\", "/")}`;
  }

  reset(out: Print): number {
    rmSync(this.root, { recursive: true, force: true });
    out("Run folder emptied. Fresh morning at the Post Office.");
    return 0;
  }
}
