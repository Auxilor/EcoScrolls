package wiki.ecohub.ecoscrolls.api.scroll

import org.bukkit.inventory.ItemStack

/** Every loaded scroll, scroll type and target. */
interface ScrollsManager {
    /** Every loaded scroll, sorted by id. */
    fun getScrolls(): Collection<Scroll>

    /**
     * Gets a loaded scroll.
     *
     * @param id The scroll id.
     * @return The scroll, or null if none has that id.
     */
    fun getScroll(id: String): Scroll?

    /** Every scroll type in `types.yml`. */
    fun getTypes(): Collection<ScrollType>

    /**
     * Gets a scroll type.
     *
     * @param id The type id.
     * @return The type, or null if none has that id.
     */
    fun getType(id: String): ScrollType?

    /** Every target in `targets.yml`, and the built-in `all` target. */
    fun getTargets(): Collection<ScrollTarget>

    /**
     * Gets a target.
     *
     * @param id The target id, or `all`.
     * @return The target, or null if none has that id.
     */
    fun getTarget(id: String): ScrollTarget?

    /** The targets in `targets.yml` that [itemStack] is one of, never `all`. */
    fun getTargetsOf(itemStack: ItemStack): List<ScrollTarget>
}
