from dataclasses import dataclass, field
from datetime import datetime


@dataclass(frozen=True)
class Flight:
    start: datetime
    end: datetime


@dataclass(frozen=True)
class Reindeer:
    name: str
    healthy: bool
    flights: list[Flight] = field(default_factory=list)
