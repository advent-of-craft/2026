import { join } from "node:path";
import { PostOffice } from "./postOffice.ts";
import { systemTerminal } from "./terminal.ts";

const home = process.cwd();
const postOffice = new PostOffice(home, join(home, "run"), systemTerminal,
  (line) => process.stdout.write(`${line}\n`), (line) => process.stderr.write(`${line}\n`));
process.exitCode = await postOffice.run(...process.argv.slice(2));
