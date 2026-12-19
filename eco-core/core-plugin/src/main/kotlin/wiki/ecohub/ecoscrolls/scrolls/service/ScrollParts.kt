package wiki.ecohub.ecoscrolls.scrolls.service

import wiki.ecohub.ecoscrolls.api.scroll.ScrollRelations
import wiki.ecohub.ecoscrolls.targets.service.Target
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList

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
