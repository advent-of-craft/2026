package christmastown.sleighteam

import java.time.format.DateTimeFormatter
import java.time.{Clock, LocalDateTime}

class StableBoard(fitness: ReindeerFitness, clock: Clock):
  private val stamp = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

  def print(stable: List[Reindeer]): String =
    val header = s"Stable board, ${LocalDateTime.now(clock).format(stamp)}\n"
    header + stable.map { reindeer =>
      val status = if fitness.canFly(reindeer) then "READY" else "GROUNDED"
      f"${reindeer.name}%-8s $status\n"
    }.mkString
