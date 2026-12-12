mod common;

use chrono::{NaiveDate, NaiveDateTime};
use common::reindeer;
use sleigh_team::clock::Clock;
use sleigh_team::fitness::ReindeerFitness;
use sleigh_team::stable_board::StableBoard;

struct FixedClock(NaiveDateTime);

impl Clock for FixedClock {
    fn now(&self) -> NaiveDateTime {
        self.0
    }
}

#[test]
fn shows_who_is_ready_and_who_is_grounded() {
    let now = NaiveDate::from_ymd_opt(2026, 12, 13).unwrap().and_hms_opt(18, 0, 0).unwrap();
    let board = StableBoard::new(ReindeerFitness, FixedClock(now));
    let stable = [reindeer("Dasher", true, vec![]), reindeer("Comet", false, vec![])];

    assert_eq!(
        board.print(&stable),
        "Stable board, 2026-12-13 18:00\n\
         Dasher   READY\n\
         Comet    GROUNDED\n"
    );
}
