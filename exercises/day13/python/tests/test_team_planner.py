import pytest

from sleigh_team.model import Reindeer
from sleigh_team.team_planner import TeamPlanner

planner = TeamPlanner()


def healthy_stable(size: int) -> list[Reindeer]:
    return [Reindeer(f"Reindeer {i}", True) for i in range(1, size + 1)]


def test_harnesses_nine_reindeer():
    assert len(planner.harness(healthy_stable(10))) == 9


def test_leaves_a_sick_reindeer_in_the_stable():
    comet = Reindeer("Comet", False)
    team = planner.harness([comet, *healthy_stable(9)])

    assert comet not in team
    assert len(team) == 9


def test_refuses_to_leave_with_fewer_than_nine():
    with pytest.raises(RuntimeError):
        planner.harness(healthy_stable(8))
