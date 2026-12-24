package com.christmastown.postoffice

import java.io.PrintStream
import java.nio.file.Path

internal class Workshops private constructor(private val workshops: List<Workshop>) {

    fun find(name: String): Workshop? = workshops.firstOrNull { Names.same(it.name, name) }

    fun builders(toy: String): List<Workshop> = workshops.filter { it.canBuild(toy) }

    fun print(out: PrintStream): Int {
        workshops.forEach {
            out.println("%-14s %2d free slots  builds: %s".format(it.name, it.freeSlots, it.builds.joinToString(", ")))
        }
        return 0
    }

    fun printBuilders(toy: String, out: PrintStream, err: PrintStream): Int {
        val builders = builders(toy)
        if (builders.isEmpty()) {
            err.println("No workshop builds: $toy")
            return 3
        }
        builders.forEach { out.println("%-14s %2d free slots".format(it.name, it.freeSlots)) }
        return 0
    }

    companion object {
        fun load(file: Path) =
            Workshops(Csv.rows(file).map { (name, builds, slots) -> Workshop(name, builds.split("|"), slots.toInt()) })
    }
}
