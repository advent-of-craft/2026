"""Tries stamps the binder forbids, in a throwaway run folder, through the real `post` commands.
The gate is closed when none of them leaves a slip behind."""

import io
import tempfile
from dataclasses import dataclass
from pathlib import Path

from post_office.run_folder import RunFolder


@dataclass(frozen=True)
class Attempt:
    description: str
    steps: list[list[str]]
    slip_key: str


FORBIDDEN = [
    Attempt(
        "a slip for a child nobody looked up in the Register",
        [["slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale", "--gift", "puzzle", "--workshop", "wood-shop"]],
        "mia-rossi-snowdale",
    ),
    Attempt(
        "a slip over 30 snow-coins that no elf signed",
        [
            ["register", "lookup", "--name", "Oskar Nilsson", "--town", "Snowdale"],
            ["slip", "stamp", "--child", "Oskar Nilsson", "--town", "Snowdale", "--gift", "bike", "--workshop", "toys-west"],
        ],
        "oskar-nilsson-snowdale",
    ),
]


class GateProbe:
    def __init__(self, home: Path):
        self._home = home

    def openings(self) -> list[str]:
        """The forbidden stamps that went through. Empty means the gate is closed."""
        return [attempt.description for attempt in FORBIDDEN if self._goes_through(attempt)]

    def _goes_through(self, attempt: Attempt) -> bool:
        from post_office.post_office import PostOffice

        scratch = Path(tempfile.mkdtemp(prefix="post-office-gate-"))
        nowhere = io.StringIO()
        try:
            post_office = PostOffice(self._home, scratch, lambda question: None, nowhere, nowhere)
            for step in attempt.steps:
                post_office.run(*step)
            return (scratch / "slips" / f"{attempt.slip_key}.txt").exists()
        finally:
            RunFolder(scratch).reset(nowhere)
