package com.arkhamcompanion.ui.cards.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.model.cards.CardsHeaderType
import com.arkhamcompanion.ui.components.ArkhamIconText
import com.arkhamcompanion.ui.icons.IconGlyph
import com.arkhamcompanion.ui.theme.CustomTheme
import com.arkhamcompanion.ui.utils.getLocalizedSubType
import com.arkhamcompanion.ui.utils.getLocalizedType

@Composable
fun CardSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    isSubTitle: Boolean = true,
    controls: @Composable (RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = if (isSubTitle) CustomTheme.colors.l10 else CustomTheme.colors.l20),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                style = CustomTheme.typography.subHeaderText,
                modifier = Modifier.weight(1f)
            )
            controls?.invoke(this)
        }
    }
}

@Composable
fun CardSectionHeaderIconButton(
    iconGlyph: IconGlyph,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(CustomTheme.shapes.circle)
            .background(color = CustomTheme.colors.d10)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        ArkhamIconText(
            iconGlyph = iconGlyph,
            color = CustomTheme.colors.l30,
            size = 24.dp,
            modifier = Modifier.padding(4.dp),
        )
    }
}

@ReadOnlyComposable
@Composable
internal fun buildHeaderTitle(
    headerType: CardsHeaderType?,
    value: Any?,
): String {
    val colon = CustomTheme.language.colon
    return when(headerType) {
        CardsHeaderType.TYPE -> {
            val code = (value as? String).orEmpty()

            val resId = getLocalizedSubType(code) ?: getLocalizedType(code)

            stringResource(resId)
        }
        CardsHeaderType.TYPE_SLOT -> {
            val pair = (value as? Pair<*, *>) ?: return stringResource(R.string.unknown)
            val slotText = if (pair.second == null) ""
                else (colon + getSlotBySortNumber(pair.second.toString()))

            val code = (pair.first as? String).orEmpty()
            val resId = getLocalizedSubType(code) ?: getLocalizedType(code)

            stringResource(resId) + slotText
        }
        CardsHeaderType.SLOT -> getSlotBySortNumber(value.toString())
        CardsHeaderType.FACTION -> getFactionBySortNumber(value.toString())
        CardsHeaderType.FACTION_PACK -> {
            val pair = (value as? Pair<*, *>) ?: return stringResource(R.string.unknown)
            val packText = if (pair.second == null) "" else (colon + pair.second.toString())

            getFactionBySortNumber(pair.first.toString()) + packText
        }
        CardsHeaderType.FACTION_LEVEL -> {
            val pair = (value as? Pair<*, *>) ?: return stringResource(R.string.unknown)
            val levelText = if (pair.second == null) "" else " (${pair.second})"

            getFactionBySortNumber(pair.first.toString()) + levelText
        }
        CardsHeaderType.COST -> {
            (value as? Int?)?.let {
                stringResource(R.string.cost_value, if (it == -2) "X" else it)
            } ?: stringResource(R.string.cost_none)
        }
        CardsHeaderType.LEVEL -> {
            (value as? Int?)?.let {
                stringResource(R.string.level_level, it)
            } ?: stringResource(R.string.none)
        }
        CardsHeaderType.CYCLE -> (value as? String) ?: stringResource(R.string.unknown)
        CardsHeaderType.PACK -> (value as? String) ?: stringResource(R.string.unknown)
        CardsHeaderType.PACK_ENCOUNTER_SET -> (value as? String)
            ?.replaceFirst(":", colon) ?: stringResource(R.string.unknown)
        CardsHeaderType.POSITION -> (value as? String) ?: stringResource(R.string.unknown)
        CardsHeaderType.ENCOUNTER_SET -> (value as? String) ?: stringResource(R.string.unknown)
        else -> stringResource(R.string.all_cards)
    }
}

@ReadOnlyComposable
@Composable
private fun getSlotBySortNumber(slotNumber: String): String {
    val intSlotNumber = slotNumber.toIntOrNull()
    return if (intSlotNumber == null) slotNumber else stringResource(when (intSlotNumber) {
        0 -> R.string.none
        1 -> R.string.hand
        2 -> R.string.hand_arcane
        3 -> R.string.hand_x2
        4 -> R.string.hand_x2_arcane
        5 -> R.string.accessory
        6 -> R.string.ally
        7 -> R.string.ally_arcane
        8 -> R.string.arcane
        9 -> R.string.arcane_x2
        10 -> R.string.arcane_accessory
        11 -> R.string.head
        12 -> R.string.body
        13 -> R.string.body_arcane
        14 -> R.string.body_hand_x2
        15 -> R.string.tarot
        99 -> R.string.other
        100 -> R.string.permanent
        else -> R.string.unknown
    })
}

@ReadOnlyComposable
@Composable
private fun getFactionBySortNumber(factionNumber: String?): String {
    return stringResource(when (factionNumber) {
        "0" -> R.string.guardian
        "1" -> R.string.seeker
        "2" -> R.string.rogue
        "3" -> R.string.mystic
        "4" -> R.string.survivor
        "5" -> R.string.neutral
        "6" -> R.string.multiclass
        else -> R.string.mythos
    })
}