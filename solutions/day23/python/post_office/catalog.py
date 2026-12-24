from pathlib import Path
from typing import TextIO

from post_office.model import Toy
from post_office.names import same
from post_office.table import rows


class Catalog:
    def __init__(self, toys: list[Toy]):
        self._toys = toys

    @staticmethod
    def load(file: Path) -> "Catalog":
        return Catalog([Toy(name, int(price), int(from_age)) for name, price, from_age in rows(file)])

    def find(self, name: str) -> Toy | None:
        return next((toy for toy in self._toys if same(toy.name, name)), None)

    def canonical(self, name: str) -> str:
        toy = self.find(name)
        return toy.name if toy else name.strip().lower()

    def print(self, out: TextIO) -> int:
        print(f"{'toy':<16} {'price':>6}  from age", file=out)
        for toy in self._toys:
            print(f"{toy.name:<16} {toy.price:>6}  {toy.from_age}", file=out)
        return 0
