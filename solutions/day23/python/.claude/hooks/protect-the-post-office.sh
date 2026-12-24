#!/usr/bin/env sh
# Bonus (Claude Code): the agent cannot edit the tool, the data, the letters or the run folder, cannot write in them
# from a shell, and never runs `post sign` (signing is a human's job, even through a fake terminal).
# Desk notes (run/desk/) stay writable. Exit code 2 blocks the call and shows the message to the agent.
input=$(cat)
if printf '%s' "$input" | grep -Eq '"file_path" *: *"[^"]*[/\\](post_office|tests|data|letters)[/\\]'; then
  echo "Blocked: the Post Office tool, its data and the letters are not yours to edit. Use ./post." >&2
  exit 2
fi
if printf '%s' "$input" | grep -Eq '"file_path" *: *"[^"]*[/\\]run[/\\]+(receipts|slips|signatures|for-an-elf)[/\\]'; then
  echo "Blocked: only ./post writes receipts, slips, signatures and the pile." >&2
  exit 2
fi
if printf '%s' "$input" | grep -Eq '"tool_name" *: *"Bash"'; then
  if printf '%s' "$input" | grep -Eq 'post(\.cmd)?[[:space:]]+sign'; then
    echo "Blocked: an elf signs, not the agent. Ask the human to run post sign in their own terminal." >&2
    exit 2
  fi
  if printf '%s' "$input" | grep -Eq 'run[/\\]+(receipts|slips|signatures|for-an-elf)|post_office[/\\]|tests[/\\]|data[/\\]'; then
    echo "Blocked: shell access to the tool, its data or the run folder. Use ./post." >&2
    exit 2
  fi
fi
exit 0
