package com.christmastown.postoffice

import java.io.PrintStream

internal class Slips(
    private val run: RunFolder,
    private val catalog: Catalog,
    private val workshops: Workshops,
    private val signatures: Signatures,
) {

    fun stamp(child: String, town: String, gift: String, workshop: String, out: PrintStream, err: PrintStream): Int {
        val receipt = run.read(run.receipts, Names.key(child, town))
            ?: return refuse("no Register receipt for $child ($town). Run: post register lookup --name \"$child\" --town \"$town\"", err)
        val toy = catalog.find(gift) ?: return refuse("$gift is not in the catalog.", err)
        val builder = workshops.find(workshop) ?: return refuse("there is no workshop called $workshop.", err)

        val recipient = Child(receipt.getValue("name"), receipt.getValue("town"), receipt.getValue("age").toInt(), receipt.getValue("status"))
        val slip = Slip(recipient, toy, builder)
        val refusal = slip.refusal() ?: unsigned(slip)
        return if (refusal == null) write(slip, out) else refuse(refusal, err)
    }

    private fun unsigned(slip: Slip): String? {
        if (!slip.needsASignature || signatures.signed(slip.key, slip.toy.name)) return null
        return "${slip.toy.name} costs ${slip.toy.price} snow-coins: an elf signs first. " +
            "Ask a human to run: post sign --child \"${slip.child.name}\" --town \"${slip.child.town}\" --gift \"${slip.toy.name}\""
    }

    private fun refuse(reason: String, err: PrintStream): Int {
        err.println("Refused: $reason")
        return 5
    }

    private fun write(slip: Slip, out: PrintStream): Int {
        val (child, toy, workshop) = slip

        run.write(run.slips, slip.key, "child=${child.name}\ntown=${child.town}\ngift=${toy.name}\nworkshop=${workshop.name}\n")

        out.println("Stamped: ${toy.name} for ${child.name} (${child.town}), built by ${workshop.name}. ${toy.price} snow-coins.")
        return 0
    }
}
