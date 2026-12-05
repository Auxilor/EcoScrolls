package com.willfp.ecoscrolls.api.scroll

interface ScrollsManager {
    /** Every loaded scroll, sorted by id. */
    fun getScrolls(): Collection<Scroll>

    fun getScroll(id: String): Scroll?
}
