import { describe, expect, it } from "vitest";
import { Slip } from "../src/slip.ts";

const slipFor = (price: number) =>
  new Slip(
    { name: "Mia Rossi", town: "Snowdale", age: 7, status: "nice" },
    { name: "sled", price, fromAge: 3 },
    { name: "wood-shop", builds: ["sled"], freeSlots: 1 },
  );

describe("the rules on a slip", () => {
  it("forty snow-coins is within budget", () => expect(slipFor(40).refusal()).toBeUndefined());
  it("forty-one snow-coins is over budget", () => expect(slipFor(41).refusal()).toBeDefined());
  it("thirty snow-coins needs no signature", () => expect(slipFor(30).needsASignature).toBe(false));
  it("thirty-one snow-coins needs a signature", () => expect(slipFor(31).needsASignature).toBe(true));
});
