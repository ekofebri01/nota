package com.ekofebri.nota.utils

import androidx.compose.ui.graphics.Color
import com.ekofebri.nota.models.Nota
import com.ekofebri.nota.models.NotaCategoryRule
import com.ekofebri.nota.models.NotaItemInput
import com.ekofebri.nota.models.Product
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentCyan
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.AccentPurple
import com.ekofebri.nota.ui.theme.AccentRose
import com.ekofebri.nota.ui.theme.TextGray
import kotlin.math.abs

object NotaCategoryEngine {

    const val DEFAULT_FALLBACK_CATEGORY = "Umum"

    fun defaultRules(): List<NotaCategoryRule> = listOf(
        NotaCategoryRule(
            id = "rule_tingwe",
            categoryName = "Tingwe",
            keywords = listOf("tingwe surya", "tingwe jarum", "tingwe"),
            priority = 100,
            isDefaultFallback = false
        ),
        NotaCategoryRule(
            id = "rule_umum",
            categoryName = DEFAULT_FALLBACK_CATEGORY,
            keywords = listOf("tembakau samsu", "papir samsu", "filter", "lem"),
            priority = 10,
            isDefaultFallback = true
        )
    )

    fun sortedRules(rules: List<NotaCategoryRule>): List<NotaCategoryRule> {
        val source = rules.ifEmpty { defaultRules() }
        return source.sortedWith(
            compareBy<NotaCategoryRule> { it.isDefaultFallback }
                .thenByDescending { it.priority }
                .thenBy { it.categoryName.lowercase() }
        )
    }

    fun getFallbackCategory(rules: List<NotaCategoryRule>): String {
        return rules.firstOrNull { it.isDefaultFallback && it.categoryName.isNotBlank() }
            ?.categoryName?.trim()
            ?: DEFAULT_FALLBACK_CATEGORY
    }

    fun resolveNotaCategory(
        items: List<NotaItemInput>,
        products: List<Product>,
        rules: List<NotaCategoryRule>
    ): String {
        val activeRules = sortedRules(rules)
        val fallbackCategory = getFallbackCategory(activeRules)
        val nonEmptyItems = items.filter { it.name.isNotBlank() }
        if (nonEmptyItems.isEmpty()) return fallbackCategory

        val productCategoryMap = HashMap<String, String>(products.size)
        products.forEach { product ->
            val key = normalizeText(product.name)
            val cat = product.category.trim()
            if (key.isNotEmpty() && cat.isNotEmpty()) {
                productCategoryMap[key] = cat
            }
        }

        val rulePriorityByCat = HashMap<String, Int>()
        val ruleFallbackByCat = HashMap<String, Boolean>()
        activeRules.forEach { rule ->
            val key = rule.categoryName.trim().lowercase()
            if (key.isNotEmpty()) {
                rulePriorityByCat[key] = rule.priority
                ruleFallbackByCat[key] = rule.isDefaultFallback
            }
        }

        data class Candidate(
            val category: String,
            val priority: Int,
            val isFallback: Boolean,
            val matchLength: Int
        )

        val candidates = mutableListOf<Candidate>()

        for (item in nonEmptyItems) {
            val normName = normalizeText(item.name)
            if (normName.isEmpty()) continue

            val matchedRule = findBestMatchingRule(normName, activeRules)
            val productCat = productCategoryMap[normName]
            val productCatLower = productCat?.lowercase().orEmpty()
            val productIsSpecialized = !productCat.isNullOrBlank() &&
                productCatLower != fallbackCategory.lowercase()

            when {
                matchedRule != null && !matchedRule.first.isDefaultFallback -> {
                    candidates += Candidate(
                        category = matchedRule.first.categoryName.trim(),
                        priority = matchedRule.first.priority,
                        isFallback = false,
                        matchLength = matchedRule.second
                    )
                }
                productIsSpecialized && productCat != null -> {
                    val customPrio = rulePriorityByCat[productCatLower] ?: 55
                    val isFb = ruleFallbackByCat[productCatLower] ?: false
                    candidates += Candidate(
                        category = productCat,
                        priority = customPrio,
                        isFallback = isFb,
                        matchLength = normName.length
                    )
                }
                matchedRule != null -> {
                    candidates += Candidate(
                        category = matchedRule.first.categoryName.trim(),
                        priority = matchedRule.first.priority,
                        isFallback = matchedRule.first.isDefaultFallback,
                        matchLength = matchedRule.second
                    )
                }
                !productCat.isNullOrBlank() -> {
                    candidates += Candidate(
                        category = productCat,
                        priority = rulePriorityByCat[productCatLower] ?: 10,
                        isFallback = productCatLower == fallbackCategory.lowercase(),
                        matchLength = 0
                    )
                }
            }
        }

        if (candidates.isEmpty()) return fallbackCategory

        val winner = candidates.sortedWith(
            compareBy<Candidate> { it.isFallback }
                .thenByDescending { it.priority }
                .thenByDescending { it.matchLength }
        ).first()

        return winner.category.ifBlank { fallbackCategory }
    }

    fun inferProductCategory(
        productName: String,
        rules: List<NotaCategoryRule>,
        fallback: String = DEFAULT_FALLBACK_CATEGORY
    ): String {
        val normName = normalizeText(productName)
        if (normName.isEmpty()) return fallback
        val activeRules = sortedRules(rules)
        val matched = findBestMatchingRule(normName, activeRules)
        return matched?.first?.categoryName?.trim()?.ifBlank { fallback } ?: fallback
    }

    fun collectAvailableCategories(
        rules: List<NotaCategoryRule>,
        notas: List<Nota>,
        products: List<Product>
    ): List<String> {
        val activeRules = sortedRules(rules)
        val result = linkedMapOf<String, String>()

        // Put non-fallback rules first
        activeRules.filter { !it.isDefaultFallback }.forEach { rule ->
            val trimmed = rule.categoryName.trim()
            if (trimmed.isNotEmpty()) {
                result.putIfAbsent(trimmed.lowercase(), trimmed)
            }
        }

        // Add any extra categories found in notas or products before fallback "Umum"
        notas.forEach { nota ->
            val cat = nota.resolvedCategory()
            if (!cat.equals(DEFAULT_FALLBACK_CATEGORY, ignoreCase = true)) {
                result.putIfAbsent(cat.lowercase(), cat)
            }
        }
        products.forEach { product ->
            val cat = product.category.trim()
            if (cat.isNotEmpty() && !cat.equals(DEFAULT_FALLBACK_CATEGORY, ignoreCase = true)) {
                result.putIfAbsent(cat.lowercase(), cat)
            }
        }

        // Finally ensure fallback rules (e.g. Umum) appear
        activeRules.filter { it.isDefaultFallback }.forEach { rule ->
            val trimmed = rule.categoryName.trim()
            if (trimmed.isNotEmpty()) {
                result.putIfAbsent(trimmed.lowercase(), trimmed)
            }
        }
        result.putIfAbsent(DEFAULT_FALLBACK_CATEGORY.lowercase(), DEFAULT_FALLBACK_CATEGORY)

        return result.values.toList()
    }

    private fun findBestMatchingRule(
        normalizedItemName: String,
        sortedRules: List<NotaCategoryRule>
    ): Pair<NotaCategoryRule, Int>? {
        val matches = mutableListOf<Pair<NotaCategoryRule, Int>>()
        for (rule in sortedRules) {
            if (rule.categoryName.isBlank()) continue
            var bestLen = 0
            for (rawKw in rule.keywords) {
                val kw = normalizeText(rawKw)
                if (kw.isEmpty()) continue
                if (matchesKeyword(normalizedItemName, kw) && kw.length > bestLen) {
                    bestLen = kw.length
                }
            }
            if (bestLen > 0) {
                matches += rule to bestLen
            }
        }
        if (matches.isEmpty()) return null
        return matches.sortedWith(
            compareBy<Pair<NotaCategoryRule, Int>> { it.first.isDefaultFallback }
                .thenByDescending { it.first.priority }
                .thenByDescending { it.second }
        ).first()
    }

    private fun matchesKeyword(normalizedText: String, normalizedKeyword: String): Boolean {
        if (normalizedText == normalizedKeyword) return true
        return if (normalizedKeyword.contains(' ')) {
            normalizedText.contains(normalizedKeyword)
        } else {
            val regex = Regex("(?:^|\\s|[^a-z0-9])${Regex.escape(normalizedKeyword)}(?:$|\\s|[^a-z0-9])")
            regex.containsMatchIn(normalizedText)
        }
    }

    private fun normalizeText(text: String): String {
        return text.trim().lowercase().replace(Regex("\\s+"), " ")
    }

    fun getCategoryAccentColor(category: String): Color {
        val trimmed = category.trim().lowercase()
        return when (trimmed) {
            "tingwe" -> AccentCyan
            "umum", "" -> TextGray
            else -> {
                val palette = listOf(
                    AccentPurple,
                    AccentEmerald,
                    AccentAmber,
                    AccentBlue,
                    AccentRose,
                    AccentCyan
                )
                palette[abs(trimmed.hashCode()) % palette.size]
            }
        }
    }
}
