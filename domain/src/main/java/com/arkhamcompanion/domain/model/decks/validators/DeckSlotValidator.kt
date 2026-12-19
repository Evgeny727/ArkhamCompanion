package com.arkhamcompanion.domain.model.decks.validators

import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.decks.DeckValidationError

interface DeckSlotValidator {
    fun add(card: CardListItem, quantity: Int)

    fun validate(): List<DeckValidationError>
}