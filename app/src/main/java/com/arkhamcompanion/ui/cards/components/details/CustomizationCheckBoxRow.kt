package com.arkhamcompanion.ui.cards.components.details

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.arkhamcompanion.ui.components.ArkhamIconText
import com.arkhamcompanion.ui.icons.AppIcon
import com.arkhamcompanion.ui.theme.CustomTheme

@Composable
fun CustomizationCheckBoxRow(
    xp: Int,
    maxXp: Int,
    modifier: Modifier = Modifier,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(maxXp) { index ->
            val xpIndex = index + 1

            CustomizationCheckBox(checked = xp >= xpIndex) {
                if (it) {
                    onValueChange(xpIndex)
                } else {
                    onValueChange((xpIndex - 1).coerceAtLeast(0))
                }
            }
        }
    }
}

@Composable
private fun CustomizationCheckBox(
    checked: Boolean,
    modifier: Modifier = Modifier,
    onValueChange: (Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .toggleable(value = checked) { newValue ->
                haptics.performHapticFeedback(
                    if (checked)
                        HapticFeedbackType.ToggleOn
                    else
                        HapticFeedbackType.ToggleOff
                )

                onValueChange(newValue)
            },
        contentAlignment = Alignment.Center
    ) {
        ArkhamIconText(
            iconGlyph = AppIcon.CheckBox,
            size = 28.dp,
            color = CustomTheme.colors.l10
        )

        ArkhamIconText(
            iconGlyph = AppIcon.CheckOnCheck,
            size = 32.dp,
            color = CustomTheme.colors.m,
            modifier = Modifier.offset(y = 3.dp)
                .alpha(
                    animateFloatAsState(
                        if (checked) 1f else 0f,
                    ).value
                )
        )
    }
}