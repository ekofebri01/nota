package com.ekofebri.nota.utils

import androidx.compose.ui.graphics.Color
import com.ekofebri.nota.models.Nota
import com.ekofebri.nota.models.NotaCategoryRule
import com.ekofebri.nota.models.NotaItemInput
import com.ekofebri.nota.models.Product
import com.ekofebri.nota.models.calculateItemSubtotal
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentCyan
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.AccentPurple
import com.ekofebri.nota.ui.theme.AccentRose
import com.ekofebri.nota.ui.theme.TextGray
import kotlin.math.abs

data class NotaCategoryBreakdown(
    val categorySubtotals: Map<String, Long>,
    val orderedCategories: List<String>
) {
    fun containsCategory(category: String): Boolean {
        return orderedCategories.any { it.equals(category, ignoreCase = true) }
    }

    fun subtotalFor(category: String): Long {
        return categorySubtotals.entries
            .firstOrNull { it.key.equals(category, ignoreCase = true) }
            ?.value ?: 0L
    }
}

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

    fun buildProductCategoryLookup(products: List<Product>): Map<String, String> {
        val lookup = HashMap<String, String>(products.size)
        products.forEach { product ->
            val key = normalizeText(product.name)
            val cat = product.category.trim()
            if (key.isNotEmpty() && cat.isNotEmpty()) {
                lookup[key] = cat
            }
        }
        return lookup
    }

    fun resolveItemCategory(
        itemName: String,
        productCategoryMap: Map<String, String>,
        sortedRules: List<NotaCategoryRule>,
        fallbackCategory: String = DEFAULT_FALLBACK_CATEGORY
    ): String {
        val normName = normalizeText(itemName)
        if (normName.isEmpty()) return fallbackCategory

        val productCat = productCategoryMap[normName]?.trim()
        if (!productCat.isNullOrBlank()) {
            return productCat
        }

        val matchedRule = findBestMatchingRule(normName, sortedRules)
        if (matchedRule != null) {
            return matchedRule.first.categoryName.trim().ifBlank { fallbackCategory }
        }

        return fallbackCategory
    }

    fun breakdownNotaRevenueByCategory(
        nota: Nota,
        productCategoryMap: Map<String, String>,
        sortedRules: List<NotaCategoryRule>,
        fallbackCategory: String = getFallbackCategory(sortedRules),
        notaFallbackSubtotal: Long = nota.subtotal
    ): NotaCategoryBreakdown {
        val nonEmptyItems = nota.items.filter { it.name.isNotBlank() }
        val notaLevelCategory = nota.category.trim().ifBlank { fallbackCategory }

        if (nonEmptyItems.isEmpty()) {
            val safeSubtotal = notaFallbackSubtotal.coerceAtLeast(0L)
            return NotaCategoryBreakdown(
                categorySubtotals = mapOf(notaLevelCategory to safeSubtotal),
                orderedCategories = listOf(notaLevelCategory)
            )
        }

        val canonicalNames = linkedMapOf<String, String>()
        val subtotalsByKey = linkedMapOf<String, Long>()
        val itemFallbackCat = if (!notaLevelCategory.equals(fallbackCategory, ignoreCase = true)) {
            notaLevelCategory
        } else {
            fallbackCategory
        }

        for (item in nonEmptyItems) {
            val resolvedCat = resolveItemCategory(
                itemName = item.name,
                productCategoryMap = productCategoryMap,
                sortedRules = sortedRules,
                fallbackCategory = itemFallbackCat
            )
            val key = resolvedCat.lowercase()
            canonicalNames.putIfAbsent(key, resolvedCat)

            val price = item.price.trim().replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0L
            val itemSubtotal = if (price > 0L) {
                calculateItemSubtotal(item.quantity.ifBlank { "1" }, price)
            } else {
                0L
            }
            subtotalsByKey[key] = (subtotalsByKey[key] ?: 0L) + itemSubtotal
        }

        val attributedSum = subtotalsByKey.values.sum()
        if (attributedSum == 0L && notaFallbackSubtotal > 0L) {
            val fallbackKey = notaLevelCategory.lowercase()
            canonicalNames.putIfAbsent(fallbackKey, notaLevelCategory)
            subtotalsByKey[fallbackKey] = notaFallbackSubtotal.coerceAtLeast(0L)
        }

        val orderedKeys = canonicalNames.keys.sortedByDescending { subtotalsByKey[it] ?: 0L }
        val orderedCategories = orderedKeys.map { canonicalNames.getValue(it) }
        val categorySubtotals = linkedMapOf<String, Long>()
        orderedKeys.forEach { key ->
            val displayName = canonicalNames.getValue(key)
            categorySubtotals[displayName] = subtotalsByKey[key] ?: 0L
        }

        return NotaCategoryBreakdown(
            categorySubtotals = categorySubtotals,
            orderedCategories = orderedCategories
        )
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

        val productCategoryMap = buildProductCategoryLookup(products)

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
            val productHasCategory = !productCat.isNullOrBlank()
            val productIsSpecialized = productHasCategory &&
                productCatLower != fallbackCategory.lowercase()

            when {
                productIsSpecialized && productCat != null -> {
                    val customPrio = rulePriorityByCat[productCatLower] ?: 75
                    val isFb = ruleFallbackByCat[productCatLower] ?: false
                    candidates += Candidate(
                        category = productCat,
                        priority = customPrio,
                        isFallback = isFb,
                        matchLength = normName.length
                    )
                }
                matchedRule != null && !matchedRule.first.isDefaultFallback -> {
                    candidates += Candidate(
                        category = matchedRule.first.categoryName.trim(),
                        priority = matchedRule.first.priority,
                        isFallback = false,
                        matchLength = matchedRule.second
                    )
                }
                productHasCategory && productCat != null -> {
                    candidates += Candidate(
                        category = productCat,
                        priority = rulePriorityByCat[productCatLower] ?: 20,
                        isFallback = productCatLower == fallbackCategory.lowercase(),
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
