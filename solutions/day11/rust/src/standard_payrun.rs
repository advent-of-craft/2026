use crate::elf::Elf;
use crate::pay::Pay;
use crate::payrun::Payrun;
use crate::week::Week;
use crate::{contract, on_call_pay, weekly_cap};

const HOURS_PER_WEEK: f64 = 40.0;
const ON_CALL_MULTIPLIER: f64 = 2.0;

/// Regular weekly run for the day-shift elves.
#[derive(Default)]
pub struct StandardPayrun;

impl Payrun for StandardPayrun {
    fn pay(&self, elf: &Elf, week: &Week) -> Result<Pay, String> {
        contract::check(elf)?;

        if on_call_pay::can_apply_to(elf, week)? {
            let amount = elf.logged_hours * elf.base_rate * ON_CALL_MULTIPLIER;
            return Ok(Pay {
                elf_id: elf.id.clone(),
                week: *week,
                amount: (amount * 100.0).round() / 100.0,
                kind: "ON-CALL",
            });
        }

        weekly_cap::check(elf)?;

        let hours = elf.logged_hours.min(HOURS_PER_WEEK);
        let amount = hours * elf.base_rate;
        Ok(Pay {
            elf_id: elf.id.clone(),
            week: *week,
            amount: (amount * 100.0).round() / 100.0,
            kind: "REG",
        })
    }
}
