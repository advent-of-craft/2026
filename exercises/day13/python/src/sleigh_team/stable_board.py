from collections.abc import Callable
from datetime import datetime

from sleigh_team.fitness import ReindeerFitness
from sleigh_team.model import Reindeer


class StableBoard:
    def __init__(self, fitness: ReindeerFitness, clock: Callable[[], datetime]):
        self._fitness = fitness
        self._clock = clock

    def render(self, stable: list[Reindeer]) -> str:
        board = f"Stable board, {self._clock():%Y-%m-%d %H:%M}\n"
        for reindeer in stable:
            board += f"{reindeer.name:<8} {'READY' if self._fitness.can_fly(reindeer) else 'GROUNDED'}\n"
        return board
