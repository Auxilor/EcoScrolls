package com.willfp.ecoscrolls.scrolls.service

import com.willfp.ecoscrolls.targets.service.Target
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList

/** How a scroll and its inscriptions are shown. */
class ScrollLooks(
    val name: String,
    val itemName: String,
    val itemLore: List<String>,
    /** The lore added to items inscribed with the scroll. */
    val lore: List<String>,
    /** `placeholders`, by identifier, for `%ecoscrolls_scroll_<id>:<identifier>%`. */
    val placeholders: Map<String, String>
)

/** The scroll item, and its crafting recipe when `item.craftable` is on. */
class ScrollItem(
    val stack: ItemStack,
    val recipe: CraftingRecipe?
)

/** Which items a scroll can go on, and how far. */
class ScrollRules(
    val maxLevel: Int,
    val maxUses: Int,
    val levelsPerLimit: Int?,
    val type: ScrollType?,
    val targets: List<Target>,
    val relations: ScrollRelations
)

/** The other scrolls a scroll needs or cannot sit beside. */
class ScrollRelations(
    val conflicts: List<String>,
    val requirements: List<ScrollRequirement>,
    /** `remove-requirements`: inscribing takes the required scrolls off. */
    val removeRequirements: Boolean
)

/** One `requirements` entry: [scrollId] at [level] or above, at least level 1. */
class ScrollRequirement(
    val scrollId: String,
    val level: Int?
)

/** What inscribing costs, checks and runs. */
class ScrollInscription(
    val conditions: ConditionList,
    val effects: Chain?,
    val price: ConfiguredPrice,
    /** `price-level-multiplier`, an expression in `%level%`. */
    val priceLevelMultiplier: String?,
    val dragAndDrop: Boolean,
    val inscriptionTable: Boolean
)

/** The effects and conditions every level of a scroll gives an item. */
class ScrollEffects(
    val effects: EffectList,
    val conditions: ConditionList
)
