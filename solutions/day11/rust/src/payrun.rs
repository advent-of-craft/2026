use crate::elf::Elf;
use crate::pay::Pay;
use crate::week::Week;

pub trait Payrun {
    fn pay(&self, elf: &Elf, week: &Week) -> Result<Pay, String>;
}
