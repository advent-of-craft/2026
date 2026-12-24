package com.christmastown.postoffice

import java.io.PrintStream
import java.nio.file.Path

internal class Register private constructor(private val children: List<Child>, private val run: RunFolder) {

    fun lookup(name: String, town: String?, out: PrintStream, err: PrintStream): Int {
        val matches = findAll(name, town)
        if (matches.isEmpty()) {
            err.println("Not in the Register: $name" + (town?.let { " ($it)" } ?: ""))
            return 3
        }
        if (matches.size > 1) {
            err.println("Several children are called $name: ${matches.joinToString { it.town }}. Look up again with --town.")
            return 4
        }
        val child = matches.single()
        val receipt = run.writeReceipt(child)
        out.println("${child.name} (${child.town}, ${child.age}): ${child.status}")
        out.println("receipt: ${run.relative(receipt)}")
        return 0
    }

    private fun findAll(name: String, town: String?): List<Child> =
        children.filter { Names.same(it.name, name) && (town == null || Names.same(it.town, town)) }

    companion object {
        fun load(file: Path, run: RunFolder) =
            Register(Csv.rows(file).map { (name, town, age, status) -> Child(name, town, age.toInt(), status) }, run)
    }
}
