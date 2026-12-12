from datetime import datetime, timedelta

from sleigh_team.model import Reindeer

MAX_FLIGHT_HOURS = 8


class ReindeerFitness:
    def can_fly(self, reindeer: Reindeer) -> bool:
        hours = 0
        for flight in reindeer.flights:
            if flight.start > datetime.now() - timedelta(hours=24):
                hours += (flight.end - flight.start).seconds // 3600
        return reindeer.healthy and hours < MAX_FLIGHT_HOURS
