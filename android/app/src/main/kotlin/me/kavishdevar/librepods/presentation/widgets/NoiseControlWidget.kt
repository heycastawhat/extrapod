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
import me.kavishdevar.librepods.core.devices.NoiseControlMode
import me.kavishdevar.librepods.data.app.LibrePodsIntents
import me.kavishdevar.librepods.services.LibrePodsService

class NoiseControlWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        LibrePodsService.instance.value?.updateWidgets()
            ?: ids.forEach { manager.updateAppWidget(it, listeningModeWidgetViews(context, it, null, null)) }
    }
}

private val buttons = mapOf(
    NoiseControlMode.OFF to R.id.widget_off_button,
    NoiseControlMode.TRANSPARENCY to R.id.widget_transparency_button,
    NoiseControlMode.ADAPTIVE to R.id.widget_adaptive_button,
    NoiseControlMode.NOISE_CANCELLATION to R.id.widget_anc_button
)

/** [modes] is null when no device is connected. */
fun listeningModeWidgetViews(
    context: Context,
    appWidgetId: Int,
    selected: NoiseControlMode?,
    modes: List<NoiseControlMode>?
) = RemoteViews(context.packageName, R.layout.listening_mode_widget).apply {
    val shown = modes ?: (NoiseControlMode.entries - NoiseControlMode.OFF)

    buttons.forEach { (mode, button) ->
        setViewVisibility(button, if (mode in shown) View.VISIBLE else View.GONE)
        setInt(
            button,
            "setBackgroundResource",
            if (mode == selected) R.drawable.widget_button_selected else R.drawable.widget_button
        )
        setColor(button, "setColorFilter", if (mode == selected) R.color.widget_on_selected else R.color.widget_on_tile)

        val intent = Intent(context, LibrePodsService::class.java).apply {
            action = LibrePodsIntents.ACTION_SET_ANC_MODE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(LibrePodsIntents.Extras.ANC_MODE, mode.ordinal + 1)
        }
        setOnClickPendingIntent(
            button,
            PendingIntent.getForegroundService(
                context,
                // Extras don't make a PendingIntent unique, so every widget and mode needs its own code.
                appWidgetId * NoiseControlMode.entries.size + mode.ordinal,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
    }
}
