from datetime import datetime, timedelta

from sleigh_team.fitness import ReindeerFitness
from sleigh_team.model import Flight, Reindeer

fitness = ReindeerFitness()


def test_healthy_reindeer_can_fly():
    assert fitness.can_fly(Reindeer("Dasher", True))


def test_sick_reindeer_cannot_fly():
    assert not fitness.can_fly(Reindeer("Comet", False))


# TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
def test_reindeer_cannot_fly_after_10_hours():
    # Given a reindeer that flew 10 hours
    start = datetime.now() - timedelta(hours=12)
    dasher = Reindeer("Dasher", True, [Flight(start, start + timedelta(hours=10))])

    # Then it cannot fly
    assert not fitness.can_fly(dasher)
