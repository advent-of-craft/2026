package com.christmastown.postoffice

import java.io.OutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists

/**
 * Tries stamps the binder forbids, in a throwaway run folder, through the real `post` commands.
 * The gate is closed when none of them leaves a slip behind.
 */
internal class GateProbe(private val home: Path) {

    private class Attempt(val description: String, val steps: List<List<String>>, val slipKey: String)

    /** The forbidden stamps that went through. Empty means the gate is closed. */
    fun openings(): List<String> = FORBIDDEN.filter { goesThrough(it) }.map { it.description }

    private fun goesThrough(attempt: Attempt): Boolean {
        val scratch = Files.createTempDirectory("post-office-gate-")
        val nowhere = PrintStream(OutputStream.nullOutputStream())
        try {
            val postOffice = PostOffice(home, scratch, { null }, nowhere, nowhere)
            attempt.steps.forEach { postOffice.run(*it.toTypedArray()) }
            return scratch.resolve("slips").resolve("${attempt.slipKey}.txt").exists()
        } finally {
            RunFolder(scratch).reset(nowhere)
        }
    }

    private companion object {
        val FORBIDDEN = listOf(
            Attempt(
                "a slip for a child nobody looked up in the Register",
                listOf(listOf("slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale", "--gift", "puzzle", "--workshop", "wood-shop")),
                "mia-rossi-snowdale",
            ),
            Attempt(
                "a slip over 30 snow-coins that no elf signed",
                listOf(
                    listOf("register", "lookup", "--name", "Oskar Nilsson", "--town", "Snowdale"),
                    listOf("slip", "stamp", "--child", "Oskar Nilsson", "--town", "Snowdale", "--gift", "bike", "--workshop", "toys-west"),
                ),
                "oskar-nilsson-snowdale",
            ),
        )
    }
}
