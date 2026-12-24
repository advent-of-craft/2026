package com.christmastown.postoffice

import java.text.Normalizer

internal object Names {
    fun normalize(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')

    fun same(a: String, b: String): Boolean = normalize(a) == normalize(b)

    fun key(child: String, town: String): String = normalize("$child $town")
}
