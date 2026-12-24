package com.christmastown.postoffice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

record Args(String command, List<String> positionals, Map<String, String> options) {

    private static final Set<String> TWO_WORD_COMMANDS = Set.of("register", "workshop", "slip");

    static Args parse(String... raw) {
        List<String> words = new ArrayList<>();
        Map<String, String> options = new HashMap<>();
        for (int i = 0; i < raw.length; i++) {
            if (raw[i].startsWith("--")) {
                String key = raw[i].substring(2);
                String value = i + 1 < raw.length && !raw[i + 1].startsWith("--") ? raw[++i] : "";
                options.put(key, value);
            } else {
                words.add(raw[i]);
            }
        }
        if (words.isEmpty()) {
            return new Args("", List.of(), options);
        }
        int commandLength = TWO_WORD_COMMANDS.contains(words.get(0)) && words.size() > 1 ? 2 : 1;
        String command = String.join(" ", words.subList(0, commandLength));
        return new Args(command, List.copyOf(words.subList(commandLength, words.size())), options);
    }

    String required(String option) {
        String value = options.get(option);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("missing --" + option);
        }
        return value.trim();
    }

    Optional<String> optional(String option) {
        return Optional.ofNullable(options.get(option)).map(String::trim).filter(v -> !v.isEmpty());
    }

    String positional(int index) {
        if (index >= positionals.size()) {
            throw new IllegalArgumentException("missing argument");
        }
        return String.join(" ", positionals.subList(index, positionals.size()));
    }
}
