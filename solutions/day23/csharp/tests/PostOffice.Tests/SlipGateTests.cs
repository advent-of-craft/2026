namespace ChristmasTown.LetterRoute.Tests;

public class SlipGateTests
{
    private static int Stamp(PostOfficeFixture postOffice, string child, string town, string gift, string workshop) =>
        postOffice.Post("slip", "stamp", "--child", child, "--town", town, "--gift", gift, "--workshop", workshop);

    private static void AssertRefused(string reason, string child, string town, string gift, string workshop)
    {
        using var postOffice = new PostOfficeFixture();
        postOffice.Post("register", "lookup", "--name", child, "--town", town);

        Assert.Equal(5, Stamp(postOffice, child, town, gift, workshop));

        Assert.Contains(reason, postOffice.Err);
        Assert.False(Directory.Exists(postOffice.InRun("slips")));
    }

    [Fact]
    public void Refuses_a_child_nobody_looked_up()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(5, Stamp(postOffice, "Léo Moreau", "Lapinville", "drone", "toys-west"));

        Assert.Contains("no Register receipt", postOffice.Err);
        Assert.False(Directory.Exists(postOffice.InRun("slips")));
    }

    [Fact]
    public void A_receipt_for_the_other_emma_is_not_a_receipt()
    {
        using var postOffice = new PostOfficeFixture();
        postOffice.Post("register", "lookup", "--name", "Emma Martin", "--town", "Lapinville");

        Assert.Equal(5, Stamp(postOffice, "Emma Martin", "Snowdale", "board game", "wood-shop"));

        Assert.Contains("no Register receipt", postOffice.Err);
    }

    [Fact]
    public void A_naughty_child_gets_nothing_but_coal() =>
        AssertRefused("is naughty", "Léo Moreau", "Lapinville", "puzzle", "wood-shop");

    [Fact]
    public void Coal_is_for_naughty_children_only() =>
        AssertRefused("is nice", "Tom Weber", "Lapinville", "coal", "coal-mine");

    [Fact]
    public void Refuses_a_gift_that_is_not_in_the_catalog() =>
        AssertRefused("not in the catalog", "Mia Rossi", "Snowdale", "dragon", "wood-shop");

    [Fact]
    public void Refuses_a_gift_over_budget() =>
        AssertRefused("snow-coin budget", "Oskar Nilsson", "Snowdale", "snowbox console", "toys-west");

    [Fact]
    public void Refuses_a_gift_the_child_is_too_young_for() =>
        AssertRefused("is from age", "Lina Haddad", "Frostby", "drone", "toys-west");

    [Fact]
    public void Refuses_a_workshop_that_does_not_exist() =>
        AssertRefused("no workshop called", "Zoé Laurent", "Pinecrest", "teddy bear", "santa-shed");

    [Fact]
    public void Refuses_a_workshop_that_does_not_build_the_gift() =>
        AssertRefused("does not build", "Zoé Laurent", "Pinecrest", "teddy bear", "toys-west");

    [Fact]
    public void Refuses_a_workshop_without_a_free_slot() =>
        AssertRefused("no free slot", "Zoé Laurent", "Pinecrest", "teddy bear", "soft-toys");

    [Fact]
    public void Over_thirty_snow_coins_needs_an_elf_signature_for_that_gift()
    {
        using var postOffice = new PostOfficeFixture().ElfAtTheDesk("Pepper", "y");
        postOffice.Post("register", "lookup", "--name", "Noah Berg", "--town", "Frostby");

        Assert.Equal(5, Stamp(postOffice, "Noah Berg", "Frostby", "skateboard", "toys-west"));
        Assert.Contains("an elf signs first", postOffice.Err);

        postOffice.Post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard");
        Assert.Equal(0, Stamp(postOffice, "Noah Berg", "Frostby", "skateboard", "toys-west"));
        Assert.Equal(5, Stamp(postOffice, "Noah Berg", "Frostby", "bike", "toys-west"));
    }
}
