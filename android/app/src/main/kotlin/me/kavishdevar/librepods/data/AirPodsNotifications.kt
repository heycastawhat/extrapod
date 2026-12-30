package me.kavishdevar.librepods.data

import me.kavishdevar.librepods.BuildConfig

enum class AirPodsNotifications(val action: String) {
    AIRPODS_CONNECTED("${BuildConfig.APPLICATION_ID}.AIRPODS_CONNECTED"),
    ANC_DATA("${BuildConfig.APPLICATION_ID}.ANC_DATA"),
    AIRPODS_DISCONNECTED("${BuildConfig.APPLICATION_ID}.AIRPODS_DISCONNECTED"),
}
