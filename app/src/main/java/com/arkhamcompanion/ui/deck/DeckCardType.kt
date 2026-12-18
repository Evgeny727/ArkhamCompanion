package com.arkhamcompanion.ui.deck

import kotlinx.serialization.Serializable

@Serializable
sealed interface DeckCardType {
    @Serializable
    object Investigator : DeckCardType

    @Serializable
    object Slots : DeckCardType

    @Serializable
    object ExtraSlots : DeckCardType

    @Serializable
    object Bonded : DeckCardType

    @Serializable
    data class LimitedSlots(val index: Int) : DeckCardType

    @Serializable
    object SideSlots : DeckCardType

    @Serializable
    data class AttachmentSlots(val index: Int) : DeckCardType

}