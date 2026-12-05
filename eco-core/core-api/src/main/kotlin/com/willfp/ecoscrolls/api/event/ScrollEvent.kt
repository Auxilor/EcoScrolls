package com.willfp.ecoscrolls.api.event

import com.willfp.ecoscrolls.api.scroll.Scroll

/** An event about one scroll. */
interface ScrollEvent {
    val scroll: Scroll
}
