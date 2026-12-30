/*
    LibrePods - AirPods liberated from Apple’s ecosystem
    Copyright (C) 2025 LibrePods contributors

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

package me.kavishdevar.librepods.presentation.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.devices.Battery
import me.kavishdevar.librepods.core.devices.BatteryComponent
import me.kavishdevar.librepods.presentation.activities.MainActivity
import me.kavishdevar.librepods.presentation.components.apple.LOW_BATTERY
import me.kavishdevar.librepods.presentation.components.apple.available
import me.kavishdevar.librepods.presentation.components.apple.isCharging
import me.kavishdevar.librepods.services.LibrePodsService

class BatteryWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        LibrePodsService.instance.value?.updateWidgets()
            ?: manager.updateAppWidget(ids, batteryWidgetViews(context, emptySet()))
    }
}

private class BatteryTile(val container: Int, val fill: Int, val text: Int, val bolt: Int)

private val tiles = mapOf(
    BatteryComponent.LEFT to BatteryTile(R.id.left_tile, R.id.left_fill, R.id.left_text, R.id.left_bolt),
    BatteryComponent.RIGHT to BatteryTile(R.id.right_tile, R.id.right_fill, R.id.right_text, R.id.right_bolt),
    BatteryComponent.CASE to BatteryTile(R.id.case_tile, R.id.case_fill, R.id.case_text, R.id.case_bolt),
    BatteryComponent.HEADSET to BatteryTile(R.id.headset_tile, R.id.headset_fill, R.id.headset_text, R.id.headset_bolt)
)

fun batteryWidgetViews(context: Context, battery: Set<Battery>) =
    RemoteViews(context.packageName, R.layout.battery_widget).apply {
        setOnClickPendingIntent(
            R.id.battery_widget,
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )

        val shown = battery.available().associateBy { it.component }
        setViewVisibility(R.id.battery_empty, if (shown.isEmpty()) View.VISIBLE else View.GONE)

        tiles.forEach { (component, tile) ->
            val level = shown[component]
            setViewVisibility(tile.container, if (level != null) View.VISIBLE else View.GONE)
            if (level != null) {
                val charging = level.status.isCharging
                setTextViewText(tile.text, "${level.level}%")
                setProgressBar(tile.fill, 100, level.level, false)
                setColorStateList(
                    tile.fill,
                    "setProgressTintList",
                    if (level.level <= LOW_BATTERY && !charging) R.color.widget_battery_low else R.color.widget_battery_fill
                )
                setViewVisibility(tile.bolt, if (charging) View.VISIBLE else View.GONE)
            }
        }
    }
