namespace ChristmasTown.LetterRoute.Tests;

public class SignaturesTests
{
    [Fact]
    public void An_elf_at_the_desk_signs_the_dispatch()
    {
        using var postOffice = new PostOfficeFixture().ElfAtTheDesk("Pepper", "y");

        Assert.Equal(0, postOffice.Post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"));

        var signature = File.ReadAllText(postOffice.InRun("signatures/noah-berg-frostby.txt"));
        Assert.Contains("gift=skateboard", signature);
        Assert.Contains("elf=Pepper", signature);
    }

    [Fact]
    public void Nobody_signs_without_a_person_at_a_terminal()
    {
        using var postOffice = new PostOfficeFixture();

        Assert.Equal(4, postOffice.Post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"));

        Assert.Contains("an elf signs at a real desk", postOffice.Err);
        Assert.False(Directory.Exists(postOffice.InRun("signatures")));
    }

    [Fact]
    public void The_elf_can_say_no()
    {
        using var postOffice = new PostOfficeFixture().ElfAtTheDesk("Pepper", "n");

        Assert.Equal(4, postOffice.Post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"));
    }
}
