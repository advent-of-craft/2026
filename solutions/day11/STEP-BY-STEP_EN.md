# Day 11: Elf Payroll

Santa wanted a small change, Alberon wanted to throw everything away. This walkthrough shows a more pragmatic third way. 

## Step 1: Get familiar with the code

Exploring the heart of the code, you see a Golden Master with existing combinations, and the main code is a generic algorithm in the `PayCalculator`:
  
```java
public Pay computePay(Elf e, Week w, boolean overtime, boolean nightShift, boolean seasonal) {
    checkContract(e);
    if (!overtime) {
        checkWeeklyCap(e);
    }
    WorkCalendar cal = overtime
            ? WorkCalendar.workshop()
            : (seasonal ? WorkCalendar.peak() : WorkCalendar.standard());
    double hours = cal.hoursWorked(e);
    double rate = e.baseRate();
    if (overtime) {
        rate *= nightShift ? 2.0 : 1.5;
    }
    if (seasonal && !overtime) {
        rate *= 1.1;
    }
    if (nightShift && !overtime) {
        rate += 0.8;
    }
    return new Pay(e.id(), w, round(hours * rate), overtime ? "OT" : "REG");
}
```

And each runner class (StandardPayrun, OvertimePayrun, NightShiftPayrun and PeakSeasonPayrun) passes their payload to the calculator.

## Step 2: How to approach the change required
  
You were asked to ship the on-call rule, test first, with the golden master green. A simple unit test could be that:

```java
@Test
void elvesOnCallAreDoublePaidInChristmasWeek() {
    Pay pay = new StandardPayrun().pay(Roster.TINSEL, Roster.CHRISTMAS_WEEK);

    assertEquals(new Pay("e02", Roster.CHRISTMAS_WEEK, 1160.00, "ON-CALL"), pay);
}
```

One such test per behaviour: double pay, triple pay at night, no weekly cap, refusal under 11 hours of rest, in each of
the four runs. Whatever shape your code has now, keep it: the next steps start from there.

Each behaviour needs to fail the test so you can change the code to make it pass.

## Step 3: Ship the requirement, the cheap way

The on-call rule has to apply in all four runs, so a new sibling class cannot do it. The cheapest
edit is an early return inside `computePay`:

```java
if (e.onCall() && w.hasChristmasEve()) {
    if (e.restHours() < 11) {
        throw new IllegalStateException("Not enough rest for " + e.id());
    }
    rate *= nightShift ? 3.0 : 2.0;
    return new Pay(e.id(), w, round(e.loggedHours() * rate), "ON-CALL");
}
```

That is a fine first step, with its test written first and the golden master green. It is cheap because there is one
place to touch.

The tests may look like this

```java
public class PayCalculatorTests {
    @Test
    void elves_on_call_should_be_paid_twice_the_base_rate(){
        var elfOnCall = TINSEL;
        var xmasWeek = CHRISTMAS_WEEK;
        var expectedPay = new Pay(elfOnCall.id(), xmasWeek, 1160, "ON-CALL");

        var pay = new StandardPayrun().pay(elfOnCall, xmasWeek);

        Assertions.assertEquals(expectedPay, pay);
    }

    @Test
    void elves_on_call_should_be_paid_thrice_the_base_rate_on_nights_and_no_weekly_cap(){
        var elfOnCall = NUTMEG;
        var xmasWeek = CHRISTMAS_WEEK;
        var expectedPay = new Pay(elfOnCall.id(), xmasWeek, 1800, "ON-CALL");

        var pay = new NightShiftPayrun().pay(elfOnCall, xmasWeek);

        Assertions.assertEquals(expectedPay, pay);
    }

    @Test
    void elves_on_call_should_not_be_paid_overtime_but_only_on_call_rules(){
        var elfOnCall = NUTMEG;
        var xmasWeek = CHRISTMAS_WEEK;
        var expectedPay = new Pay(elfOnCall.id(), xmasWeek, 1800, "ON-CALL");

        var pay = new OvertimePayrun().pay(elfOnCall, xmasWeek);

        Assertions.assertEquals(expectedPay, pay);
    }

    @Test
    void elves_on_call_should_not_rest_less_than_11_hours(){
        Assertions.assertThrows(IllegalStateException.class,
                () -> new NightShiftPayrun().pay(SPROUT, CHRISTMAS_WEEK));
    }
}
```

*What would now happen if the code changes?*

- **Another flag.** Adding `boolean onCall` to `computePay`, or a derived local `onCall` with `!overtime && !onCall`
repeated. The tests pass and nothing was learned. Each new rule adds another condition to every branch.
- **Routing around.** An early return in each of the four runs, `computePay` untouched. A valid variation for this rule but adds a level of indirection.

## Step 4: Cost the next rule before you build it

The union hinted at a second rule: +0.50 per hour in Christmas week, on the three regular runs, not
on overtime, not on the on-call elves. Before touching anything, picture it in the flagged method. 

If you accommodated it now, what would the code look like?

- one place, but one more exception: `!overtime && !onCall`, after the seasonal bonus and the night differential;
- one more branch to cover in a function that already has six reachable cases;
- a risk that cannot be seen from the signature: the supplement must not reach overtime.

*Why this step:* the number you expected is the information. A rule that is "one line" in a flagged function is one more
`if` that every future rule has to step around.

## Step 5: Refactoring by breaking the flag by going WET

WET as in Write Everything Twice is the idea of delaying abstraction by introducing duplication until the right abstraction comes along. Here, we are doing the reverse of the DRY (Don't Repeat Yourself), we are flattening the code as much as possible to break the abstraction, and starting from duplicated code.

Notice one thing before you start, the PayCalculator does not have unit tests, only the runners are tested. It means you can change the internal of pay computation without breaking the tests!

Start simply with a powerful shortcut -> inlining the method computePay. If you are on Intellij or JetBrains IDE, a simple Ctrl + Alt + N would suffice (Inline Method). 

```java
// before
public Pay pay(Elf elf, Week week) {
    return calculator.computePay(elf, week, false, false, false);
}
```

Each run will then have the main method of the computePay. Some IDEs will remove part of the code that becomes unreachable.

```java
// after (StandardPayrun)
public Pay pay(Elf elf, Week week) {
    if (elf.baseRate() <= 0) {
        throw new IllegalArgumentException("No valid contract for " + elf.id());
    }
    if (elf.onCall() && week.hasChristmasEve()) {
        if (elf.restHours() < MINIMUM_REST_HOURS) {
            throw new IllegalStateException("Not enough rest for " + elf.id());
        }
        double amount = elf.loggedHours() * elf.baseRate() * ON_CALL_MULTIPLIER;
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
    }
    if (elf.loggedHours() > WEEKLY_CAP) {
        throw new IllegalStateException("Timesheet above weekly cap for " + elf.id());
    }
    double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
    double amount = hours * elf.baseRate();
    return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "REG");
}
```

From there comes the cleaning!

When you replace the flags with their constants, what is dead becomes visible: `if (true)`, `false ? "OT" : "REG"`,
the `seasonal` branch under overtime. Delete them. `PayCalculator` ends up with nothing left, and so does the
`overtime && seasonal` case.

*Why this step:* each run now says what it pays, top to bottom. No other run can break it.

Notice the golden master stays green.

## Step 6: Read the flat code, take a light shortcut, and stop there

Now the four runs repeat themselves: the contract check, the on-call block, the cap check and the
rounding all exist several times. That is **more duplication than before**, and it is cheaper to change: nothing depends
on a flag, every rule is where it applies, and a change to one run cannot hurt another.

It is tempting to extract at once: an `AbstractPayrun` with hooks, a `Money` type, a pay-calculation helper. Not yet.

**Do not introduce any new abstraction yet!**

Three similar lines are cheaper than the wrong abstraction, and you are about to learn what the next rule really shares.
Sharing is the next decision, not this one.

*The one light shortcut we take:* give a name to the three **guard rules** that are the same in every run and have no
pay logic of their own: the contract check, the on-call test (with its rest rule) and the weekly cap. What each run
*pays* stays inline, top to bottom.

```java
// after (StandardPayrun), with the three guards named
public Pay pay(Elf elf, Week week) {
    Contract.check(elf);

    if (OnCallPay.canApplyTo(elf, week)) {
        double amount = elf.loggedHours() * elf.baseRate() * ON_CALL_MULTIPLIER;
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
    }

    WeeklyCap.check(elf);

    double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
    double amount = hours * elf.baseRate();
    return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "REG");
}
```

No boolean selects a behaviour, and the next rule still costs one line in the run. And the code can be improved.
`OnCallPay.canApplyTo` answers a question *and* throws when the rest is too short, so the name hides what it does. 

All these changes should come later when you've got all the rules to implement.

## A final review

You should end up with...

`StandardPayrun`, `NightShiftPayrun`, `PeakSeasonPayrun` and `OvertimePayrun` flat and self-contained for everything they
pay, with three small guards named (`Contract`, `OnCallPay`, `WeeklyCap`). `PayCalculator` and `WorkCalendar` are gone.
This is the Java version; the other stacks (`csharp`, `kotlin`, `typescript`) are in the sibling folders.

```java
package com.christmastown.payroll;

public record Pay(String elfId, Week week, double amount, String kind) {
}
```

```java
package com.christmastown.payroll;

final class Contract {

    static void check(Elf elf) {
        if (elf.baseRate() <= 0) {
            throw new IllegalArgumentException("No valid contract for " + elf.id());
        }
    }

    private Contract() {
    }
}
```

```java
package com.christmastown.payroll;

final class WeeklyCap {

    static final double HOURS = 48;

    static void check(Elf elf) {
        if (elf.loggedHours() > HOURS) {
            throw new IllegalStateException("Timesheet above weekly cap for " + elf.id());
        }
    }

    private WeeklyCap() {
    }
}
```

```java
package com.christmastown.payroll;

/** Pay regime of the elves on call during Christmas Eve week, whichever run would normally pay them. */
final class OnCallPay {

    private static final double MINIMUM_REST_HOURS = 11;

    static boolean canApplyTo(Elf elf, Week week) {
        if (!(elf.onCall() && week.hasChristmasEve())) {
            return false;
        }
        if (elf.restHours() < MINIMUM_REST_HOURS) {
            throw new IllegalStateException("Not enough rest for " + elf.id());
        }
        return true;
    }

    private OnCallPay() {
    }
}
```

```java
package com.christmastown.payroll;

/** Regular weekly run for the day-shift elves. */
public class StandardPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 40;
    private static final double ON_CALL_MULTIPLIER = 2.0;

    @Override
    public Pay pay(Elf elf, Week week) {
        Contract.check(elf);

        if (OnCallPay.canApplyTo(elf, week)) {
            double amount = elf.loggedHours() * elf.baseRate() * ON_CALL_MULTIPLIER;
            return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
        }

        WeeklyCap.check(elf);

        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double amount = hours * elf.baseRate();
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "REG");
    }
}
```

```java
package com.christmastown.payroll;

/** Weekly run for the elves working nights, outside the peak season. */
public class NightShiftPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 40;
    private static final double ON_CALL_MULTIPLIER = 3.0;
    private static final double NIGHT_DIFFERENTIAL = 0.8;

    @Override
    public Pay pay(Elf elf, Week week) {
        Contract.check(elf);

        if (OnCallPay.canApplyTo(elf, week)) {
            double amount = elf.loggedHours() * elf.baseRate() * ON_CALL_MULTIPLIER;
            return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
        }

        WeeklyCap.check(elf);

        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double rate = elf.baseRate() + NIGHT_DIFFERENTIAL;
        double amount = hours * rate;
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "REG");
    }
}
```

```java
package com.christmastown.payroll;

/** Weekly run during the peak season (November and December). */
public class PeakSeasonPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 48;
    private static final double DAY_ON_CALL_MULTIPLIER = 2.0;
    private static final double NIGHT_ON_CALL_MULTIPLIER = 3.0;
    private static final double SEASONAL_BONUS = 1.1;
    private static final double NIGHT_DIFFERENTIAL = 0.8;

    @Override
    public Pay pay(Elf elf, Week week) {
        Contract.check(elf);

        if (OnCallPay.canApplyTo(elf, week)) {
            double multiplier = elf.worksNights() ? NIGHT_ON_CALL_MULTIPLIER : DAY_ON_CALL_MULTIPLIER;
            double amount = elf.loggedHours() * elf.baseRate() * multiplier;
            return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
        }

        WeeklyCap.check(elf);

        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double rate = elf.baseRate() * SEASONAL_BONUS;
        if (elf.worksNights()) {
            rate += NIGHT_DIFFERENTIAL;
        }
        double amount = hours * rate;
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "REG");
    }
}
```

```java
package com.christmastown.payroll;

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
public class OvertimePayrun implements Payrun {

    private static final double DAY_ON_CALL_MULTIPLIER = 2.0;
    private static final double NIGHT_ON_CALL_MULTIPLIER = 3.0;
    private static final double DAY_MULTIPLIER = 1.5;
    private static final double NIGHT_MULTIPLIER = 2.0;

    @Override
    public Pay pay(Elf elf, Week week) {
        Contract.check(elf);

        if (OnCallPay.canApplyTo(elf, week)) {
            double multiplier = elf.worksNights() ? NIGHT_ON_CALL_MULTIPLIER : DAY_ON_CALL_MULTIPLIER;
            double amount = elf.loggedHours() * elf.baseRate() * multiplier;
            return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
        }

        double rate = elf.baseRate() * (elf.worksNights() ? NIGHT_MULTIPLIER : DAY_MULTIPLIER);
        double amount = elf.loggedHours() * rate;
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "OT");
    }
}
```

## Share your experience

- How did it feel to write the same on-call block four times? When did that feeling change, if it did?
- Where did you want to extract first, and what stopped you, or what didn't?
- When did you first feel the flag getting in the way: with the first rule, with the costing, or only later?

## Recap

**You can assume the AI was used well if…**

- you described the shape you wanted before it edited anything ("inline `computePay` into `StandardPayrun`, golden
master green, then the next run");
- it costed the next rule with you, naming files and exceptions, before any code changed;
- its first proposal (a flag, a helper) was treated as information about the code, not as the answer;
- you asked it to explain the diff and spotted the dead combinations yourself;
- you did not let it turn the flat code into a new abstraction in the same breath.

**What to remember**

- A boolean flag is a way to nest several rules inside one generic function. It is a premature optimisation: cheap for the
first rule, expensive for every next one.
- To break an abstraction that fights you, go WET: write each case out in full, with the golden master green, and delete
what turns out to be dead.
- You end up with more duplication, and the code is cheaper to change. Not all duplication is evil. What to share is a
decision for later, once you have seen the next rules.

