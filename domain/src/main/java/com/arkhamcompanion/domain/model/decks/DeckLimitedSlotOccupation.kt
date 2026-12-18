package com.arkhamcompanion.domain.model.decks

import com.arkhamcompanion.domain.model.cards.DeckOption
import kotlinx.collections.immutable.ImmutableList

data class LimitedSlotOccupation(
    val cards: ImmutableList<DeckCardItem>,
    val totalCount: Int,
    val index: Int,
    val option: DeckOption,
)