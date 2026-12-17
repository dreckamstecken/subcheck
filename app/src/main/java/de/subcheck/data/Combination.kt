package de.subcheck.data

/**
 * Tag-based analysis for combinations of 2+ substances.
 *
 * Pairwise rules cover the classic pairs; these hints cover emergent
 * effects that only appear when several substances stack in the same
 * direction (e.g. multiple sedatives, stimulants masking depressants).
 */
data class CombinationHint(
    val id: String,
    val severity: Severity,
    val textDe: String,
    val textEn: String,
) {
    fun text(german: Boolean) = if (german) textDe else textEn
}

object Combination {

    /** Returns hints for the selected substances based on their effect tags. */
    fun hints(subs: List<Substance>): List<CombinationHint> {
        if (subs.size < 2) return emptyList()
        val counts = mutableMapOf<Tag, Int>()
        for (s in subs) for (t in s.tags) counts[t] = (counts[t] ?: 0) + 1

        fun count(t: Tag) = counts[t] ?: 0

        val hints = mutableListOf<CombinationHint>()

        if (count(Tag.SEDATIVE) >= 2) {
            hints += CombinationHint(
                id = "sedstack", severity = Severity.MODERATE,
                textDe = "Mehrere sedierende Substanzen: additive Müdigkeit, ggf. Schwindel.",
                textEn = "Multiple sedating substances: additive drowsiness, possibly dizzy.",
            )
        }
        if (count(Tag.STIMULANT) >= 2) {
            hints += CombinationHint(
                id = "stimstack", severity = Severity.MODERATE,
                textDe = "Mehrere Stimulanzien: erhöhter Herzrasen, Unruhe, evtl. Angst.",
                textEn = "Multiple stimulants: increased heart racing, restlessness, possibly anxiety.",
            )
        }
        if (count(Tag.DEPRESSANT) >= 2) {
            hints += CombinationHint(
                id = "depressstack", severity = Severity.MODERATE,
                textDe = "Mehrere dämpfende Substanzen: additive Verlangsamung von Atem- und Kreislauf.",
                textEn = "Multiple depressant substances: additive slowing of breathing and circulation.",
            )
        }
        if (count(Tag.HANGOVER) >= 2) {
            hints += CombinationHint(
                id = "hangoverstack", severity = Severity.MINOR,
                textDe = "Mehrere Kater-Verursacher: Next-Day-Müdigkeit deutlich wahrscheinlicher.",
                textEn = "Multiple hangover contributors: next-day grogginess much more likely.",
            )
        }
        if (count(Tag.STIMULANT) >= 1 && count(Tag.DEPRESSANT) >= 1) {
            hints += CombinationHint(
                id = "stimmask", severity = Severity.MODERATE,
                textDe = "Stimulans überdeckt Dämpfung: Man fühlt sich nüchterner als man ist — Dosis im Blick behalten.",
                textEn = "Stimulant masks depression: you feel more sober than you are — keep an eye on the dose.",
            )
        }
        if (count(Tag.SEROTONERGIC) >= 2) {
            hints += CombinationHint(
                id = "serostack", severity = Severity.MODERATE,
                textDe = "Mehrere serotonerge Substanzen: Serotonin-Last — auf Zeichen eines Serotonin-Syndroms achten.",
                textEn = "Multiple serotonergic substances: serotonin load — watch for signs of serotonin syndrome.",
            )
        }
        if (count(Tag.OPIOID) >= 2) {
            hints += CombinationHint(
                id = "opioidstack", severity = Severity.MODERATE,
                textDe = "Mehrere Opioide: additive Schmerzlinderung, Müdigkeit und Atemdämpfung.",
                textEn = "Multiple opioids: additive pain relief, drowsiness and breathing suppression.",
            )
        }
        if (count(Tag.VASODILATOR) >= 2) {
            hints += CombinationHint(
                id = "vasostack", severity = Severity.MINOR,
                textDe = "Mehrere gefäßerweiternde Substanzen: Flushing und Neigung zu niedrigerem Blutdruck.",
                textEn = "Multiple vasodilating substances: flushing and tendency toward lower blood pressure.",
            )
        }
        if (count(Tag.PSYCHEDELIC) >= 2) {
            hints += CombinationHint(
                id = "psychstack", severity = Severity.MINOR,
                textDe = "Überlappende psychedelische Effekte: Gesamtwirkung kann stärker sein als erwartet.",
                textEn = "Overlapping psychedelic effects: total effect can be stronger than expected.",
            )
        }
        if (count(Tag.METABOLIC) >= 2) {
            hints += CombinationHint(
                id = "metastack", severity = Severity.MINOR,
                textDe = "Mehrere Substanzen konkurrieren um den Leberabbau: Wirkungen können sich verstärken oder verlängern.",
                textEn = "Multiple substances compete for liver metabolism: effects may intensify or last longer.",
            )
        }
        if (count(Tag.GABA) >= 2) {
            hints += CombinationHint(
                id = "gabastack", severity = Severity.MODERATE,
                textDe = "Mehrere GABAerge Substanzen (Benzos, GHB/GBL, Phenibut, Kava …) gleichzeitig: additive Beruhigung, Sedierung und motorische Schwäche.",
                textEn = "Multiple GABAergic substances (benzos, GHB/GBL, phenibut, kava …) at once: additive calming, sedation and reduced motor skills.",
            )
        }
        if (subs.size >= 5) {
            hints += CombinationHint(
                id = "toomany", severity = Severity.MODERATE,
                textDe = "Viele Substanzen gleichzeitig: Auch ohne direkte Paar-Interaktion können sich Effekte überschlagen. Reihenfolge und Dosierungen im Blick behalten.",
                textEn = "Many substances at once: effects can pile up even without direct pair interactions. Keep track of order and dosages.",
            )
        }
        return hints
    }
}