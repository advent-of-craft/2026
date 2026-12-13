from datetime import datetime, timedelta

from sleigh_team.model import Reindeer

# Maximum number of flight hours allowed
MAX_FLIGHT_HOURS = 8


class ReindeerFitness:
    def can_fly(self, reindeer: Reindeer) -> bool:
        # Calculate the total flight hours in the last 24 hours
        # IMPROVE: StableBoard already takes a clock. What if this rule used it too, instead of datetime.now()? It could then be tested at a fixed time.
        hours = 0
        for flight in reindeer.flights:
            # TOFIX: flight time is lost twice: .seconds // 3600 drops the minutes (7h50 + 0h50 counts 7) and the days, and a flight that started before the window counts zero, even its hours inside the last 24.
            if flight.start > datetime.now() - timedelta(hours=24):
                hours += (flight.end - flight.start).seconds // 3600
        # Check if the reindeer is healthy and has not exceeded the max flight hours
        # TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
        return reindeer.healthy and hours < MAX_FLIGHT_HOURS
