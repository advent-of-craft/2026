import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { PostOfficeFixture } from "./postOfficeFixture.ts";

describe("workshops", () => {
  let postOffice: PostOfficeFixture;
  beforeEach(() => {
    postOffice = new PostOfficeFixture();
  });
  afterEach(() => postOffice.dispose());

  it("lists every workshop that builds a toy with its free slots", async () => {
    expect(await postOffice.post("workshop", "can-build", "drone")).toBe(0);

    expect(postOffice.out).toContain("gadgets-north   0 free slots");
    expect(postOffice.out).toContain("toys-west       4 free slots");
  });

  it("says so when nobody builds it", async () => {
    expect(await postOffice.post("workshop", "can-build", "real", "dragon")).toBe(3);
  });
});
