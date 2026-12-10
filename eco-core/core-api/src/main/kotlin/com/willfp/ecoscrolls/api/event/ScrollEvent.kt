package com.willfp.ecoscrolls.api.event

import com.willfp.ecoscrolls.api.scroll.Scroll

/** An event about one scroll. */
interface ScrollEvent {
    /** The scroll the event is about. */
    val scroll: Scroll
}
