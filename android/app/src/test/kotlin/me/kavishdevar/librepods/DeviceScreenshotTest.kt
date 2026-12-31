package me.kavishdevar.librepods

import android.app.Application
import android.appwidget.AppWidgetManager
import android.view.View
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.WindowManager
import me.kavishdevar.librepods.database.app.AppSettingsEntity
import me.kavishdevar.librepods.presentation.overlays.IslandWindow
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowWindowManagerImpl
import me.kavishdevar.librepods.core.devices.NoiseControlMode
import me.kavishdevar.librepods.data.app.FontSettings
import me.kavishdevar.librepods.data.app.IslandSettings
import me.kavishdevar.librepods.data.app.LibrePodsIntents
import me.kavishdevar.librepods.data.app.NightTheme
import me.kavishdevar.librepods.data.app.ProximityCardSettings
import me.kavishdevar.librepods.presentation.overlays.IslandContent
import me.kavishdevar.librepods.presentation.overlays.IslandState
import me.kavishdevar.librepods.presentation.overlays.IslandType
import me.kavishdevar.librepods.presentation.overlays.ProximityCardContent
import me.kavishdevar.librepods.presentation.overlays.ProximityCardState
import me.kavishdevar.librepods.presentation.screens.settings.appearance.AppAppearanceSettingsScreen
import me.kavishdevar.librepods.presentation.widgets.batteryWidgetViews
import me.kavishdevar.librepods.presentation.widgets.listeningModeWidgetViews
import org.junit.Assert.assertEquals
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import com.github.takahirom.roborazzi.captureRoboImage
import me.kavishdevar.librepods.core.bluetooth.MacAddress
import me.kavishdevar.librepods.core.bluetooth.aacp.types.ControlCommandIdentifier
import me.kavishdevar.librepods.core.devices.AirPodsModel
import me.kavishdevar.librepods.core.devices.Battery
import me.kavishdevar.librepods.core.devices.BatteryComponent
import me.kavishdevar.librepods.core.devices.BatterySource
import me.kavishdevar.librepods.core.devices.BatteryStatus
import me.kavishdevar.librepods.data.app.ColorStyle
import me.kavishdevar.librepods.data.app.Design
import me.kavishdevar.librepods.presentation.design.LibrePodsTheme
import me.kavishdevar.librepods.presentation.navigation.DeviceSection
import me.kavishdevar.librepods.presentation.screens.apple.AppleSectionScreen
import me.kavishdevar.librepods.presentation.screens.apple.AppleSettingsScreenPreview
import me.kavishdevar.librepods.presentation.screens.apple.previewUiState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [36], qualifiers = "w412dp-h1500dp-420dpi")
class DeviceScreenshotTest {
    private fun shot(
        name: String,
        dark: Boolean = false,
        colorStyle: ColorStyle = ColorStyle.Wallpaper,
        content: @Composable () -> Unit
    ) = captureRoboImage("build/screenshots/$name.png") {
        // Infinite animations never let Robolectric go idle; inspection mode turns them off.
        CompositionLocalProvider(LocalInspectionMode provides true) {
            LibrePodsTheme(darkTheme = dark, design = Design(colorStyle = colorStyle), content = content)
        }
    }

    @Test fun main_light() = shot("main_light") { AppleSettingsScreenPreview(previewUiState) }
    @Test fun main_dark() = shot("main_dark", dark = true) { AppleSettingsScreenPreview(previewUiState) }
    @Test fun main_default_colors() = shot("main_default", dark = true, ColorStyle.Default) {
        AppleSettingsScreenPreview(previewUiState)
    }

    @Test fun main_off_mode() = shot("main_off") {
        AppleSettingsScreenPreview(previewUiState.copy(
            isPremium = false,
            state = previewUiState.state.copy(
                battery = emptySet(),
                controlStates = mapOf(
                    ControlCommandIdentifier.LISTENING_MODE to byteArrayOf(1),
                    ControlCommandIdentifier.ALLOW_OFF_OPTION to byteArrayOf(1)
                )
            )
        ))
    }

    @Test fun main_max() = shot("main_max") {
        AppleSettingsScreenPreview(previewUiState.copy(
            metadata = previewUiState.metadata.copy(name = "AirPods Max", model = AirPodsModel.AIRPODS_MAX_USBC),
            state = previewUiState.state.copy(
                battery = setOf(Battery(BatteryComponent.HEADSET, 71, BatteryStatus.NOT_CHARGING, BatterySource.AACP, 0))
            )
        ))
    }

    @Test fun sections() = DeviceSection.entries.forEach { section ->
        shot("section_${section.name.lowercase()}") {
            AppleSectionScreen(
                uiState = previewUiState,
                macAddress = MacAddress("00:00:00:00:00:00"),
                section = section,
                setControlCommand = { _, _ -> },
                writeATTCharacteristic = { _, _ -> },
                updateSettings = {},
                navigateBack = {},
                navigate = {}
            )
        }
    }

    private val batteries = setOf(
        Battery(BatteryComponent.LEFT, 82, BatteryStatus.NOT_CHARGING, BatterySource.AACP, 0),
        Battery(BatteryComponent.RIGHT, 16, BatteryStatus.NOT_CHARGING, BatterySource.AACP, 0),
        Battery(BatteryComponent.CASE, 64, BatteryStatus.CHARGING, BatterySource.AACP, 0)
    )

    private fun card(name: String, dark: Boolean) = shot(name, dark) {
        Box(Modifier.size(412.dp, 400.dp)) {
            ProximityCardContent(
                name = "Josh's AirPods Pro",
                batteries = batteries,
                settings = ProximityCardSettings(),
                caseImageRes = me.kavishdevar.librepods.core.R.drawable.img_airpods_pro_2_case,
                cardState = ProximityCardState.VISIBLE,
                onConnect = {},
                onClosed = {}
            )
        }
    }

    @Test fun card_light() = card("card_light", dark = false)
    @Test fun card_dark() = card("card_dark", dark = true)

    private fun island(name: String, state: IslandState, controls: Boolean) = shot(name, dark = true) {
        Box(Modifier.size(412.dp, 180.dp), contentAlignment = Alignment.Center) {
            IslandContent(
                name = "Josh's AirPods Pro",
                type = IslandType.CONNECTED,
                batteryLevel = 76,
                reversed = false,
                otherDeviceName = null,
                islandSettings = IslandSettings(showListeningModeControl = controls, expandedHeight = if (controls) 420f else 300f),
                islandState = state,
                listeningMode = NoiseControlMode.ADAPTIVE,
                listeningModes = NoiseControlMode.entries - NoiseControlMode.OFF,
                onListeningModeChanged = {}
            )
        }
    }

    @Test fun island_expanded() = island("island_expanded", IslandState.EXPANDED, controls = false)
    @Test fun island_controls() = island("island_controls", IslandState.EXPANDED, controls = true)
    @Test fun island_compact() = island("island_compact", IslandState.COMPACT, controls = false)

    private fun widgets(name: String) = shot(name) {
        val context = LocalContext.current
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(
                batteryWidgetViews(context, batteries),
                batteryWidgetViews(context, setOf(Battery(BatteryComponent.HEADSET, 71, BatteryStatus.NOT_CHARGING, BatterySource.AACP, 0))),
                batteryWidgetViews(context, emptySet()),
                listeningModeWidgetViews(context, 1, NoiseControlMode.TRANSPARENCY, NoiseControlMode.entries),
                listeningModeWidgetViews(context, 1, null, null)
            ).forEach { views ->
                AndroidView({ views.apply(it, FrameLayout(it)) }, Modifier.size(260.dp, 76.dp))
            }
        }
    }

    @Test fun widgets_light() = widgets("widgets_light")

    @Test fun widgets_dark() {
        RuntimeEnvironment.setQualifiers("+night")
        widgets("widgets_dark")
    }

    @Test fun appearance() = shot("appearance") {
        AppAppearanceSettingsScreen(
            navigateToAppColorSettingsScreen = {},
            navigateToHazeSettingsScreen = {},
            nightMode = NightTheme.System,
            onNightModeChanged = {},
            fontSettings = FontSettings(),
            onFontSettingsChanged = {}
        )
    }

    @Test fun widget_buttons_send_their_own_mode() {
        val app = RuntimeEnvironment.getApplication()
        val widgets = listOf(1, 2).associateWith { id ->
            listeningModeWidgetViews(app, id, null, NoiseControlMode.entries).apply(app, FrameLayout(app))
        }
        widgets.forEach { (id, view) ->
            mapOf(
                R.id.widget_off_button to 1,
                R.id.widget_anc_button to 2,
                R.id.widget_transparency_button to 3,
                R.id.widget_adaptive_button to 4
            ).forEach { (button, mode) ->
                view.findViewById<View>(button).performClick()
                val intent = shadowOf(app).nextStartedService
                assertEquals(LibrePodsIntents.ACTION_SET_ANC_MODE, intent.action)
                assertEquals(mode, intent.getIntExtra(LibrePodsIntents.Extras.ANC_MODE, -1))
                assertEquals(id, intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1))
            }
        }
    }

    @Test fun island_window_fits_its_content() {
        val context = RuntimeEnvironment.getApplication()
        val settings = AppSettingsEntity()
        IslandWindow(context, settings).show(keepOpen = true)

        val windows = Shadow.extract<ShadowWindowManagerImpl>(context.getSystemService(WindowManager::class.java)).views
        assertEquals(settings.islandSettings.expandedWidth.toInt(), windows.single().layoutParams.width)
    }
}
