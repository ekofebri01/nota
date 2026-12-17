package com.ekofebri.nota.models

import kotlinx.serialization.Serializable

@Serializable
data class Nota(
    val id: String,
    val referenceCode: String = "",
    val customerName: String,
    val phoneNumber: String = "",
    val address: String = "",
    val customerLabel: String = "",
    val date: String,
    val total: String,
    val status: String,
    val subtotal: Long = 0L,
    val taxPercent: Double = 0.0,
    val discount: Long = 0L,
    val shippingCost: Long = 0L,
    val deposit: Long = 0L,
    val paymentMethod: String = "Tunai",
    val notes: String = "",
    val items: List<NotaItemInput> = emptyList(),
    val isPickedUp: Boolean = false,
    val category: String = ""
) {
    fun resolvedCategory(): String = category.trim().ifBlank { "Umum" }
}

@Serializable
data class NotaCategoryRule(
    val id: String,
    val categoryName: String,
    val keywords: List<String> = emptyList(),
    val priority: Int = 50,
    val isDefaultFallback: Boolean = false
)

@Serializable
data class NotaItemInput(
    val name: String = "",
    val quantity: String = "1",
    val unit: String = "",
    val price: String = "",
    val isDone: Boolean = false,
    val doneQuantity: Double? = null
)

fun parseQuantityAmount(raw: String): Double? {
    val normalized = raw.trim().replace(',', '.')
    if (normalized.isEmpty()) return null
    return normalized.toDoubleOrNull()
}

fun sanitizeDecimalInput(raw: String, maxDecimals: Int = 3): String {
    if (raw.isEmpty()) return ""
    val sb = StringBuilder()
    var hasComma = false
    var decimalDigits = 0
    for (ch in raw) {
        when {
            ch.isDigit() -> {
                if (hasComma) {
                    if (decimalDigits < maxDecimals) {
                        sb.append(ch)
                        decimalDigits++
                    }
                } else {
                    sb.append(ch)
                }
            }
            (ch == ',' || ch == '.') && !hasComma -> {
                if (sb.isEmpty()) {
                    sb.append('0')
                }
                sb.append(',')
                hasComma = true
            }
        }
    }
    return sb.toString()
}

fun NotaItemInput.parsedTotalQty(): Double {
    return parseQuantityAmount(quantity)?.takeIf { it > 0.0 } ?: 1.0
}

fun NotaItemInput.resolvedDoneQty(): Double {
    val total = parsedTotalQty()
    val raw = doneQuantity ?: if (isDone) total else 0.0
    return raw.coerceIn(0.0, total)
}

fun NotaItemInput.isFullyDone(): Boolean {
    return resolvedDoneQty() >= parsedTotalQty() - 1e-6
}

fun NotaItemInput.isPartiallyDone(): Boolean {
    val done = resolvedDoneQty()
    val total = parsedTotalQty()
    return done > 1e-6 && done < total - 1e-6
}

fun formatQuantityAmount(value: Double): String {
    val safe = if (value < 1e-6) 0.0 else value
    val rounded = kotlin.math.round(safe)
    return if (kotlin.math.abs(safe - rounded) < 1e-4) {
        rounded.toLong().toString()
    } else {
        java.math.BigDecimal.valueOf(safe)
            .setScale(3, java.math.RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
            .replace('.', ',')
    }
}

fun formatQuantityDisplay(raw: String, fallback: String = "1"): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return fallback
    val parsed = parseQuantityAmount(trimmed)
    return if (parsed != null && parsed >= 0.0) {
        formatQuantityAmount(parsed)
    } else {
        trimmed.replace('.', ',')
    }
}

fun calculateItemSubtotal(quantity: String, price: Long): Long {
    val qty = parseQuantityAmount(quantity)?.takeIf { it >= 0.0 } ?: 0.0
    return kotlin.math.round(qty * price).toLong().coerceAtLeast(0L)
}

@Serializable
data class Product(
    val id: String = "",
    val name: String = "",
    val price: Long = 0L,
    val unit: String = "Pcs",
    val category: String = "",
    val code: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class Customer(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val label: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomerSuggestion(
    val name: String,
    val phoneNumber: String = "",
    val address: String = "",
    val label: String = ""
)

data class CustomerProductSuggestion(
    val name: String,
    val unit: String = "Pack",
    val price: String = "",
    val purchaseCount: Int = 1,
    val lastRecencyScore: Long = 0L
) {
    fun toNotaItemInput(): NotaItemInput = NotaItemInput(
        name = name,
        quantity = "1",
        unit = unit.ifBlank { "Pack" },
        price = price
    )
}

@Serializable
data class BusinessProfile(
    val name: String = "",
    val address: String = "",
    val notes: String = "",
    val logoUri: String? = null,
    val bankName: String = "",
    val bankAccount: String = "",
    val bankHolder: String = "",
    val qrisUri: String? = null,
    val eWalletInfo: String = ""
)

@Serializable
data class InvoiceConfig(
    val template: String = "Modern",
    val paperSize: String = "58mm",
    val showLogo: Boolean = true,
    val showFooter: Boolean = true,
    val showSignature: Boolean = false
)

@Serializable
data class WhatsNewEntry(
    val version: String = "",
    val icon: String = "new_releases",
    val title: String,
    val description: String
)

fun normalizePaymentMethod(method: String?): String {
    val trimmed = method?.trim()
    return if (trimmed.isNullOrEmpty()) "Tunai" else trimmed
}

fun normalizeNotaStatus(status: String?): String {
    val trimmed = status?.trim()
    if (trimmed.isNullOrEmpty()) return "Lunas"
    return when (trimmed.lowercase()) {
        "lunas" -> "Lunas"
        "tagihan", "belum lunas", "piutang" -> "Tagihan"
        else -> trimmed
    }
}
