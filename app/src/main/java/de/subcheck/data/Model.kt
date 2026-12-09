package de.subcheck.data

enum class Category { PSYCHOPHARMA, MEDICINE, DRUG, HERB }

data class Substance(
    val id: String,
    val nameDe: String,
    val nameEn: String,
    val category: Category,
    val emoji: String,
) {
    fun name(german: Boolean) = if (german) nameDe else nameEn
}

enum class Severity { DANGEROUS, MODERATE, MINOR }

data class InteractionRule(
    val a: String,
    val b: String,
    val severity: Severity,
    val textDe: String,
    val textEn: String,
) {
    val key: String get() = listOf(a, b).sorted().joinToString("+")
    fun text(german: Boolean) = if (german) textDe else textEn
}
