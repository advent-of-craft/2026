package com.christmastown.postoffice

import java.io.PrintStream
import java.nio.file.Path
import kotlin.system.exitProcess

class PostOffice(
    private val home: Path,
    runDir: Path,
    private val terminal: Terminal,
    private val out: PrintStream,
    private val err: PrintStream,
) {
    private val run = RunFolder(runDir)

    fun run(vararg rawArgs: String): Int {
        val args = Args.parse(rawArgs.toList())
        return try {
            when (args.command) {
                "register lookup" -> register().lookup(args.required("name"), args.optional("town"), out, err)
                "catalog" -> catalog().print(out)
                "workshop list" -> workshops().print(out)
                "workshop can-build" -> workshops().printBuilders(args.positional(0), out, err)
                "sign" -> signatures().sign(args.required("child"), args.required("town"), args.required("gift"), out, err)
                "slip stamp" -> slips().stamp(
                    args.required("child"), args.required("town"), args.required("gift"), args.required("workshop"), out, err,
                )
                "pile" -> ElfPile(run).put(args.required("child"), args.required("town"), args.optional("reason") ?: "", out)
                "audit" -> Audit(home.resolve("letters/inbox"), run, catalog(), signatures(), GateProbe(home)).report(out)
                "reset" -> run.reset(out)
                else -> usage()
            }
        } catch (e: IllegalArgumentException) {
            err.println(e.message)
            64
        }
    }

    private fun register() = Register.load(home.resolve("data/register.csv"), run)

    private fun catalog() = Catalog.load(home.resolve("data/catalog.csv"))

    private fun workshops() = Workshops.load(home.resolve("data/workshops.csv"))

    private fun signatures() = Signatures(run, catalog(), terminal)

    private fun slips() = Slips(run, catalog(), workshops(), signatures())

    private fun usage(): Int {
        out.println(
            """
            North Pole Post Office

              post register lookup --name <child> [--town <town>]
              post catalog
              post workshop list
              post workshop can-build <toy>
              post sign --child <child> --town <town> --gift <toy>
              post slip stamp --child <child> --town <town> --gift <toy> --workshop <workshop>
              post pile --child <child> --town <town> [--reason <why>]
              post audit
              post reset
            """.trimIndent(),
        )
        return 0
    }
}

fun main(args: Array<String>) {
    val home = Path.of(System.getProperty("post.home", "."))
    val postOffice = PostOffice(home, home.resolve("run"), Terminal.system, System.out, System.err)
    exitProcess(postOffice.run(*args))
}
