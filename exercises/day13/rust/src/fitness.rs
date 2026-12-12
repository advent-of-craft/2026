use crate::model::Reindeer;

pub struct ReindeerFitness;

impl ReindeerFitness {
    pub fn can_fly(&self, r: &Reindeer) -> bool {
        r.healthy
    }
}
