package com.christmastown.postoffice

import java.io.PrintStream
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteRecursively
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readLines
import kotlin.io.path.writeText

internal class RunFolder(private val root: Path) {

    val receipts: Path get() = root.resolve("receipts")
    val slips: Path get() = root.resolve("slips")
    val signatures: Path get() = root.resolve("signatures")
    val elfPile: Path get() = root.resolve("for-an-elf")

    fun writeReceipt(child: Child): Path = write(
        receipts, Names.key(child.name, child.town),
        "name=${child.name}\ntown=${child.town}\nage=${child.age}\nstatus=${child.status}\n",
    )

    fun write(folder: Path, key: String, content: String): Path {
        folder.createDirectories()
        val file = folder.resolve("$key.txt")
        file.writeText(content, Charsets.UTF_8)
        return file
    }

    fun read(folder: Path, key: String): Map<String, String>? {
        val file = folder.resolve("$key.txt")
        if (!file.exists()) return null
        return file.readLines(Charsets.UTF_8)
            .filter { '=' in it && !it.startsWith("#") }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
    }

    fun keys(folder: Path): List<String> =
        if (!folder.isDirectory()) emptyList()
        else folder.listDirectoryEntries("*.txt").map { it.name.removeSuffix(".txt") }.sorted()

    fun relative(file: Path): String = root.name + "/" + root.relativize(file).toString().replace('\\', '/')

    @OptIn(ExperimentalPathApi::class)
    fun reset(out: PrintStream): Int {
        if (root.exists()) root.deleteRecursively()
        out.println("Run folder emptied. Fresh morning at the Post Office.")
        return 0
    }
}
