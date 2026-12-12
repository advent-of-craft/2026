from sleigh_team.model import Reindeer


class ReindeerFitness:
    def can_fly(self, r: Reindeer) -> bool:
        return r.healthy
