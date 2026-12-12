namespace ChristmasTown.Payroll;

public record Elf(
    string Id,
    string Name,
    double BaseRate,
    double LoggedHours,
    double RestHours,
    bool WorksNights,
    bool OnCall);
