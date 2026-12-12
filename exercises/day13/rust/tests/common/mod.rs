#![allow(dead_code)]

use sleigh_team::model::{Flight, Reindeer};

pub fn reindeer(name: &str, healthy: bool, flights: Vec<Flight>) -> Reindeer {
    Reindeer { name: name.to_string(), healthy, flights }
}

pub fn healthy_stable(size: usize) -> Vec<Reindeer> {
    (1..=size).map(|i| reindeer(&format!("Reindeer {i}"), true, vec![])).collect()
}
