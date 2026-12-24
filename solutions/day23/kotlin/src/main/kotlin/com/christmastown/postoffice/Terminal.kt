package com.christmastown.postoffice

import java.io.Console

/** Asks a person at a real keyboard. Null when nobody is sitting at a terminal. */
fun interface Terminal {
    fun ask(question: String): String?

    companion object {
        val system = Terminal { question -> interactiveConsole()?.readLine("%s", question) }

        private fun interactiveConsole(): Console? {
            val console = System.console() ?: return null
            return try {
                val isTerminal = Console::class.java.getMethod("isTerminal")
                if (isTerminal.invoke(console) == true) console else null
            } catch (e: NoSuchMethodException) {
                console
            } catch (e: ReflectiveOperationException) {
                null
            }
        }
    }
}
