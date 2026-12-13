namespace ChristmasTown.SleighTeam;

public class ReindeerFitness
{
    // Maximum number of flight hours allowed
    private const int MaxFlightHours = 8;

    public bool CanFly(Reindeer reindeer)
    {
        // Calculate the total flight hours in the last 24 hours
        // IMPROVE: StableBoard already takes a TimeProvider. What if this rule used it too, instead of DateTime.Now? It could then be tested at a fixed time.
        var hours = 0;
        foreach (var flight in reindeer.Flights)
        {
            // TOFIX: flight time is lost twice: .Hours keeps the hours and drops the minutes (7h50 + 0h50 counts 7), and a flight that started before the window counts zero, even its hours inside the last 24.
            if (flight.Start > DateTime.Now.AddHours(-24))
            {
                hours += (flight.End - flight.Start).Hours;
            }
        }
        // Check if the reindeer is healthy and has not exceeded the max flight hours
        // TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
        return reindeer.Healthy && hours < MaxFlightHours;
    }
}
