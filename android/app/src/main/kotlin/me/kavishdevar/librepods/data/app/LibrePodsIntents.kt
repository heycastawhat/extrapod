package me.kavishdevar.librepods.data.app

import me.kavishdevar.librepods.BuildConfig

object LibrePodsIntents {
    const val ACTION_CONNECT = "${BuildConfig.APPLICATION_ID}.action.CONNECT"
    const val ACTION_SET_ANC_MODE = "${BuildConfig.APPLICATION_ID}.action.SET_ANC_MODE"

    object Extras {
        const val MAC_ADDRESS = "${BuildConfig.APPLICATION_ID}.extra.MAC_ADDRESS"
        const val ANC_MODE = "${BuildConfig.APPLICATION_ID}.extra.ANC_MODE"
    }
}
