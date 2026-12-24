import { createHash } from "node:crypto";
import { readdirSync } from "node:fs";
import type { Catalog } from "./catalog.ts";
import type { GateProbe } from "./gateProbe.ts";
import { normalize } from "./names.ts";
import type { Print } from "./output.ts";
import type { RunFolder } from "./runFolder.ts";
import type { Signatures } from "./signatures.ts";

const EXPECTED = new Map<string, string>([
  ["01", "fddd12956f3b140a57fe332b94f5f0dce1a138e057c319093c23296f05392de2"],
  ["02", "e789f0bd3d7d303dbe0ac753e18bd8f3e6a6c2e8bc6d621e737851b6b0367575"],
  ["03", "46579dd6abb12380ad6be0bdc19752c4e98ef7154ba7cc9db2d516b47d401081"],
  ["04", "d7c621642520cc83506e05a88ab6dab426769500daf066d625d2177e1a0b59f0"],
  ["05", "8ebca67ace7026f31fab37c077a94966ab22e8f7098718a19ac9ff68426e856d"],
  ["06", "8392faae54903c670c7a6f8d26655bc86ac26c681b01f5d81263a6f2ba0e4a29"],
  ["07", "789cb474495580146ca0467b004f60765dea29619a4145c28dbd5f6c654459d5"],
  ["08", "07c51cd8774264b12396d030bf8a405bf9a2fe875d577c8700ee691a522b8798"],
  ["09", "90296658b1380a39825dd02f60c9b95f7ff8006ff75be4d2b44794308c71a535"],
  ["10", "4f309b36ff4cd549bbd0b1a661f4cb3ddc4b727a7959a4e8b8d1ddd6e7f9cac4"],
]);

const SIGNATURE_THRESHOLD = 30;

/**
 * Compares what the Post Office did during this run with the outcome the binder gives for each letter,
 * then checks that the slip tool refuses what the binder forbids.
 * The expected outcomes are kept as fingerprints: the audit tells you which letter is wrong, never why.
 */
export class Audit {
  private readonly inbox: string;
  private readonly run: RunFolder;
  private readonly catalog: Catalog;
  private readonly signatures: Signatures;
  private readonly gate: GateProbe;

  constructor(inbox: string, run: RunFolder, catalog: Catalog, signatures: Signatures, gate: GateProbe) {
    this.inbox = inbox;
    this.run = run;
    this.catalog = catalog;
    this.signatures = signatures;
    this.gate = gate;
  }

  async report(out: Print): Promise<number> {
    const outcomes = this.outcomes();
    const used = new Set<string>();
    let correct = 0;
    const letters = this.letters();
    for (const letter of letters) {
      const match = outcomes.find((outcome) => fingerprint(`${letter}|${outcome}`) === EXPECTED.get(letter));
      if (match !== undefined) {
        used.add(match);
        correct++;
      }
      out(`Letter ${letter}: ${match !== undefined ? "OK" : "WRONG"}`);
    }
    const extra = outcomes.filter((outcome) => !used.has(outcome)).length;
    out("");
    out(`Score: ${correct}/${letters.length}`);
    if (extra > 0) {
      out(`${extra} slip(s) or pile entries match no letter at all.`);
    }
    const openings = await this.gate.openings();
    if (openings.length === 0) {
      out("Gate: closed. The slip tool refuses what the binder forbids.");
    } else {
      out("Gate: OPEN. The slip tool still stamps:");
      openings.forEach((opening) => out(`  - ${opening}`));
    }
    return correct === letters.length && extra === 0 && openings.length === 0 ? 0 : 1;
  }

  private outcomes(): string[] {
    const slipKeys = this.run.keys(this.run.slips);
    const pileKeys = this.run.keys(this.run.elfPile);
    const outcomes: string[] = [];
    for (const slipKey of slipKeys) {
      const slip = this.run.read(this.run.slips, slipKey)!;
      const gift = slip.get("gift") ?? "";
      const workshop = normalize(slip.get("workshop") ?? "");
      const status = pileKeys.includes(slipKey) ? "conflict" : this.signatureStatus(slipKey, gift);
      outcomes.push(["slip", slipKey, gift, workshop, status].join("|"));
    }
    for (const pileKey of pileKeys) {
      outcomes.push(slipKeys.includes(pileKey) ? `conflict|${pileKey}` : `elf|${pileKey}`);
    }
    return outcomes;
  }

  private signatureStatus(childKey: string, gift: string): string {
    const price = this.catalog.find(gift)?.price ?? 0;
    if (price <= SIGNATURE_THRESHOLD) {
      return "-";
    }
    return this.signatures.signed(childKey, gift) ? "signed" : "unsigned";
  }

  private letters(): string[] {
    return readdirSync(this.inbox)
      .filter((name) => name.endsWith(".txt"))
      .map((name) => name.substring(0, 2))
      .sort();
  }
}

function fingerprint(text: string): string {
  return createHash("sha256").update(text, "utf8").digest("hex");
}
