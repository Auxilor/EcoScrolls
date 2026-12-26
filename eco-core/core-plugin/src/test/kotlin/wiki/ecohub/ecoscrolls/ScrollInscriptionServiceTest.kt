package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionDenialReason
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.inscription.service.ScrollInscriptionService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ScrollInscriptionServiceTest {
    private val item = mockk<ItemStack>()
    private val player = mockk<Player>()
    private val sharpness = scroll("sharpness")
    private val smite = scroll("smite")
    private val gone = scroll("gone")
    private val inscribed = FakeInscribed()
    private val rules = mockk<InscriptionRules> {
        every { denialReason(any(), any()) } returns InscriptionDenialReason.MAX_LEVEL
        every { canInscribe(any(), any(), any()) } returns true
    }
    private val inscription = mockk<InscriptionService> {
        every { tryInscribe(any(), any(), any()) } returns true
        every { inscribe(any(), any()) } answers { inscribed.put(secondArg(), 1) }
    }
    private val api = ScrollInscriptionService(scrollServiceOf(sharpness, smite), inscribed.store, rules, inscription)

    @Test
    fun `inscribed in order`() {
        inscribed.put(smite, 2)
        inscribed.put(sharpness, 1)

        assertEquals(listOf(smite to 2, sharpness to 1), api.getInscribed(item).toList())
    }

    @Test
    fun `level of loaded scrolls`() {
        inscribed.put(sharpness, 2)

        assertEquals(2, api.getLevel(item, scroll("sharpness")))
        assertEquals(0, api.getLevel(item, smite))
        assertEquals(0, api.getLevel(item, gone))
    }

    @Test
    fun `denial from the rules`() {
        assertEquals(InscriptionDenialReason.MAX_LEVEL, api.getDenialReason(item, sharpness))
        assertEquals(InscriptionDenialReason.OTHER, api.getDenialReason(item, gone))
    }

    @Test
    fun `passing denial is null`() {
        every { rules.denialReason(any(), any()) } returns null

        assertNull(api.getDenialReason(item, sharpness))
    }

    @Test
    fun `can inscribe needs loaded`() {
        assertTrue(api.canInscribe(item, sharpness, player))
        assertFalse(api.canInscribe(item, gone, player))
    }

    @Test
    fun `try inscribe goes through`() {
        assertTrue(api.tryInscribe(item, sharpness, player))
        assertFalse(api.tryInscribe(item, gone, player))
        verify(exactly = 1) { inscription.tryInscribe(item, sharpness, player) }
    }

    @Test
    fun `inscribe adds a level`() {
        assertTrue(api.inscribe(item, sharpness))
        assertFalse(api.inscribe(item, gone))
        assertEquals(1, inscribed.levels.single().level)
    }

    @Test
    fun `set level and take off`() {
        every { inscribed.store.setLevel(any(), any(), any()) } answers {
            inscribed.levels = inscribed.levels.filterTo(LinkedHashSet()) { level -> level.scroll != secondArg() }
            if (thirdArg<Int>() > 0) {
                inscribed.put(secondArg(), thirdArg())
            }
        }

        assertTrue(api.setLevel(item, sharpness, 3))
        assertEquals(3, api.getLevel(item, sharpness))
        assertFalse(api.setLevel(item, gone, 3))

        assertTrue(api.uninscribe(item, sharpness))
        assertEquals(0, api.getLevel(item, sharpness))
        assertFalse(api.uninscribe(item, sharpness))
    }
}
