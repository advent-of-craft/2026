namespace ChristmasTown.SleighTeam;

public class ReindeerFitness
{
    // Maximum number of flight hours allowed
    private const int MaxFlightHours = 8;

    public bool CanFly(Reindeer reindeer)
    {
        // Calculate the total flight hours in the last 24 hours
        var hours = 0;
        foreach (var flight in reindeer.Flights)
        {
            if (flight.Start > DateTime.Now.AddHours(-24))
            {
                hours += (flight.End - flight.Start).Hours;
            }
        }
        // Check if the reindeer is healthy and has not exceeded the max flight hours
        return reindeer.Healthy && hours < MaxFlightHours;
    }
}
