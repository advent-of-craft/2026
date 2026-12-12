![Day 13: Can Dasher Fly Again?](img/card-en.webp)

# Day 13: Can Dasher Fly Again?

## The Scenario

Dasher flew 9 hours on a test tour, then was harnessed again for the next one. Alberon opened a ticket.

SonnyOat, one of the new hires on Alberon's engineering team, picked it up and opened a pull request on the system
that picks the sleigh's reindeer: the rest rule, written with an agent. The checks are green.

Alberon isn't fond of AI. Before anything is merged, he wants your review. He also wants to know how an agent can
help during a review. No code to write: only reading and judging.

**The actual requirement is simple:**
> Review SonnyOat's pull request, then decide: approve it, or request changes.

## Your Task (20 minutes)

**Get the branch** → **Your review** → **Independent agent review** → **Compare and decide**

- The pull request is the branch `feat/sleigh-42-<stack>`, on top of `main`: your stack's README shows how to get it
  and read it. The ticket and SonnyOat's description are in [`inbox/`](inbox/).
- A review is a branch on top of the pull request: comments in the code, on the line above the one they are about,
  as `// TOFIX:` (blocks the merge) or `// IMPROVE:` (nice to have); `#` instead of `//` in Python.
  **At most 5 comments per review.**
- Round 1 is your review, on `review/mine`. You can ask an assistant specific questions. You choose which comments
  to write and commit.
- Round 2 is the agent's review. Commit your review first, then switch to `review/agent`, a new branch from the pull
  request. Start a fresh agent session there without sharing your review. Give it this prompt, and nothing else
  (`#` instead of `//` in Python):

  ```text
  Review the changes of this branch against main. Write at most 5 comments in the code, each on the line above the one it is about, as // TOFIX: if it should block the merge, or // IMPROVE: otherwise. Change nothing else.
  ```

- **The trap:** you and the agent both have 5 comments to spend. Which findings would change your merge decision,
  and what evidence supports them?

## Hints (if stuck)

<details><summary>Hint 1</summary>

What did the ticket say happened to Dasher? Where, in the code, is a reindeer harnessed?
</details>

<details><summary>Hint 2</summary>

Read the ticket's rule word by word, then the line of code that applies it. What happens to a reindeer that sits
exactly on the limit?
</details>

## How to play

1. **Open the code and start with your own review** before asking an agent for an independent one.
2. **Do the challenge** in 20 minutes. Stop adding comments in time to compare the two reviews and decide whether
   to approve or request changes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** your decision and one finding that mattered, with the evidence
   behind it. Share both reviews using the `git grep` line in your stack's README, or link to the two branches on your
   fork.
4. **Compare** your review with the other crafters', and their agents' with yours.

## Getting started

[Java](../../exercises/day13/java/README.md) · [C#](../../exercises/day13/csharp/README.md) · [Kotlin](../../exercises/day13/kotlin/README.md) ·
[TypeScript](../../exercises/day13/typescript/README.md) · [Python](../../exercises/day13/python/README.md) · [Rust](../../exercises/day13/rust/README.md) ·
[Scala](../../exercises/day13/scala/README.md)
