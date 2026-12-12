package christmastown.sleighteam

import java.time.LocalDateTime

case class Flight(start: LocalDateTime, end: LocalDateTime)

case class Reindeer(name: String, healthy: Boolean, flights: List[Flight] = Nil)
