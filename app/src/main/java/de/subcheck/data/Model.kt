package de.subcheck.data

enum class Category { PSYCHOPHARMA, MEDICINE, DRUG, HERB }

/** Broad effect tags used for combination analysis (3+ substances). */
enum class Tag {
    STIMULANT,        // makes you active / alert
    DEPRESSANT,       // slows the body down (incl. alcohol)
    SEDATIVE,         // makes you sleepy / drowsy
    EUPHORIC,         // boosts mood / euphoria
    EMPATHOGENIC,     // raises empathy / openness (entactogens)
    PSYCHEDELIC,      // alters perception / consciousness
    DISSOCIATIVE,     // detachment from body or surroundings
    CANNABINOID,      // cannabis-like effects
    SEROTONERGIC,     // raises serotonin activity
    OPIOID,           // opioid receptor effects
    VASODILATOR,      // widens blood vessels (flushing)
    VASOCONSTRICTOR,  // narrows blood vessels
    HANGOVER,         // contributes to next-day grogginess
    ANTIHISTAMINE,    // H1 blockade (drowsiness)
    CHOLINERGIC,      // acetylcholine activity
    GABA,             // GABA-A / GABA-B activity (benzos, GHB, phenibut, kava …)
    METABOLIC,        // competes for liver metabolism (CYP effects)
}

data class Substance(
    val id: String,
    val nameDe: String,
    val nameEn: String,
    val category: Category,
    val emoji: String,
    val tags: Set<Tag> = emptySet(),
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

/**
 * A general amplifying effect: one substance makes another one's effects
 * stronger, regardless of the specific pair rule. Evaluated for every
 * combination of substances.
 */
data class Amplifier(
    val sourceId: String,
    /** Predicate selecting which substances the source amplifies. */
    val targets: (Substance) -> Boolean,
    val severity: Severity,
    val textDe: String,
    val textEn: String,
) {
    fun text(german: Boolean) = if (german) textDe else textEn
}
