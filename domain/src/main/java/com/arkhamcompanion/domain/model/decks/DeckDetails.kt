package com.arkhamcompanion.domain.model.decks

import com.arkhamcompanion.domain.enums.DeckSource
import com.arkhamcompanion.domain.model.cards.FullFanMadeCard
import com.arkhamcompanion.domain.model.meta.Pack
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableList

data class DeckDetails(
    val id: String,
    val name: String,
    val description: String,
    val exiledCards: DeckSlots,
    val ignoreDeckLimitSlots: DeckSlots,
    val investigatorCode: String,
    val meta: DeckMeta,
    val nextDeckId: String?,
    val previousDeckId: String?,
    val sideSlots: DeckSlots,
    val slots: DeckSlots,
    val problem: String?,
    val source: DeckSource,
    val tabooId: Int?,
    val tags: ImmutableList<String>,
    val version: String,
    val xpAdjustment: Int?,
    val xpSpent: Int?,
    val xp: Int?,
    val totalXp: Int,
    val createdAt: String,
    val updatedAt: String,
)

data class DeckMeta(
    val alternateFrontCode: String?,
    val alternateBackCode: String?,
    val transformInto: String?,
    val cardPool: ImmutableList<String>,
    val selections: Selections,
    val extraDeck: DeckSlots,
    val customizations: ImmutableMap<String, ImmutableList<Customization>>,
    val attachments: ImmutableMap<String, DeckSlots>,
    val fanmadeCards: ImmutableMap<String, FullFanMadeCard>,
    val fanMadePacks: ImmutableList<Pack> = fanmadeCards.map { it.value.pack }.distinct().toImmutableList()
)

data class Customization(
    val index: Int,
    val xp: Int,
    val choiceValue: String?,
)
