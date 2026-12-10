package com.example.kksl.data.domain

import com.example.kksl.data.model.json.CategoriesAndKeywords

data class CategoryMatch(
    val categoryId: String,
    val matchedKeyword: String
)

class Categoriser(categoriesAndKeywords: CategoriesAndKeywords) {

    private data class KeywordRule(
        val categoryId: String,
        val rawKeyword: String,
        val normalisedKeyword: String,
        val tokens: Array<String>,
        val tokenCount: Int,
        val charCount: Int,
        val categoryOrder: Int
    )

    private val rules: Array<KeywordRule>
    private val singleTokenMap: Map<String, List<KeywordRule>>

    init {
        val list = mutableListOf<KeywordRule>()
        categoriesAndKeywords.categories.forEachIndexed { index, cat ->
            val allKeywords = cat.keywordsManual + cat.keywordsData
            for (rawKw in allKeywords) {
                val normKw = KeywordNormaliser.normalise(rawKw)
                if (normKw.isNotBlank()) {
                    val tokens = normKw.split(" ").toTypedArray()
                    list.add(
                        KeywordRule(
                            categoryId = cat.id,
                            rawKeyword = rawKw,
                            normalisedKeyword = normKw,
                            tokens = tokens,
                            tokenCount = tokens.size,
                            charCount = normKw.length,
                            categoryOrder = index
                        )
                    )
                }
            }
        }
        val sortedList = list.sortedWith(
            compareByDescending<KeywordRule> { it.tokenCount }
                .thenByDescending { it.charCount }
                .thenBy { it.categoryOrder }
        )
        rules = sortedList.toTypedArray()

        val singleMap = mutableMapOf<String, MutableList<KeywordRule>>()
        for (rule in sortedList) {
            if (rule.tokenCount == 1) {
                singleMap.getOrPut(rule.tokens[0]) { mutableListOf() }.add(rule)
            }
        }
        singleTokenMap = singleMap
    }

    fun categorise(
        rawMerchant: String,
        userMappings: Map<String, String> = emptyMap()
    ): CategoryMatch? {
        val normMerchant = KeywordNormaliser.normalise(rawMerchant)
        if (normMerchant.isBlank()) return null

        userMappings[normMerchant]?.let { userCatId ->
            return CategoryMatch(categoryId = userCatId, matchedKeyword = normMerchant)
        }

        val merchantTokens = normMerchant.split(" ")
        val merchantTokenCount = merchantTokens.size

        var bestMatch: KeywordRule? = null

        // 1. Multi-token rules search
        for (i in 0 until rules.size) {
            val rule = rules[i]
            if (rule.tokenCount < 2) break
            if (rule.tokenCount > merchantTokenCount) continue

            val limit = merchantTokenCount - rule.tokenCount
            for (pos in 0..limit) {
                var matches = true
                for (j in 0 until rule.tokenCount) {
                    if (merchantTokens[pos + j] != rule.tokens[j]) {
                        matches = false
                        break
                    }
                }
                if (matches) {
                    if (bestMatch == null || isBetter(rule, bestMatch)) {
                        bestMatch = rule
                    }
                }
            }
        }

        // 2. Single-token rules lookup
        for (token in merchantTokens) {
            val candidateRules = singleTokenMap[token] ?: continue
            for (rule in candidateRules) {
                if (bestMatch == null || isBetter(rule, bestMatch)) {
                    bestMatch = rule
                }
            }
        }

        return bestMatch?.let { CategoryMatch(categoryId = it.categoryId, matchedKeyword = it.rawKeyword) }
    }

    private fun isBetter(candidate: KeywordRule, currentBest: KeywordRule): Boolean {
        if (candidate.tokenCount != currentBest.tokenCount) {
            return candidate.tokenCount > currentBest.tokenCount
        }
        if (candidate.charCount != currentBest.charCount) {
            return candidate.charCount > currentBest.charCount
        }
        return candidate.categoryOrder < currentBest.categoryOrder
    }
}
