from datetime import datetime, timedelta

from sleigh_team.model import Reindeer

# Maximum number of flight hours allowed
MAX_FLIGHT_HOURS = 8


class ReindeerFitness:
    def can_fly(self, reindeer: Reindeer) -> bool:
        # Calculate the total flight hours in the last 24 hours
        hours = 0
        for flight in reindeer.flights:
            if flight.start > datetime.now() - timedelta(hours=24):
                hours += (flight.end - flight.start).seconds // 3600
        # Check if the reindeer is healthy and has not exceeded the max flight hours
        return reindeer.healthy and hours < MAX_FLIGHT_HOURS
