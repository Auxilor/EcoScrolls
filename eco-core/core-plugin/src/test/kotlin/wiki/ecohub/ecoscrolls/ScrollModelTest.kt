package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionDenialReason
import wiki.ecohub.ecoscrolls.scrolls.model.InscriptionCheck
import wiki.ecohub.ecoscrolls.scrolls.model.denialReason
import wiki.ecohub.ecoscrolls.scrolls.model.limitCost
import wiki.ecohub.ecoscrolls.scrolls.model.sortByLoreOrder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ScrollModelTest {
    private enum class Failing { TARGET, MAX_LEVEL, LIMIT, CONFLICT, REQUIREMENT, TYPE }

    private fun check(vararg failing: Failing) = denialReason(
        InscriptionCheck(
            matchesTarget = Failing.TARGET !in failing,
            atMaxLevel = Failing.MAX_LEVEL in failing,
            exceedsLimit = Failing.LIMIT in failing,
            conflicts = Failing.CONFLICT in failing,
            requirementsMet = Failing.REQUIREMENT !in failing,
            typeFull = Failing.TYPE in failing
        )
    )

    @Test
    fun `no level costs nothing`() {
        assertEquals(0, limitCost(level = 0, levelsPerLimit = null))
        assertEquals(0, limitCost(level = -2, levelsPerLimit = 3))
    }

    @Test
    fun `default cost is one`() {
        assertEquals(1, limitCost(level = 1, levelsPerLimit = null))
        assertEquals(1, limitCost(level = 9, levelsPerLimit = null))
    }

    @Test
    fun `cost per levels per limit`() {
        assertEquals(1, limitCost(level = 1, levelsPerLimit = 2))
        assertEquals(1, limitCost(level = 2, levelsPerLimit = 2))
        assertEquals(2, limitCost(level = 3, levelsPerLimit = 2))
        assertEquals(3, limitCost(level = 5, levelsPerLimit = 2))
    }

    @Test
    fun `zero levels per limit is free`() {
        assertEquals(0, limitCost(level = 4, levelsPerLimit = 0))
        assertEquals(0, limitCost(level = 4, levelsPerLimit = -1))
    }

    @Test
    fun `passing check has no reason`() {
        assertNull(check())
    }

    @Test
    fun `target miss wins over all`() {
        assertEquals(
            InscriptionDenialReason.OTHER,
            check(Failing.TARGET, Failing.LIMIT, Failing.CONFLICT, Failing.TYPE)
        )
    }

    @Test
    fun `limit before conflicts`() {
        assertEquals(InscriptionDenialReason.GLOBAL_LIMIT, check(Failing.LIMIT, Failing.CONFLICT))
    }

    @Test
    fun `max level ignores limit`() {
        assertEquals(InscriptionDenialReason.MAX_LEVEL, check(Failing.MAX_LEVEL, Failing.LIMIT))
    }

    @Test
    fun `conflicts and requirements`() {
        assertEquals(InscriptionDenialReason.OTHER, check(Failing.CONFLICT, Failing.TYPE))
        assertEquals(InscriptionDenialReason.OTHER, check(Failing.REQUIREMENT))
    }

    @Test
    fun `type limit before max level`() {
        assertEquals(InscriptionDenialReason.TYPE_LIMIT, check(Failing.TYPE, Failing.MAX_LEVEL))
    }

    @Test
    fun `denial message keys`() {
        assertEquals("denied-type-limit", InscriptionDenialReason.TYPE_LIMIT.messageKey)
        assertEquals("denied-max-level", InscriptionDenialReason.MAX_LEVEL.messageKey)
        assertEquals("denied-global-limit", InscriptionDenialReason.GLOBAL_LIMIT.messageKey)
        assertNull(InscriptionDenialReason.OTHER.messageKey)
    }

    @Test
    fun `empty lore order keeps order`() {
        assertEquals(listOf("b", "a"), sortByLoreOrder(values = listOf("b", "a"), order = emptyList()) { it })
    }

    @Test
    fun `lore order with other slot`() {
        val values = listOf("x" to null, "a" to "combat", "b" to "tool", "c" to "unknown")

        val sorted = sortByLoreOrder(values, listOf("tool", "other", "combat")) { it.second }

        assertEquals(listOf("b", "x", "c", "a"), sorted.map { it.first })
    }

    @Test
    fun `lore order without other`() {
        val values = listOf("x" to null, "a" to "combat", "b" to "combat", "c" to "tool")

        val sorted = sortByLoreOrder(values, listOf("tool", "combat")) { it.second }

        assertEquals(listOf("c", "a", "b", "x"), sorted.map { it.first })
    }
}
