package com.arkhamcompanion.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.arkhamcompanion.R
import com.arkhamcompanion.ui.components.ArkhamIconText
import com.arkhamcompanion.ui.icons.IconGlyph
import com.arkhamcompanion.ui.theme.CustomTheme
import com.arkhamcompanion.ui.theme.Light30

@Composable
fun ArkhamTopAppBar(
    title: String,
    subtitle: String?,
    color: Color,
    contentColor: Color,
    leftAction: @Composable ((Color) -> Unit)?,
    rightActions: @Composable (RowScope.(Color) -> Unit)?,
    exception: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        color = color,
        shadowElevation = 4.dp
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
            ) {
                leftAction?.invoke(contentColor)
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        color = contentColor,
                        style = CustomTheme.typography.header,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    subtitle?.let {
                        Text(
                            text = subtitle,
                            color = contentColor,
                            style = CustomTheme.typography.run { small + italic },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (rightActions != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        rightActions(contentColor)
                    }
                }
            }

            if (exception) {
                Surface(
                    modifier = modifier.fillMaxWidth(),
                    color = CustomTheme.colors.warn
                ) {
                    Text(
                        text = stringResource(R.string.reconnect_account),
                        style = CustomTheme.typography.small,
                        color = Light30,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ArkhamAppBarAction(
    contentColor: Color,
    onClick: () -> Unit,
    iconGlyph: IconGlyph? = null,
    text: String? = null,
    isActive: Boolean = false,
) {
    if (iconGlyph != null) {
        Box {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CustomTheme.shapes.circle)
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                ArkhamIconText(
                    iconGlyph = iconGlyph,
                    size = 28.dp,
                    color = contentColor
                )
            }

            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.TopEnd)
                        .background(
                            color = CustomTheme.colors.faction.rogue.border,
                            shape = CustomTheme.shapes.circle
                        )
                )
            }
        }
    } else if (text != null) {
        Box(
            modifier = Modifier
                .padding(4.dp)
                .clip(CustomTheme.shapes.circle)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = CustomTheme.typography.text,
                color = contentColor,
            )
        }
    }
}

@Stable
class TopAppBarState {
    var title by mutableStateOf("")
        private set

    var subtitle by mutableStateOf<String?>(null)
        private set

    var color by mutableStateOf<Color?>(null)
        private set

    var contentColor by mutableStateOf<Color?>(null)
        private set

    var rightActions: (@Composable RowScope.(Color) -> Unit)? by mutableStateOf(null)
        private set

    var leftAction: (@Composable ((Color) -> Unit))? by mutableStateOf(null)
        private set

    var ignoreErrorState: Boolean by mutableStateOf(false)
        private set

    var hideBottomBar: Boolean by mutableStateOf(false)
        private set

    fun update(
        entryKey: NavKey,
        activeEntryKey: NavKey?,
        title: String = this.title,
        subtitle: String? = this.subtitle,
        color: Color? = this.color,
        contentColor: Color? = this.contentColor,
        rightActions: (@Composable RowScope.(Color) -> Unit)? = this.rightActions,
        leftAction: (@Composable ((Color) -> Unit))? = this.leftAction,
        ignoreErrorState: Boolean = false,
        hideBottomBar: Boolean = false
    ) {
        if (entryKey != activeEntryKey) return

        this.title = title
        this.subtitle = subtitle
        this.color = color
        this.contentColor = contentColor
        this.rightActions = rightActions
        this.leftAction = leftAction
        this.ignoreErrorState = ignoreErrorState
        this.hideBottomBar = hideBottomBar
    }
}