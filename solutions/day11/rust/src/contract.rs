use crate::elf::Elf;

pub fn check(elf: &Elf) -> Result<(), String> {
    if elf.base_rate <= 0.0 {
        return Err(format!("No valid contract for {}", elf.id));
    }
    Ok(())
}
