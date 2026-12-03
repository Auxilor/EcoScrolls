package com.willfp.ecoscrolls.gui

import com.willfp.ecoscrolls.plugin
import com.willfp.ecoscrolls.scrolls.Scroll
import com.willfp.ecoscrolls.scrolls.scroll
import com.willfp.ecoscrolls.scrolls.useScroll
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.fast
import wiki.ecohub.modules.menus.addCustomSlots
import wiki.ecohub.modules.menus.captiveSlot
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.getGUIRows
import wiki.ecohub.modules.menus.getSlotLocations
import wiki.ecohub.modules.menus.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.menuStateVar
import wiki.ecohub.modules.menus.onEvent
import wiki.ecohub.modules.menus.onLeftClick
import wiki.ecohub.modules.menus.setMask
import wiki.ecohub.modules.menus.slot
import wiki.ecohub.modules.menus.slot.CustomSlot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.captive.CaptiveItem
import wiki.ecohub.modules.menus.slot.captive.CaptiveItemChangeEvent
import wiki.ecohub.modules.menus.slot.captive.addComponent
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.formatEco
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

@Volatile
lateinit var inscriptionTable: Menu
    private set

private enum class InscriptionStatus {
    ALLOW,
    DENY,
    EMPTY
}

private val Menu.status by menuStateVar(InscriptionStatus.EMPTY)

private val Menu.scroll by menuStateVar<Optional<Scroll>>()

@Volatile
private lateinit var capturedItem: CaptiveItem

@Volatile
private lateinit var capturedScrollItem: CaptiveItem

internal fun updateInscribeMenu() {
    val newCapturedItem = CaptiveItem()
    val newCapturedScrollItem = CaptiveItem()

    val violationContext = ViolationContext(plugin, "Inscription Table")

    val openEffects = Effects.compileChain(
        plugin.configYml.getSubsections("gui.open-effects"),
        violationContext.with("Open Effects")
    )

    val closeEffects = Effects.compileChain(
        plugin.configYml.getSubsections("gui.close-effects"),
        violationContext.with("Close Effects")
    )

    val newInscriptionTable = menu(plugin.configYml.getGUIRows("gui")) {
        allowChangingHeldItem()

        setTitle(plugin.configYml.getFormattedString("gui.title"))

        val indicatorSlot = IndicatorSlot()
        val indicatorPattern = plugin.configYml.getStrings("gui.indicator.pattern")
        for (i in 1..indicatorPattern.size) {
            val row = indicatorPattern[i - 1]
            for (j in 1..9) {
                if (row[j - 1] != '0') {
                    setSlot(row = i, column = j, slot = indicatorSlot)
                }
            }
        }

        setMask(plugin.configYml, "gui")

        val inscriber = Inscriber()
        for (location in plugin.configYml.getSlotLocations("gui.inscribe-slot")) {
            addComponent(location.row, location.column, inscriber)
        }

        addComponent(
            plugin.configYml.getInt("gui.scroll-slot.row"),
            plugin.configYml.getInt("gui.scroll-slot.column"),
            captiveSlot(),
            bindCaptive = newCapturedScrollItem
        )

        addComponent(
            plugin.configYml.getInt("gui.item-slot.row"),
            plugin.configYml.getInt("gui.item-slot.column"),
            captiveSlot(),
            bindCaptive = newCapturedItem
        )

        addComponent(closeButton(plugin.configYml.getSubsection("gui.close")))

        onEvent<CaptiveItemChangeEvent> { player, menu, _ ->
            menu.scroll[player] = Optional.empty()
            val item = capturedItem[player]
            val scrollItem = capturedScrollItem[player]

            if (item == null || scrollItem == null) {
                menu.status[player] = InscriptionStatus.EMPTY
            } else {
                val scroll = scrollItem.scroll
                if (scroll == null || !scroll.isInscriptionTableEnabled) {
                    menu.status[player] = InscriptionStatus.DENY
                } else if (scroll.canInscribe(item)) {
                    menu.scroll[player] = Optional.of(scroll)
                    menu.status[player] = if (scroll.canInscribe(item, player)) {
                        InscriptionStatus.ALLOW
                    } else {
                        InscriptionStatus.DENY
                    }
                } else {
                    menu.status[player] = InscriptionStatus.DENY
                }
            }
        }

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

        addCustomSlots(plugin.configYml, "gui")
    }

    capturedItem = newCapturedItem
    capturedScrollItem = newCapturedScrollItem
    inscriptionTable = newInscriptionTable
}

private class IndicatorSlot : CustomSlot() {
    private val allowed = Items.lookup(plugin.configYml.getString("gui.indicator.allow-item")).getItem()
    private val denied = Items.lookup(plugin.configYml.getString("gui.indicator.deny-item")).getItem()

    init {
        create()
    }

    private fun create() {
        init(slot { player, menu ->
            val status = menu.status[player]

            when (status) {
                InscriptionStatus.ALLOW -> allowed
                else -> denied
            }
        })
    }
}

private class Inscriber : GUIComponent {
    private val allowSlot = AllowSlot()
    private val denySlot = DenySlot()
    private val emptySlot = EmptySlot()

    override fun getColumns() = 1
    override fun getRows() = 1

    override fun getSlotAt(row: Int, column: Int, player: Player, menu: Menu): Slot {
        val status = menu.status[player]

        return when (status) {
            InscriptionStatus.ALLOW -> allowSlot
            InscriptionStatus.DENY -> denySlot
            InscriptionStatus.EMPTY -> emptySlot
        }
    }
}

private abstract class MenuSlot(
    private val status: InscriptionStatus
) : CustomSlot() {
    private val item = Items.lookup(plugin.configYml.getString("gui.${status.name.lowercase()}.item"))
        .getItem()

    init {
        create()
    }

    protected open fun onClick(player: Player, event: InventoryClickEvent, slot: Slot, menu: Menu) {
        // Override
    }

    private fun create() {
        init(slot(::getItem) {
            onLeftClick { player, event, slot, menu ->
                onClick(player, event, slot, menu)
            }
        })
    }

    private fun getItem(player: Player, menu: Menu): ItemStack {
        val name = plugin.configYml.getString("gui.${status.name.lowercase()}.name")
            .injectPlaceholders(player, menu)

        val lore = plugin.configYml.getStrings("gui.${status.name.lowercase()}.lore")
            .map { it.injectPlaceholders(player, menu) }

        return item.fast().apply {
            setDisplayName(name)
            setLore(lore)
        }.unwrap()
    }

    private fun String.injectPlaceholders(player: Player, menu: Menu): String {
        val scroll = menu.scroll[player]?.getOrNull()
        val price = scroll?.getInscriptionPriceDisplay(player, capturedItem[player])

        return this
            .replaceNullable("%price%", price)
            .replaceNullable("%scroll%", scroll?.name)
            .formatEco(player = player, formatPlaceholders = true)
    }

    private fun String.replaceNullable(find: String, replace: String?): String {
        return if (replace == null) {
            this
        } else {
            this.replace(find, replace)
        }
    }
}

private open class InscribeSlot(status: InscriptionStatus) : MenuSlot(status) {
    override fun onClick(player: Player, event: InventoryClickEvent, slot: Slot, menu: Menu) {
        val scroll = menu.scroll[player]?.getOrNull() ?: return
        val item = capturedItem[player] ?: return

        val didInscribe = plugin.inscriptionHandler.tryInscribe(item, scroll, player)

        if (didInscribe) {
            val scrollItem = capturedScrollItem[player]

            scrollItem?.useScroll()
        }

        menu.callEvent(player, CaptiveItemChangeEvent(0, 0, null, null))
    }
}

private class AllowSlot : InscribeSlot(InscriptionStatus.ALLOW)
private class DenySlot : InscribeSlot(InscriptionStatus.DENY) {
    override fun onClick(player: Player, event: InventoryClickEvent, slot: Slot, menu: Menu) {
        val scroll = menu.scroll[player]?.getOrNull() ?: return
        val item = capturedItem[player] ?: return

        if (scroll.canInscribe(item, player)) {
            menu.callEvent(player, CaptiveItemChangeEvent(0, 0, null, null))
        } else {
            super.onClick(player, event, slot, menu)
        }
    }
}
private class EmptySlot : MenuSlot(InscriptionStatus.EMPTY)
