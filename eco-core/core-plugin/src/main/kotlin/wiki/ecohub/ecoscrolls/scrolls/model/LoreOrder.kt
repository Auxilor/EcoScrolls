package wiki.ecohub.ecoscrolls.scrolls.model

/**
 * Sorts [values] by the position of their type id in [order]. Values with no type, or a type
 * not in [order], go where `other` is, else last. The sort is stable, so values in one group
 * keep their order.
 */
fun <T> sortByLoreOrder(values: Collection<T>, order: List<String>, typeOf: (T) -> String?): List<T> {
    if (order.isEmpty()) {
        return values.toList()
    }

    val otherIndex = order.indexOf(OTHER).takeIf { it >= 0 } ?: Int.MAX_VALUE

    return values.sortedBy { value ->
        typeOf(value)?.run { order.indexOf(this).takeIf { it >= 0 } } ?: otherIndex
    }
}

private const val OTHER = "other"
