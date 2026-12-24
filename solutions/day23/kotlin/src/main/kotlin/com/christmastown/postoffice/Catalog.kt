package com.christmastown.postoffice

import java.io.PrintStream
import java.nio.file.Path

internal class Catalog private constructor(private val toys: List<Toy>) {

    fun find(name: String): Toy? = toys.firstOrNull { Names.same(it.name, name) }

    fun canonical(name: String): String = find(name)?.name ?: name.trim().lowercase()

    fun print(out: PrintStream): Int {
        out.println("%-16s %6s  %s".format("toy", "price", "from age"))
        toys.forEach { out.println("%-16s %6d  %d".format(it.name, it.price, it.fromAge)) }
        return 0
    }

    companion object {
        fun load(file: Path) =
            Catalog(Csv.rows(file).map { (name, price, fromAge) -> Toy(name, price.toInt(), fromAge.toInt()) })
    }
}
