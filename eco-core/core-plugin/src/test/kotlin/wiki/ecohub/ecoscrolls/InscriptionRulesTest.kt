package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionDenialReason
import wiki.ecohub.ecoscrolls.api.scroll.ScrollRelations
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitService
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollType
import io.mockk.every
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InscriptionRulesTest {
    private val item = mockk<ItemStack>()
    private val inscribed = FakeInscribed()
    private var overLimit = false
    private val limits = mockk<ScrollLimitService> {
        every { exceeds(any(), any(), any()) } answers { overLimit }
    }

    private fun rules(vararg loaded: Scroll) = InscriptionRules(scrollServiceOf(*loaded), inscribed.store, limits)

    private fun targeted(
        id: String,
        relations: ScrollRelations = relations(),
        type: ScrollType? = null,
        matches: Boolean = true
    ) = scroll(id = id, relations = relations, type = type, targets = listOf(target(matches = matches)))

    @Test
    fun `fresh item can inscribe`() {
        val sharpness = targeted("sharpness")

        assertNull(rules(sharpness).denialReason(item, sharpness))
        assertTrue(rules(sharpness).canInscribe(item, sharpness))
    }

    @Test
    fun `untargeted item is denied`() {
        val sharpness = targeted("sharpness", matches = false)

        assertEquals(InscriptionDenialReason.OTHER, rules(sharpness).denialReason(item, sharpness))
        assertFalse(rules(sharpness).matchesTarget(item, sharpness))
    }

    @Test
    fun `max level is denied`() {
        val sharpness = targeted("sharpness")
        inscribed.put(sharpness, 3)

        assertEquals(InscriptionDenialReason.MAX_LEVEL, rules(sharpness).denialReason(item, sharpness))
    }

    @Test
    fun `over the limit is denied`() {
        val sharpness = targeted("sharpness")
        overLimit = true

        assertEquals(InscriptionDenialReason.GLOBAL_LIMIT, rules(sharpness).denialReason(item, sharpness))
    }

    @Test
    fun `conflicts either way`() {
        val sharpness = targeted("sharpness", relations = relations(conflicts = listOf("smite")))
        val smite = targeted("smite")
        inscribed.put(smite, 1)

        assertEquals(InscriptionDenialReason.OTHER, rules(sharpness, smite).denialReason(item, sharpness))
        inscribed.levels = setOf(sharpness.getLevel(1))
        assertEquals(InscriptionDenialReason.OTHER, rules(sharpness, smite).denialReason(item, smite))
    }

    @Test
    fun `requirement needs the level`() {
        val base = targeted("base")
        val upgrade = targeted("upgrade", relations = relations(requirements = mapOf("base" to 2)))
        inscribed.put(base, 1)

        assertEquals(InscriptionDenialReason.OTHER, rules(base, upgrade).denialReason(item, upgrade))
        inscribed.put(base, 2)
        assertNull(rules(base, upgrade).denialReason(item, upgrade))
    }

    @Test
    fun `requirement defaults to one`() {
        val base = targeted("base")
        val upgrade = targeted("upgrade", relations = relations(requirements = mapOf("base" to null)))

        assertEquals(InscriptionDenialReason.OTHER, rules(base, upgrade).denialReason(item, upgrade))
        inscribed.put(base, 1)
        assertNull(rules(base, upgrade).denialReason(item, upgrade))
    }

    @Test
    fun `unloaded requirement fails`() {
        val upgrade = targeted("upgrade", relations = relations(requirements = mapOf("gone" to 1)))

        assertEquals(InscriptionDenialReason.OTHER, rules(upgrade).denialReason(item, upgrade))
    }

    @Test
    fun `type limit counts others`() {
        val enchant = ScrollType(id = "enchant", displayName = "Enchant", limit = 1)
        val sharpness = targeted("sharpness", type = enchant)
        val smite = targeted("smite", type = enchant)
        inscribed.put(smite, 1)

        assertEquals(InscriptionDenialReason.TYPE_LIMIT, rules(sharpness, smite).denialReason(item, sharpness))
        assertNull(rules(sharpness, smite).denialReason(item, smite))
    }

    @Test
    fun `no item multiplier is one`() {
        val sharpness = targeted("sharpness")

        assertEquals(1.0, rules(sharpness).priceMultiplier(null, sharpness))
        assertEquals(1.0, rules(sharpness).priceMultiplier(item, sharpness))
    }
}
