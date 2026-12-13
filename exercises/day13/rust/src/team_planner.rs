use crate::model::Reindeer;

pub const TEAM_SIZE: usize = 9;

pub struct TeamPlanner;

impl TeamPlanner {
    pub fn harness(&self, stable: &[Reindeer]) -> Result<Vec<Reindeer>, String> {
        let team: Vec<Reindeer> = stable
            .iter()
            // TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls can_fly: Dasher is still harnessed tonight.
            .filter(|reindeer| reindeer.healthy)
            .take(TEAM_SIZE)
            .cloned()
            .collect();
        if team.len() < TEAM_SIZE {
            return Err(format!("Not enough reindeer to harness: {} of {}", team.len(), TEAM_SIZE));
        }
        Ok(team)
    }
}
