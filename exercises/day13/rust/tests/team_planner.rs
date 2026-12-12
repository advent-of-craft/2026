mod common;

use common::{healthy_stable, reindeer};
use sleigh_team::team_planner::TeamPlanner;

#[test]
fn harnesses_nine_reindeer() {
    assert_eq!(TeamPlanner.harness(&healthy_stable(10)).unwrap().len(), 9);
}

#[test]
fn leaves_a_sick_reindeer_in_the_stable() {
    let comet = reindeer("Comet", false, vec![]);
    let mut stable = vec![comet.clone()];
    stable.extend(healthy_stable(9));
    let team = TeamPlanner.harness(&stable).unwrap();

    assert!(!team.contains(&comet));
    assert_eq!(team.len(), 9);
}

#[test]
fn refuses_to_leave_with_fewer_than_nine() {
    assert!(TeamPlanner.harness(&healthy_stable(8)).is_err());
}
