package com.arkhamcompanion.domain.model.decks

import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap

sealed interface DeckValidationError {

    data class DeckRequirementsNotMet(
        val details: ImmutableList<Detail>,
    ) : DeckValidationError {
        data class Detail(
            val code: String,
            val name: String = "",
            val quantity: Int,
            val required: Int,
        )
    }

    data class Forbidden(
        val details: ImmutableList<Detail>,
    ) : DeckValidationError {
        data class Detail(
            val code: String,
            val realName: String,
            val target: CardpoolTarget,
        )
    }

    data class CardNotInLimitedPool(
        val details: ImmutableList<Detail>,
    ) : DeckValidationError {
        data class Detail(
            val code: String,
            val realName: String,
            val xp: Int,
        )
    }

    data class InvalidCardCount(
        val details: ImmutableList<DeckLimitViolation>,
    ) : DeckValidationError

    data class InvalidDeckOption(
        val count: String,
        val error: String,
        val minimum: DeckCompositionMinimum? = null,
    ) : DeckValidationError

    data class TooFewCards(
        val target: CardpoolTarget,
        val count: Int,
        val countRequired: Int,
    ) : DeckValidationError

    data class TooManyCards(
        val target: CardpoolTarget,
        val count: Int,
        val countRequired: Int,
    ) : DeckValidationError

    data object InvalidInvestigator : DeckValidationError
}

data class DeckCompositionMinimum(
    val property: Property,
    val count: Int,
    val groups: Int,
    val counts: ImmutableMap<String, Int>,
) {
    enum class Property {
        FACTION,
        TYPE,
        TRAIT,
    }
}

data class DeckLimitViolation(
    val code: String,
    val name: String,
    val limit: Int,
    val quantity: Int,
)