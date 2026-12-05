package com.willfp.ecoscrolls.scrolls.integration

import com.willfp.ecoscrolls.core.error.LoadContext
import com.willfp.ecoscrolls.core.registry.ConfigLoader
import com.willfp.ecoscrolls.scrolls.service.Scroll
import com.willfp.ecoscrolls.scrolls.service.ScrollEffects
import com.willfp.ecoscrolls.scrolls.service.ScrollInscription
import com.willfp.ecoscrolls.scrolls.service.ScrollItem
import com.willfp.ecoscrolls.scrolls.service.ScrollItemStore
import com.willfp.ecoscrolls.scrolls.service.ScrollLooks
import com.willfp.ecoscrolls.scrolls.service.ScrollRelations
import com.willfp.ecoscrolls.scrolls.service.ScrollRequirement
import com.willfp.ecoscrolls.scrolls.service.ScrollRules
import com.willfp.ecoscrolls.scrolls.service.ScrollType
import com.willfp.ecoscrolls.scrolls.service.ScrollTypeService
import com.willfp.ecoscrolls.targets.service.Target
import com.willfp.ecoscrolls.targets.service.TargetService
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.fast
import wiki.ecohub.modules.recipe.Recipes
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.text.formatEco

/** Reads a scroll from `scrolls/`, and registers its custom item and recipe. */
class ScrollLoader(
    private val plugin: EcoPlugin,
    private val types: ScrollTypeService,
    private val targets: TargetService,
    private val itemStore: () -> ScrollItemStore
) : ConfigLoader<Scroll> {
    override fun load(id: String, config: Config, context: LoadContext): Scroll {
        val looks = looks(config)
        val rules = rules(config, context)
        val stack = itemStack(id, config, looks, rules.maxUses)

        CustomItem(plugin.createNamespacedKey("scroll_$id"), { itemStore().scrollOf(it)?.id == id }, stack).register()

        return Scroll(
            id = id,
            looks = looks,
            item = ScrollItem(stack, recipe(id, config, stack)),
            rules = rules,
            inscription = inscription(config, context),
            effects = ScrollEffects(
                effects = Effects.compile(config.getSubsections("effects"), context.violationContext.with("effects")),
                conditions = Conditions.compile(
                    config.getSubsections("conditions"),
                    context.violationContext.with("conditions")
                )
            )
        )
    }

    private fun looks(config: Config) = ScrollLooks(
        name = config.getFormattedString("name"),
        itemName = config.getString("item.name"),
        itemLore = config.getStrings("item.lore"),
        lore = config.getStrings("lore"),
        placeholders = config.getSubsection("placeholders").let { section ->
            section.getKeys(false).associateWith { section.getString(it) }
        }
    )

    private fun rules(config: Config, context: LoadContext) = ScrollRules(
        maxLevel = config.getInt("max-level"),
        maxUses = config.getInt("max-uses"),
        levelsPerLimit = config.getIntOrNull("levels-per-limit"),
        type = config.getStringOrNull("type")?.let { id -> type(id, context) },
        targets = config.getStrings("targets").mapNotNull { id -> target(id, context) },
        relations = ScrollRelations(
            conflicts = config.getStrings("conflicts"),
            requirements = config.getSubsections("requirements").map {
                ScrollRequirement(it.getString("scroll"), it.getIntOrNull("level"))
            },
            removeRequirements = config.getBool("remove-requirements")
        )
    )

    private fun type(id: String, context: LoadContext): ScrollType? {
        val type = types.find(id)

        if (type == null) {
            context.violation(param = "type", message = "Unknown scroll type '$id'")
        }

        return type
    }

    private fun target(id: String, context: LoadContext): Target? {
        val target = targets.find(id)

        if (target == null) {
            context.violation(param = "targets", message = "Unknown target '$id'")
        }

        return target
    }

    private fun inscription(config: Config, context: LoadContext) = ScrollInscription(
        conditions = Conditions.compile(
            config.getSubsections("inscription.conditions"),
            context.violationContext.with("inscription conditions")
        ),
        effects = Effects.compileChain(
            config.getSubsections("inscription.effects"),
            context.violationContext.with("inscription effects")
        ),
        price = ConfiguredPrice.createOrFree(config.getSubsection("inscription.price")),
        priceLevelMultiplier = config.getStringOrNull("inscription.price-level-multiplier"),
        dragAndDrop = config.getBool("inscription.drag-and-drop"),
        inscriptionTable = config.getBool("inscription.inscription-table")
    )

    private fun itemStack(id: String, config: Config, looks: ScrollLooks, maxUses: Int): ItemStack {
        val fastItem = Items.lookup(config.getString("item.item")).getItem().fast()
        itemStore().setScroll(fastItem.persistentDataContainer, id)
        fastItem.setDisplayName(looks.itemName.formatEco())
        fastItem.setLore(looks.itemLore.formatEco().map { Display.PREFIX + it } + fastItem.getLore())
        itemStore().setUsesLeft(fastItem.persistentDataContainer, maxUses)
        return fastItem.unwrap()
    }

    private fun recipe(id: String, config: Config, stack: ItemStack): CraftingRecipe? {
        val recipeStrings = config.getStrings("item.recipe")

        if (!config.getBool("item.craftable") || recipeStrings.isEmpty()) {
            return null
        }

        return Recipes.createAndRegisterRecipe(
            plugin,
            id,
            stack.clone(),
            recipeStrings,
            config.getStringOrNull("item.recipe-permission"),
            config.getBool("item.shapeless")
        )
    }
}
