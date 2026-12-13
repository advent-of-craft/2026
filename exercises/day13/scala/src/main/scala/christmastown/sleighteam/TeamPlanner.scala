package christmastown.sleighteam

object TeamPlanner:
  val TeamSize = 9

class TeamPlanner:
  import TeamPlanner.TeamSize

  def harness(stable: List[Reindeer]): List[Reindeer] =
    val team = stable
      // TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls canFly: Dasher is still harnessed tonight.
      .filter(_.healthy)
      .take(TeamSize)
    if team.size < TeamSize then
      throw IllegalStateException(s"Not enough reindeer to harness: ${team.size} of $TeamSize")
    team
