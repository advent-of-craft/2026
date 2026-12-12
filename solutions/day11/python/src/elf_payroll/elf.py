from dataclasses import dataclass


@dataclass(frozen=True)
class Elf:
    id: str
    name: str
    base_rate: float
    logged_hours: float
    rest_hours: float
    works_nights: bool
    on_call: bool
