package christmastown.sleighteam

object TeamPlanner:
  val TeamSize = 9

class TeamPlanner:
  import TeamPlanner.TeamSize

  def harness(stable: List[Reindeer]): List[Reindeer] =
    val team = stable
      .filter(_.healthy)
      .take(TeamSize)
    if team.size < TeamSize then
      throw IllegalStateException(s"Not enough reindeer to harness: ${team.size} of $TeamSize")
    team
