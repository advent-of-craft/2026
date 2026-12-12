from dataclasses import dataclass
from datetime import date, timedelta


@dataclass(frozen=True)
class Week:
    start: date

    def includes(self, day: date) -> bool:
        return self.start <= day < self.start + timedelta(days=7)

    def has_christmas_eve(self) -> bool:
        return self.includes(date(self.start.year, 12, 24))

    def __str__(self) -> str:
        return f"week of {self.start.isoformat()}"
