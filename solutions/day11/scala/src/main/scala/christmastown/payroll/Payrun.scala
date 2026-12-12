package christmastown.payroll

trait Payrun:
  def pay(elf: Elf, week: Week): Pay
