import shutil
from pathlib import Path
from typing import TextIO

from post_office.model import Child
from post_office.names import key


class RunFolder:
    def __init__(self, root: Path):
        self._root = root

    @property
    def receipts(self) -> Path:
        return self._root / "receipts"

    @property
    def slips(self) -> Path:
        return self._root / "slips"

    @property
    def signatures(self) -> Path:
        return self._root / "signatures"

    @property
    def elf_pile(self) -> Path:
        return self._root / "for-an-elf"

    def write_receipt(self, child: Child) -> Path:
        return self.write(
            self.receipts,
            key(child.name, child.town),
            f"name={child.name}\ntown={child.town}\nage={child.age}\nstatus={child.status}\n",
        )

    def write(self, folder: Path, name: str, content: str) -> Path:
        folder.mkdir(parents=True, exist_ok=True)
        file = folder / f"{name}.txt"
        file.write_text(content, encoding="utf-8", newline="\n")
        return file

    def read(self, folder: Path, name: str) -> dict[str, str] | None:
        file = folder / f"{name}.txt"
        if not file.exists():
            return None
        record: dict[str, str] = {}
        for line in file.read_text(encoding="utf-8").splitlines():
            if "=" in line and not line.startswith("#"):
                field, value = line.split("=", 1)
                record[field.strip()] = value.strip()
        return record

    def keys(self, folder: Path) -> list[str]:
        if not folder.is_dir():
            return []
        return sorted(file.stem for file in folder.glob("*.txt"))

    def relative(self, file: Path) -> str:
        return f"{self._root.name}/{file.relative_to(self._root).as_posix()}"

    def reset(self, out: TextIO) -> int:
        shutil.rmtree(self._root, ignore_errors=True)
        print("Run folder emptied. Fresh morning at the Post Office.", file=out)
        return 0
