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

import me.kavishdevar.librepods.core.bluetooth.aacp.types.ControlCommandIdentifier
import me.kavishdevar.librepods.core.devices.AirPodsSpecs
import me.kavishdevar.librepods.core.devices.AppleDevice
import me.kavishdevar.librepods.core.devices.BaseCapability
import me.kavishdevar.librepods.core.devices.ConnectionState
import me.kavishdevar.librepods.core.devices.Device
import me.kavishdevar.librepods.core.devices.NoiseControlMode
import me.kavishdevar.librepods.presentation.screens.apple.isOn

/** The device a widget or tile should show when none was picked: connected first, then in range. */
fun Collection<Device<*, *, *>>.active(): AppleDevice? =
    filterIsInstance<AppleDevice>().minByOrNull {
        when (it.connectionState.value) {
            ConnectionState.CONNECTED -> 0
            ConnectionState.CONNECTING, ConnectionState.AVAILABLE -> 1
            else -> if (it.state.value.battery.any { battery -> battery.level > 0 }) 2 else 3
        }
    }

/** In the order they're shown, or empty if the device has no listening modes. */
val AppleDevice.listeningModes: List<NoiseControlMode>
    get() {
        val capabilities = AirPodsSpecs.getSpec(metadata.value.model).baseCapabilities
        if (BaseCapability.LISTENING_MODE !in capabilities) return emptyList()
        return buildList {
            if (state.value.isOn(ControlCommandIdentifier.ALLOW_OFF_OPTION)) add(NoiseControlMode.OFF)
            add(NoiseControlMode.TRANSPARENCY)
            if (BaseCapability.ADAPTIVE_AUDIO in capabilities) add(NoiseControlMode.ADAPTIVE)
            add(NoiseControlMode.NOISE_CANCELLATION)
        }
    }

fun AppleDevice.setListeningMode(mode: NoiseControlMode) {
    setControlCommand(ControlCommandIdentifier.LISTENING_MODE, mode.ordinal + 1)
}
