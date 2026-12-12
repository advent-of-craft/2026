package christmastown.payroll

final case class Elf(
    id: String,
    name: String,
    baseRate: Double,
    loggedHours: Double,
    restHours: Double,
    worksNights: Boolean,
    onCall: Boolean
)
