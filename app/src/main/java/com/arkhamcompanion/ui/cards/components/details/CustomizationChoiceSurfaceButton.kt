package com.arkhamcompanion.ui.cards.components.details

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.model.decks.CustomizationChoiceValue
import com.arkhamcompanion.ui.components.ArkhamSurfaceButton
import com.arkhamcompanion.ui.components.ArkhamSurfaceButtonGroup
import com.arkhamcompanion.ui.icons.AppIcon
import com.arkhamcompanion.ui.utils.getLocalizedSkill
import com.arkhamcompanion.ui.utils.getLocalizedSlot
import com.arkhamcompanion.ui.utils.getLocalizedTrait

@Composable
fun CustomizationChoiceSurfaceButton(
    choiceValue: CustomizationChoiceValue,
    quantity: Int,
    modifier: Modifier = Modifier,
    editable: Boolean = true,
    onClick: () -> Unit
) {
    ArkhamSurfaceButtonGroup(modifier = modifier) {
        ArkhamSurfaceButton(
            title = when (choiceValue) {
                is CustomizationChoiceValue.ChosenCards -> {
                    pluralStringResource(
                        R.plurals.name_quantity_card,
                        quantity,
                        quantity
                    )
                }

                is CustomizationChoiceValue.ChosenSkill -> {
                    stringResource(R.string.skill)
                }

                is CustomizationChoiceValue.ChosenTraits -> {
                    pluralStringResource(
                        R.plurals.choose_quantity_trait,
                        quantity,
                        quantity
                    )
                }

                is CustomizationChoiceValue.RemovedSlot -> {
                    stringResource(R.string.slot)
                }
            },
            valueLabel = when (choiceValue) {
                is CustomizationChoiceValue.ChosenCards -> {
                    choiceValue.cardNames.joinToString(", ")
                }

                is CustomizationChoiceValue.ChosenSkill -> {
                    stringResource(getLocalizedSkill(choiceValue.skill))
                }

                is CustomizationChoiceValue.ChosenTraits -> {
                    choiceValue.traits.map { trait ->
                        val localizedTrait = getLocalizedTrait(trait)

                        if (localizedTrait != R.string.unknown) {
                            stringResource(localizedTrait)
                        } else {
                            trait
                        }
                    }.joinToString(", ")
                }

                is CustomizationChoiceValue.RemovedSlot -> {
                    stringResource(getLocalizedSlot(choiceValue.slot))
                }
            },
            editable = editable,
            icon = when (choiceValue) {
                is CustomizationChoiceValue.ChosenSkill -> when (choiceValue.skill) {
                    "intellect" -> AppIcon.Intellect
                    "willpower" -> AppIcon.Willpower
                    "agility" -> AppIcon.Agility
                    "combat" -> AppIcon.Combat
                    else -> null
                }

                else -> null
            },
            onClick = onClick
        )
    }
}