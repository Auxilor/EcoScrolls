package com.willfp.ecoscrolls.scrolls.integration

import com.willfp.ecoscrolls.scrolls.service.ScrollItemStore
import com.willfp.ecoscrolls.scrolls.service.ScrollService
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.lookup.CustomItemTag

/** The `ecoscrolls:scroll` item tag: any scroll item. */
class ScrollTag(
    plugin: EcoPlugin,
    private val scrolls: ScrollService,
    private val itemStore: ScrollItemStore
) : CustomItemTag(plugin.createNamespacedKey("scroll")) {
    override fun matches(p0: ItemStack): Boolean = itemStore.scrollOf(p0) != null

    override fun getExampleItem(): ItemStack? = scrolls.all().randomOrNull()?.itemStack
}
