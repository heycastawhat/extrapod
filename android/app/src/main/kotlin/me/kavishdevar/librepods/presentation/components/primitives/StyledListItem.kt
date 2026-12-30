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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.presentation.design.LocalDesign
import me.kavishdevar.librepods.presentation.icons.LocalIcons

@Composable
fun StyledListItem(
    modifier: Modifier = Modifier,
    title: String? = null,
    onClick: (() -> Unit)?,
    content: @Composable () -> Unit,
    supportingContent: (@Composable () -> Unit)? = null,
    height: Dp = 58.dp,
    enabled: Boolean = true,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    index: Int = 0,
    count: Int = 1,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor // because having just containerColor uses a deprecated overload
        )
    }
) {
    val design = LocalDesign.current
    Column {
        title?.let {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 8.dp)
            ) {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
        Column(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(
                    Color.Transparent,
                    RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
        ) {
            StyledListItemContent(
                onClick = onClick,
                content = content,
                supportingContent = supportingContent,
                height = height,
                enabled = enabled,
                index = index,
                count = count,
                orientation = orientation,
                leadingContent = leadingContent,
                trailingContent = trailingContent,
                colors = colors
            )
        }
    }
}

@Composable
fun StyledListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    title: String? = null,
    contentText: String,
    height: Dp = 58.dp,
    enabled: Boolean = true,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    index: Int = 0,
    count: Int = 1,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor
        )
    }
) {
    val design = LocalDesign.current
    Column {
        title?.let {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 8.dp)
            ) {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
        Column(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(
                    Color.Transparent,
                    RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
        ) {
            StyledListItemContent(
                onClick = onClick,
                content = {
                    Text(
                        text = contentText,
                        style = MaterialTheme.typography.bodyMediumEmphasized,
                    )
                },
                supportingContent = null,
                height = height,
                enabled = enabled,
                index = index,
                count = count,
                orientation = orientation,
                leadingContent = leadingContent,
                trailingContent = trailingContent,
                colors = colors
            )
        }
    }
}

@Composable
fun StyledListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    title: String? = null,
    contentText: String,
    supportingContent: @Composable () -> Unit,
    height: Dp = 58.dp,
    enabled: Boolean = true,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    index: Int = 0,
    count: Int = 1,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor
        )
    }
) {
    val design = LocalDesign.current
    Column {
        title?.let {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 8.dp)
            ) {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
        Column(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(
                    Color.Transparent,
                    RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
        ) {
            StyledListItemContent(
                onClick = onClick,
                content = {
                    Text(
                        text = contentText,
                        style = MaterialTheme.typography.bodyMediumEmphasized,
                    )
                },
                supportingContent = supportingContent,
                height = height,
                enabled = enabled,
                index = index,
                count = count,
                orientation = orientation,
                leadingContent = leadingContent,
                trailingContent = trailingContent,
                colors = colors
            )
        }
    }
}

@Composable
fun StyledListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    title: String? = null,
    contentText: String,
    supportingText: String? = null,
    height: Dp = 58.dp,
    enabled: Boolean = true,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    index: Int = 0,
    count: Int = 1,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor
        )
    }
) {
    val design = LocalDesign.current
    Column {
        title?.let {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 8.dp)
            ) {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
        Column(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(
                    Color.Transparent,
                    RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
        ) {
            StyledListItemContent(
                onClick = onClick,
                content = {
                    Text(
                        text = contentText,
                        style = MaterialTheme.typography.bodyMediumEmphasized,
                    )
                },
                supportingContent = if (supportingText != null) {
                    @Composable {
                        Text(
                            text = supportingText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(0.7f),
                        )
                    }
                } else null,
                height = height,
                enabled = enabled,
                index = index,
                count = count,
                orientation = orientation,
                leadingContent = leadingContent,
                trailingContent = trailingContent,
                colors = colors
            )
        }
    }
}

@Composable
fun StyledListScope.styledListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentText: String,
    enabled: Boolean = onClick != null,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    selected: Boolean? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor
        )
    }
) {
    val design = LocalDesign.current
    item { index, count ->
        StyledListItemContent(
            onClick = onClick,
            content = {
                Text(
                    text = contentText,
                    style = MaterialTheme.typography.bodyMediumEmphasized,
                )
            },
            enabled = enabled,
            index = index,
            count = count,
            orientation = orientation,
            modifier = modifier,
            selected = selected,
            leadingContent = leadingContent,
            trailingContent = trailingContent,
            colors = colors
        )
    }
}

@Composable
fun StyledListScope.styledListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
    supportingContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = onClick != null,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    selected: Boolean? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor
        )
    }
) {
    item { index, count ->
        StyledListItemContent(
            onClick = onClick,
            content = content,
            supportingContent = supportingContent,
            enabled = enabled,
            index = index,
            count = count,
            orientation = orientation,
            modifier = modifier,
            selected = selected,
            leadingContent = leadingContent,
            trailingContent = trailingContent,
            colors = colors
        )
    }
}

@Composable
fun StyledListScope.styledListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentText: String,
    supportingContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = onClick != null,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    selected: Boolean? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor
        )
    }
) {
    val design = LocalDesign.current
    item { index, count ->
        StyledListItemContent(
            onClick = onClick,
            content = {
                Text(
                    text = contentText,
                    style = MaterialTheme.typography.bodyMediumEmphasized,
                )
            },
            supportingContent = supportingContent,
            enabled = enabled,
            index = index,
            count = count,
            orientation = orientation,
            modifier = modifier,
            selected = selected,
            leadingContent = leadingContent,
            trailingContent = trailingContent,
            colors = colors
        )
    }
}

@Composable
fun StyledListScope.styledListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentText: String,
    supportingText: String? = null,
    enabled: Boolean = onClick != null,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    selected: Boolean? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor
        )
    }
) {
    val design = LocalDesign.current
    item { index, count ->
        StyledListItemContent(
            onClick = onClick,
            content = {
                Text(
                    text = contentText,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            supportingContent = if (supportingText != null) {
                   @Composable {
                        Text(
                            text = supportingText,
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalContentColor.current.copy(0.7f), // TODO: move to color scheme
                        )
                    }
                } else null,
            enabled = enabled,
            index = index,
            count = count,
            orientation = orientation,
            modifier = modifier,
            selected = selected,
            leadingContent = leadingContent,
            trailingContent = trailingContent,
            colors = colors
        )
    }
}

// TODO: get rid of this, Apple dynamically arranges
enum class StyledListItemOrientation{
    Horizontal,
    Vertical
}

@Composable
private fun StyledListItemContent(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)?,
    content: @Composable () -> Unit,
    supportingContent: (@Composable () -> Unit)? = null,
    height: Dp = 58.dp,
    enabled: Boolean = true,
    index: Int,
    count: Int,
    orientation: StyledListItemOrientation = StyledListItemOrientation.Horizontal,
    selected: Boolean? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors = if (onClick == null) {
        ListItemDefaults.segmentedColors().run {
            copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = contentColor,
                disabledSupportingContentColor = supportingContentColor,
                disabledTrailingContentColor = trailingContentColor
            )
        }
    } else ListItemDefaults.segmentedColors().run {
        copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = disabledContainerColor
        )
    }
) {
    val design = LocalDesign.current

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val defaultShape = when {
        count == 1 -> RoundedCornerShape(24.dp)

        index == 0 -> RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp,
            bottomStart = 8.dp,
            bottomEnd = 8.dp
        )

        index == count - 1 -> RoundedCornerShape(
            topStart = 8.dp,
            topEnd = 8.dp,
            bottomStart = 24.dp,
            bottomEnd = 24.dp
        )

        else -> RoundedCornerShape(8.dp)
    }
    Column {
        SegmentedListItem(
            modifier = modifier.heightIn(min = 64.dp),
            shapes = ListItemDefaults.shapes().copy(
                shape = defaultShape,
                pressedShape = RoundedCornerShape(24.dp),
                selectedShape = RoundedCornerShape(24.dp),
                hoveredShape = RoundedCornerShape(24.dp),
            ),
            onClick = onClick ?: {},
            leadingContent = leadingContent,
            trailingContent = {
                if (trailingContent == null) {
                    if (onClick != null) {
                        if (selected == true) {
                            Icon(
                                imageVector = LocalIcons.current.Check,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(24.dp),
                            )
                        } else if (selected == null) {
                            Icon(
                                imageVector = LocalIcons.current.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(start = if (supportingContent != null && orientation == StyledListItemOrientation.Horizontal) 6.dp else 0.dp)
                            )
                        }
                    }
                } else {
                    trailingContent()
                }
            },
            supportingContent = supportingContent,
            content = content,
            verticalAlignment = Alignment.CenterVertically,
            colors = colors,
            enabled = onClick != null && enabled,
            selected = selected ?: false,
        )
        if (index+1 != count) {
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
