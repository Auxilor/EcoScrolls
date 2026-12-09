package com.willfp.ecoscrolls

import com.willfp.ecoscrolls.api.EcoScrollsApi
import com.willfp.ecoscrolls.commands.CommandServices
import com.willfp.ecoscrolls.commands.ecoScrollsCommand
import com.willfp.ecoscrolls.commands.inscribeCommand
import com.willfp.ecoscrolls.core.api.EcoScrollsServices
import com.willfp.ecoscrolls.core.error.LoadReport
import com.willfp.ecoscrolls.core.event.BukkitEventDispatcher
import com.willfp.ecoscrolls.core.placeholders.PlaceholderRegistrar
import com.willfp.ecoscrolls.core.registry.CategoryOptions
import com.willfp.ecoscrolls.core.registry.ConfigDrivenRegistry
import com.willfp.ecoscrolls.inscription.integration.InscriptionSettings
import com.willfp.ecoscrolls.inscription.integration.ScrollDragAndDrop
import com.willfp.ecoscrolls.inscription.integration.ScrollLimitArgParser
import com.willfp.ecoscrolls.inscription.integration.ScrollLimitPlaceholders
import com.willfp.ecoscrolls.inscription.service.InscriptionRules
import com.willfp.ecoscrolls.inscription.service.InscriptionService
import com.willfp.ecoscrolls.inscription.service.ScrollInscriptionService
import com.willfp.ecoscrolls.inscription.service.ScrollLimitService
import com.willfp.ecoscrolls.inscription.service.ScrollLimitStore
import com.willfp.ecoscrolls.inscription.ui.InscriptionTable
import com.willfp.ecoscrolls.libreforge.LibreforgeRegistrations
import com.willfp.ecoscrolls.scrolls.integration.ScrollFinder
import com.willfp.ecoscrolls.scrolls.integration.ScrollLoader
import com.willfp.ecoscrolls.scrolls.integration.ScrollPlaceholders
import com.willfp.ecoscrolls.scrolls.integration.ScrollSettings
import com.willfp.ecoscrolls.scrolls.integration.ScrollTag
import com.willfp.ecoscrolls.scrolls.integration.ScrollTypeLoader
import com.willfp.ecoscrolls.scrolls.integration.TypesYml
import com.willfp.ecoscrolls.scrolls.service.InscribedScrollStore
import com.willfp.ecoscrolls.scrolls.service.Scroll
import com.willfp.ecoscrolls.scrolls.service.ScrollCatalogueService
import com.willfp.ecoscrolls.scrolls.service.ScrollItemStore
import com.willfp.ecoscrolls.scrolls.service.ScrollLevel
import com.willfp.ecoscrolls.scrolls.service.ScrollService
import com.willfp.ecoscrolls.scrolls.service.ScrollTypeService
import com.willfp.ecoscrolls.scrolls.ui.ScrollDisplay
import com.willfp.ecoscrolls.scrolls.ui.ScrollText
import com.willfp.ecoscrolls.targets.integration.TargetLoader
import com.willfp.ecoscrolls.targets.integration.TargetsYml
import com.willfp.ecoscrolls.targets.service.TargetService
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.block.guard.preventPlacing
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.menus.drag.DragAndDropHandlers
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerHolderPlaceholderProvider
import wiki.ecohub.rules.holder.registerHolderProvider
import wiki.ecohub.ui.display.DisplayModule

/** Composition root: wiring only. */
class EcoScrollsPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }

    private val targets = TargetService()
    private val types = ScrollTypeService()
    private val targetLoader = TargetLoader(this, TargetsYml(this), targets, report)
    private val typeLoader = ScrollTypeLoader(TypesYml(this), types, report)

    private val scrollRegistry: ConfigDrivenRegistry<Scroll> = ConfigDrivenRegistry(
        id = "scroll",
        directory = "scrolls",
        displayName = "scrolls",
        loader = ScrollLoader(this, types, targets, ::scrollItemStore),
        report = report,
        options = CategoryOptions(onBeforeReload = ::reloadTargetsAndTypesFirst)
    )

    private val scrolls = ScrollService(scrollRegistry)
    private val itemStore = ScrollItemStore(scrolls)
    private val inscribed = InscribedScrollStore(scrolls)
    private val limitStore = ScrollLimitStore()

    private val scrollSettings = ScrollSettings(this)
    private val inscriptionSettings = InscriptionSettings(this)
    private val limits = ScrollLimitService(inscribed, targets, limitStore) { inscriptionSettings.globalScrollLimit }
    private val rules = InscriptionRules(scrolls, inscribed, limits)
    private val inscription = InscriptionService(rules, inscribed, inscriptionSettings, BukkitEventDispatcher)

    private val text = ScrollText(itemStore, inscribed)
    private val table = InscriptionTable(this, itemStore, rules, inscription)
    private val placeholderRegistrar = PlaceholderRegistrar(this)

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(scrollRegistry)

    override fun handleEnable() {
        LibreforgeRegistrations(scrolls, types, inscribed, limits, rules, inscription).register()

        Items.registerTag(ScrollTag(this, scrolls, itemStore))
        Items.registerArgParser(ScrollLimitArgParser(limitStore))

        registerHolderProvider(ScrollFinder(inscribed).toHolderProvider())
        registerHolderPlaceholderProvider<ScrollLevel> { holder, _ -> listOf(NamedValue("level", holder.level)) }

        DragAndDropHandlers.register(ScrollDragAndDrop(itemStore, rules, inscription, inscriptionSettings))

        preventPlacing { itemStore.scrollOf(it) != null }

        server.servicesManager.register(
            EcoScrollsApi::class.java,
            EcoScrollsServices(
                scrolls = ScrollCatalogueService(scrolls, types, targets),
                items = itemStore,
                inscriptions = ScrollInscriptionService(scrolls, inscribed, rules, inscription),
                limits = limits,
                menus = table
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        table.rebuild()
        inscriptionSettings.reload()
        scrollSettings.reload()
        placeholderRegistrar.registerAll(listOf(ScrollPlaceholders(scrolls, text), ScrollLimitPlaceholders(limits)))

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun handleDisable() {
        DragAndDropHandlers.unregisterAll("ecoscrolls")
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        ecoScrollsCommand(CommandServices(scrolls, inscribed, rules, inscription, table)),
        inscribeCommand(table)
    )

    override fun loadDisplayModules(): List<DisplayModule> = listOf(
        ScrollDisplay(this, itemStore, inscribed, text, scrollSettings)
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_scrolls") { scrolls.all().size },
        EcoMetricsChart.SingleLine("total_scroll_types") { types.all().size },
        EcoMetricsChart.SingleLine("total_targets") { targets.all().size },
        EcoMetricsChart.SingleLine("inscription_scroll_limit") { configYml.getInt("inscription.scroll-limit") },
        EcoMetricsChart.SimplePie("discover_recipes") {
            if (configYml.getBool("discover-recipes")) "enabled" else "disabled"
        }
    )

    private fun scrollItemStore(): ScrollItemStore = itemStore

    private fun reloadTargetsAndTypesFirst() {
        for (scroll in scrolls.all()) {
            scroll.item.recipe?.let { Recipes.unregister(it) }
        }

        targetLoader.reload()
        typeLoader.reload()
    }
}
