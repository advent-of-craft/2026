from sleigh_team.fitness import ReindeerFitness
from sleigh_team.model import Reindeer

fitness = ReindeerFitness()


def test_healthy_reindeer_can_fly():
    assert fitness.can_fly(Reindeer("Dasher", True))


def test_sick_reindeer_cannot_fly():
    assert not fitness.can_fly(Reindeer("Comet", False))
