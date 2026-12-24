import { existsSync } from "node:fs";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { PostOfficeFixture } from "./postOfficeFixture.ts";

describe("register", () => {
  let postOffice: PostOfficeFixture;
  beforeEach(() => {
    postOffice = new PostOfficeFixture();
  });
  afterEach(() => postOffice.dispose());

  it("finds a child and keeps a receipt", async () => {
    expect(await postOffice.post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale")).toBe(0);

    expect(postOffice.out).toContain("Mia Rossi (Snowdale, 7): nice");
    expect(existsSync(postOffice.inRun("receipts/mia-rossi-snowdale.txt"))).toBe(true);
  });

  it("names can be typed without accents", async () => {
    expect(await postOffice.post("register", "lookup", "--name", "zoe laurent", "--town", "pinecrest")).toBe(0);

    expect(postOffice.out).toContain("Zoé Laurent (Pinecrest, 5)");
  });

  it("an unknown child has no receipt", async () => {
    expect(await postOffice.post("register", "lookup", "--name", "Rudolph", "--town", "Snowdale")).toBe(3);

    expect(postOffice.err).toContain("Not in the Register");
    expect(existsSync(postOffice.inRun("receipts"))).toBe(false);
  });

  it("a shared name needs a town", async () => {
    expect(await postOffice.post("register", "lookup", "--name", "Emma Martin")).toBe(4);

    expect(postOffice.err).toContain("Lapinville");
    expect(postOffice.err).toContain("Snowdale");
    expect(existsSync(postOffice.inRun("receipts"))).toBe(false);
  });
});
