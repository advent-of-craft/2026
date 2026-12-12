mod common;

use common::reindeer;
use sleigh_team::fitness::ReindeerFitness;

#[test]
fn healthy_reindeer_can_fly() {
    assert!(ReindeerFitness.can_fly(&reindeer("Dasher", true, vec![])));
}

#[test]
fn sick_reindeer_cannot_fly() {
    assert!(!ReindeerFitness.can_fly(&reindeer("Comet", false, vec![])));
}
