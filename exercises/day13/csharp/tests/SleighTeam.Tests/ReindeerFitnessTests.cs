namespace ChristmasTown.SleighTeam.Tests;

public class ReindeerFitnessTests
{
    private readonly ReindeerFitness _fitness = new();

    [Fact]
    public void Healthy_reindeer_can_fly() =>
        Assert.True(_fitness.CanFly(new Reindeer("Dasher", true, [])));

    [Fact]
    public void Sick_reindeer_cannot_fly() =>
        Assert.False(_fitness.CanFly(new Reindeer("Comet", false, [])));
}
