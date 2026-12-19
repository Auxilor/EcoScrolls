package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.api.EcoScrollsApi
import wiki.ecohub.ecoscrolls.commands.CommandServices
import wiki.ecohub.ecoscrolls.commands.ecoScrollsCommand
import wiki.ecohub.ecoscrolls.commands.inscribeCommand
import wiki.ecohub.ecoscrolls.core.api.EcoScrollsServices
import wiki.ecohub.ecoscrolls.core.error.LoadReport
import wiki.ecohub.ecoscrolls.core.event.BukkitEventDispatcher
import wiki.ecohub.ecoscrolls.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecoscrolls.core.registry.CategoryOptions
import wiki.ecohub.ecoscrolls.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoscrolls.inscription.integration.InscriptionSettings
import wiki.ecohub.ecoscrolls.inscription.integration.ScrollDragAndDrop
import wiki.ecohub.ecoscrolls.inscription.integration.ScrollLimitArgParser
import wiki.ecohub.ecoscrolls.inscription.integration.ScrollLimitPlaceholders
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.inscription.service.ScrollInscriptionService
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitService
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitStore
import wiki.ecohub.ecoscrolls.inscription.ui.InscriptionTable
import wiki.ecohub.ecoscrolls.libreforge.LibreforgeRegistrations
import wiki.ecohub.ecoscrolls.scrolls.integration.ScrollFinder
import wiki.ecohub.ecoscrolls.scrolls.integration.ScrollLoader
import wiki.ecohub.ecoscrolls.scrolls.integration.ScrollPlaceholders
import wiki.ecohub.ecoscrolls.scrolls.integration.ScrollSettings
import wiki.ecohub.ecoscrolls.scrolls.integration.ScrollTag
import wiki.ecohub.ecoscrolls.scrolls.integration.ScrollTypeLoader
import wiki.ecohub.ecoscrolls.scrolls.integration.TypesYml
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollCatalogueService
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItemStore
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollLevel
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollTypeService
import wiki.ecohub.ecoscrolls.scrolls.ui.ScrollDisplay
import wiki.ecohub.ecoscrolls.scrolls.ui.ScrollText
import wiki.ecohub.ecoscrolls.targets.integration.TargetLoader
import wiki.ecohub.ecoscrolls.targets.integration.TargetsYml
import wiki.ecohub.ecoscrolls.targets.service.TargetService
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
