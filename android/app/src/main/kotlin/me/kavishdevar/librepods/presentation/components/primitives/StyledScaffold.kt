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

package me.kavishdevar.librepods.presentation.components.primitives

import android.view.RoundedCorner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import me.kavishdevar.librepods.data.app.ColorStyle
import me.kavishdevar.librepods.presentation.design.LocalDesign

@Composable
fun StyledScaffold(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    title: String,
    navigateBack: (() -> Unit)?,
    actionButtons: List<@Composable (hazeInput: HazeInput) -> Unit> = emptyList(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable BoxScope.(topPadding: Dp, bottomPadding: Dp) -> Unit
) {
    val design = LocalDesign.current

    val hazeState = rememberHazeState()

    val windowInsets = LocalView.current.rootWindowInsets
    val density = LocalDensity.current

    val topRadius = with(density) {
        windowInsets
            ?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)
            ?.radius
            ?.toDp() ?: 0.dp
    }
    val bottomRadius = with(density) {
        windowInsets
            ?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)
            ?.radius
            ?.toDp() ?: 0.dp
    }

    val screenCutoutShape = RoundedCornerShape(topStart = topRadius, topEnd = topRadius, bottomStart = bottomRadius, bottomEnd = bottomRadius)

    Scaffold(
        containerColor = if (design.colorStyle == ColorStyle.Custom) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier
            .then(
                if (MaterialTheme.colorScheme.surface.luminance() > 0.5) Modifier.shadow(
                    elevation = 36.dp,
                    shape = screenCutoutShape,
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                ) else Modifier.shadow(
                    elevation = 36.dp,
                    shape = screenCutoutShape,
                    ambientColor = Color.Gray,
                    spotColor = Color.Gray
                )
            )
            .clip(screenCutoutShape),
        topBar = {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it })
            ) {
                TopAppBar(
                    navigationIcon = {
                        if (navigateBack != null) {
                            Row {
                                Spacer(modifier = Modifier.width(12.dp))
                                FilledTonalIconButton(
                                    onClick = navigateBack,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(
                                            IconButtonDefaults.mediumContainerSize(
                                                IconButtonDefaults.IconButtonWidthOption.Narrow
                                            )
                                        ),
                                    shape = IconButtonDefaults.mediumRoundShape
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Default.ArrowBack,
                                        contentDescription = "",
                                        modifier = Modifier.size(IconButtonDefaults.mediumIconSize),
                                    )
                                }
                            }
                        }
                    },
                    title = {
                        Crossfade(targetState = title) {
                            Text(
                                text = it,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = if (navigateBack != null) 8.dp else 12.dp, end = 12.dp),
                                style = MaterialTheme.typography.titleLargeEmphasized
                            )
                        }
                    },
                    actions = {
                        actionButtons.forEach { actionButton ->
                            actionButton(HazeInput.Sources(hazeState))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    },
                    modifier = if (design.blurTopBarInMaterial) Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                    ) else Modifier,
                    colors = TopAppBarDefaults.topAppBarColors().copy(containerColor = if (design.blurTopBarInMaterial) Color.Transparent else if (design.colorStyle == ColorStyle.Custom) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer)
                )
            }
        },
    ) { paddingValues ->
        Box(
            modifier = modifier
                .then(
                    if (visible) Modifier.padding(
                        start = paddingValues.calculateStartPadding(
                            LocalLayoutDirection.current
                        ),
                        end = paddingValues.calculateEndPadding(LocalLayoutDirection.current)
                    ) else Modifier
                )
                .fillMaxSize()
                .hazeSource(hazeState)
                .clip(screenCutoutShape)
        ) {
            content(paddingValues.calculateTopPadding(), paddingValues.calculateBottomPadding())
        }
    }
}
