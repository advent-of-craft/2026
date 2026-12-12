use chrono::{Local, TimeDelta};

use crate::model::Reindeer;

const MAX_FLIGHT_HOURS: i64 = 8;

pub struct ReindeerFitness;

impl ReindeerFitness {
    pub fn can_fly(&self, reindeer: &Reindeer) -> bool {
        let mut hours = 0;
        for flight in &reindeer.flights {
            if flight.start > Local::now().naive_local() - TimeDelta::hours(24) {
                hours += (flight.end - flight.start).num_hours();
            }
        }
        reindeer.healthy && hours < MAX_FLIGHT_HOURS
    }
}
