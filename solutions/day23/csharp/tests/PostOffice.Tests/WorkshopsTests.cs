namespace ChristmasTown.LetterRoute.Tests;

public class WorkshopsTests
{
    [Fact]
    public void Lists_every_workshop_that_builds_a_toy_with_its_free_slots()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(0, postOffice.Post("workshop", "can-build", "drone"));

        Assert.Contains("gadgets-north   0 free slots", postOffice.Out);
        Assert.Contains("toys-west       4 free slots", postOffice.Out);
    }

    [Fact]
    public void Says_so_when_nobody_builds_it()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(3, postOffice.Post("workshop", "can-build", "real", "dragon"));
    }
}
