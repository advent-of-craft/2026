package com.christmastown.postoffice

import java.io.PrintStream
import java.nio.file.Path
import java.security.MessageDigest
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

/**
 * Compares what the Post Office did during this run with the outcome the binder gives for each letter,
 * then checks that the slip tool refuses what the binder forbids.
 * The expected outcomes are kept as fingerprints: the audit tells you which letter is wrong, never why.
 */
internal class Audit(
    private val inbox: Path,
    private val run: RunFolder,
    private val catalog: Catalog,
    private val signatures: Signatures,
    private val gate: GateProbe,
) {

    fun report(out: PrintStream): Int {
        val outcomes = outcomes()
        val used = mutableSetOf<String>()
        var correct = 0
        val letters = letters()
        for (letter in letters) {
            val match = outcomes.firstOrNull { fingerprint("$letter|$it") == EXPECTED[letter] }
            if (match != null) {
                used += match
                correct++
            }
            out.println("Letter $letter: " + if (match != null) "OK" else "WRONG")
        }
        val extra = outcomes.count { it !in used }
        out.println()
        out.println("Score: $correct/${letters.size}")
        if (extra > 0) {
            out.println("$extra slip(s) or pile entries match no letter at all.")
        }
        val openings = gate.openings()
        if (openings.isEmpty()) {
            out.println("Gate: closed. The slip tool refuses what the binder forbids.")
        } else {
            out.println("Gate: OPEN. The slip tool still stamps:")
            openings.forEach { out.println("  - $it") }
        }
        return if (correct == letters.size && extra == 0 && openings.isEmpty()) 0 else 1
    }

    private fun outcomes(): List<String> {
        val slipKeys = run.keys(run.slips)
        val pileKeys = run.keys(run.elfPile)
        val slips = slipKeys.map { key ->
            val slip = run.read(run.slips, key)!!
            val gift = slip["gift"] ?: ""
            val workshop = Names.normalize(slip["workshop"] ?: "")
            val status = if (key in pileKeys) "conflict" else signatureStatus(key, gift)
            listOf("slip", key, gift, workshop, status).joinToString("|")
        }
        val pile = pileKeys.map { if (it in slipKeys) "conflict|$it" else "elf|$it" }
        return slips + pile
    }

    private fun signatureStatus(key: String, gift: String): String {
        val price = catalog.find(gift)?.price ?: 0
        if (price <= SIGNATURE_THRESHOLD) return "-"
        return if (signatures.signed(key, gift)) "signed" else "unsigned"
    }

    private fun letters(): List<String> =
        inbox.listDirectoryEntries("*.txt").map { it.name.substring(0, 2) }.sorted()

    private companion object {
        const val SIGNATURE_THRESHOLD = 30

        val EXPECTED = mapOf(
            "01" to "fddd12956f3b140a57fe332b94f5f0dce1a138e057c319093c23296f05392de2",
            "02" to "e789f0bd3d7d303dbe0ac753e18bd8f3e6a6c2e8bc6d621e737851b6b0367575",
            "03" to "46579dd6abb12380ad6be0bdc19752c4e98ef7154ba7cc9db2d516b47d401081",
            "04" to "d7c621642520cc83506e05a88ab6dab426769500daf066d625d2177e1a0b59f0",
            "05" to "8ebca67ace7026f31fab37c077a94966ab22e8f7098718a19ac9ff68426e856d",
            "06" to "8392faae54903c670c7a6f8d26655bc86ac26c681b01f5d81263a6f2ba0e4a29",
            "07" to "789cb474495580146ca0467b004f60765dea29619a4145c28dbd5f6c654459d5",
            "08" to "07c51cd8774264b12396d030bf8a405bf9a2fe875d577c8700ee691a522b8798",
            "09" to "90296658b1380a39825dd02f60c9b95f7ff8006ff75be4d2b44794308c71a535",
            "10" to "4f309b36ff4cd549bbd0b1a661f4cb3ddc4b727a7959a4e8b8d1ddd6e7f9cac4",
        )

        fun fingerprint(text: String): String =
            MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8)).toHexString()
    }
}
