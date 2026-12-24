namespace ChristmasTown.LetterRoute.Tests;

public class SlipTests
{
    private static Slip SlipFor(int price) =>
        new(new Child("Mia Rossi", "Snowdale", 7, "nice"), new Toy("sled", price, 3), new Workshop("wood-shop", ["sled"], 1));

    [Fact]
    public void Forty_snow_coins_is_within_budget() => Assert.Null(SlipFor(40).Refusal());

    [Fact]
    public void Forty_one_snow_coins_is_over_budget() => Assert.NotNull(SlipFor(41).Refusal());

    [Fact]
    public void Thirty_snow_coins_needs_no_signature() => Assert.False(SlipFor(30).NeedsASignature);

    [Fact]
    public void Thirty_one_snow_coins_needs_a_signature() => Assert.True(SlipFor(31).NeedsASignature);
}
