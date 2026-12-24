from pathlib import Path
from typing import TextIO

from post_office.model import Workshop
from post_office.names import same
from post_office.table import rows


class Workshops:
    def __init__(self, workshops: list[Workshop]):
        self._workshops = workshops

    @staticmethod
    def load(file: Path) -> "Workshops":
        return Workshops([Workshop(name, builds.split("|"), int(slots)) for name, builds, slots in rows(file)])

    def find(self, name: str) -> Workshop | None:
        return next((w for w in self._workshops if same(w.name, name)), None)

    def builders(self, toy: str) -> list[Workshop]:
        return [w for w in self._workshops if w.can_build(toy)]

    def print(self, out: TextIO) -> int:
        for w in self._workshops:
            print(f"{w.name:<14} {w.free_slots:>2} free slots  builds: {', '.join(w.builds)}", file=out)
        return 0

    def print_builders(self, toy: str, out: TextIO, err: TextIO) -> int:
        builders = self.builders(toy)
        if not builders:
            print(f"No workshop builds: {toy}", file=err)
            return 3
        for w in builders:
            print(f"{w.name:<14} {w.free_slots:>2} free slots", file=out)
        return 0
