namespace ChristmasTown.SleighTeam;

public class TeamPlanner
{
    public const int TeamSize = 9;

    public IReadOnlyList<Reindeer> Harness(IEnumerable<Reindeer> stable)
    {
        var team = stable
            // TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls CanFly: Dasher is still harnessed tonight.
            .Where(reindeer => reindeer.Healthy)
            .Take(TeamSize)
            .ToList();
        if (team.Count < TeamSize)
        {
            throw new InvalidOperationException($"Not enough reindeer to harness: {team.Count} of {TeamSize}");
        }
        return team;
    }
}
