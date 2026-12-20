package com.arkhamcompanion.domain.model.decks.validators

import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.decks.DeckLimitViolation
import com.arkhamcompanion.domain.model.decks.DeckMeta
import com.arkhamcompanion.domain.model.decks.DeckSlots
import com.arkhamcompanion.domain.model.decks.DeckValidationError
import com.arkhamcompanion.domain.utils.SpecialCardCodes.ELDRITCH_BRAND
import com.arkhamcompanion.domain.utils.SpecialCardCodes.PRECIOUS_MEMENTOS
import com.arkhamcompanion.domain.utils.SpecialCardCodes.UNDERWORLD_SUPPORT
import com.arkhamcompanion.domain.utils.orZero
import kotlinx.collections.immutable.toImmutableList

class DeckLimitsValidator(
    private val ignoreDeckLimitSlots: DeckSlots,
    slots: DeckSlots,
    deckMeta: DeckMeta
) : DeckSlotValidator {
    private val violations = mutableMapOf<String, DeckLimitViolation>()

    private val propertiesByName = mutableMapOf<String, CardLimitProperties>()

    private val limitOverride: Int? =
        if (slots[UNDERWORLD_SUPPORT] != null) 1
        else null

    private val eldritchBranded: String? = parseBrandedCard(deckMeta)

    override fun add(card: CardListItem, quantity: Int) {
        if (card.xp == null) return

        val name = if (card.code in PRECIOUS_MEMENTOS) {
            "${card.name} (${card.subname})"
        } else {
            card.name
        }

        // Some copies may be ignored when calculating deck limits.
        val copies = quantity - (ignoreDeckLimitSlots[card.code].orZero())
        val limit = getCardLimit(card)

        val properties = propertiesByName.getOrPut(name) {
            CardLimitProperties(
                quantity = 0,
                limit = limit,
            )
        }

        properties.quantity += copies
        properties.limit = minOf(properties.limit, limit)

        if (properties.quantity > properties.limit) {
            violations[name] = DeckLimitViolation(
                code = card.code,
                name = name,
                limit = properties.limit,
                quantity = properties.quantity,
            )
        }
    }

    override fun validate(): List<DeckValidationError> {
        return if (violations.values.isNotEmpty()) {
            listOf(
                DeckValidationError.InvalidCardCount(
                    details = violations.values.toImmutableList(),
                )
            )
        } else emptyList()
    }

    private fun getCardLimit(card: CardListItem): Int {
        if (card.myriad) return limitOverride ?: 3

        if (eldritchBranded == card.code) return 1

        return limitOverride ?: card.deckLimit.orZero()
    }

    private fun parseBrandedCard(deckMeta: DeckMeta): String? {
        val branded = deckMeta.attachments["attachments_$ELDRITCH_BRAND"] ?: return null

        return branded.entries.firstOrNull { (_, quantity) -> quantity > 0 }?.key
    }

    private data class CardLimitProperties(
        var quantity: Int,
        var limit: Int,
    )
}