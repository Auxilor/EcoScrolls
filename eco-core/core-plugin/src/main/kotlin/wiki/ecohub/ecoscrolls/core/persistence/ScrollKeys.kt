package wiki.ecohub.ecoscrolls.core.persistence

import org.bukkit.NamespacedKey
import wiki.ecohub.core.platform.namespacedKeyOf

/** Every persistent data key EcoScrolls writes on items, in one place. */
object ScrollKeys {
    /** The id of the scroll a scroll item is; also the id of one inscribed scroll. */
    val scroll: NamespacedKey = namespacedKeyOf(namespace = "ecoscrolls", key = "scroll")

    /** How many inscriptions a scroll item has left. */
    val usesLeft: NamespacedKey = namespacedKeyOf(namespace = "ecoscrolls", key = "scroll_uses_left")

    /** The scrolls inscribed on an item, one tag per scroll. */
    val inscribed: NamespacedKey = namespacedKeyOf(namespace = "ecoscrolls", key = "scrolls")

    /** The level of one inscribed scroll. */
    val level: NamespacedKey = namespacedKeyOf(namespace = "ecoscrolls", key = "level")

    /** A scroll limit set on an item, overriding its targets' limits. */
    val scrollLimit: NamespacedKey = namespacedKeyOf(namespace = "ecoscrolls", key = "scroll_limit")

    /** Scroll limit added to an item by effects, negative when taken away. */
    val scrollLimitBonus: NamespacedKey = namespacedKeyOf(namespace = "ecoscrolls", key = "scroll_limit_bonus")

    /** The holder id of one scroll at one level. */
    fun holder(scroll: String, level: Int): NamespacedKey =
        namespacedKeyOf(namespace = "ecoscrolls", key = "${scroll}_$level")
}
