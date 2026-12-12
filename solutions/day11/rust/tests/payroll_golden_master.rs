mod roster;

use std::fs;
use std::path::PathBuf;

use elf_payroll::elf::Elf;
use elf_payroll::night_shift_payrun::NightShiftPayrun;
use elf_payroll::overtime_payrun::OvertimePayrun;
use elf_payroll::payrun::Payrun;
use elf_payroll::peak_season_payrun::PeakSeasonPayrun;
use elf_payroll::standard_payrun::StandardPayrun;
use elf_payroll::week::Week;
use roster::{christmas_week, day_elves, heavy_timesheets, night_elves, peak_week};

#[test]
fn payruns_keep_paying_the_same_way() {
    verify("payroll", &all_runs(&peak_week()));
}

#[test]
fn christmas_eve_week() {
    verify("christmas-week", &all_runs(&christmas_week()));
}

fn all_runs(week: &Week) -> String {
    let mut out = String::new();
    section(&mut out, "standard", &StandardPayrun, &day_elves(), week);
    section(&mut out, "night shift", &NightShiftPayrun, &night_elves(), week);
    section(&mut out, "peak season", &PeakSeasonPayrun, &day_elves(), week);
    section(&mut out, "peak season, night elves", &PeakSeasonPayrun, &night_elves(), week);
    section(&mut out, "overtime", &OvertimePayrun, &heavy_timesheets(), week);
    out
}

fn section(out: &mut String, title: &str, payrun: &dyn Payrun, elves: &[Elf], week: &Week) {
    out.push_str(&format!("# {title}\n"));
    for elf in elves {
        out.push_str(&format!("{} {}\n", elf.id, render(payrun, elf, week)));
    }
}

fn render(payrun: &dyn Payrun, elf: &Elf, week: &Week) -> String {
    match payrun.pay(elf, week) {
        Ok(pay) => format!("{} {:.2}", pay.kind, pay.amount),
        Err(refused) => format!("REFUSED {refused}"),
    }
}

fn verify(name: &str, actual: &str) {
    let dir = PathBuf::from(env!("CARGO_MANIFEST_DIR")).join("tests");
    let approved_file = dir.join(format!("{name}.approved.txt"));
    let received_file = dir.join(format!("{name}.received.txt"));
    if !approved_file.exists() {
        fs::write(&received_file, actual).unwrap();
        panic!(
            "No approved file yet. Review {} and rename it to {}",
            received_file.display(),
            approved_file.display()
        );
    }
    let approved = fs::read_to_string(&approved_file).unwrap().replace("\r\n", "\n");
    if approved != actual {
        fs::write(&received_file, actual).unwrap();
    } else {
        let _ = fs::remove_file(&received_file);
    }
    assert_eq!(approved, actual);
}
