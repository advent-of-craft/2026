namespace ChristmasTown.SleighTeam;

public record Reindeer(string Name, bool Healthy, IReadOnlyList<Flight> Flights);
