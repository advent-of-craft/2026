const TWO_WORD_COMMANDS = new Set(["register", "workshop", "slip"]);

export class UsageError extends Error {}

export class Args {
  readonly command: string;
  readonly positionals: string[];
  readonly options: Map<string, string>;

  private constructor(command: string, positionals: string[], options: Map<string, string>) {
    this.command = command;
    this.positionals = positionals;
    this.options = options;
  }

  static parse(raw: string[]): Args {
    const words: string[] = [];
    const options = new Map<string, string>();
    for (let i = 0; i < raw.length; i++) {
      if (raw[i].startsWith("--")) {
        const name = raw[i].substring(2);
        const value = i + 1 < raw.length && !raw[i + 1].startsWith("--") ? raw[++i] : "";
        options.set(name, value);
      } else {
        words.push(raw[i]);
      }
    }
    if (words.length === 0) {
      return new Args("", [], options);
    }
    const commandLength = TWO_WORD_COMMANDS.has(words[0]) && words.length > 1 ? 2 : 1;
    return new Args(words.slice(0, commandLength).join(" "), words.slice(commandLength), options);
  }

  required(option: string): string {
    const value = this.options.get(option);
    if (value === undefined || value.trim() === "") {
      throw new UsageError(`missing --${option}`);
    }
    return value.trim();
  }

  optional(option: string): string | undefined {
    const value = this.options.get(option)?.trim();
    return value ? value : undefined;
  }

  positional(index: number): string {
    if (index >= this.positionals.length) {
      throw new UsageError("missing argument");
    }
    return this.positionals.slice(index).join(" ");
  }
}
