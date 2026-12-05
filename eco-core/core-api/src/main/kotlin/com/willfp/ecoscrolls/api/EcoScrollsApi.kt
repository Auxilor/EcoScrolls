package com.willfp.ecoscrolls.api

import com.willfp.ecoscrolls.api.scroll.ScrollsManager
import org.bukkit.Bukkit

/** EcoScrolls' public API, registered with Bukkit's services manager while EcoScrolls is enabled. */
interface EcoScrollsApi {
    /** Every loaded scroll. */
    val scrolls: ScrollsManager

    companion object {
        @JvmStatic
        fun get(): EcoScrollsApi =
            Bukkit.getServicesManager().load(EcoScrollsApi::class.java) ?: error("EcoScrolls is not enabled")
    }
}
