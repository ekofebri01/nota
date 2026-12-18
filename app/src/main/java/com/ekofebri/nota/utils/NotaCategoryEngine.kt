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

    val LEGACY_UMUM_KEYWORDS = setOf("tembakau samsu", "papir samsu", "filter", "lem")

    fun defaultRules(): List<NotaCategoryRule> = listOf(
        NotaCategoryRule(
            id = "rule_tingwe",
            categoryName = "Tingwe",
            keywords = listOf("tingwe surya", "tingwe jarum", "tingwe"),
            priority = 50,
            isDefaultFallback = false
        ),
        NotaCategoryRule(
            id = "rule_umum",
            categoryName = DEFAULT_FALLBACK_CATEGORY,
            keywords = emptyList(),
            priority = 0,
            isDefaultFallback = true
        )
    )

    fun sortedRules(rules: List<NotaCategoryRule>): List<NotaCategoryRule> {
        val source = rules.ifEmpty { defaultRules() }
        return source.sortedWith(
            compareBy<NotaCategoryRule> { it.isDefaultFallback }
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

    fun buildCanonicalCategoryMap(rules: List<NotaCategoryRule>): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        rules.forEach { rule ->
            val trimmed = rule.categoryName.trim()
            if (trimmed.isNotEmpty()) {
                map.putIfAbsent(trimmed.lowercase(), trimmed)
            }
        }
        return map
    }

    fun extractFrontWordCategory(
        itemName: String,
        canonicalCategoryMap: Map<String, String> = emptyMap()
    ): String? {
        val trimmed = itemName.trim()
        if (trimmed.isEmpty()) return null
        val firstToken = trimmed.split(Regex("\\s+")).firstOrNull().orEmpty()
        val cleanToken = firstToken.replace(Regex("^[^\\p{L}0-9]+|[^\\p{L}0-9]+$"), "")
        if (cleanToken.length < 2 || !cleanToken.first().isLetter()) return null

        val lower = cleanToken.lowercase()
        canonicalCategoryMap[lower]?.let { return it }

        return lower.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(java.util.Locale.getDefault()) else ch.toString()
        }
    }

    fun resolveItemCategory(
        itemName: String,
        productCategoryMap: Map<String, String> = emptyMap(),
        sortedRules: List<NotaCategoryRule>,
        fallbackCategory: String = DEFAULT_FALLBACK_CATEGORY,
        canonicalCategoryMap: Map<String, String> = buildCanonicalCategoryMap(sortedRules)
    ): String {
        val normName = normalizeText(itemName)
        if (normName.isEmpty()) return fallbackCategory

        val matchedRule = findBestMatchingRule(normName, sortedRules)
        if (matchedRule != null) {
            return matchedRule.first.categoryName.trim().ifBlank { fallbackCategory }
        }

        val frontWord = extractFrontWordCategory(itemName, canonicalCategoryMap)
        if (!frontWord.isNullOrBlank()) {
            return frontWord
        }

        return fallbackCategory
    }

    fun breakdownNotaRevenueByCategory(
        nota: Nota,
        productCategoryMap: Map<String, String> = emptyMap(),
        sortedRules: List<NotaCategoryRule>,
        fallbackCategory: String = getFallbackCategory(sortedRules),
        notaFallbackSubtotal: Long = nota.subtotal,
        canonicalCategoryMap: Map<String, String> = buildCanonicalCategoryMap(sortedRules)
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
                fallbackCategory = itemFallbackCat,
                canonicalCategoryMap = canonicalCategoryMap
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

        val canonicalMap = buildCanonicalCategoryMap(activeRules)
        val displayByKey = linkedMapOf<String, String>()
        val weightByKey = linkedMapOf<String, Long>()

        for (item in nonEmptyItems) {
            val cat = resolveItemCategory(
                itemName = item.name,
                sortedRules = activeRules,
                fallbackCategory = fallbackCategory,
                canonicalCategoryMap = canonicalMap
            )
            val key = cat.lowercase()
            displayByKey.putIfAbsent(key, cat)
            val price = item.price.trim().replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0L
            val sub = if (price > 0L) calculateItemSubtotal(item.quantity.ifBlank { "1" }, price) else 1L
            weightByKey[key] = (weightByKey[key] ?: 0L) + sub
        }

        val topKey = displayByKey.keys
            .sortedWith(
                compareBy<String> { it == fallbackCategory.lowercase() }
                    .thenByDescending { weightByKey[it] ?: 0L }
            )
            .firstOrNull()

        return topKey?.let { displayByKey[it] } ?: fallbackCategory
    }

    fun inferProductCategory(
        productName: String,
        rules: List<NotaCategoryRule>,
        fallback: String = DEFAULT_FALLBACK_CATEGORY
    ): String {
        val activeRules = sortedRules(rules)
        return resolveItemCategory(
            itemName = productName,
            sortedRules = activeRules,
            fallbackCategory = fallback
        )
    }

    fun collectAvailableCategories(
        rules: List<NotaCategoryRule>,
        notas: List<Nota>,
        products: List<Product>
    ): List<String> {
        val activeRules = sortedRules(rules)
        val fallbackCategory = getFallbackCategory(activeRules)
        val canonicalMap = buildCanonicalCategoryMap(activeRules)
        val result = linkedMapOf<String, String>()

        // 1. Kategori dari aturan kata kunci non-fallback
        activeRules.filter { !it.isDefaultFallback }.forEach { rule ->
            val trimmed = rule.categoryName.trim()
            if (trimmed.isNotEmpty()) {
                result.putIfAbsent(trimmed.lowercase(), trimmed)
            }
        }

        // 2. Kategori otomatis dari seluruh item barang di nota (kata kunci + kata pertama produk)
        notas.forEach { nota ->
            val nonEmptyItems = nota.items.filter { it.name.isNotBlank() }
            if (nonEmptyItems.isEmpty()) {
                val cat = nota.resolvedCategory()
                if (!cat.equals(fallbackCategory, ignoreCase = true) && !cat.equals(DEFAULT_FALLBACK_CATEGORY, ignoreCase = true)) {
                    result.putIfAbsent(cat.lowercase(), cat)
                }
            } else {
                nonEmptyItems.forEach { item ->
                    val cat = resolveItemCategory(
                        itemName = item.name,
                        sortedRules = activeRules,
                        fallbackCategory = fallbackCategory,
                        canonicalCategoryMap = canonicalMap
                    )
                    if (!cat.equals(fallbackCategory, ignoreCase = true) && !cat.equals(DEFAULT_FALLBACK_CATEGORY, ignoreCase = true)) {
                        result.putIfAbsent(cat.lowercase(), cat)
                    }
                }
            }
        }

        // 3. Kategori dari produk (aturan + kata pertama nama produk)
        products.forEach { product ->
            val resolvedProdCat = resolveItemCategory(
                itemName = product.name,
                sortedRules = activeRules,
                fallbackCategory = product.category.trim().ifBlank { fallbackCategory },
                canonicalCategoryMap = canonicalMap
            )
            if (resolvedProdCat.isNotEmpty() &&
                !resolvedProdCat.equals(fallbackCategory, ignoreCase = true) &&
                !resolvedProdCat.equals(DEFAULT_FALLBACK_CATEGORY, ignoreCase = true)
            ) {
                result.putIfAbsent(resolvedProdCat.lowercase(), resolvedProdCat)
            }
        }

        // 4. Kategori cadangan (Umum) di posisi paling akhir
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
        rules: List<NotaCategoryRule>
    ): Pair<NotaCategoryRule, Int>? {
        val matches = mutableListOf<Pair<NotaCategoryRule, Int>>()
        for (rule in rules) {
            if (rule.isDefaultFallback || rule.categoryName.isBlank()) continue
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
            compareByDescending<Pair<NotaCategoryRule, Int>> { it.second }
                .thenBy { it.first.categoryName.lowercase() }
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
