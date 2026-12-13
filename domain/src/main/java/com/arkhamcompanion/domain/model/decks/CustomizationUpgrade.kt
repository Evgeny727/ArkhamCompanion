package com.arkhamcompanion.domain.model.decks

import kotlinx.collections.immutable.ImmutableList

data class CustomizationUpgrade(
    val xp: Int,
    val maxXp: Int,
    val choiceValue: CustomizationChoiceValue? = null,
    val choiceQuantity: Int? = null,
)

sealed interface CustomizationChoiceValue {
    data class RemovedSlot(val slot: String) : CustomizationChoiceValue
    data class ChosenCards(val cardNames: ImmutableList<String>) : CustomizationChoiceValue
    data class ChosenTraits(val traits: ImmutableList<String>) : CustomizationChoiceValue
    data class ChosenSkill(val skill: String) : CustomizationChoiceValue
}