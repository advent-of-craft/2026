namespace ChristmasTown.SleighTeam;

public class ReindeerFitness
{
    private const int MaxFlightHours = 8;

    public bool CanFly(Reindeer reindeer)
    {
        var hours = 0;
        foreach (var flight in reindeer.Flights)
        {
            if (flight.Start > DateTime.Now.AddHours(-24))
            {
                hours += (flight.End - flight.Start).Hours;
            }
        }
        return reindeer.Healthy && hours < MaxFlightHours;
    }
}
