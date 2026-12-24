import { existsSync, readFileSync } from "node:fs";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { PostOfficeFixture } from "./postOfficeFixture.ts";

describe("signatures", () => {
  let postOffice: PostOfficeFixture;
  beforeEach(() => {
    postOffice = new PostOfficeFixture();
  });
  afterEach(() => postOffice.dispose());

  it("an elf at the desk signs the dispatch", async () => {
    postOffice.elfAtTheDesk("Pepper", "y");

    expect(await postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard")).toBe(0);

    const signature = readFileSync(postOffice.inRun("signatures/noah-berg-frostby.txt"), "utf8");
    expect(signature).toContain("gift=skateboard");
    expect(signature).toContain("elf=Pepper");
  });

  it("nobody signs without a person at a terminal", async () => {
    expect(await postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard")).toBe(4);

    expect(postOffice.err).toContain("an elf signs at a real desk");
    expect(existsSync(postOffice.inRun("signatures"))).toBe(false);
  });

  it("the elf can say no", async () => {
    postOffice.elfAtTheDesk("Pepper", "n");

    expect(await postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard")).toBe(4);
  });
});
