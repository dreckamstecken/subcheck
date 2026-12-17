package de.subcheck.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Data integrity checks for the knowledge base: IDs, rule references,
 * duplicate pair keys and non-empty texts.
 */
class DataIntegrityTest {

    @Test
    fun substanceIdsAreUnique() {
        val dupes = Substances.all.groupBy { it.id }
            .filter { it.value.size > 1 }
            .keys
        assertTrue("Duplicate substance ids: $dupes", dupes.isEmpty())
    }

    @Test
    fun substanceNamesAreNotEmpty() {
        for (s in Substances.all) {
            assertTrue("Empty DE name: ${s.id}", s.nameDe.isNotBlank())
            assertTrue("Empty EN name: ${s.id}", s.nameEn.isNotBlank())
            assertTrue("Empty emoji: ${s.id}", s.emoji.isNotBlank())
        }
    }

    @Test
    fun ruleReferencesExist() {
        for (rule in Interactions.rules) {
            assertNotNull("Unknown substance '${rule.a}' in rule ${rule.key}", Substances.byId(rule.a))
            assertNotNull("Unknown substance '${rule.b}' in rule ${rule.key}", Substances.byId(rule.b))
        }
    }

    @Test
    fun rulePairKeysAreUnique() {
        val dupes = Interactions.rules.groupBy { it.key }
            .filter { it.value.size > 1 }
            .mapKeys { it.value.first().key }
        assertTrue("Duplicate pair keys: ${dupes.keys}", dupes.isEmpty())
    }

    @Test
    fun ruleTextsAreNotEmpty() {
        for (rule in Interactions.rules) {
            assertTrue("Empty DE text: ${rule.key}", rule.textDe.isNotBlank())
            assertTrue("Empty EN text: ${rule.key}", rule.textEn.isNotBlank())
        }
    }

    @Test
    fun amplifierSourcesExistAndTextsFilled() {
        for (amp in Interactions.amplifiers) {
            assertNotNull("Unknown amplifier source '${amp.sourceId}'", Substances.byId(amp.sourceId))
            assertTrue("Empty DE text: ${amp.sourceId}", amp.textDe.isNotBlank())
            assertTrue("Empty EN text: ${amp.sourceId}", amp.textEn.isNotBlank())
        }
    }

    @Test
    fun knownBenzoOpioidPairIsDangerous() {
        val diazepam = Substances.byId("diazepam")
        val tramadol = Substances.byId("tramadol")
        assertNotNull(diazepam)
        assertNotNull(tramadol)
        if (diazepam != null && tramadol != null) {
            val result = Interactions.find(diazepam, tramadol)
            assertNotNull("Expected a result for benzo x opioid", result)
            assertEquals(Severity.DANGEROUS, result?.severity)
        }
    }
}