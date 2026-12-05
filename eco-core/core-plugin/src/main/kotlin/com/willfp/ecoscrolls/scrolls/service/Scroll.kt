package com.willfp.ecoscrolls.scrolls.service

import com.willfp.ecoscrolls.api.scroll.InscriptionOptions
import com.willfp.ecoscrolls.api.scroll.Scroll as ApiScroll
import com.willfp.ecoscrolls.api.scroll.ScrollLooks
import com.willfp.ecoscrolls.api.scroll.ScrollRelations
import com.willfp.ecoscrolls.core.persistence.ScrollKeys
import com.willfp.ecoscrolls.scrolls.model.limitCost
import com.willfp.ecoscrolls.targets.service.Target
import org.bukkit.inventory.ItemStack
import java.util.concurrent.ConcurrentHashMap

/** A scroll loaded from `scrolls/<id>.yml`. */
class Scroll(
    override val id: String,
    override val looks: ScrollLooks,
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

    override val levelsPerLimit: Int?
        get() = rules.levelsPerLimit

    override val type: ScrollType?
        get() = rules.type

    override val targets: List<Target>
        get() = rules.targets

    override val relations: ScrollRelations
        get() = rules.relations

    override val inscriptionOptions = InscriptionOptions(
        dragAndDrop = inscription.dragAndDrop,
        inscriptionTable = inscription.inscriptionTable,
        priceLevelMultiplier = inscription.priceLevelMultiplier
    )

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
