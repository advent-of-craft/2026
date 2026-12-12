using System.Text;

namespace ChristmasTown.SleighTeam;

public class StableBoard(ReindeerFitness fitness, TimeProvider clock)
{
    public string Print(IEnumerable<Reindeer> stable)
    {
        var board = new StringBuilder($"Stable board, {clock.GetLocalNow():yyyy-MM-dd HH:mm}\n");
        foreach (var reindeer in stable)
        {
            board.Append($"{reindeer.Name,-8} {(fitness.CanFly(reindeer) ? "READY" : "GROUNDED")}\n");
        }
        return board.ToString();
    }
}
