from datetime import datetime

from sleigh_team.fitness import ReindeerFitness
from sleigh_team.model import Reindeer
from sleigh_team.stable_board import StableBoard

board = StableBoard(ReindeerFitness(), lambda: datetime(2026, 12, 13, 18, 0))


def test_shows_who_is_ready_and_who_is_grounded():
    stable = [Reindeer("Dasher", True), Reindeer("Comet", False)]

    assert board.render(stable) == (
        "Stable board, 2026-12-13 18:00\n"
        "Dasher   READY\n"
        "Comet    GROUNDED\n"
    )
