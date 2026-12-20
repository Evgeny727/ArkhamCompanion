package com.arkhamcompanion.domain.model.decks.validators

import com.arkhamcompanion.domain.enums.CardSubType
import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.decks.DeckLimitViolation
import com.arkhamcompanion.domain.model.decks.DeckValidationError
import com.arkhamcompanion.domain.utils.orZero
import kotlinx.collections.immutable.toImmutableList

class SideDeckLimitsValidator(
    private val limitOverride: Int? = null,
) : DeckSlotValidator {
    private val cards = mutableListOf<CardListItem>()
    private val quantities = mutableListOf<Int>()

    override fun add(card: CardListItem, quantity: Int) {
        if (card.subType != CardSubType.BasicWeakness) {
            cards += card
            quantities += quantity
        }
    }

    override fun validate(): List<DeckValidationError> {
        val errors = buildList {
            cards.forEachIndexed { index, card ->
                val quantity = quantities[index]
                val limit = limitOverride ?: card.deckLimit.orZero()

                if (quantity > limit && card.xp != null) {
                    add(
                        DeckLimitViolation(
                            code = card.code,
                            name = card.name,
                            limit = 1,
                            quantity = quantity,
                        )
                    )
                }
            }
        }
        return if (errors.isNotEmpty()) {
            listOf(
                DeckValidationError.InvalidCardCount(
                    details = errors.toImmutableList()
                )
            )
        } else emptyList()
    }
}