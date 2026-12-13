mod common;

use chrono::{Local, TimeDelta};
use common::reindeer;
use sleigh_team::fitness::ReindeerFitness;
use sleigh_team::model::Flight;

#[test]
fn healthy_reindeer_can_fly() {
    assert!(ReindeerFitness.can_fly(&reindeer("Dasher", true, vec![])));
}

#[test]
fn sick_reindeer_cannot_fly() {
    assert!(!ReindeerFitness.can_fly(&reindeer("Comet", false, vec![])));
}

// TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
#[test]
fn reindeer_cannot_fly_after_10_hours() {
    // Given a reindeer that flew 10 hours
    let start = Local::now().naive_local() - TimeDelta::hours(12);
    let dasher = reindeer("Dasher", true, vec![Flight { start, end: start + TimeDelta::hours(10) }]);

    // Then it cannot fly
    assert!(!ReindeerFitness.can_fly(&dasher));
}
