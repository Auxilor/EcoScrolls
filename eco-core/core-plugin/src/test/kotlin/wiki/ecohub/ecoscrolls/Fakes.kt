package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.api.scroll.ScrollLooks
import wiki.ecohub.ecoscrolls.api.scroll.ScrollRelations
import wiki.ecohub.ecoscrolls.api.scroll.ScrollRequirement
import wiki.ecohub.ecoscrolls.core.event.EventDispatcher
import wiki.ecohub.ecoscrolls.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollEffects
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollInscription
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItem
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollLevel
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollRules
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollType
import wiki.ecohub.ecoscrolls.targets.service.Target
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import java.util.concurrent.CopyOnWriteArrayList
import org.bukkit.NamespacedKey
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf

/** Lets `ScrollKeys` build keys without a running eco. */
fun offlineKeys() {
    mockkStatic("wiki.ecohub.core.platform.NamespacedKeyUtilsExtensions")
    every { namespacedKeyOf(any<String>(), any<String>()) } answers {
        NamespacedKey(firstArg<String>(), secondArg<String>())
    }
}

/** A scroll with max level 3, one use and a relaxed price mock. */
fun scroll(
    id: String = "sharpness",
    relations: ScrollRelations = relations(),
    levelsPerLimit: Int? = null,
    type: ScrollType? = null,
    targets: List<Target> = emptyList()
): Scroll {
    offlineKeys()

    return Scroll(
        id = id,
        looks = ScrollLooks(
            name = id.uppercase(),
            itemName = "item",
            itemLore = emptyList(),
            lore = emptyList(),
            placeholders = emptyMap()
        ),
        item = ScrollItem(mockk(relaxed = true), null),
        rules = ScrollRules(
            maxLevel = 3,
            maxUses = 1,
            levelsPerLimit = levelsPerLimit,
            type = type,
            targets = targets,
            relations = relations
        ),
        inscription = ScrollInscription(
            conditions = mockk(),
            effects = null,
            price = mockk(relaxed = true),
            priceLevelMultiplier = null,
            dragAndDrop = true,
            inscriptionTable = true
        ),
        effects = ScrollEffects(mockk(), mockk())
    )
}

fun relations(
    conflicts: List<String> = emptyList(),
    requirements: Map<String, Int?> = emptyMap(),
    removeRequirements: Boolean = false
) = ScrollRelations(
    conflicts,
    requirements.map { (id, level) -> ScrollRequirement(id, level) },
    removeRequirements
)

/** A target that matches every item, with a fixed [limit]. */
fun target(id: String = "swords", limit: Int? = null, matches: Boolean = true): Target = mockk {
    every { this@mockk.id } returns id
    every { matches(any()) } returns matches
    every { scrollLimitFor(any()) } returns limit
}

fun scrollServiceOf(vararg scrolls: Scroll): ScrollService = ScrollService(
    mockk<ConfigDrivenRegistry<Scroll>> {
        every { all() } returns scrolls.toList()
        every { find(any()) } answers { scrolls.firstOrNull { scroll -> scroll.id == firstArg<String?>() } }
    }
)

/** An inscribed scroll store backed by one item's [levels]. */
class FakeInscribed {
    var levels: Set<ScrollLevel> = emptySet()

    val store: InscribedScrollStore = mockk {
        every { inscribed(any<ItemStack>()) } answers { levels }
        every { setInscribed(any(), any()) } answers { levels = secondArg() }
        every { levelOf(any(), any()) } answers {
            levels.find { level -> level.scroll == secondArg<Scroll>() }?.level ?: 0
        }
    }

    fun put(scroll: Scroll, level: Int) {
        levels = levels.filterTo(LinkedHashSet()) { it.scroll != scroll } + scroll.getLevel(level)
    }
}

/** Records every event and cancels those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}
