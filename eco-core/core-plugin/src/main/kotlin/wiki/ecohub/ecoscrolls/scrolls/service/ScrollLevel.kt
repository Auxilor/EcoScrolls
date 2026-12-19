package wiki.ecohub.ecoscrolls.scrolls.service

import org.bukkit.NamespacedKey
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList
import wiki.ecohub.rules.holder.Holder

/** One scroll at one level, as the holder an inscribed item provides. */
class ScrollLevel(
    val scroll: Scroll,
    val level: Int,
    override val id: NamespacedKey,
    private val parts: ScrollEffects
) : Holder {
    override val effects: EffectList
        get() = parts.effects

    override val conditions: ConditionList
        get() = parts.conditions

    override fun equals(other: Any?): Boolean = other is ScrollLevel && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "ScrollLevel(scroll=$scroll, level=$level)"
}
