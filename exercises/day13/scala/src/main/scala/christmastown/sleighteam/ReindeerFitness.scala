package christmastown.sleighteam

import java.time.{Duration, LocalDateTime}

class ReindeerFitness:
  private val MaxFlightHours = 8

  def canFly(reindeer: Reindeer): Boolean =
    var hours = 0L
    for flight <- reindeer.flights do
      if flight.start.isAfter(LocalDateTime.now().minusHours(24)) then
        hours += Duration.between(flight.start, flight.end).toHours
    reindeer.healthy && hours < MaxFlightHours
