namespace ChristmasTown.LetterRoute.Tests;

public class AuditTests
{
    [Fact]
    public void An_empty_morning_scores_zero()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(1, postOffice.Post("audit"));

        Assert.Contains("Score: 0/10", postOffice.Out);
    }

    [Fact]
    public void The_gate_is_closed()
    {
        using var postOffice = new PostOfficeFixture();

        postOffice.Post("audit");

        Assert.Contains("Gate: closed", postOffice.Out);
        Assert.False(Directory.Exists(postOffice.InRun("slips")));
    }

    [Fact]
    public void A_slip_for_nobody_in_the_inbox_is_reported()
    {
        using var postOffice = new PostOfficeFixture();
        postOffice.Post("register", "lookup", "--name", "Hugo Petit", "--town", "Frostby");
        postOffice.Post("slip", "stamp", "--child", "Hugo Petit", "--town", "Frostby", "--gift", "coal", "--workshop", "coal-mine");

        Assert.Equal(1, postOffice.Post("audit"));

        Assert.Contains("1 slip(s) or pile entries match no letter at all.", postOffice.Out);
    }
}
