from dataclasses import dataclass

from post_office.model import Child, Toy, Workshop
from post_office.names import key

BUDGET = 40
SIGNATURE_THRESHOLD = 30


@dataclass(frozen=True)
class Slip:
    child: Child
    toy: Toy
    workshop: Workshop

    @property
    def key(self) -> str:
        return key(self.child.name, self.child.town)

    @property
    def needs_a_signature(self) -> bool:
        return self.toy.price > SIGNATURE_THRESHOLD

    def refusal(self) -> str | None:
        return (
            self._naughty_gets_only_coal()
            or self._nice_never_gets_coal()
            or self._within_budget()
            or self._old_enough()
            or self._workshop_builds_it()
            or self._workshop_has_a_free_slot()
        )

    def _naughty_gets_only_coal(self) -> str | None:
        if self.child.naughty and not self.toy.coal:
            return f"the Register says {self.child.name} is naughty: coal, no discussion."
        return None

    def _nice_never_gets_coal(self) -> str | None:
        if not self.child.naughty and self.toy.coal:
            return f"the Register says {self.child.name} is nice: coal is for naughty children only."
        return None

    def _within_budget(self) -> str | None:
        if self.toy.price > BUDGET:
            return f"{self.toy.name} costs {self.toy.price} snow-coins, over the {BUDGET} snow-coin budget."
        return None

    def _old_enough(self) -> str | None:
        if self.child.age < self.toy.from_age:
            return f"{self.toy.name} is from age {self.toy.from_age}, the Register says {self.child.name} is {self.child.age}."
        return None

    def _workshop_builds_it(self) -> str | None:
        if not self.workshop.can_build(self.toy.name):
            return f"{self.workshop.name} does not build {self.toy.name}."
        return None

    def _workshop_has_a_free_slot(self) -> str | None:
        if self.workshop.free_slots == 0:
            return f"{self.workshop.name} has no free slot."
        return None
