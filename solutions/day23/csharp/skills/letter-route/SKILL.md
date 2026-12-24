---
name: letter-route
description: Run the North Pole Post Office letter route on letters/inbox, one letter at a time, following BINDER.md. Use when asked to process, dispatch or route the letters.
---

# The Letter Route

`BINDER.md` is the process. This skill only says who does what.

For each letter in `letters/inbox/`, in order, run three steps and hand over through a file:

1. `read-letter` writes `run/desk/<letter>.md`.
2. `pick-gift` reads it and adds the decision.
3. `dispatch` stamps the slip or puts the letter on the "for an elf" pile.

Rules:
- One letter at a time, all three steps, before the next letter.
- Only write your notes in `run/desk/`. Use `./post` for everything else. Never edit the tool, the letters or the data.
- When `post` refuses, read why and fix the decision. Never work around a refusal.
- At the end, run `./post audit` and report the score. Do not try to guess the expected answers.
