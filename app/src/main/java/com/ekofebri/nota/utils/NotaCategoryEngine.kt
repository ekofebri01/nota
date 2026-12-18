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

    private val WHITESPACE_REGEX = Regex("\\s+")
    private val NON_ALNUM_EDGE_REGEX = Regex("^[^\\p{L}0-9]+|[^\\p{L}0-9]+$")
    private val DIGITS_ONLY_REGEX = Regex("[^0-9]")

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
        val firstToken = trimmed.split(WHITESPACE_REGEX).firstOrNull().orEmpty()
        val cleanToken = firstToken.replace(NON_ALNUM_EDGE_REGEX, "")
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
        sortedRules: List<NotaCategoryRule> = emptyList(),
        fallbackCategory: String = DEFAULT_FALLBACK_CATEGORY,
        canonicalCategoryMap: Map<String, String> = emptyMap()
    ): String {
        val normName = normalizeText(itemName)
        if (normName.isEmpty()) return fallbackCategory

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

        for (item in nonEmptyItems) {
            val resolvedCat = resolveItemCategory(
                itemName = item.name,
                productCategoryMap = productCategoryMap,
                sortedRules = sortedRules,
                fallbackCategory = fallbackCategory,
                canonicalCategoryMap = canonicalCategoryMap
            )
            val key = resolvedCat.lowercase()
            canonicalNames.putIfAbsent(key, resolvedCat)

            val price = item.price.trim().replace(DIGITS_ONLY_REGEX, "").toLongOrNull() ?: 0L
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
            val price = item.price.trim().replace(DIGITS_ONLY_REGEX, "").toLongOrNull() ?: 0L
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
        val fallbackCategory = DEFAULT_FALLBACK_CATEGORY
        val detected = linkedMapOf<String, String>()

        // 1. Kategori otomatis murni dari kata pertama setiap item barang di nota
        notas.forEach { nota ->
            val nonEmptyItems = nota.items.filter { it.name.isNotBlank() }
            if (nonEmptyItems.isEmpty()) {
                val cat = nota.resolvedCategory()
                if (!cat.equals(fallbackCategory, ignoreCase = true)) {
                    detected.putIfAbsent(cat.lowercase(), cat)
                }
            } else {
                nonEmptyItems.forEach { item ->
                    val cat = resolveItemCategory(
                        itemName = item.name,
                        fallbackCategory = fallbackCategory
                    )
                    if (!cat.equals(fallbackCategory, ignoreCase = true)) {
                        detected.putIfAbsent(cat.lowercase(), cat)
                    }
                }
            }
        }

        // 2. Kategori otomatis murni dari kata pertama setiap produk di Master Produk
        products.forEach { product ->
            val resolvedProdCat = resolveItemCategory(
                itemName = product.name,
                fallbackCategory = fallbackCategory
            )
            if (resolvedProdCat.isNotEmpty() &&
                !resolvedProdCat.equals(fallbackCategory, ignoreCase = true)
            ) {
                detected.putIfAbsent(resolvedProdCat.lowercase(), resolvedProdCat)
            }
        }

        val sortedNamed = detected.values
            .sortedBy { it.lowercase() }
            .toMutableList()

        // 3. Kategori cadangan (Umum) di posisi paling akhir
        if (sortedNamed.none { it.equals(DEFAULT_FALLBACK_CATEGORY, ignoreCase = true) }) {
            sortedNamed.add(DEFAULT_FALLBACK_CATEGORY)
        }

        return sortedNamed
    }

    private fun normalizeText(text: String): String {
        return text.trim().lowercase().replace(WHITESPACE_REGEX, " ")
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
