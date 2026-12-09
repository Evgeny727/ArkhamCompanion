package com.arkhamcompanion.domain.model.decks

import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.AttachmentIcon
import com.arkhamcompanion.domain.model.cards.CardListItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class DeckCardItem(
    val card: CardListItem,
    val quantity: Int,
    val attachments: ImmutableList<AttachmentInfo> = persistentListOf()
)

data class AttachmentInfo(
    val icon: AttachmentIcon,
    val count: Int
)

data class AttachmentSlots(
    val name: String,
    val faction: Faction,
    val targetSize: Int,
    val totalCount: Int,
    val icon: AttachmentIcon,
    val cards: ImmutableList<Pair<CardListItem, Int>>
)