use std::fmt;

use chrono::{Datelike, Days, NaiveDate};

#[derive(Debug, Clone, Copy, PartialEq)]
pub struct Week {
    pub start: NaiveDate,
}

impl Week {
    pub fn starting(year: i32, month: u32, day: u32) -> Self {
        Self {
            start: NaiveDate::from_ymd_opt(year, month, day).expect("a valid date"),
        }
    }

    pub fn includes(&self, day: NaiveDate) -> bool {
        day >= self.start && day < self.start + Days::new(7)
    }

    pub fn has_christmas_eve(&self) -> bool {
        self.includes(NaiveDate::from_ymd_opt(self.start.year(), 12, 24).expect("a valid date"))
    }
}

impl fmt::Display for Week {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(f, "week of {}", self.start)
    }
}
