package com.arkhamcompanion.ui.deck

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class DeckCardDetailsScreen(
    val deckId: String,
    val code: String,
    val tabooSetId: Int?,
    val cardType: DeckCardType,
) : NavKey