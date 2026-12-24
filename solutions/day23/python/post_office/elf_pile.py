from typing import TextIO

from post_office.names import key
from post_office.run_folder import RunFolder


class ElfPile:
    def __init__(self, run: RunFolder):
        self._run = run

    def put(self, child: str, town: str, reason: str, out: TextIO) -> int:
        self._run.write(self._run.elf_pile, key(child, town), f"child={child}\ntown={town}\nreason={reason}\n")
        print(f'On the "for an elf" pile: {child} ({town})', file=out)
        return 0
