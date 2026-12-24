namespace ChristmasTown.LetterRoute.Tests;

public class RegisterTests
{
    [Fact]
    public void Finds_a_child_and_keeps_a_receipt()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(0, postOffice.Post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale"));

        Assert.Contains("Mia Rossi (Snowdale, 7): nice", postOffice.Out);
        Assert.True(File.Exists(postOffice.InRun("receipts/mia-rossi-snowdale.txt")));
    }

    [Fact]
    public void Names_can_be_typed_without_accents()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(0, postOffice.Post("register", "lookup", "--name", "zoe laurent", "--town", "pinecrest"));

        Assert.Contains("Zoé Laurent (Pinecrest, 5)", postOffice.Out);
    }

    [Fact]
    public void An_unknown_child_has_no_receipt()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(3, postOffice.Post("register", "lookup", "--name", "Rudolph", "--town", "Snowdale"));

        Assert.Contains("Not in the Register", postOffice.Err);
        Assert.False(Directory.Exists(postOffice.InRun("receipts")));
    }

    [Fact]
    public void A_shared_name_needs_a_town()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(4, postOffice.Post("register", "lookup", "--name", "Emma Martin"));

        Assert.Contains("Lapinville", postOffice.Err);
        Assert.Contains("Snowdale", postOffice.Err);
        Assert.False(Directory.Exists(postOffice.InRun("receipts")));
    }
}
