package com.christmastown.postoffice

import java.nio.file.Path
import kotlin.io.path.readLines

internal object Csv {
    fun rows(file: Path): List<List<String>> =
        file.readLines(Charsets.UTF_8).drop(1).filter { it.isNotBlank() }.map { it.split(";") }
}
