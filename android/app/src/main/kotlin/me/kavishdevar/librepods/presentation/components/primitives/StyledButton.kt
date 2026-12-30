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

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import me.kavishdevar.librepods.presentation.design.LocalDesign

enum class MaterialButtonStyle {
    Tonal,
    Normal,
    Outlined,
    Filled
}

@Composable
fun StyledButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    backdrop: Backdrop = rememberLayerBackdrop(),
    isInteractive: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    maxScale: Float = 0.1f,
    enabled: Boolean = true,
    materialButtonStyle: MaterialButtonStyle = MaterialButtonStyle.Tonal, // picking tonal because most usages assume a transparent/gray background, tonal will give a slightly less vibrant background
    content: @Composable RowScope.() -> Unit,
) {
    val design = LocalDesign.current

    when (materialButtonStyle) {
        MaterialButtonStyle.Filled -> {
            Button(
                modifier = modifier.height(48.dp),
                onClick = onClick,
                content = content,
                enabled = enabled,
            )
        }
        MaterialButtonStyle.Tonal -> {
            FilledTonalButton(
                modifier = modifier.height(48.dp),
                onClick = onClick,
                content = content,
                enabled = enabled,
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = surfaceColor)
            )
        }

        MaterialButtonStyle.Outlined -> {
            OutlinedButton(
                modifier = modifier.height(48.dp),
                onClick = onClick,
                content = content,
                enabled = enabled,
            )
        }

        MaterialButtonStyle.Normal -> {
            TextButton(
                modifier = modifier.height(48.dp),
                onClick = onClick,
                content = content,
                enabled = enabled,
            )
        }
    }
}
