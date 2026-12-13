use chrono::{Local, TimeDelta};

use crate::model::Reindeer;

// Maximum number of flight hours allowed
const MAX_FLIGHT_HOURS: i64 = 8;

pub struct ReindeerFitness;

impl ReindeerFitness {
    pub fn can_fly(&self, reindeer: &Reindeer) -> bool {
        // Calculate the total flight hours in the last 24 hours
        // IMPROVE: StableBoard already takes a Clock. What if this rule used it too, instead of Local::now()? It could then be tested at a fixed time.
        let mut hours = 0;
        for flight in &reindeer.flights {
            // TOFIX: flight time is lost twice: num_hours() drops the minutes (7h50 + 0h50 counts 7), and a flight that started before the window counts zero, even its hours inside the last 24.
            if flight.start > Local::now().naive_local() - TimeDelta::hours(24) {
                hours += (flight.end - flight.start).num_hours();
            }
        }
        // Check if the reindeer is healthy and has not exceeded the max flight hours
        // TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
        reindeer.healthy && hours < MAX_FLIGHT_HOURS
    }
}
