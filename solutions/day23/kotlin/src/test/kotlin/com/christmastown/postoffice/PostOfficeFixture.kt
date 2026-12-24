package com.christmastown.postoffice

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

internal class PostOfficeFixture : AutoCloseable {
    val run: Path = Files.createTempDirectory("post-office-test-")
    private val answers = ArrayDeque<String>()
    private var atADesk = false
    private val outBuffer = ByteArrayOutputStream()
    private val errBuffer = ByteArrayOutputStream()

    val out: String get() = outBuffer.toString(Charsets.UTF_8)
    val err: String get() = errBuffer.toString(Charsets.UTF_8)

    fun elfAtTheDesk(vararg answers: String): PostOfficeFixture {
        atADesk = true
        this.answers.addAll(answers)
        return this
    }

    fun post(vararg args: String): Int {
        outBuffer.reset()
        errBuffer.reset()
        val terminal = Terminal { if (atADesk) answers.removeFirstOrNull() else null }
        val postOffice = PostOffice(
            Path.of("."), run, terminal,
            PrintStream(outBuffer, true, Charsets.UTF_8), PrintStream(errBuffer, true, Charsets.UTF_8),
        )
        return postOffice.run(*args)
    }

    fun inRun(path: String): Path = run.resolve(path)

    @OptIn(ExperimentalPathApi::class)
    override fun close() {
        run.deleteRecursively()
    }
}
