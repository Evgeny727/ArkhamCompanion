package com.arkhamcompanion.ui.deck.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import com.arkhamcompanion.domain.model.decks.DeckValidationError
import com.arkhamcompanion.ui.components.ArkhamScalableIconText
import com.arkhamcompanion.ui.icons.AppIcon
import com.arkhamcompanion.ui.theme.CustomTheme
import com.arkhamcompanion.ui.theme.Light30
import com.arkhamcompanion.ui.utils.getLocalizedDeckOptionError
import kotlinx.collections.immutable.ImmutableList

@Composable
fun DeckErrorsExpandableSurface(
    deckErrors: ImmutableList<DeckValidationError>,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        color = CustomTheme.colors.warn,
        border = BorderStroke(1.dp, CustomTheme.colors.warnText),
        shape = CustomTheme.shapes.large,
        modifier = modifier,
        onClick = { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArkhamScalableIconText(
                    iconGlyph = AppIcon.WarningBold,
                    size = 24.sp,
                    color = Light30,
                )

                Text(
                    text = stringResource(R.string.error),
                    style = CustomTheme.typography.large,
                    color = Light30,
                    modifier = Modifier.weight(1f),
                )

                ArkhamScalableIconText(
                    iconGlyph = if (expanded) AppIcon.ExpandLess else AppIcon.ExpandMore,
                    size = 24.sp,
                    color = Light30,
                )
            }

            if (expanded) {
                deckErrors.forEach { error ->
                    val errorMessage = when (error) {
                        is DeckValidationError.CardNotInLimitedPool -> {
                            val baseError = stringResource(R.string.error_cards_not_in_limited_pool)

                            baseError + "\n" + error.details.mapIndexed { index, detail ->
                                "${index + 1}. ${detail.realName} (${detail.xp})"
                            }.joinToString(
                                separator = "\n\t",
                                prefix = "\t"
                            )
                        }

                        is DeckValidationError.DeckRequirementsNotMet -> {
                            val baseError = stringResource(R.string.error_deck_requirements_not_met)

                            baseError + "\n" + error.details.mapIndexed { index, detail ->
                                "${index + 1}. ${detail.name} (${detail.quantity}/${detail.required})"
                            }.joinToString(
                                separator = "\n\t",
                                prefix = "\t"
                            )
                        }

                        is DeckValidationError.Forbidden -> {
                            val baseError = stringResource(R.string.error_forbidden_cards)

                            baseError + "\n" + error.details.mapIndexed { index, detail ->
                                "${index + 1}. ${detail.realName}"
                            }.joinToString(
                                separator = "\n\t",
                                prefix = "\t"
                            )
                        }

                        is DeckValidationError.InvalidCardCount -> {
                            val baseError = stringResource(R.string.error_invalid_card_count)

                            baseError + "\n" + error.details.mapIndexed { index, violation ->
                                "${index + 1}. ${violation.name} (${violation.quantity}/${violation.limit})"
                            }.joinToString(
                                separator = "\n\t",
                                prefix = "\t"
                            )
                        }

                        is DeckValidationError.InvalidDeckOption -> {
                            val localizedError = getLocalizedDeckOptionError(error.error)?.let {
                                stringResource(it)
                            } ?: error.error
                            "$localizedError ${error.count}"
                        }

                        DeckValidationError.InvalidInvestigator -> {
                            stringResource(R.string.error_invalid_investigator)
                        }

                        is DeckValidationError.TooFewCards -> {
                            val slotsName = stringResource(if (error.target == CardpoolTarget.Slots){
                                R.string.deck
                            } else {
                                R.string.extra_deck
                            })

                            stringResource(
                                R.string.error_too_few_cards,
                                slotsName,
                                error.count,
                                error.countRequired
                            )
                        }

                        is DeckValidationError.TooManyCards -> {
                            val slotsName = stringResource(if (error.target == CardpoolTarget.Slots){
                                R.string.deck
                            } else {
                                R.string.extra_deck
                            })

                            stringResource(
                                R.string.error_too_many_cards,
                                slotsName,
                                error.count,
                                error.countRequired
                            )
                        }
                    }

                    Text(
                        text = "• $errorMessage",
                        style = CustomTheme.typography.text,
                        color = Light30,
                    )
                }
            }
        }
    }
}