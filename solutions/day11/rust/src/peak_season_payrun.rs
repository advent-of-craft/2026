use crate::elf::Elf;
use crate::pay::Pay;
use crate::payrun::Payrun;
use crate::week::Week;
use crate::{contract, on_call_pay, weekly_cap};

const HOURS_PER_WEEK: f64 = 48.0;
const DAY_ON_CALL_MULTIPLIER: f64 = 2.0;
const NIGHT_ON_CALL_MULTIPLIER: f64 = 3.0;
const SEASONAL_BONUS: f64 = 1.1;
const NIGHT_DIFFERENTIAL: f64 = 0.8;

/// Weekly run during the peak season (November and December).
#[derive(Default)]
pub struct PeakSeasonPayrun;

impl Payrun for PeakSeasonPayrun {
    fn pay(&self, elf: &Elf, week: &Week) -> Result<Pay, String> {
        contract::check(elf)?;

        if on_call_pay::can_apply_to(elf, week)? {
            let multiplier = if elf.works_nights {
                NIGHT_ON_CALL_MULTIPLIER
            } else {
                DAY_ON_CALL_MULTIPLIER
            };
            let amount = elf.logged_hours * elf.base_rate * multiplier;
            return Ok(Pay {
                elf_id: elf.id.clone(),
                week: *week,
                amount: (amount * 100.0).round() / 100.0,
                kind: "ON-CALL",
            });
        }

        weekly_cap::check(elf)?;

        let hours = elf.logged_hours.min(HOURS_PER_WEEK);
        let mut rate = elf.base_rate * SEASONAL_BONUS;
        if elf.works_nights {
            rate += NIGHT_DIFFERENTIAL;
        }
        let amount = hours * rate;
        Ok(Pay {
            elf_id: elf.id.clone(),
            week: *week,
            amount: (amount * 100.0).round() / 100.0,
            kind: "REG",
        })
    }
}
