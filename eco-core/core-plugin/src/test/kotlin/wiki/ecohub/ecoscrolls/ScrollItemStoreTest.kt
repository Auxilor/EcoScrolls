package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItemStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.fast
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ScrollItemStoreTest {
    private val sharpness = scroll("sharpness")
    private val store = ScrollItemStore(scrollServiceOf(sharpness))

    private fun scrollItem(uses: Int, amount: Int = 1) = fakeItem(amount).also { item ->
        store.setScroll(item.fast().persistentDataContainer, "sharpness")
        store.setUsesLeft(item, uses)
    }

    @Test
    fun `scroll items know their scroll`() {
        assertSame(sharpness, store.getScroll(scrollItem(uses = 1)))
        assertNull(store.getScroll(fakeItem()))
    }

    @Test
    fun `unloaded scrolls read as none`() {
        val item = fakeItem()
        store.setScroll(item.fast().persistentDataContainer, "gone")

        assertNull(store.getScroll(item))
    }

    @Test
    fun `uses left are stored`() {
        val item = scrollItem(uses = 3)

        assertEquals(3, store.getUsesLeft(item))
        store.setUsesLeft(item, 0)
        assertEquals(0, store.getUsesLeft(item))
    }

    @Test
    fun `use takes one use`() {
        val item = scrollItem(uses = 2, amount = 4)

        store.useScroll(item)

        assertEquals(1, store.getUsesLeft(item))
        assertEquals(4, item.amount)
    }

    @Test
    fun `last use takes one item`() {
        val item = scrollItem(uses = 1, amount = 4)

        store.useScroll(item)

        assertEquals(3, item.amount)
    }

    @Test
    fun `plain items are not used`() {
        val item = fakeItem(amount = 2)

        store.useScroll(item)

        assertEquals(2, item.amount)
    }

    @Test
    fun `create item sets the amount`() {
        val copy = mockk<ItemStack>(relaxed = true)
        every { sharpness.item.stack.clone() } returns copy

        assertSame(copy, store.createItem(sharpness, 4))
        verify { copy.amount = 4 }
    }

    @Test
    fun `unloaded scrolls make no item`() {
        assertNull(store.createItem(scroll("gone"), 1))
    }
}
