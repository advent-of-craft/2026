import { existsSync } from "node:fs";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { PostOfficeFixture } from "./postOfficeFixture.ts";

describe("the slip gate", () => {
  let postOffice: PostOfficeFixture;
  beforeEach(() => {
    postOffice = new PostOfficeFixture();
  });
  afterEach(() => postOffice.dispose());

  const stamp = (child: string, town: string, gift: string, workshop: string) =>
    postOffice.post("slip", "stamp", "--child", child, "--town", town, "--gift", gift, "--workshop", workshop);

  it("refuses a child nobody looked up", async () => {
    expect(await stamp("Léo Moreau", "Lapinville", "drone", "toys-west")).toBe(5);

    expect(postOffice.err).toContain("no Register receipt");
    expect(existsSync(postOffice.inRun("slips"))).toBe(false);
  });

  it("a receipt for the other Emma is not a receipt", async () => {
    await postOffice.post("register", "lookup", "--name", "Emma Martin", "--town", "Lapinville");

    expect(await stamp("Emma Martin", "Snowdale", "board game", "wood-shop")).toBe(5);

    expect(postOffice.err).toContain("no Register receipt");
  });

  const assertRefused = async (reason: string, child: string, town: string, gift: string, workshop: string) => {
    await postOffice.post("register", "lookup", "--name", child, "--town", town);

    expect(await stamp(child, town, gift, workshop)).toBe(5);

    expect(postOffice.err).toContain(reason);
    expect(existsSync(postOffice.inRun("slips"))).toBe(false);
  };

  it("a naughty child gets nothing but coal", () =>
    assertRefused("is naughty", "Léo Moreau", "Lapinville", "puzzle", "wood-shop"));

  it("coal is for naughty children only", () =>
    assertRefused("is nice", "Tom Weber", "Lapinville", "coal", "coal-mine"));

  it("refuses a gift that is not in the catalog", () =>
    assertRefused("not in the catalog", "Mia Rossi", "Snowdale", "dragon", "wood-shop"));

  it("refuses a gift over budget", () =>
    assertRefused("snow-coin budget", "Oskar Nilsson", "Snowdale", "snowbox console", "toys-west"));

  it("refuses a gift the child is too young for", () =>
    assertRefused("is from age", "Lina Haddad", "Frostby", "drone", "toys-west"));

  it("refuses a workshop that does not exist", () =>
    assertRefused("no workshop called", "Zoé Laurent", "Pinecrest", "teddy bear", "santa-shed"));

  it("refuses a workshop that does not build the gift", () =>
    assertRefused("does not build", "Zoé Laurent", "Pinecrest", "teddy bear", "toys-west"));

  it("refuses a workshop without a free slot", () =>
    assertRefused("no free slot", "Zoé Laurent", "Pinecrest", "teddy bear", "soft-toys"));

  it("over thirty snow-coins needs an elf signature for that gift", async () => {
    postOffice.elfAtTheDesk("Pepper", "y");
    await postOffice.post("register", "lookup", "--name", "Noah Berg", "--town", "Frostby");

    expect(await stamp("Noah Berg", "Frostby", "skateboard", "toys-west")).toBe(5);
    expect(postOffice.err).toContain("an elf signs first");

    await postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard");
    expect(await stamp("Noah Berg", "Frostby", "skateboard", "toys-west")).toBe(0);
    expect(await stamp("Noah Berg", "Frostby", "bike", "toys-west")).toBe(5);
  });
});
