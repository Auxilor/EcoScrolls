package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.api.event.ScrollInscribeEvent
import wiki.ecohub.ecoscrolls.api.event.ScrollTryInscribeEvent
import wiki.ecohub.ecoscrolls.api.inscription.InscriptionDenialReason
import wiki.ecohub.ecoscrolls.inscription.integration.InscriptionSettings
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InscriptionServiceTest {
    private val item = mockk<ItemStack>()
    private val player = mockk<Player>(relaxed = true)
    private val sharpness = scroll("sharpness")
    private val price = sharpness.inscription.price
    private val inscribed = FakeInscribed()
    private val rules = mockk<InscriptionRules> {
        every { canInscribe(any(), any()) } returns true
        every { notMetConditions(any(), any(), any()) } returns emptyList()
        every { canAfford(any(), any(), any()) } returns true
        every { priceMultiplier(any(), any()) } returns 2.0
        every { denialReason(any(), any()) } returns null
    }
    private val settings = mockk<InscriptionSettings> {
        every { applyEffects } returns null
        every { denyEffects } returns null
        every { inscribeSound } returns null
        every { failSound } returns null
        every { message(any()) } answers { "message ${firstArg<String>()}" }
    }

    private fun service(events: RecordingEvents = RecordingEvents()) =
        InscriptionService(rules, inscribed.store, settings, events)

    @Test
    fun `inscribe adds one level`() {
        service().inscribe(item, sharpness)
        service().inscribe(item, sharpness)

        assertEquals(2, inscribed.levels.single().level)
    }

    @Test
    fun `inscribe keeps other scrolls`() {
        val smite = scroll("smite")
        inscribed.put(smite, 1)

        service().inscribe(item, sharpness)

        assertEquals(listOf("smite", "sharpness"), inscribed.levels.map { it.scroll.id })
    }

    @Test
    fun `inscribe removes requirements`() {
        val base = scroll("base")
        val upgrade = scroll(
            "upgrade",
            relations = relations(requirements = mapOf("base" to 1), removeRequirements = true)
        )
        inscribed.put(base, 1)

        service().inscribe(item, upgrade)

        assertEquals(listOf("upgrade"), inscribed.levels.map { it.scroll.id })
    }

    @Test
    fun `inscribe keeps requirements`() {
        val base = scroll("base")
        val upgrade = scroll("upgrade", relations = relations(requirements = mapOf("base" to 1)))
        inscribed.put(base, 1)

        service().inscribe(item, upgrade)

        assertEquals(listOf("base", "upgrade"), inscribed.levels.map { it.scroll.id })
    }

    @Test
    fun `try inscribe fires both events`() {
        val events = RecordingEvents()

        assertTrue(service(events).tryInscribe(item, sharpness, player))

        assertEquals(1, inscribed.levels.single().level)
        assertTrue(events.fired[0] is ScrollTryInscribeEvent)
        val inscribeEvent = events.fired[1] as ScrollInscribeEvent
        assertSame(sharpness, inscribeEvent.scroll)
        assertSame(item, inscribeEvent.itemStack)
        verify { price.pay(player, 2.0) }
    }

    @Test
    fun `cancelled try does nothing`() {
        val events = RecordingEvents { it is ScrollTryInscribeEvent }

        assertFalse(service(events).tryInscribe(item, sharpness, player))

        assertTrue(inscribed.levels.isEmpty())
        assertEquals(1, events.fired.size)
        verify(exactly = 0) { rules.canInscribe(any(), any()) }
        verify(exactly = 0) { player.sendMessage(any<String>()) }
    }

    @Test
    fun `denied sends the reason`() {
        every { rules.canInscribe(any(), any()) } returns false
        every { rules.denialReason(any(), any()) } returns InscriptionDenialReason.MAX_LEVEL
        val events = RecordingEvents()

        assertFalse(service(events).tryInscribe(item, sharpness, player))

        verify { player.sendMessage("message denied-max-level") }
        assertTrue(events.fired.none { it is ScrollInscribeEvent })
        verify(exactly = 0) { price.pay(any(), any()) }
    }

    @Test
    fun `other denial has no message`() {
        every { rules.canInscribe(any(), any()) } returns false
        every { rules.denialReason(any(), any()) } returns InscriptionDenialReason.OTHER

        service().tryInscribe(item, sharpness, player)

        verify(exactly = 0) { player.sendMessage(any<String>()) }
    }

    @Test
    fun `cannot afford is told`() {
        every { rules.canAfford(any(), any(), any()) } returns false

        assertFalse(service().tryInscribe(item, sharpness, player))

        assertTrue(inscribed.levels.isEmpty())
        verify { player.sendMessage("message denied-cannot-afford") }
    }

    @Test
    fun `attempt fires no events`() {
        val events = RecordingEvents()

        assertTrue(service(events).attempt(item, sharpness, player).inscribed)
        assertTrue(events.fired.isEmpty())
    }
}
