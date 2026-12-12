//! Pay regime of the elves on call during Christmas Eve week, whichever run would normally pay them.

use crate::elf::Elf;
use crate::week::Week;

const MINIMUM_REST_HOURS: f64 = 11.0;

pub fn can_apply_to(elf: &Elf, week: &Week) -> Result<bool, String> {
    if !(elf.on_call && week.has_christmas_eve()) {
        return Ok(false);
    }
    if elf.rest_hours < MINIMUM_REST_HOURS {
        return Err(format!("Not enough rest for {}", elf.id));
    }
    Ok(true)
}
