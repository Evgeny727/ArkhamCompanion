package com.arkhamcompanion.domain.utils

import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.cards.DeckOption
import com.arkhamcompanion.domain.model.decks.DeckCardItem
import com.arkhamcompanion.domain.model.decks.Selections

typealias OptionCardQuantities = Map<Int, Map<String, Int>>

fun mapCardsToDeckOptions(
    cards: List<DeckCardItem>,
    deckOptions: List<DeckOption>,
    selections: Selections,
    logMessage: (String) -> Unit,
): Map<Int, List<DeckCardItem>> {
    val (cardsByOption, _) = mapCardsToDeckOptions(
        cards = cards.map { it.card },
        quantities = cards.associate { it.card.code to it.quantity },
        deckOptions = deckOptions,
        selections = selections,
        logMessage = logMessage,
    )

    return cardsByOption.mapValues { (_, value) ->
        value.mapNotNull { (key, value) ->
            cards.firstOrNull { it.card.code == key }?.copy(quantity = value)
        }
    }
}

fun mapCardsToDeckOptions(
    cards: List<CardListItem>,
    quantities: Map<String, Int>,
    deckOptions: List<DeckOption>,
    selections: Selections,
    logMessage: (String) -> Unit,
): Pair<OptionCardQuantities, OptionCardQuantities> {
    val cardsByOption = mutableMapOf<Int, MutableMap<String, Int>>()
    val overflowByOption = mutableMapOf<Int, MutableMap<String, Int>>()

    val matchedByCard = mutableMapOf<String, Int>()

    val optionFilters = deckOptions.map { option ->
        if (option.virtual) {
            null
        } else {
            optionFilter(
                option,
                selections,
                isActualCustomizations = true,
                logMessage
            )
        }
    }

    // Once a card matches a `not` option, later options cannot match it.
    val exclusions = mutableMapOf<String, Int>()

    deckOptions.forEachIndexed { optionIndex, option ->
        if (option.virtual) return@forEachIndexed

        val filter = optionFilters.getOrNull(optionIndex) ?: return@forEachIndexed

        var optionMatchCount = 0

        val limit = if (option.not) null else option.limit

        // Greedy heuristic: cards with fewer later limited options get allocated first.
        val orderedCards = if (limit != null) {
            cards.sortedBy { card ->
                countLaterLimitedOptions(
                    card = card,
                    currentOptionIndex = optionIndex,
                    deckOptions = deckOptions,
                    optionFilters = optionFilters,
                )
            }
        } else {
            cards
        }

        for (card in orderedCards) {
            if (card.code in exclusions) continue

            val quantity = quantities[card.code].orZero()
            val matchedQuantity = matchedByCard[card.code].orZero()

            if (quantity <= matchedQuantity || !filter(card)) continue

            if (option.not) {
                exclusions[card.code] = optionIndex
                continue
            }

            val availableQuantity = quantity - matchedQuantity

            val availableOptionSlots = if (limit == null) {
                availableQuantity
            } else {
                limit - optionMatchCount
            }

            val matchCount = minOf(
                availableQuantity,
                availableOptionSlots,
            )

            if (matchCount > 0) {
                addCardQuantity(
                    mapping = cardsByOption,
                    optionIndex = optionIndex,
                    code = card.code,
                    quantity = matchCount,
                )

                matchedByCard[card.code] =
                    matchedQuantity + matchCount

                optionMatchCount += matchCount
            }

            if (limit != null && optionMatchCount >= limit) {
                break
            }
        }
    }

    // Attribute unmatched copies to the last limited option that could actually accept them.
    cards.forEach { card ->
        val unmatchedCount = quantities[card.code].orZero() - matchedByCard[card.code].orZero()

        if (unmatchedCount <= 0) return@forEach

        val exclusionIndex = exclusions[card.code]

        val optionIndex = deckOptions.indices
            .reversed()
            .firstOrNull { index ->
                val option = deckOptions[index]

                if (
                    option.limit == null ||
                    option.not ||
                    option.virtual ||
                    option.atLeast != null ||
                    (exclusionIndex != null && index >= exclusionIndex)
                ) {
                    return@firstOrNull false
                }

                optionFilters[index]?.invoke(card) == true
            } ?: return@forEach

        addCardQuantity(
            mapping = cardsByOption,
            optionIndex = optionIndex,
            code = card.code,
            quantity = unmatchedCount,
        )

        addCardQuantity(
            mapping = overflowByOption,
            optionIndex = optionIndex,
            code = card.code,
            quantity = unmatchedCount,
        )
    }

    return cardsByOption to overflowByOption
}

private fun countLaterLimitedOptions(
    card: CardListItem,
    currentOptionIndex: Int,
    deckOptions: List<DeckOption>,
    optionFilters: List<((CardListItem) -> Boolean)?>,
): Int {
    var count = 0

    for (optionIndex in currentOptionIndex + 1 until deckOptions.size) {
        val option = deckOptions[optionIndex]
        val filter = optionFilters[optionIndex]

        if (filter == null || !filter(card)) continue

        if (option.not) break

        if (
            option.limit != null &&
            !option.virtual &&
            option.atLeast == null
        ) {
            count++
        }
    }

    return count
}

private fun addCardQuantity(
    mapping: MutableMap<Int, MutableMap<String, Int>>,
    optionIndex: Int,
    code: String,
    quantity: Int,
) {
    val optionMapping = mapping.getOrPut(optionIndex) {
        mutableMapOf()
    }

    optionMapping[code] = optionMapping[code].orZero() + quantity
}
