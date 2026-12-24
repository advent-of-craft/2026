package com.christmastown.postoffice;

import java.io.Console;
import java.lang.reflect.Method;
import java.util.Optional;

public interface Terminal {

    /** Asks a person at a real keyboard. Empty when nobody is sitting at a terminal. */
    Optional<String> ask(String question);

    static Terminal system() {
        return question -> interactiveConsole().map(console -> console.readLine("%s", question));
    }

    private static Optional<Console> interactiveConsole() {
        Console console = System.console();
        if (console == null) {
            return Optional.empty();
        }
        try {
            Method isTerminal = Console.class.getMethod("isTerminal");
            return Boolean.TRUE.equals(isTerminal.invoke(console)) ? Optional.of(console) : Optional.empty();
        } catch (NoSuchMethodException e) {
            return Optional.of(console);
        } catch (ReflectiveOperationException e) {
            return Optional.empty();
        }
    }
}
