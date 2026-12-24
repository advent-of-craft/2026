namespace ChristmasTown.LetterRoute.Tests;

public class SlipsTests
{
    [Fact]
    public void Stamps_a_dispatch_slip()
    {
        using var postOffice = new PostOfficeFixture();
        postOffice.Post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale");

        Assert.Equal(0, postOffice.Post("slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale",
            "--gift", "Puzzle", "--workshop", "wood-shop"));

        var slip = File.ReadAllText(postOffice.InRun("slips/mia-rossi-snowdale.txt"));
        Assert.Contains("gift=puzzle", slip);
        Assert.Contains("workshop=wood-shop", slip);
        Assert.Contains("12 snow-coins", postOffice.Out);
    }
}
