package wiki.ecohub.ecoscrolls.targets.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.HashedItem
import java.time.Duration

/** The loaded targets, and which targets an item belongs to. */
class TargetService {
    @Volatile
    private var targets: Map<String, Target> = emptyMap()

    private val cache = EcoCache.builder<HashedItem, List<Target>>()
        .expireAfterAccess(Duration.ofSeconds(CACHE_SECONDS))
        .build()

    /** Swaps in [configured] and a fresh `all` target named [allName]. */
    fun reload(configured: List<Target>, allName: String) {
        val loaded = configured.associateBy { it.id }
        targets = loaded + (AllTarget.ALL to AllTarget(allName) { loaded.values })
        cache.invalidateAll()
    }

    fun all(): Collection<Target> = targets.values

    fun find(id: String?): Target? = targets[id]

    /** The configured targets [item] matches, never `all`. */
    fun targetsOf(item: ItemStack): List<Target> = cache.get(HashedItem.from(item)) {
        targets.values.filter { target -> target !is AllTarget && target.matches(item) }
    }
}

private const val CACHE_SECONDS = 5L
