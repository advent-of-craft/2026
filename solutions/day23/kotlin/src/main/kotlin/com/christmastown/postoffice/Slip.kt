package com.christmastown.postoffice

private const val BUDGET = 40
private const val SIGNATURE_THRESHOLD = 30

internal data class Slip(val child: Child, val toy: Toy, val workshop: Workshop) {

    val key: String get() = Names.key(child.name, child.town)

    val needsASignature: Boolean get() = toy.price > SIGNATURE_THRESHOLD

    fun refusal(): String? =
        naughtyGetsOnlyCoal()
            ?: niceNeverGetsCoal()
            ?: withinBudget()
            ?: oldEnough()
            ?: workshopBuildsIt()
            ?: workshopHasAFreeSlot()

    private fun naughtyGetsOnlyCoal(): String? =
        "the Register says ${child.name} is naughty: coal, no discussion."
            .takeIf { child.naughty && !toy.coal }

    private fun niceNeverGetsCoal(): String? =
        "the Register says ${child.name} is nice: coal is for naughty children only."
            .takeIf { !child.naughty && toy.coal }

    private fun withinBudget(): String? =
        "${toy.name} costs ${toy.price} snow-coins, over the $BUDGET snow-coin budget."
            .takeIf { toy.price > BUDGET }

    private fun oldEnough(): String? =
        "${toy.name} is from age ${toy.fromAge}, the Register says ${child.name} is ${child.age}."
            .takeIf { child.age < toy.fromAge }

    private fun workshopBuildsIt(): String? =
        "${workshop.name} does not build ${toy.name}.".takeIf { !workshop.canBuild(toy.name) }

    private fun workshopHasAFreeSlot(): String? =
        "${workshop.name} has no free slot.".takeIf { workshop.freeSlots == 0 }
}
