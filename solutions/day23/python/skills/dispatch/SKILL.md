---
name: dispatch
description: Carry out the decision of one desk note: find a workshop, get an elf signature when needed, stamp the slip or pile the letter. Step 3 of the letter route.
---

# Dispatch

- `pile: <reason>` → `./post pile --child "<child>" --town "<town>" --reason "<reason>"`.
- `coal` → `./post slip stamp ... --gift coal --workshop coal-mine`.
- A toy:
  1. `./post workshop can-build "<toy>"`. Take a workshop with a free slot. None → pile it ("no workshop has a free slot"). Never go back to the child's next wish: an elf decides.
  2. Over 30 snow-coins → **stop and ask the human** to run, in their own terminal:
     `./post sign --child "<child>" --town "<town>" --gift "<toy>"`. Wait until they say it's done. You cannot sign.
  3. `./post slip stamp --child "<child>" --town "<town>" --gift "<toy>" --workshop <workshop>`.

Write the command's answer at the end of the desk note.
