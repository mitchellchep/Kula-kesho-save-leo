package com.example.kksl.data.domain

object KeywordNormaliser {
    fun normalise(input: String): String {
        val stripped = input.lowercase()
            .replace("'", "")
            .replace("’", "")
        val alphaSpace = stripped.replace(Regex("[^a-z0-9]+"), " ")
        return alphaSpace.trim().replace(Regex("\\s+"), " ")
    }
}
