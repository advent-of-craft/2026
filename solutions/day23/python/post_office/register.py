from pathlib import Path
from typing import TextIO

from post_office.model import Child
from post_office.names import same
from post_office.run_folder import RunFolder
from post_office.table import rows


class Register:
    def __init__(self, children: list[Child], run: RunFolder):
        self._children = children
        self._run = run

    @staticmethod
    def load(file: Path, run: RunFolder) -> "Register":
        return Register([Child(name, town, int(age), status) for name, town, age, status in rows(file)], run)

    def lookup(self, name: str, town: str | None, out: TextIO, err: TextIO) -> int:
        matches = self._find_all(name, town)
        if not matches:
            print(f"Not in the Register: {name}" + (f" ({town})" if town else ""), file=err)
            return 3
        if len(matches) > 1:
            towns = ", ".join(match.town for match in matches)
            print(f"Several children are called {name}: {towns}. Look up again with --town.", file=err)
            return 4
        child = matches[0]
        receipt = self._run.write_receipt(child)
        print(f"{child.name} ({child.town}, {child.age}): {child.status}", file=out)
        print(f"receipt: {self._run.relative(receipt)}", file=out)
        return 0

    def _find_all(self, name: str, town: str | None) -> list[Child]:
        return [c for c in self._children if same(c.name, name) and (town is None or same(c.town, town))]
