use chrono::NaiveDateTime;

#[derive(Debug, Clone, PartialEq)]
pub struct Flight {
    pub start: NaiveDateTime,
    pub end: NaiveDateTime,
}

#[derive(Debug, Clone, PartialEq)]
pub struct Reindeer {
    pub name: String,
    pub healthy: bool,
    pub flights: Vec<Flight>,
}
