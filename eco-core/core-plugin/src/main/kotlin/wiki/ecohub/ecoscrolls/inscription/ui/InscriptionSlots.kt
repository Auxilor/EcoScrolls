package wiki.ecohub.ecoscrolls.inscription.ui

import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItemStore
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.fast
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.CustomSlot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.captive.CaptiveItemChangeEvent
import wiki.ecohub.ui.text.formatEco
import kotlin.jvm.optionals.getOrNull

/** The indicator and inscribe button slots of one build of the inscription table. */
internal class InscriptionSlots(
    private val plugin: EcoPlugin,
    private val itemStore: ScrollItemStore,
    private val rules: InscriptionRules,
    private val inscription: InscriptionService,
    private val captured: CapturedItems
) {
    fun indicator(): IndicatorSlot = IndicatorSlot(
        allowed = Items.lookup(plugin.configYml.getString("gui.indicator.allow-item")).getItem(),
        denied = Items.lookup(plugin.configYml.getString("gui.indicator.deny-item")).getItem()
    )

    fun inscriber(): GUIComponent = Inscriber(
        allow = StatusSlot(InscriptionStatus.ALLOW, ::inscribe),
        deny = StatusSlot(InscriptionStatus.DENY, ::denyOrRefresh),
        empty = StatusSlot(InscriptionStatus.EMPTY) { _, _ -> }
    )

    private fun inscribe(player: Player, menu: Menu) {
        val scroll = menu.scroll[player]?.getOrNull() ?: return
        val item = captured.item[player] ?: return

        if (inscription.tryInscribe(item, scroll, player)) {
            captured.scrollItem[player]?.let { itemStore.useScroll(it) }
        }

        refresh(player, menu)
    }

    private fun denyOrRefresh(player: Player, menu: Menu) {
        val scroll = menu.scroll[player]?.getOrNull() ?: return
        val item = captured.item[player] ?: return

        if (rules.canInscribe(item, scroll, player)) {
            refresh(player, menu)
        } else {
            inscribe(player, menu)
        }
    }

    private fun refresh(player: Player, menu: Menu) {
        menu.callEvent(player, CaptiveItemChangeEvent(0, 0, null, null))
    }

    private inner class StatusSlot(
        status: InscriptionStatus,
        private val onClick: (Player, Menu) -> Unit
    ) : CustomSlot() {
        private val path = "gui.${status.name.lowercase()}"

        private val item = Items.lookup(plugin.configYml.getString("$path.item")).getItem()

        init {
            init(slot(::itemFor) { onLeftClick { player, _, _, menu -> onClick(player, menu) } })
        }

        private fun itemFor(player: Player, menu: Menu): ItemStack {
            val name = plugin.configYml.getString("$path.name").injectPlaceholders(player, menu)
            val lore = plugin.configYml.getStrings("$path.lore").map { it.injectPlaceholders(player, menu) }

            return item.fast().apply {
                setDisplayName(name)
                setLore(lore)
            }.unwrap()
        }

        private fun String.injectPlaceholders(player: Player, menu: Menu): String {
            val scroll = menu.scroll[player]?.getOrNull()
            val price = scroll?.let { rules.priceDisplay(player, captured.item[player], it) }

            return this
                .replaceIfPresent(find = "%price%", replace = price)
                .replaceIfPresent(find = "%scroll%", replace = scroll?.name)
                .formatEco(player = player, formatPlaceholders = true)
        }
    }
}

/** Shows the allow item when the table would inscribe, else the deny item. */
internal class IndicatorSlot(
    private val allowed: ItemStack,
    private val denied: ItemStack
) : CustomSlot() {
    init {
        init(
            slot(provider = { player, menu -> if (menu.status[player] == InscriptionStatus.ALLOW) allowed else denied })
        )
    }
}

/** The inscribe button, showing the slot for the player's status. */
private class Inscriber(
    private val allow: Slot,
    private val deny: Slot,
    private val empty: Slot
) : GUIComponent {
    override fun getColumns() = 1

    override fun getRows() = 1

    override fun getSlotAt(row: Int, column: Int, player: Player, menu: Menu): Slot = when (menu.status[player]) {
        InscriptionStatus.ALLOW -> allow
        InscriptionStatus.DENY -> deny
        InscriptionStatus.EMPTY -> empty
    }
}

private fun String.replaceIfPresent(find: String, replace: String?): String =
    if (replace == null) this else replace(oldValue = find, newValue = replace)
