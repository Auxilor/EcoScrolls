package com.willfp.ecoscrolls

import com.willfp.ecoscrolls.scrolls.service.ScrollType
import com.willfp.ecoscrolls.scrolls.service.ScrollTypeService
import com.willfp.ecoscrolls.targets.service.AllTarget
import com.willfp.ecoscrolls.targets.service.TargetService
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CatalogueServicesTest {
    @Test
    fun `scrolls are found by id`() {
        val sharpness = scroll("sharpness")
        val scrolls = scrollServiceOf(sharpness, scroll("smite"))

        assertSame(sharpness, scrolls.find("sharpness"))
        assertSame(sharpness, scrolls.getScroll("sharpness"))
        assertNull(scrolls.find("gone"))
        assertNull(scrolls.find(null))
        assertEquals(listOf("sharpness", "smite"), scrolls.getScrolls().map { it.id })
        assertEquals(scrolls.all(), scrolls.getScrolls())
    }

    @Test
    fun `types swap on reload`() {
        val types = ScrollTypeService()
        types.reload(listOf(ScrollType(id = "enchant", displayName = "Enchant", limit = 2)))
        types.reload(listOf(ScrollType(id = "rune", displayName = "Rune", limit = 1)))

        assertNull(types.find("enchant"))
        assertEquals(1, types.find("rune")?.limit)
        assertEquals(listOf("rune"), types.all().map { it.id })
    }

    @Test
    fun `types compare by id`() {
        assertEquals(
            ScrollType(id = "rune", displayName = "A", limit = 1),
            ScrollType(id = "rune", displayName = "B", limit = 2)
        )
    }

    @Test
    fun `targets add the all target`() {
        val targets = TargetService()
        val swords = target("swords")
        targets.reload(listOf(swords), "Everything")

        assertSame(swords, targets.find("swords"))
        val all = targets.find(AllTarget.ALL) as? AllTarget
        assertNotNull(all)
        assertEquals("Everything", all?.displayName)
        assertNull(all?.scrollLimitFor(mockk<ItemStack>()))
        assertTrue(targets.all().any { target -> target === all })
    }
}
