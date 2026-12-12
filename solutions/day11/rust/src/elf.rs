#[derive(Debug, Clone, PartialEq)]
pub struct Elf {
    pub id: String,
    pub name: String,
    pub base_rate: f64,
    pub logged_hours: f64,
    pub rest_hours: f64,
    pub works_nights: bool,
    pub on_call: bool,
}

impl Elf {
    pub fn new(
        id: &str,
        name: &str,
        base_rate: f64,
        logged_hours: f64,
        rest_hours: f64,
        works_nights: bool,
        on_call: bool,
    ) -> Self {
        Self {
            id: id.to_string(),
            name: name.to_string(),
            base_rate,
            logged_hours,
            rest_hours,
            works_nights,
            on_call,
        }
    }
}
