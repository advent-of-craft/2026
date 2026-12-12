package christmastown.sleighteam

import java.time.{Duration, LocalDateTime}

class ReindeerFitness:
  // Maximum number of flight hours allowed
  private val MaxFlightHours = 8

  def canFly(reindeer: Reindeer): Boolean =
    // Calculate the total flight hours in the last 24 hours
    var hours = 0L
    for flight <- reindeer.flights do
      if flight.start.isAfter(LocalDateTime.now().minusHours(24)) then
        hours += Duration.between(flight.start, flight.end).toHours
    // Check if the reindeer is healthy and has not exceeded the max flight hours
    reindeer.healthy && hours < MaxFlightHours
