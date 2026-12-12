use crate::week::Week;

#[derive(Debug, Clone, PartialEq)]
pub struct Pay {
    pub elf_id: String,
    pub week: Week,
    pub amount: f64,
    pub kind: &'static str,
}
