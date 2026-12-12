using Microsoft.Extensions.Time.Testing;

namespace ChristmasTown.SleighTeam.Tests;

public class StableBoardTests
{
    private readonly StableBoard _board = new(
        new ReindeerFitness(),
        new FakeTimeProvider(new DateTimeOffset(2026, 12, 13, 18, 0, 0, TimeSpan.Zero)));

    [Fact]
    public void Shows_who_is_ready_and_who_is_grounded()
    {
        Reindeer[] stable = [new("Dasher", true, []), new("Comet", false, [])];

        Assert.Equal(
            "Stable board, 2026-12-13 18:00\n" +
            "Dasher   READY\n" +
            "Comet    GROUNDED\n",
            _board.Print(stable));
    }
}
