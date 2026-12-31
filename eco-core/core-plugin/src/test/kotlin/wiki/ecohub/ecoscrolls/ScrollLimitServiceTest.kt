package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.inscription.model.UNLIMITED
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitService
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitStore
import wiki.ecohub.ecoscrolls.targets.service.Target
import wiki.ecohub.ecoscrolls.targets.service.TargetService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ScrollLimitServiceTest {
    private val item = mockk<ItemStack>()
    private val inscribed = FakeInscribed()
    private var stored: Int? = null
    private var bonus = 0
    private val store = mockk<ScrollLimitStore> {
        every { storedLimit(any<ItemStack>()) } answers { stored }
        every { bonus(any()) } answers { bonus }
        every { setBonus(any(), any()) } answers { bonus = secondArg() }
    }

    private fun limits(targets: List<Target> = emptyList(), global: Int = UNLIMITED) = ScrollLimitService(
        inscribed.store,
        mockk<TargetService> { every { targetsOf(any()) } returns targets },
        store
    ) { global }

    @Test
    fun `base uses target limits`() {
        assertEquals(2, limits(listOf(target(limit = 4), target(limit = 2), target(limit = null))).getBaseLimit(item))
    }

    @Test
    fun `base uses the global limit`() {
        assertEquals(3, limits(listOf(target(limit = 9)), global = 3).getBaseLimit(item))
    }

    @Test
    fun `stored limit overrides`() {
        stored = 6

        assertEquals(6, limits(listOf(target(limit = 1))).getBaseLimit(item))
    }

    @Test
    fun `limit adds the bonus`() {
        bonus = 2

        assertEquals(5, limits(global = 3).getLimit(item))
    }

    @Test
    fun `used sums scroll costs`() {
        inscribed.put(scroll("a"), 3)
        inscribed.put(scroll("b", levelsPerLimit = 2), 3)
        inscribed.put(scroll("c", levelsPerLimit = 0), 3)

        assertEquals(3, limits().getUsedLimit(item))
    }

    @Test
    fun `free is limit minus used`() {
        inscribed.put(scroll("a"), 1)

        assertEquals(2, limits(global = 3).getFreeLimit(item))
    }

    @Test
    fun `exceeds on the next cost`() {
        val sharpness = scroll("a", levelsPerLimit = 2)
        inscribed.put(sharpness, 2)
        inscribed.put(scroll("b"), 1)

        assertTrue(limits(global = 2).exceeds(item, sharpness, 2))
        assertFalse(limits(global = 2).exceeds(item, sharpness, 1))
    }

    @Test
    fun `add limit stores the bonus`() {
        assertTrue(limits(global = 3).addLimit(item, 2.0))
        assertEquals(2, bonus)
    }

    @Test
    fun `stored limit is set`() {
        every { store.setStoredLimit(any<ItemStack>(), any()) } answers { stored = secondArg() }

        limits().setStoredLimit(item, 4)

        assertEquals(4, limits().getStoredLimit(item))
        assertEquals(4, limits().getBaseLimit(item))
    }

    @Test
    fun `bonus is read`() {
        bonus = -2

        assertEquals(-2, limits(global = 5).getBonusLimit(item))
        assertEquals(3, limits(global = 5).getLimit(item))
    }

    @Test
    fun `unlimited items take no bonus`() {
        assertFalse(limits().addLimit(item, 2.0))
        verify(exactly = 0) { store.setBonus(any(), any()) }
    }
}
