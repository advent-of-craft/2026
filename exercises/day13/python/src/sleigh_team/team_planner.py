from sleigh_team.model import Reindeer

TEAM_SIZE = 9


class TeamPlanner:
    def harness(self, stable: list[Reindeer]) -> list[Reindeer]:
        # TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls can_fly: Dasher is still harnessed tonight.
        team = [reindeer for reindeer in stable if reindeer.healthy][:TEAM_SIZE]
        if len(team) < TEAM_SIZE:
            raise RuntimeError(f"Not enough reindeer to harness: {len(team)} of {TEAM_SIZE}")
        return team
