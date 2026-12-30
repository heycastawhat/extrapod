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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.devices.NoiseControlMode

@Composable
fun ListeningModePicker(
    selected: NoiseControlMode?,
    showOff: Boolean,
    showAdaptive: Boolean,
    onSelect: (NoiseControlMode) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    adaptiveStrength: Int = 50,
    onAdaptiveStrengthChange: (Int) -> Unit = {},
    adaptiveStrengthEnabled: Boolean = false
) {
    val options = buildList {
        if (showOff) add(Triple(NoiseControlMode.OFF, R.string.off, R.drawable.ic_listening_off))
        add(Triple(NoiseControlMode.TRANSPARENCY, R.string.transparency, R.drawable.ic_transparency))
        if (showAdaptive) add(Triple(NoiseControlMode.ADAPTIVE, R.string.adaptive, R.drawable.ic_adaptive))
        add(Triple(NoiseControlMode.NOISE_CANCELLATION, R.string.noise_cancellation, R.drawable.ic_noise_cancellation))
    }

    Column(modifier) {
        if (!compact) {
            Text(
                text = stringResource(R.string.listening_mode),
                style = MaterialTheme.typography.titleMediumEmphasized,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            options.forEachIndexed { index, (mode, label, icon) ->
                ToggleButton(
                    checked = selected == mode,
                    onCheckedChange = { if (it) onSelect(mode) },
                    shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                    colors = ToggleButtonDefaults.colors(
                        containerColor = if (compact) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = if (compact) 4.dp else 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compact) 56.dp else 104.dp)
                        .semantics { role = Role.RadioButton }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = if (compact) stringResource(label) else null,
                            modifier = Modifier.size(36.dp)
                        )
                        if (!compact) {
                            Text(
                                text = stringResource(label),
                                style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Center,
                                minLines = if (options.size > 3) 2 else 1,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = !compact && showAdaptive && selected == NoiseControlMode.ADAPTIVE) {
            AdaptiveStrength(adaptiveStrength, onAdaptiveStrengthChange, adaptiveStrengthEnabled)
        }
    }
}

@Composable
private fun AdaptiveStrength(strength: Int, onChange: (Int) -> Unit, enabled: Boolean) {
    // The AirPods report cancellation strength; the slider shows how much noise is let in.
    var letIn by remember(strength) { mutableFloatStateOf(100f - strength) }
    val description = stringResource(R.string.adaptive_audio)

    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Slider(
                value = letIn,
                onValueChange = { letIn = it },
                onValueChangeFinished = { onChange(100 - letIn.toInt()) },
                valueRange = 0f..100f,
                enabled = enabled,
                modifier = Modifier.semantics { contentDescription = description }
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.adaptive_less_noise), style = MaterialTheme.typography.labelMedium)
                Text(stringResource(R.string.adaptive_more_noise), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
