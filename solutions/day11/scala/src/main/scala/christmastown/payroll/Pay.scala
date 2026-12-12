package christmastown.payroll

final case class Pay(elfId: String, week: Week, amount: Double, kind: String)
