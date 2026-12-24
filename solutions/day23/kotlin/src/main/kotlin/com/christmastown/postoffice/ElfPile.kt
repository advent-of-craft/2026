package com.christmastown.postoffice

import java.io.PrintStream

internal class ElfPile(private val run: RunFolder) {

    fun put(child: String, town: String, reason: String, out: PrintStream): Int {
        run.write(run.elfPile, Names.key(child, town), "child=$child\ntown=$town\nreason=$reason\n")
        out.println("On the \"for an elf\" pile: $child ($town)")
        return 0
    }
}
