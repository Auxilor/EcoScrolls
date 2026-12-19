package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.api.limit.ScrollLimitsManager
import wiki.ecohub.ecoscrolls.inscription.model.UNLIMITED
import wiki.ecohub.ecoscrolls.inscription.ui.InscriptionTable
import wiki.ecohub.ecoscrolls.targets.service.Target
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

class ApiEdgesTest {
    @Test
    fun `table before build is closed`() {
        val table = InscriptionTable(mockk(), mockk(), mockk(), mockk())

        assertDoesNotThrow { table.openInscriptionTable(mockk<Player>()) }
    }

    @Test
    fun `targets match their items`() {
        val sword = mockk<ItemStack>()
        val target = object : Target {
            override val id = "swords"
            override val displayName = "Swords"
            override val slot = mockk<SlotType>()
            override val items = listOf(
                mockk<TestableItem> { every { matches(any()) } answers { firstArg<Any?>() === sword } }
            )

            override fun scrollLimitFor(itemStack: ItemStack): Int? = null
        }

        assertTrue(target.matches(sword))
        assertFalse(target.matches(mockk()))
    }

    @Test
    fun `unlimited is the api value`() {
        assertEquals(ScrollLimitsManager.UNLIMITED, UNLIMITED)
    }
}
