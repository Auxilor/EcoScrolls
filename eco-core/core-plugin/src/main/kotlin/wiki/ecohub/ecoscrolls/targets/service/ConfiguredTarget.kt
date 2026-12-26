package wiki.ecohub.ecoscrolls.targets.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.ui.placeholder.PlaceholderContext
import java.util.concurrent.atomic.AtomicBoolean
import java.util.logging.Logger

/**
 * A target defined in `targets.yml`. Its item lookups resolve on first use, so items from
 * plugins that register later still match.
 */
class ConfiguredTarget(
    override val id: String,
    override val displayName: String,
    override val slot: SlotType,
    private val lookups: List<String>,
    private val scrollLimit: ScrollLimitSetting,
    private val logger: Logger
) : Target {
    override val items: List<TestableItem> by lazy {
        lookups.map { Items.lookup(it) }.filterNot { it is EmptyTestableItem }
    }

    private val warnedInvalidExpression = AtomicBoolean()

    override fun scrollLimitFor(itemStack: ItemStack): Int? = scrollLimit.fixed
        ?: scrollLimit.expression
            ?.takeUnless { evaluatingLimit.get() }
            ?.let { evaluateLimit(it, itemStack) }

    private fun evaluateLimit(expression: String, itemStack: ItemStack): Int? {
        evaluatingLimit.set(true)
        val limit = try {
            NumberUtils.evaluateExpressionOrNull(expression, PlaceholderContext(null, itemStack, null, emptyList()))
        } finally {
            evaluatingLimit.set(false)
        }

        if (limit == null && warnedInvalidExpression.compareAndSet(false, true)) {
            logger.warning("Target $id has an invalid scroll-limit expression: $expression")
        }

        return limit?.toInt()
    }

    override fun equals(other: Any?): Boolean = other is Target && other.id == id

    override fun hashCode(): Int = id.hashCode()

    private companion object {
        /** Stops a limit expression that reads the scroll limit from evaluating itself. */
        val evaluatingLimit: ThreadLocal<Boolean> = ThreadLocal.withInitial { false }
    }
}

/** A target's `scroll-limit`: a fixed number, or an expression worked out per item. */
class ScrollLimitSetting(
    val fixed: Int?,
    val expression: String?
)
