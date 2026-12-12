namespace ChristmasTown.SleighTeam.Tests;

public class TeamPlannerTests
{
    private readonly TeamPlanner _planner = new();

    [Fact]
    public void Harnesses_nine_reindeer() =>
        Assert.Equal(9, _planner.Harness(HealthyStable(10)).Count);

    [Fact]
    public void Leaves_a_sick_reindeer_in_the_stable()
    {
        var comet = new Reindeer("Comet", false, []);
        var team = _planner.Harness([comet, .. HealthyStable(9)]);

        Assert.DoesNotContain(comet, team);
        Assert.Equal(9, team.Count);
    }

    [Fact]
    public void Refuses_to_leave_with_fewer_than_nine() =>
        Assert.Throws<InvalidOperationException>(() => _planner.Harness(HealthyStable(8)));

    private static List<Reindeer> HealthyStable(int size) =>
        Enumerable.Range(1, size).Select(i => new Reindeer($"Reindeer {i}", true, [])).ToList();
}
