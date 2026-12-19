package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionsManager
import wiki.ecohub.ecoscrolls.api.item.ScrollItemsManager
import wiki.ecohub.ecoscrolls.api.limit.ScrollLimitsManager
import wiki.ecohub.ecoscrolls.api.menu.ScrollMenusManager
import wiki.ecohub.ecoscrolls.api.scroll.InscriptionOptions
import wiki.ecohub.ecoscrolls.api.scroll.ScrollRequirement
import wiki.ecohub.ecoscrolls.core.api.EcoScrollsServices
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollCatalogueService
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollType
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollTypeService
import wiki.ecohub.ecoscrolls.targets.service.AllTarget
import wiki.ecohub.ecoscrolls.targets.service.TargetService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CatalogueServicesTest {
    private val enchant = ScrollType(id = "enchant", displayName = "Enchant", limit = 2)
    private val swords = target("swords", limit = 3)
    private val sharpness = scroll("sharpness", type = enchant, targets = listOf(swords))
    private val types = ScrollTypeService().apply { reload(listOf(enchant)) }
    private val targets = TargetService().apply { reload(listOf(swords), "Everything") }
    private val scrolls = scrollServiceOf(sharpness, scroll("smite"))
    private val catalogue = ScrollCatalogueService(scrolls, types, targets)

    @Test
    fun `every manager is exposed`() {
        val items = mockk<ScrollItemsManager>()
        val inscriptions = mockk<InscriptionsManager>()
        val limits = mockk<ScrollLimitsManager>()
        val menus = mockk<ScrollMenusManager>()

        val api = EcoScrollsServices(catalogue, items, inscriptions, limits, menus)

        assertSame(catalogue, api.scrolls)
        assertSame(items, api.items)
        assertSame(inscriptions, api.inscriptions)
        assertSame(limits, api.limits)
        assertSame(menus, api.menus)
    }

    @Test
    fun `scrolls are found by id`() {
        assertSame(sharpness, catalogue.getScroll("sharpness"))
        assertNull(catalogue.getScroll("gone"))
        assertEquals(listOf("sharpness", "smite"), catalogue.getScrolls().map { it.id })
    }

    @Test
    fun `loaded resolves by id`() {
        assertSame(sharpness, scrolls.loaded(scroll("sharpness")))
        assertNull(scrolls.loaded(scroll("gone")))
        assertNull(scrolls.find(null))
    }

    @Test
    fun `types are found by id`() {
        assertSame(enchant, catalogue.getType("enchant"))
        assertNull(catalogue.getType("rune"))
        assertEquals(listOf(enchant), catalogue.getTypes().toList())
        assertEquals("Enchant", enchant.displayName)
        assertEquals(2, enchant.limit)
    }

    @Test
    fun `targets are found by id`() {
        assertSame(swords, catalogue.getTarget("swords"))
        assertNotNull(catalogue.getTarget(AllTarget.ALL))
        assertEquals(setOf("swords", "all"), catalogue.getTargets().map { it.id }.toSet())
    }

    @Test
    fun `targets of an item`() {
        val item = mockk<ItemStack>()
        val matching = mockk<TargetService> { every { targetsOf(item) } returns listOf(swords) }

        assertEquals(listOf(swords), ScrollCatalogueService(scrolls, types, matching).getTargetsOf(item))
    }

    @Test
    fun `scroll reads its config`() {
        assertEquals("SHARPNESS", sharpness.name)
        assertEquals("SHARPNESS", sharpness.looks.name)
        assertEquals(3, sharpness.maxLevel)
        assertEquals(1, sharpness.maxUses)
        assertNull(sharpness.levelsPerLimit)
        assertSame(enchant, sharpness.type)
        assertEquals(listOf(swords), sharpness.targets)
        assertEquals(InscriptionOptions(true, true, null), sharpness.inscriptionOptions)
    }

    @Test
    fun `scroll relations are read`() {
        val upgrade = scroll(
            "upgrade",
            relations = relations(conflicts = listOf("smite"), requirements = mapOf("sharpness" to 2))
        )

        assertEquals(listOf("smite"), upgrade.relations.conflicts)
        assertEquals(listOf(ScrollRequirement("sharpness", 2)), upgrade.relations.requirements)
        assertFalse(upgrade.relations.removeRequirements)
        assertTrue(upgrade.conflictsWith(scroll("smite")))
    }

    @Test
    fun `types swap on reload`() {
        types.reload(listOf(ScrollType(id = "rune", displayName = "Rune", limit = 1)))

        assertNull(types.find("enchant"))
        assertEquals(1, types.find("rune")?.limit)
    }

    @Test
    fun `types compare by id`() {
        assertEquals(
            ScrollType(id = "rune", displayName = "A", limit = 1),
            ScrollType(id = "rune", displayName = "B", limit = 2)
        )
    }

    @Test
    fun `all target matches no limit`() {
        val all = targets.find(AllTarget.ALL) as? AllTarget
        val item = mockk<ItemStack>()
        every { swords.items } returns emptyList()

        assertEquals("Everything", all?.displayName)
        assertNull(all?.scrollLimitFor(item))
        assertEquals(3, swords.scrollLimitFor(item))
    }
}
