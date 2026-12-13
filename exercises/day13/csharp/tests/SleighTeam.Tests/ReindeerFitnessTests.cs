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

    // TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
    [Fact]
    public void Reindeer_cannot_fly_after_10_hours()
    {
        // Given a reindeer that flew 10 hours
        var start = DateTime.Now.AddHours(-12);
        var dasher = new Reindeer("Dasher", true, [new Flight(start, start.AddHours(10))]);

        // Then it cannot fly
        Assert.False(_fitness.CanFly(dasher));
    }
}
