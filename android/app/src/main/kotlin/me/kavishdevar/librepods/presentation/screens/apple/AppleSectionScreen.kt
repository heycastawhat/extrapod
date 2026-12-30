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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.bluetooth.MacAddress
import me.kavishdevar.librepods.core.bluetooth.aacp.types.ControlCommandIdentifier
import me.kavishdevar.librepods.core.bluetooth.att.ATTHandle
import me.kavishdevar.librepods.core.data.apple.BuddyState
import me.kavishdevar.librepods.core.devices.AppleSettings
import me.kavishdevar.librepods.core.devices.BaseCapability
import me.kavishdevar.librepods.presentation.components.apple.AboutCard
import me.kavishdevar.librepods.presentation.components.apple.AudioSettings
import me.kavishdevar.librepods.presentation.components.apple.CallControlSettings
import me.kavishdevar.librepods.presentation.components.apple.ConnectionSettings
import me.kavishdevar.librepods.presentation.components.apple.HearingHealthSettings
import me.kavishdevar.librepods.presentation.components.apple.PressAndHoldSettings
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItem
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItemOrientation
import me.kavishdevar.librepods.presentation.components.primitives.StyledScaffold
import me.kavishdevar.librepods.presentation.components.primitives.StyledToggle
import me.kavishdevar.librepods.presentation.navigation.DeviceSection
import me.kavishdevar.librepods.presentation.navigation.Screen
import me.kavishdevar.librepods.presentation.utils.LocalDebugMode
import me.kavishdevar.librepods.presentation.viewmodel.AppleUiState
import me.kavishdevar.librepods.presentation.viewmodel.AppleViewModel

@Composable
fun AppleSectionRoute(
    viewModel: AppleViewModel,
    macAddress: MacAddress,
    section: DeviceSection,
    navigateBack: (() -> Unit)?,
    navigate: (Screen) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    AppleSectionScreen(
        uiState = uiState,
        macAddress = macAddress,
        section = section,
        setControlCommand = { id, value -> viewModel.setControlCommand(id, value) },
        writeATTCharacteristic = viewModel::writeATTCharacteristic,
        updateSettings = viewModel::updateSettings,
        navigateBack = navigateBack,
        navigate = navigate
    )
}

@Composable
fun AppleSectionScreen(
    uiState: AppleUiState,
    macAddress: MacAddress,
    section: DeviceSection,
    setControlCommand: (ControlCommandIdentifier, Boolean) -> Unit,
    writeATTCharacteristic: (ATTHandle, ByteArray) -> Unit,
    updateSettings: (transform: (AppleSettings) -> AppleSettings) -> Unit,
    navigateBack: (() -> Unit)?,
    navigate: (Screen) -> Unit
) {
    val title = stringResource(
        when (section) {
            DeviceSection.Sound -> R.string.section_sound
            DeviceSection.Controls -> R.string.section_controls
            DeviceSection.Connection -> R.string.section_connection
            DeviceSection.Health -> R.string.section_health
            DeviceSection.About -> R.string.about
        }
    )

    StyledScaffold(title = title, navigateBack = navigateBack) { topPadding, bottomPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = topPadding + 8.dp, bottom = bottomPadding + 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (section) {
                DeviceSection.Sound -> SoundSection(uiState, macAddress, setControlCommand, writeATTCharacteristic, navigate)
                DeviceSection.Controls -> ControlsSection(uiState, macAddress, navigate)
                DeviceSection.Connection -> ConnectionSection(uiState, macAddress, setControlCommand, updateSettings, navigate)
                DeviceSection.Health -> HealthSection(uiState, macAddress, navigate)
                DeviceSection.About -> AboutSection(uiState, macAddress, updateSettings, navigate)
            }
        }
    }
}

@Composable
private fun SoundSection(
    uiState: AppleUiState,
    macAddress: MacAddress,
    setControlCommand: (ControlCommandIdentifier, Boolean) -> Unit,
    writeATTCharacteristic: (ATTHandle, ByteArray) -> Unit,
    navigate: (Screen) -> Unit
) {
    val state = uiState.state
    val capabilities = uiState.capabilities

    AudioSettings(
        adaptiveVolumeCapability = BaseCapability.ADAPTIVE_VOLUME in capabilities,
        conversationAwarenessCapability = BaseCapability.CONVERSATION_AWARENESS in capabilities,
        loudSoundReductionCapability = BaseCapability.LOUD_SOUND_REDUCTION in capabilities,
        customEqCapability = uiState.metadata.firmwareMajor >= 9,
        adaptiveVolumeChecked = state.isOn(ControlCommandIdentifier.ADAPTIVE_VOLUME_CONFIG),
        onAdaptiveVolumeCheckedChange = { setControlCommand(ControlCommandIdentifier.ADAPTIVE_VOLUME_CONFIG, it) },
        conversationAwarenessChecked = state.isOn(ControlCommandIdentifier.CONVERSATION_DETECT_CONFIG) && uiState.isPremium,
        onConversationAwarenessCheckedChange = { setControlCommand(ControlCommandIdentifier.CONVERSATION_DETECT_CONFIG, it) },
        loudSoundReductionChecked = state.loudSoundReductionEnabled,
        onLoudSoundReductionCheckedChange = {
            writeATTCharacteristic(ATTHandle.LOUD_SOUND_REDUCTION, byteArrayOf(if (it) 1 else 0))
        },
        navigateToEqualizer = { navigate(Screen.Equalizer(macAddress)) },
        vendorIdHook = uiState.vendorIdHook,
        isPremium = uiState.isPremium
    )

    StyledListItem(
        contentText = stringResource(R.string.microphone_mode),
        supportingText = stringResource(
            when (state.control(ControlCommandIdentifier.MIC_MODE)) {
                1 -> R.string.microphone_always_right
                2 -> R.string.microphone_always_left
                else -> R.string.microphone_automatic
            }
        ),
        onClick = { navigate(Screen.MicrophoneSettings(macAddress)) }
    )

    if (BaseCapability.LOUD_SOUND_REDUCTION in capabilities && uiState.metadata.firmwareMajor >= 8) {
        StyledToggle(
            label = stringResource(R.string.off_listening_mode),
            description = stringResource(R.string.off_listening_mode_description),
            checked = state.isOn(ControlCommandIdentifier.ALLOW_OFF_OPTION),
            onCheckedChange = { setControlCommand(ControlCommandIdentifier.ALLOW_OFF_OPTION, it) }
        )
    }
}

@Composable
private fun ControlsSection(uiState: AppleUiState, macAddress: MacAddress, navigate: (Screen) -> Unit) {
    val settings = uiState.settings
    val left = stringResource(R.string.left)
    val right = stringResource(R.string.right)

    if (BaseCapability.STEM_CONFIG in uiState.capabilities) {
        PressAndHoldSettings(
            leftAction = settings.leftLongPressAction,
            rightAction = settings.rightLongPressAction,
            navigateToLeftLongPress = { navigate(Screen.LongPress(macAddress, left)) },
            navigateToRightLongPress = { navigate(Screen.LongPress(macAddress, right)) }
        )
    }

    CallControlSettings(
        flipped = uiState.state.controlStates[ControlCommandIdentifier.CALL_MANAGEMENT_CONFIG]
            ?.getOrNull(1) == 0x02.toByte(),
        navigateToCallControlScreen = { navigate(Screen.CallControl(macAddress, it)) }
    )

    if (BaseCapability.HEAD_GESTURES in uiState.capabilities) {
        StyledListItem(
            contentText = stringResource(R.string.head_gestures),
            supportingText = stringResource(if (settings.headGesturesEnabled) R.string.on else R.string.off),
            onClick = { navigate(Screen.HeadTracking(macAddress)) }
        )
    }
}

@Composable
private fun ConnectionSection(
    uiState: AppleUiState,
    macAddress: MacAddress,
    setControlCommand: (ControlCommandIdentifier, Boolean) -> Unit,
    updateSettings: (transform: (AppleSettings) -> AppleSettings) -> Unit,
    navigate: (Screen) -> Unit
) {
    val state = uiState.state
    val settings = uiState.settings

    ConnectionSettings(
        automaticEarDetectionEnabled = state.isOn(ControlCommandIdentifier.EAR_DETECTION_CONFIG) || settings.earDetectionEnabled,
        onAutomaticEarDetectionChanged = { enabled ->
            setControlCommand(ControlCommandIdentifier.EAR_DETECTION_CONFIG, enabled)
            updateSettings { it.copy(earDetectionEnabled = enabled) }
        },
        automaticConnectionEnabled = state.isOn(ControlCommandIdentifier.SMART_ROUTING_MODE),
        onAutomaticConnectionChanged = { setControlCommand(ControlCommandIdentifier.SMART_ROUTING_MODE, it) },
        disconnectWhenNotWearing = settings.disconnectWhenNotWearing,
        onDisconnectWhenNotWearingChanged = { enabled ->
            updateSettings { it.copy(disconnectWhenNotWearing = enabled) }
        },
        navigateToProxConnectSettings = { navigate(Screen.ProxConnectSettings(macAddress)) }
    )

    if (BaseCapability.SLEEP_DETECTION in uiState.capabilities) {
        StyledToggle(
            label = stringResource(R.string.sleep_detection),
            checked = state.isOn(ControlCommandIdentifier.SLEEP_DETECTION_CONFIG),
            onCheckedChange = { setControlCommand(ControlCommandIdentifier.SLEEP_DETECTION_CONFIG, it) },
            enabled = uiState.isPremium
        )
    }

    StyledToggle(
        label = stringResource(R.string.optimized_charging),
        description = stringResource(R.string.optimized_charging_description),
        checked = state.isOn(ControlCommandIdentifier.DYNAMIC_END_OF_CHARGE),
        onCheckedChange = { setControlCommand(ControlCommandIdentifier.DYNAMIC_END_OF_CHARGE, it) }
    )
}

@Composable
private fun HealthSection(uiState: AppleUiState, macAddress: MacAddress, navigate: (Screen) -> Unit) {
    val state = uiState.state
    val capabilities = uiState.capabilities

    if (BaseCapability.HRM in capabilities) {
        val alertsDisabled = state.hrmState != BuddyState.ACTIVE && uiState.settings.hrmAlertEnabled
        StyledListItem(
            contentText = stringResource(R.string.heart_rate),
            supportingText = if (alertsDisabled) stringResource(R.string.heart_rate_alerts_disabled_warning)
                else state.currentHeartRate?.let { "${it.bpm} bpm" },
            orientation = if (alertsDisabled) StyledListItemOrientation.Vertical else StyledListItemOrientation.Horizontal,
            onClick = { navigate(Screen.HeartRate(macAddress)) }
        )
    }

    HearingHealthSettings(
        hasPPECapability = BaseCapability.PPE in capabilities,
        hasHearingAidCapability = BaseCapability.HEARING_AID in capabilities,
        vendorIdHook = uiState.vendorIdHook,
        navigateToHearingProtection = { navigate(Screen.HearingProtection(macAddress)) },
        navigateToHearingAid = { navigate(Screen.HearingAid(macAddress)) }
    )
}

@Composable
private fun AboutSection(
    uiState: AppleUiState,
    macAddress: MacAddress,
    updateSettings: (transform: (AppleSettings) -> AppleSettings) -> Unit,
    navigate: (Screen) -> Unit
) {
    val metadata = uiState.metadata

    StyledListItem(
        contentText = stringResource(R.string.name),
        supportingText = metadata.name,
        onClick = { navigate(Screen.Rename(macAddress)) }
    )

    AboutCard(
        modelName = metadata.modelName,
        actualModel = metadata.modelNumber,
        serialNumbers = listOf(metadata.serialNumber, metadata.leftSerialNumber, metadata.rightSerialNumber),
        version = metadata.version3,
        navigateToVersion = { navigate(Screen.VersionInfo(macAddress)) }
    )

    if (LocalDebugMode.current) {
        StyledToggle(
            label = "show cached battery",
            checked = uiState.settings.cacheDisconnectedComponentBattery,
            onCheckedChange = { enabled ->
                updateSettings { it.copy(cacheDisconnectedComponentBattery = enabled) }
            }
        )
        StyledListItem(contentText = "debug", onClick = { navigate(Screen.Debug(macAddress)) })
    }
}
