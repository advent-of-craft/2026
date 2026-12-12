namespace ChristmasTown.SleighTeam;

public class TeamPlanner
{
    public const int TeamSize = 9;

    public IReadOnlyList<Reindeer> Harness(IEnumerable<Reindeer> stable)
    {
        var team = stable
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
