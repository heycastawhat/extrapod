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

package me.kavishdevar.librepods.presentation.components.apple

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.devices.Battery
import me.kavishdevar.librepods.core.devices.BatteryComponent
import me.kavishdevar.librepods.core.devices.BatteryStatus
import me.kavishdevar.librepods.presentation.icons.LocalIcons

const val LOW_BATTERY = 20

val BatteryStatus.isCharging get() = this == BatteryStatus.CHARGING || this == BatteryStatus.OPTIMIZED_CHARGING

fun Set<Battery>.available(): List<Battery> =
    find { it.component == BatteryComponent.HEADSET }?.let(::listOf)
        ?: filter { it.level > 0 }.sortedBy { it.component.ordinal }

fun Set<Battery>.lowestWornLevel(): Int =
    available().filter { it.component != BatteryComponent.CASE }.minOfOrNull { it.level } ?: 0

@Composable
fun DeviceHero(
    battery: Set<Battery>,
    @DrawableRes primaryImageRes: Int,
    @DrawableRes caseImageRes: Int?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(36.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            DeviceImages(battery, primaryImageRes, caseImageRes, Modifier.height(140.dp))
            BatteryLevels(battery)
        }
    }
}

@Composable
fun DeviceImages(
    battery: Set<Battery>,
    @DrawableRes primaryImageRes: Int,
    @DrawableRes caseImageRes: Int?,
    modifier: Modifier = Modifier
) {
    val isHeadset = battery.any { it.component == BatteryComponent.HEADSET }

    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        listOfNotNull(primaryImageRes, caseImageRes.takeUnless { isHeadset }).forEach {
            Image(
                painter = painterResource(it),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
fun BatteryLevels(battery: Set<Battery>, modifier: Modifier = Modifier) {
    val shown = battery.available()

    if (shown.isEmpty()) {
        Text(
            text = stringResource(R.string.battery_not_available),
            style = MaterialTheme.typography.bodyMedium,
            modifier = modifier
        )
    } else {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            shown.forEach { BatteryLevel(it, Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun BatteryLevel(battery: Battery, modifier: Modifier = Modifier) {
    val charging = battery.status.isCharging
    val progress by animateFloatAsState(battery.level / 100f, MaterialTheme.motionScheme.slowEffectsSpec())
    val color = if (battery.level <= LOW_BATTERY && !charging) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier.alpha(if (battery.status == BatteryStatus.DISCONNECTED) 0.5f else 1f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(
                when (battery.component) {
                    BatteryComponent.LEFT -> R.string.left
                    BatteryComponent.RIGHT -> R.string.right
                    BatteryComponent.CASE -> R.string.case_alt
                    BatteryComponent.HEADSET -> R.string.battery
                }
            ),
            style = MaterialTheme.typography.labelLarge
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${battery.level}%",
                style = MaterialTheme.typography.headlineSmallEmphasized
            )
            if (charging) {
                Icon(
                    imageVector = LocalIcons.current.Bolt,
                    contentDescription = stringResource(R.string.charging),
                    modifier = Modifier.padding(start = 2.dp).size(18.dp)
                )
            }
        }
        val trackColor = LocalContentColor.current.copy(alpha = 0.16f)
        // The wavy indicator redraws every frame even at zero amplitude, so only use it while charging.
        if (charging) {
            LinearWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = color,
                trackColor = trackColor,
                amplitude = { 1f },
                waveSpeed = if (LocalInspectionMode.current) 0.dp else 12.dp
            )
        } else {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                color = color,
                trackColor = trackColor
            )
        }
    }
}
