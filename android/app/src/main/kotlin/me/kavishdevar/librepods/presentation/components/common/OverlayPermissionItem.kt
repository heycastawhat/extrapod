package me.kavishdevar.librepods.presentation.components.common

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItem
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItemOrientation

fun Context.openOverlayPermission() =
    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:$packageName".toUri()))

/** Shown only while popups can't appear because the permission is missing. */
@Composable
fun OverlayPermissionItem() {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { allowed = Settings.canDrawOverlays(context) }

    if (!allowed) {
        StyledListItem(
            contentText = stringResource(R.string.popups_blocked),
            supportingText = stringResource(R.string.popups_blocked_description),
            orientation = StyledListItemOrientation.Vertical,
            onClick = context::openOverlayPermission
        )
    }
}
