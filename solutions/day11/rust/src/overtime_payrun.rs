use crate::elf::Elf;
use crate::pay::Pay;
use crate::payrun::Payrun;
use crate::week::Week;
use crate::{contract, on_call_pay};

const DAY_ON_CALL_MULTIPLIER: f64 = 2.0;
const NIGHT_ON_CALL_MULTIPLIER: f64 = 3.0;
const DAY_MULTIPLIER: f64 = 1.5;
const NIGHT_MULTIPLIER: f64 = 2.0;

/// Pays the timesheets that the regular runs refuse because they are above the weekly cap.
#[derive(Default)]
pub struct OvertimePayrun;

impl Payrun for OvertimePayrun {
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

        let multiplier = if elf.works_nights {
            NIGHT_MULTIPLIER
        } else {
            DAY_MULTIPLIER
        };
        let rate = elf.base_rate * multiplier;
        let amount = elf.logged_hours * rate;
        Ok(Pay {
            elf_id: elf.id.clone(),
            week: *week,
            amount: (amount * 100.0).round() / 100.0,
            kind: "OT",
        })
    }
}
