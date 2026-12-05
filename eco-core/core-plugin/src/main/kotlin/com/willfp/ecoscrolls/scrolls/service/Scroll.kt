package com.willfp.ecoscrolls.scrolls.service

import com.willfp.ecoscrolls.api.scroll.Scroll as ApiScroll
import com.willfp.ecoscrolls.core.persistence.ScrollKeys
import com.willfp.ecoscrolls.scrolls.model.limitCost
import org.bukkit.inventory.ItemStack
import java.util.concurrent.ConcurrentHashMap

/** A scroll loaded from `scrolls/<id>.yml`. */
class Scroll(
    override val id: String,
    val looks: ScrollLooks,
    val item: ScrollItem,
    val rules: ScrollRules,
    val inscription: ScrollInscription,
    private val effects: ScrollEffects
) : ApiScroll {
    private val levels = ConcurrentHashMap<Int, ScrollLevel>()

    override val name: String
        get() = looks.name

    override val maxLevel: Int
        get() = rules.maxLevel

    override val maxUses: Int
        get() = rules.maxUses

    /** A fresh copy of the scroll item, with its full uses. */
    val itemStack: ItemStack
        get() = item.stack.clone()

    /** The holder for this scroll at [level], one instance per level. */
    fun getLevel(level: Int): ScrollLevel = levels.computeIfAbsent(level) {
        ScrollLevel(this, level, ScrollKeys.holder(id, level), effects)
    }

    /** The scroll limit this scroll takes up at [level]. */
    fun limitCost(level: Int): Int = limitCost(level, rules.levelsPerLimit)

    fun conflictsWith(other: Scroll): Boolean =
        id in other.rules.relations.conflicts || other.id in rules.relations.conflicts

    override fun equals(other: Any?): Boolean = other is Scroll && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
