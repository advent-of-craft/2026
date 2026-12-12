use crate::elf::Elf;

pub const HOURS: f64 = 48.0;

pub fn check(elf: &Elf) -> Result<(), String> {
    if elf.logged_hours > HOURS {
        return Err(format!("Timesheet above weekly cap for {}", elf.id));
    }
    Ok(())
}
