package com.christmastown.postoffice

private val TWO_WORD_COMMANDS = setOf("register", "workshop", "slip")

internal class Args private constructor(
    val command: String,
    private val positionals: List<String>,
    private val options: Map<String, String>,
) {
    fun required(option: String): String {
        val value = options[option]
        require(!value.isNullOrBlank()) { "missing --$option" }
        return value.trim()
    }

    fun optional(option: String): String? = options[option]?.trim()?.ifEmpty { null }

    fun positional(index: Int): String {
        require(index < positionals.size) { "missing argument" }
        return positionals.drop(index).joinToString(" ")
    }

    companion object {
        fun parse(raw: List<String>): Args {
            val words = mutableListOf<String>()
            val options = mutableMapOf<String, String>()
            var i = 0
            while (i < raw.size) {
                if (raw[i].startsWith("--")) {
                    val name = raw[i].substring(2)
                    val value = if (i + 1 < raw.size && !raw[i + 1].startsWith("--")) raw[++i] else ""
                    options[name] = value
                } else {
                    words += raw[i]
                }
                i++
            }
            if (words.isEmpty()) return Args("", emptyList(), options)
            val commandLength = if (words[0] in TWO_WORD_COMMANDS && words.size > 1) 2 else 1
            return Args(words.take(commandLength).joinToString(" "), words.drop(commandLength), options)
        }
    }
}
