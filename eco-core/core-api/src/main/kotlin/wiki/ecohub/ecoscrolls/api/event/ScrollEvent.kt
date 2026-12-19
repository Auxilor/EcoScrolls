package wiki.ecohub.ecoscrolls.api.event

import wiki.ecohub.ecoscrolls.api.scroll.Scroll

/** An event about one scroll. */
interface ScrollEvent {
    /** The scroll the event is about. */
    val scroll: Scroll
}
