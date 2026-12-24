from dataclasses import dataclass

from post_office.names import same


@dataclass(frozen=True)
class Child:
    name: str
    town: str
    age: int
    status: str

    @property
    def naughty(self) -> bool:
        return self.status == "naughty"


@dataclass(frozen=True)
class Toy:
    name: str
    price: int
    from_age: int

    @property
    def coal(self) -> bool:
        return self.name == "coal"


@dataclass(frozen=True)
class Workshop:
    name: str
    builds: list[str]
    free_slots: int

    def can_build(self, toy: str) -> bool:
        return any(same(built, toy) for built in self.builds)
