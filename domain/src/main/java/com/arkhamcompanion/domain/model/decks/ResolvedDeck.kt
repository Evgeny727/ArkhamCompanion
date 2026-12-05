package com.arkhamcompanion.domain.model.decks

import com.arkhamcompanion.domain.model.cards.CardDetailsWithRelations
import com.arkhamcompanion.domain.model.cards.CardListItem
import kotlinx.collections.immutable.ImmutableMap

data class ResolvedDeck(
    val deck: DeckDetails,
    val investigator: CardDetailsWithRelations,
    val cards: ImmutableMap<String, CardListItem>
)
