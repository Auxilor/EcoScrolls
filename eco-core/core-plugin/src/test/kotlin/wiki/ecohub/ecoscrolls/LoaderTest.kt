package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.core.error.LoadReport
import wiki.ecohub.ecoscrolls.scrolls.integration.ScrollTypeLoader
import wiki.ecohub.ecoscrolls.scrolls.integration.TypesYml
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollTypeService
import wiki.ecohub.ecoscrolls.targets.integration.TargetLoader
import wiki.ecohub.ecoscrolls.targets.integration.TargetsYml
import wiki.ecohub.ecoscrolls.targets.service.AllTarget
import wiki.ecohub.ecoscrolls.targets.service.TargetService
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin

class LoaderTest {
    private val report = LoadReport().apply { quiet = true }
    private val plugin = mockk<EcoPlugin>(relaxed = true) {
        every { langYml.getFormattedString("all") } returns "All"
    }

    @Test
    fun `bad slot skips the target`() {
        val config = mockk<Config> {
            every { getString("id") } returns "swords"
            every { getString("slot") } returns "nope"
        }
        val targetsYml = mockk<TargetsYml> { every { getSubsections("targets") } returns listOf(config) }
        val targets = TargetService()

        TargetLoader(plugin, targetsYml, targets, report).reload()

        assertNull(targets.find("swords"))
        assertEquals("All", targets.find(AllTarget.ALL)?.displayName)
        assertEquals(1, report.violationCount)
        assertEquals("Loaded 0 targets (1 violation - see above)", report.summary())
    }

    @Test
    fun `targets load with limits`() {
        val config = mockk<Config> {
            every { getString("id") } returns "swords"
            every { getString("slot") } returns "mainhand"
            every { getFormattedString("display-name") } returns "Swords"
            every { getStrings("items") } returns listOf("diamond_sword")
            every { getIntOrNull("scroll-limit") } returns 4
            every { getStringOrNull("scroll-limit") } returns "4"
        }
        val targetsYml = mockk<TargetsYml> { every { getSubsections("targets") } returns listOf(config) }
        val targets = TargetService()

        TargetLoader(plugin, targetsYml, targets, report).reload()

        val swords = targets.find("swords")
        assertEquals("Swords", swords?.displayName)
        assertEquals(4, swords?.scrollLimitFor(mockk()))
        assertEquals("Loaded 1 targets", report.summary())
    }

    @Test
    fun `types load from types yml`() {
        val config = mockk<Config> {
            every { getString("id") } returns "enchant"
            every { getFormattedString("display-name") } returns "Enchant"
            every { getInt("limit") } returns 2
        }
        val typesYml = mockk<TypesYml> { every { getSubsections("types") } returns listOf(config) }
        val types = ScrollTypeService()

        ScrollTypeLoader(typesYml, types, report).reload()

        assertEquals(2, types.find("enchant")?.limit)
        assertEquals("Enchant", types.find("enchant")?.displayName)
        assertEquals("Loaded 1 scroll types", report.summary())
    }

    @Test
    fun `report counts and resets`() {
        report.recordLoaded("targets", 2)
        report.recordLoaded("scrolls", 5)
        report.recordViolation()
        report.recordViolation()

        assertEquals("Loaded 2 targets, 5 scrolls (2 violations - see above)", report.summary())
        report.reset()
        assertEquals("Loaded nothing", report.summary())
    }
}
