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

package me.kavishdevar.librepods.services

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.devices.AppleDevice
import me.kavishdevar.librepods.core.devices.ConnectionState
import me.kavishdevar.librepods.core.devices.NoiseControlMode
import me.kavishdevar.librepods.presentation.activities.MainActivity
import me.kavishdevar.librepods.presentation.screens.apple.listeningMode

class AirPodsQSService : TileService() {
    private var scope: CoroutineScope? = null

    private val device: AppleDevice?
        get() = LibrePodsService.instance.value?.devices?.value?.values?.active()

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onStartListening() {
        scope?.cancel()
        scope = MainScope().apply {
            launch {
                LibrePodsService.instance
                    .flatMapLatest { it?.devices ?: flowOf(emptyMap()) }
                    .flatMapLatest { devices ->
                        devices.values
                            .flatMap { listOf(it.state, it.connectionState, it.metadata) }
                            .merge()
                            .onStart { emit(Unit) }
                    }
                    .collect { updateTile() }
            }
        }
    }

    override fun onStopListening() {
        scope?.cancel()
        scope = null
    }

    override fun onClick() {
        val device = device
        when (device?.connectionState?.value) {
            ConnectionState.CONNECTED -> {
                val modes = device.listeningModes
                if (modes.isEmpty()) return openApp()
                val next = modes[(modes.indexOf(device.state.value.listeningMode) + 1) % modes.size]
                scope?.launch(Dispatchers.IO) { device.setListeningMode(next) }
            }
            ConnectionState.AVAILABLE -> scope?.launch(Dispatchers.IO) { device.connect() }
            else -> openApp()
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE))
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val device = device
        val connected = device?.connectionState?.value == ConnectionState.CONNECTED
        val mode = device?.state?.value?.listeningMode?.takeIf { connected }

        tile.state = if (connected && mode != NoiseControlMode.OFF) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(
            when (mode) {
                NoiseControlMode.OFF -> R.string.off
                NoiseControlMode.TRANSPARENCY -> R.string.transparency
                NoiseControlMode.ADAPTIVE -> R.string.adaptive
                NoiseControlMode.NOISE_CANCELLATION -> R.string.noise_cancellation
                null -> R.string.listening_mode
            }
        )
        tile.subtitle = if (connected) device.metadata.value.name else getString(R.string.not_connected)
        tile.icon = Icon.createWithResource(
            this,
            when (mode) {
                NoiseControlMode.OFF -> R.drawable.ic_listening_off
                NoiseControlMode.NOISE_CANCELLATION -> R.drawable.ic_noise_cancellation
                NoiseControlMode.TRANSPARENCY -> R.drawable.ic_transparency
                NoiseControlMode.ADAPTIVE -> R.drawable.ic_adaptive
                null -> R.drawable.ic_airpods
            }
        )
        tile.updateTile()
    }
}
