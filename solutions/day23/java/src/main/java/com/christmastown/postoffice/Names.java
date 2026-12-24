package com.christmastown.postoffice;

import java.text.Normalizer;
import java.util.Locale;

final class Names {

    private Names() {
    }

    static String normalize(String text) {
        String withoutAccents = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return withoutAccents.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    static boolean same(String a, String b) {
        return normalize(a).equals(normalize(b));
    }

    static String key(String child, String town) {
        return normalize(child + " " + town);
    }
}
