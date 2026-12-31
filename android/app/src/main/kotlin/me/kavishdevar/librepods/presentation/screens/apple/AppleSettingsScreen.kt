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

package me.kavishdevar.librepods.presentation.screens.apple

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.bluetooth.MacAddress
import me.kavishdevar.librepods.core.bluetooth.aacp.types.ControlCommandIdentifier
import me.kavishdevar.librepods.core.bluetooth.att.ATTHandle
import me.kavishdevar.librepods.core.devices.AirPodsModel
import me.kavishdevar.librepods.core.devices.AirPodsSpecs
import me.kavishdevar.librepods.core.devices.AppleMetadata
import me.kavishdevar.librepods.core.devices.AppleSettings
import me.kavishdevar.librepods.core.devices.AppleState
import me.kavishdevar.librepods.core.devices.BaseCapability
import me.kavishdevar.librepods.core.devices.Battery
import me.kavishdevar.librepods.core.devices.BatteryComponent
import me.kavishdevar.librepods.core.devices.BatterySource
import me.kavishdevar.librepods.core.devices.BatteryStatus
import me.kavishdevar.librepods.core.devices.NoiseControlMode
import me.kavishdevar.librepods.core.devices.format
import me.kavishdevar.librepods.presentation.components.apple.DeviceHero
import me.kavishdevar.librepods.presentation.components.apple.ListeningModePicker
import me.kavishdevar.librepods.presentation.components.apple.QuickToggle
import me.kavishdevar.librepods.presentation.components.apple.QuickToggles
import me.kavishdevar.librepods.presentation.components.common.OverlayPermissionItem
import me.kavishdevar.librepods.presentation.components.primitives.StyledList
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItemOrientation
import me.kavishdevar.librepods.presentation.components.primitives.StyledListScope
import me.kavishdevar.librepods.presentation.components.primitives.StyledScaffold
import me.kavishdevar.librepods.presentation.components.primitives.styledListItem
import me.kavishdevar.librepods.presentation.design.LibrePodsTheme
import me.kavishdevar.librepods.presentation.icons.LocalIcons
import me.kavishdevar.librepods.presentation.navigation.DeviceSection
import me.kavishdevar.librepods.presentation.navigation.Screen
import me.kavishdevar.librepods.presentation.utils.LocalDebugMode
import me.kavishdevar.librepods.presentation.viewmodel.AppleUiState
import me.kavishdevar.librepods.presentation.viewmodel.AppleViewModel
import kotlin.math.roundToInt

internal fun AppleState.control(id: ControlCommandIdentifier) = controlStates[id]?.getOrNull(0)?.toInt()
internal fun AppleState.isOn(id: ControlCommandIdentifier) = control(id) == 1

internal val AppleState.listeningMode
    get() = control(ControlCommandIdentifier.LISTENING_MODE)?.let { NoiseControlMode.entries.getOrNull(it - 1) }

internal val AppleMetadata.firmwareMajor get() = version3.firstOrNull()?.digitToIntOrNull() ?: 0

internal val AppleUiState.capabilities get() = AirPodsSpecs.getSpec(metadata.model).baseCapabilities

internal val AppleUiState.hasHealthSection
    get() = BaseCapability.HRM in capabilities || BaseCapability.PPE in capabilities ||
        (BaseCapability.HEARING_AID in capabilities && vendorIdHook)

@Composable
fun AppleSettingsRoute(
    viewModel: AppleViewModel,
    macAddress: MacAddress,
    navigateBack: (() -> Unit)?,
    navigate: (Screen) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    AppleSettingsScreen(
        uiState = uiState,
        macAddress = macAddress,
        setControlCommandInt = { id, value -> viewModel.setControlCommand(id, value) },
        setControlCommandBoolean = { id, value -> viewModel.setControlCommand(id, value) },
        writeATTCharacteristic = viewModel::writeATTCharacteristic,
        updateSettings = viewModel::updateSettings,
        disconnect = viewModel::disconnect,
        navigateBack = navigateBack,
        navigate = navigate
    )
}

@Composable
fun AppleSettingsScreen(
    uiState: AppleUiState,
    macAddress: MacAddress,
    setControlCommandInt: (ControlCommandIdentifier, Int) -> Unit,
    setControlCommandBoolean: (ControlCommandIdentifier, Boolean) -> Unit,
    writeATTCharacteristic: (ATTHandle, ByteArray) -> Unit,
    updateSettings: (transform: (AppleSettings) -> AppleSettings) -> Unit,
    disconnect: () -> Unit,
    navigateBack: (() -> Unit)?,
    navigate: (Screen) -> Unit
) {
    val state = uiState.state
    val metadata = uiState.metadata
    val capabilities = uiState.capabilities
    val spec = AirPodsSpecs.getSpec(metadata.model)

    StyledScaffold(title = metadata.name, navigateBack = navigateBack) { topPadding, bottomPadding ->
        if (LocalDebugMode.current) DebugOverlay(state)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topPadding + 8.dp,
                bottom = bottomPadding + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item(key = "hero") {
                Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    DeviceHero(state.battery, spec.primaryImageRes, spec.caseImageRes)
                    OverlayPermissionItem()
                }
            }

            if (BaseCapability.LISTENING_MODE in capabilities) {
                item(key = "listening_mode") {
                    ListeningModePicker(
                        selected = state.listeningMode,
                        showOff = state.isOn(ControlCommandIdentifier.ALLOW_OFF_OPTION),
                        showAdaptive = BaseCapability.ADAPTIVE_AUDIO in capabilities,
                        onSelect = { setControlCommandInt(ControlCommandIdentifier.LISTENING_MODE, it.ordinal + 1) },
                        adaptiveStrength = state.control(ControlCommandIdentifier.AUTO_ANC_STRENGTH) ?: 50,
                        onAdaptiveStrengthChange = {
                            setControlCommandInt(ControlCommandIdentifier.AUTO_ANC_STRENGTH, it)
                        },
                        adaptiveStrengthEnabled = uiState.isPremium
                    )
                }
            }

            item(key = "quick_toggles") {
                QuickToggles(
                    quickToggles(uiState, setControlCommandBoolean, writeATTCharacteristic, updateSettings)
                )
            }

            if (!uiState.isPremium) {
                item(key = "upgrade") {
                    Button(
                        onClick = { navigate(Screen.Purchase) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) {
                        Text(stringResource(R.string.unlock_advanced_features))
                    }
                }
            }

            item(key = "sections") {
                val openSection = { section: DeviceSection -> navigate(Screen.AppleSection(macAddress, section)) }

                StyledList {
                    sectionItem(
                        icon = rememberVectorPainter(LocalIcons.current.SpeakerMax),
                        title = stringResource(R.string.section_sound),
                        summary = stringResource(R.string.section_sound_summary)
                    ) { openSection(DeviceSection.Sound) }
                    sectionItem(
                        icon = painterResource(R.drawable.ic_touch),
                        title = stringResource(R.string.section_controls),
                        summary = stringResource(R.string.section_controls_summary)
                    ) { openSection(DeviceSection.Controls) }
                    sectionItem(
                        icon = rememberVectorPainter(LocalIcons.current.Bluetooth),
                        title = stringResource(R.string.section_connection),
                        summary = stringResource(R.string.section_connection_summary)
                    ) { openSection(DeviceSection.Connection) }
                    if (uiState.hasHealthSection) {
                        sectionItem(
                            icon = rememberVectorPainter(Icons.Default.Favorite),
                            title = stringResource(R.string.section_health),
                            summary = state.currentHeartRate?.let { "${it.bpm} bpm" }
                                ?: stringResource(R.string.section_health_summary)
                        ) { openSection(DeviceSection.Health) }
                    }
                    if (metadata.firmwareMajor >= 8) {
                        sectionItem(
                            icon = painterResource(R.drawable.ic_mic),
                            title = stringResource(R.string.recorder),
                            summary = stringResource(R.string.recorder_description)
                        ) { navigate(Screen.Recording(macAddress)) }
                    }
                    sectionItem(
                        icon = painterResource(R.drawable.ic_accessibility),
                        title = stringResource(R.string.accessibility)
                    ) { navigate(Screen.Accessibility(macAddress)) }
                    sectionItem(
                        icon = rememberVectorPainter(LocalIcons.current.Overlay),
                        title = stringResource(R.string.overlay_settings)
                    ) { navigate(Screen.OverlaySettings(macAddress)) }
                    sectionItem(
                        icon = rememberVectorPainter(Icons.Default.Info),
                        title = stringResource(R.string.about),
                        summary = stringResource(R.string.section_about_summary)
                    ) { openSection(DeviceSection.About) }
                }
            }

            item(key = "disconnect") {
                FilledTonalButton(
                    onClick = disconnect,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                ) {
                    Text(stringResource(R.string.disconnect))
                }
            }
        }
    }
}

@Composable
private fun StyledListScope.sectionItem(
    icon: Painter,
    title: String,
    summary: String? = null,
    onClick: () -> Unit
) = styledListItem(
    contentText = title,
    supportingText = summary,
    orientation = StyledListItemOrientation.Vertical,
    leadingContent = { Icon(icon, contentDescription = null) },
    onClick = onClick
)

@Composable
private fun quickToggles(
    uiState: AppleUiState,
    setControlCommand: (ControlCommandIdentifier, Boolean) -> Unit,
    writeATTCharacteristic: (ATTHandle, ByteArray) -> Unit,
    updateSettings: (transform: (AppleSettings) -> AppleSettings) -> Unit
): List<QuickToggle> {
    val state = uiState.state
    val capabilities = uiState.capabilities
    val icons = LocalIcons.current

    return buildList {
        if (BaseCapability.CONVERSATION_AWARENESS in capabilities) {
            add(QuickToggle(
                label = stringResource(R.string.conversation_awareness),
                icon = painterResource(R.drawable.ic_chat_bubble),
                checked = state.isOn(ControlCommandIdentifier.CONVERSATION_DETECT_CONFIG) && uiState.isPremium,
                enabled = uiState.isPremium
            ) { setControlCommand(ControlCommandIdentifier.CONVERSATION_DETECT_CONFIG, it) })
        }
        if (BaseCapability.ADAPTIVE_VOLUME in capabilities) {
            add(QuickToggle(
                label = stringResource(R.string.personalized_volume),
                icon = rememberVectorPainter(icons.SpeakerMax),
                checked = state.isOn(ControlCommandIdentifier.ADAPTIVE_VOLUME_CONFIG),
                enabled = uiState.isPremium
            ) { setControlCommand(ControlCommandIdentifier.ADAPTIVE_VOLUME_CONFIG, it) })
        }
        add(QuickToggle(
            label = stringResource(R.string.ear_detection),
            icon = rememberVectorPainter(icons.Headphones),
            checked = state.isOn(ControlCommandIdentifier.EAR_DETECTION_CONFIG) || uiState.settings.earDetectionEnabled
        ) { enabled ->
            setControlCommand(ControlCommandIdentifier.EAR_DETECTION_CONFIG, enabled)
            updateSettings { it.copy(earDetectionEnabled = enabled) }
        })
        if (BaseCapability.LOUD_SOUND_REDUCTION in capabilities && uiState.vendorIdHook) {
            add(QuickToggle(
                label = stringResource(R.string.loud_sound_reduction),
                icon = rememberVectorPainter(icons.SpeakerMin),
                checked = state.loudSoundReductionEnabled,
                enabled = uiState.isPremium
            ) { writeATTCharacteristic(ATTHandle.LOUD_SOUND_REDUCTION, byteArrayOf(if (it) 1 else 0)) })
        }
    }
}

@Composable
private fun BoxScope.DebugOverlay(state: AppleState) {
    var offset by remember { mutableStateOf(Offset.Zero) }

    Text(
        text = "[debug]" +
            "\n${state.aacpPackets.size} aacp packets" +
            "\nstate: ${state.state}" +
            "\ncase lid: ${state.caseLidOpen}" +
            "\nbattery: ${state.battery.format()}" +
            "\nconnectedDevices: ${state.connectedDevices.joinToString(",") { it.macAddress.value }}" +
            "\naudioSource: ${state.audioSource.mac} (${state.audioSource.type})" +
            "\nprimary: ${state.primaryComponent}",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.sp),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .fillMaxWidth(0.35f)
            .zIndex(999f)
            .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
            .background(MaterialTheme.colorScheme.surfaceDim.copy(0.4f))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offset += dragAmount
                }
            }
            .padding(8.dp)
    )
}

internal val previewUiState = AppleUiState(
    state = AppleState(
        battery = setOf(
            Battery(BatteryComponent.LEFT, 84, BatteryStatus.NOT_CHARGING, BatterySource.AACP, 0),
            Battery(BatteryComponent.RIGHT, 18, BatteryStatus.NOT_CHARGING, BatterySource.AACP, 0),
            Battery(BatteryComponent.CASE, 62, BatteryStatus.CHARGING, BatterySource.AACP, 0)
        ),
        controlStates = mapOf(
            ControlCommandIdentifier.LISTENING_MODE to byteArrayOf(4),
            ControlCommandIdentifier.CONVERSATION_DETECT_CONFIG to byteArrayOf(1),
            ControlCommandIdentifier.AUTO_ANC_STRENGTH to byteArrayOf(40)
        )
    ),
    metadata = AppleMetadata(
        name = "AirPods Pro",
        model = AirPodsModel.AIRPODS_PRO_3,
        modelName = "AirPods Pro 3",
        modelNumber = "A3064",
        version3 = "8B34"
    ),
    isPremium = true
)

@Composable
internal fun AppleSettingsScreenPreview(uiState: AppleUiState) {
    AppleSettingsScreen(
        uiState = uiState,
        macAddress = MacAddress("00:00:00:00:00:00"),
        setControlCommandInt = { _, _ -> },
        setControlCommandBoolean = { _, _ -> },
        writeATTCharacteristic = { _, _ -> },
        updateSettings = {},
        disconnect = {},
        navigateBack = {},
        navigate = {}
    )
}

@Preview(name = "Material")
@Composable
fun AppleSettingsScreenPreviewMaterial() {
    LibrePodsTheme { AppleSettingsScreenPreview(previewUiState) }
}
