package com.arkhamcompanion.ui.deck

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