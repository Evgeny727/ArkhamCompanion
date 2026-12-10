package com.arkhamcompanion.ui.deck.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.model.cards.AttachmentIcon
import com.arkhamcompanion.ui.theme.CustomTheme

@Composable
fun AttachmentButton(
    icon: AttachmentIcon,
    modifier: Modifier = Modifier,
    count: Int = 0,
    reverseColor: Boolean = false,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = CustomTheme.shapes.small,
        color = if (count > 0) {
            if (reverseColor) CustomTheme.colors.d10 else CustomTheme.colors.l10
        } else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(4.dp)
        ) {
            AttachmentIcon(icon = icon, reverseColor = reverseColor)

            if (count > 0) {
                Text(
                    text = "×$count",
                    style = CustomTheme.typography.text,
                    color = if (reverseColor) CustomTheme.colors.l30 else Color.Unspecified
                )
            }
        }
    }
}

@Composable
internal fun AttachmentIcon(
    icon: AttachmentIcon,
    color: Color? = null,
    reverseColor: Boolean = false
) {
    val color = color ?: if (reverseColor) CustomTheme.colors.l30 else CustomTheme.colors.d30

    when (icon) {
        is AttachmentIcon.Link -> {
            AsyncImage(
                model = icon.link,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                error = painterResource(R.drawable.file_question_mark),
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(color)
            )
        }

        else -> {
            Icon(
                painter = painterResource(when (icon) {
                    AttachmentIcon.Lightbulb -> R.drawable.lightbulb
                    AttachmentIcon.Package -> R.drawable.resource_package
                    AttachmentIcon.Stamp -> R.drawable.stamp
                    AttachmentIcon.Store -> R.drawable.store
                    AttachmentIcon.Wand -> R.drawable.wand
                }),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}