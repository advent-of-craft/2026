# Jour 11 : La paie des elfes

Santa voulait une petite modification, Alberon voulait tout jeter. Cette solution pas à pas montre une troisième voie, plus pragmatique.

## Étape 1 : Prends en main le code

En explorant le cœur du code, tu vois un golden master avec des combinaisons existantes, et le code principal est un algorithme générique dans `PayCalculator` :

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

Chaque payrun (`StandardPayrun`, `OvertimePayrun`, `NightShiftPayrun` et `PeakSeasonPayrun`) passe ses paramètres au calculateur.

## Étape 2 : Comment aborder le changement demandé

On te demande de livrer la règle d'astreinte, test d'abord, golden master au vert. Un test simple pourrait être :

```java
@Test
void elvesOnCallAreDoublePaidInChristmasWeek() {
    Pay pay = new StandardPayrun().pay(Roster.TINSEL, Roster.CHRISTMAS_WEEK);

    assertEquals(new Pay("e02", Roster.CHRISTMAS_WEEK, 1160.00, "ON-CALL"), pay);
}
```

Un test par comportement : paie double, paie triple la nuit, pas de plafond hebdomadaire, refus sous 11 heures de repos,
dans chacun des quatre payruns. Quelle que soit la forme de ton code maintenant, garde-la : les étapes suivantes partent de là.

Chaque comportement doit d'abord faire échouer son test, puis tu changes le code pour le faire passer.

## Étape 3 : Livre le besoin, au moins cher

La règle d'astreinte s'applique aux quatre payruns, une nouvelle classe sœur ne peut donc pas la porter. La modification la
moins chère est un retour anticipé dans `computePay` :

```java
if (e.onCall() && w.hasChristmasEve()) {
    if (e.restHours() < 11) {
        throw new IllegalStateException("Not enough rest for " + e.id());
    }
    rate *= nightShift ? 3.0 : 2.0;
    return new Pay(e.id(), w, round(e.loggedHours() * rate), "ON-CALL");
}
```

C'est un premier pas correct, avec son test écrit d'abord et le golden master au vert. Il est peu cher parce qu'il n'y a
qu'un seul endroit à toucher.

Les tests pourraient ressembler à ça :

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

*Que se passe-t-il si le code change maintenant ?*

- **Un flag de plus.** Ajouter `boolean onCall` à `computePay`, ou une variable locale `onCall` dérivée avec `!overtime && !onCall`
  répété. Les tests passent et rien n'a été appris. Chaque nouvelle règle ajoute une condition de plus à chaque branche.
- **Contourner.** Un retour anticipé dans chacun des quatre payruns, `computePay` intact. Une variante valable pour cette
  règle, mais qui ajoute un niveau d'indirection.

## Étape 4 : Chiffre la prochaine règle avant de la construire

Le syndicat a laissé entendre une seconde règle : +0,50 par heure la semaine de Noël, sur les trois payruns réguliers, pas
sur les heures supplémentaires, pas sur les elfes d'astreinte. Avant de toucher à quoi que ce soit, imagine-la dans la méthode à flags.
Si tu l'intégrais maintenant, à quoi ressemblerait le code ?

- un seul endroit, mais une exception de plus : `!overtime && !onCall`, après le bonus saisonnier et la majoration de nuit ;
- une branche de plus à couvrir dans une fonction qui a déjà six cas atteignables ;
- un risque qu'on ne voit pas dans la signature : le supplément ne doit pas atteindre les heures supplémentaires.

*Pourquoi cette étape :* le chiffre que tu attendais est l'information. Une règle qui tient en « une ligne » dans une
fonction à flags est un `if` de plus que chaque règle future devra contourner.

## Étape 5 : Refactoring, on casse le flag en passant en WET

WET, comme *Write Everything Twice*, consiste à retarder l'abstraction en introduisant de la duplication jusqu'à ce que la
bonne abstraction apparaisse. Ici, on fait l'inverse du DRY (*Don't Repeat Yourself*) : on aplatit le code au maximum pour
casser l'abstraction, et on repart de code dupliqué.

Remarque avant de commencer : `PayCalculator` n'a pas de tests unitaires, seuls les payruns sont testés. Tu peux donc changer
l'intérieur du calcul de paie sans casser les tests !

Commence simplement, avec un raccourci puissant : inliner la méthode `computePay`. Dans IntelliJ ou un IDE JetBrains, un simple Ctrl + Alt + N suffit (*Inline Method*).

```java
// avant
public Pay pay(Elf elf, Week week) {
    return calculator.computePay(elf, week, false, false, false);
}
```

Chaque payrun reçoit alors le corps de `computePay`. Certains IDE retirent la partie du code qui devient inatteignable.

```java
// après (StandardPayrun)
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

Ensuite, on nettoie !

Quand tu remplaces les flags par leurs constantes, ce qui est mort devient visible : `if (true)`, `false ? "OT" : "REG"`,
la branche `seasonal` sous `overtime`. Supprime-les. `PayCalculator` finit sans rien, et le cas `overtime && seasonal` aussi.

*Pourquoi cette étape :* chaque payrun dit maintenant ce qu'il paie, de haut en bas. Aucun autre payrun ne peut le casser.

Remarque que le golden master reste au vert.

## Étape 6 : Lis le code à plat, prends un raccourci léger, et arrête-toi là

Les quatre payruns se répètent maintenant : la vérification du contrat, le bloc d'astreinte, la vérification du plafond et
l'arrondi existent en plusieurs exemplaires. C'est **plus de duplication qu'avant**, et c'est moins cher à modifier : rien
ne dépend d'un flag, chaque règle est là où elle s'applique, et modifier un payrun ne peut pas en casser un autre.

La tentation est d'extraire tout de suite : un `AbstractPayrun` avec des hooks, un type `Money`, un utilitaire de calcul de
paie. Pas encore.

**N'introduis aucune nouvelle abstraction pour l'instant !**

Trois lignes semblables coûtent moins cher que la mauvaise abstraction, et tu es sur le point d'apprendre ce que la
prochaine règle partage vraiment. Partager est la décision suivante, pas celle-ci.

*Le seul raccourci léger qu'on prend :* donner un nom aux trois **règles de garde** qui sont les mêmes dans chaque payrun
et n'ont pas de logique de paie propre : la vérification du contrat, le test d'astreinte (avec sa règle de repos) et le
plafond hebdomadaire. Ce que chaque payrun *paie* reste en ligne, de haut en bas.

```java
// après (StandardPayrun), avec les trois gardes nommées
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

Aucun booléen ne choisit un comportement, et la prochaine règle coûte encore une ligne dans le payrun. Et le code peut
encore être amélioré : `OnCallPay.canApplyTo` répond à une question *et* lève une exception quand le repos est trop court,
donc son nom cache ce qu'il fait.

Tous ces changements viendront plus tard, quand tu auras toutes les règles à implémenter.

## Une dernière revue

Tu devrais arriver à...

`StandardPayrun`, `NightShiftPayrun`, `PeakSeasonPayrun` et `OvertimePayrun` à plat et autonomes pour tout ce qu'ils
paient, avec trois petites gardes nommées (`Contract`, `OnCallPay`, `WeeklyCap`). `PayCalculator` et `WorkCalendar` ont
disparu. C'est la version Java ; les autres stacks (`csharp`, `kotlin`, `typescript`) sont dans les dossiers voisins.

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

## Partage ton expérience

- Qu'as-tu ressenti en écrivant quatre fois le même bloc d'astreinte ? À quel moment ce sentiment a-t-il changé, s'il a changé ?
- Où as-tu voulu extraire en premier, et qu'est-ce qui t'en a empêché, ou non ?
- Quand as-tu senti le flag te gêner pour la première fois : avec la première règle, avec le chiffrage, ou seulement plus tard ?

## Récap

**Tu peux considérer que l'IA a été bien utilisée si…**

- tu as décrit la forme voulue avant qu'elle ne modifie quoi que ce soit (« inline `computePay` dans `StandardPayrun`,
  golden master au vert, puis le payrun suivant ») ;
- elle a chiffré la prochaine règle avec toi, en nommant fichiers et exceptions, avant tout changement de code ;
- sa première proposition (un flag, un utilitaire) a été traitée comme une information sur le code, pas comme la réponse ;
- tu lui as demandé d'expliquer le diff et tu as repéré toi-même les combinaisons mortes ;
- tu ne l'as pas laissée transformer le code à plat en nouvelle abstraction dans la foulée.

**À retenir**

- Un flag booléen est une façon d'imbriquer plusieurs règles dans une fonction générique. C'est une optimisation
  prématurée : peu chère pour la première règle, coûteuse pour chaque suivante.
- Pour casser une abstraction qui te résiste, passe en WET : écris chaque cas en entier, golden master au vert, et supprime
  ce qui se révèle mort.
- Tu obtiens plus de duplication, et un code moins cher à modifier. Toute duplication n'est pas mauvaise. Que partager est
  une décision pour plus tard, une fois que tu as vu les règles suivantes.
