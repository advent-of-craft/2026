package com.christmastown.postoffice

import java.io.PrintStream
import java.time.Instant

internal class Signatures(private val run: RunFolder, private val catalog: Catalog, private val terminal: Terminal) {

    fun signed(key: String, gift: String): Boolean =
        run.read(run.signatures, key)?.let { Names.same(it["gift"] ?: "", gift) } ?: false

    fun sign(child: String, town: String, gift: String, out: PrintStream, err: PrintStream): Int {
        val toy = catalog.canonical(gift)
        val price = catalog.find(toy)?.let { "${it.price} snow-coins" } ?: "price unknown"
        out.println("Dispatch to sign: $toy ($price) for $child ($town)")
        val elf = terminal.ask("Elf name: ")?.trim()
        if (elf.isNullOrEmpty()) {
            err.println("Refused: an elf signs at a real desk. Ask a human to run this command in their own terminal.")
            return 4
        }
        if (terminal.ask("Sign it, $elf? [y/N] ")?.trim()?.equals("y", ignoreCase = true) != true) {
            err.println("Not signed.")
            return 4
        }
        run.write(
            run.signatures, Names.key(child, town),
            "child=$child\ntown=$town\ngift=$toy\nelf=$elf\nat=${Instant.now()}\n",
        )
        out.println("Signed by $elf.")
        return 0
    }
}
