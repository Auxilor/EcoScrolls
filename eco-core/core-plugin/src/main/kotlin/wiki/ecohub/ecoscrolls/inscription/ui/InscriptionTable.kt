package wiki.ecohub.ecoscrolls.inscription.ui

import wiki.ecohub.ecoscrolls.api.menu.ScrollMenusManager
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItemStore
import java.util.Optional
import org.bukkit.entity.Player
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.captiveSlot
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.menu.menuStateVar
import wiki.ecohub.modules.menus.helper.onEvent
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.slot.captive.CaptiveItem
import wiki.ecohub.modules.menus.slot.captive.CaptiveItemChangeEvent
import wiki.ecohub.modules.menus.slot.captive.addComponent
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.TriggerData

internal enum class InscriptionStatus {
    ALLOW,
    DENY,
    EMPTY
}

internal val Menu.status by menuStateVar(InscriptionStatus.EMPTY)

internal val Menu.scroll by menuStateVar<Optional<Scroll>>()

/** The `/inscribe` menu: a scroll slot, an item slot and a button that inscribes one with the other. */
class InscriptionTable(
    private val plugin: EcoPlugin,
    private val itemStore: ScrollItemStore,
    private val rules: InscriptionRules,
    private val inscription: InscriptionService
) : ScrollMenusManager {
    @Volatile
    private var menu: Menu? = null

    override fun openInscriptionTable(player: Player) {
        menu?.open(player)
    }

    /** Builds the menu again from config.yml `gui`. */
    fun rebuild() {
        val captured = CapturedItems(CaptiveItem(), CaptiveItem())
        val slots = InscriptionSlots(plugin, itemStore, rules, inscription, captured)

        menu = menu(plugin.configYml.getGUIRows("gui")) {
            allowChangingHeldItem()
            setTitle(plugin.configYml.getFormattedString("gui.title"))
            setIndicators(slots.indicator())
            setMask(plugin.configYml, "gui")

            val inscriber = slots.inscriber()
            for (location in plugin.configYml.getSlotLocations("gui.inscribe-slot")) {
                addComponent(row = location.row, column = location.column, component = inscriber)
            }

            addCaptive("gui.scroll-slot", captured.scrollItem)
            addCaptive("gui.item-slot", captured.item)
            addComponent(closeButton(plugin.configYml.getSubsection("gui.close")))

            onEvent<CaptiveItemChangeEvent> { player, menu, _ -> update(player, menu, captured) }

            addEffects()

            addCustomSlots(plugin.configYml, "gui")
        }
    }

    private fun MenuBuilder.setIndicators(indicator: IndicatorSlot) {
        for ((rowIndex, row) in plugin.configYml.getStrings("gui.indicator.pattern").withIndex()) {
            for (column in 1..COLUMNS) {
                if (row[column - 1] != '0') {
                    setSlot(row = rowIndex + 1, column = column, slot = indicator)
                }
            }
        }
    }

    private fun MenuBuilder.addCaptive(path: String, captive: CaptiveItem) {
        addComponent(
            row = plugin.configYml.getInt("$path.row"),
            column = plugin.configYml.getInt("$path.column"),
            slot = captiveSlot(),
            bindCaptive = captive
        )
    }

    private fun MenuBuilder.addEffects() {
        val context = ViolationContext(plugin, "Inscription Table")
        val openEffects = Effects.compileChain(
            plugin.configYml.getSubsections("gui.open-effects"),
            context.with("Open Effects")
        )
        val closeEffects = Effects.compileChain(
            plugin.configYml.getSubsections("gui.close-effects"),
            context.with("Close Effects")
        )

        onOpen { player, _ ->
            openEffects?.trigger(player.toDispatcher(), TriggerData(player = player))
        }

        onClose { event, menu ->
            val player = event.player as Player

            closeEffects?.trigger(player.toDispatcher(), TriggerData(player = player))

            DropQueue(player)
                .addItems(menu.getCaptiveItems(player))
                .setLocation(player.eyeLocation)
                .giveDirectly()
                .push()
        }
    }

    private fun update(player: Player, menu: Menu, captured: CapturedItems) {
        menu.scroll[player] = Optional.empty()
        val item = captured.item[player]
        val scroll = captured.scrollItem[player]?.let { itemStore.scrollOf(it) }

        menu.status[player] = when {
            item == null || captured.scrollItem[player] == null -> {
                InscriptionStatus.EMPTY
            }
            scroll == null || !scroll.inscription.inscriptionTable || !rules.canInscribe(item, scroll) -> {
                InscriptionStatus.DENY
            }
            else -> {
                menu.scroll[player] = Optional.of(scroll)
                if (rules.canInscribe(item, scroll, player)) InscriptionStatus.ALLOW else InscriptionStatus.DENY
            }
        }
    }
}

/** The two captive slots of one build of the table. */
internal class CapturedItems(
    val item: CaptiveItem,
    val scrollItem: CaptiveItem
)

private const val COLUMNS = 9
