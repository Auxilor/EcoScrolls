package wiki.ecohub.ecoscrolls.scrolls.service

/** The loaded scroll types. */
class ScrollTypeService {
    @Volatile
    private var types: Map<String, ScrollType> = emptyMap()

    fun reload(loaded: List<ScrollType>) {
        types = loaded.associateBy { it.id }
    }

    fun all(): Collection<ScrollType> = types.values

    fun find(id: String?): ScrollType? = types[id]
}
