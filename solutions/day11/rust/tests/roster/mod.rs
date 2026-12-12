#![allow(dead_code)]

use elf_payroll::elf::Elf;
use elf_payroll::week::Week;

pub fn peak_week() -> Week {
    Week::starting(2026, 12, 7)
}

pub fn christmas_week() -> Week {
    Week::starting(2026, 12, 21)
}

pub fn pip() -> Elf {
    Elf::new("e01", "Pip", 12.00, 38.0, 14.0, false, false)
}

pub fn tinsel() -> Elf {
    Elf::new("e02", "Tinsel", 14.50, 40.0, 12.0, false, true)
}

pub fn jingle() -> Elf {
    Elf::new("e03", "Jingle", 11.00, 46.0, 11.0, false, false)
}

pub fn holly() -> Elf {
    Elf::new("e04", "Holly", 13.00, 36.0, 15.0, true, false)
}

pub fn sprout() -> Elf {
    Elf::new("e05", "Sprout", 12.50, 44.0, 10.0, true, true)
}

pub fn bramble() -> Elf {
    Elf::new("e06", "Bramble", 15.00, 52.0, 9.0, false, false)
}

pub fn nutmeg() -> Elf {
    Elf::new("e07", "Nutmeg", 12.00, 50.0, 12.0, true, true)
}

pub fn day_elves() -> Vec<Elf> {
    vec![pip(), tinsel(), jingle(), bramble()]
}

pub fn night_elves() -> Vec<Elf> {
    vec![holly(), sprout(), nutmeg()]
}

pub fn heavy_timesheets() -> Vec<Elf> {
    vec![bramble(), nutmeg()]
}

pub fn on_call_elves() -> Vec<Elf> {
    vec![tinsel(), sprout(), nutmeg()]
}
