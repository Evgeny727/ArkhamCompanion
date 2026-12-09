package com.arkhamcompanion.ui.deck.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.arkhamcompanion.R
import com.arkhamcompanion.ui.theme.CustomTheme

@Composable
fun DeckSlotsGroupHeader(
    title: String,
    cardsCount: Int,
    totalXp: Int?,
    modifier: Modifier = Modifier,
) {
    val displayText = "$title · $cardsCount" + if (totalXp != null) {
        " (${pluralStringResource(
            R.plurals.value_xp,
            totalXp,
            totalXp
        )})"
    } else {
        ""
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
    ) {
        Text(
            text = displayText,
            style = CustomTheme.typography.subHeaderText,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        HorizontalDivider(color = CustomTheme.colors.divider)
    }
}