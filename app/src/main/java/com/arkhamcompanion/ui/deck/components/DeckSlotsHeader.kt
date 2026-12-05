package com.arkhamcompanion.ui.deck.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arkhamcompanion.ui.theme.CustomTheme
import com.arkhamcompanion.ui.theme.FactionColors

@Composable
fun DeckSlotsHeader(
    title: String,
    factionColor: FactionColors,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.padding(vertical = 16.dp, horizontal = 8.dp),
        shape = CustomTheme.shapes.circle,
        color = factionColor.background
    ) {
        Row(
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "— $title —",
                style = CustomTheme.typography.header,
                color = Color.White,
            )
        }
    }
}