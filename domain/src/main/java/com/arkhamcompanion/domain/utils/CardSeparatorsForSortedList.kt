package com.arkhamcompanion.domain.utils

import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.cards.CardListItemUiModel
import com.arkhamcompanion.domain.model.cards.CardsHeaderType
import com.arkhamcompanion.domain.model.decks.DeckCardItem

fun List<DeckCardItem>.withCategoryHeaders(
    sortOrder: List<String>,
    countXp: Boolean = false
): List<CardListItemUiModel<DeckCardItem>> {
    val groups = this@withCategoryHeaders.groupByCategory(sortOrder)

    return buildList {
        groups.forEach { group ->
            add(
                group.header.copy(
                    cardCount = group.items.sumOf { it.quantity },
                    totalXp = if (countXp) {
                        group.items.sumOf {
                            var xp = it.card.xp.orZero()
                            if (it.card.exceptional) xp *= 2
                            xp += it.card.tabooXp.orZero()

                            xp * it.quantity
                        }
                    } else {
                        null
                    }
                )
            )

            group.items.forEach {
                add(CardListItemUiModel.CardItem(it))
            }
        }
    }
}

private data class CardGroup(
    val header: CardListItemUiModel.CategoryHeader,
    val items: List<DeckCardItem>
)

private fun List<DeckCardItem>.groupByCategory(sortOrder: List<String>): List<CardGroup> {
    val groups = mutableListOf<CardGroup>()
    var currentItems = mutableListOf<DeckCardItem>()
    var currentHeader: CardListItemUiModel.CategoryHeader? = null

    forEachIndexed { index, item ->
        val header = createCategoryHeader(
            previous = getOrNull(index - 1),
            next = item,
            sortOrder = sortOrder,
            spoiler = false,
            getCard = { it.card }
        )

        if (header != null) {
            if (currentHeader != null) {
                groups += CardGroup(
                    header = currentHeader,
                    items = currentItems
                )
            }

            currentHeader = header
            currentItems = mutableListOf()
        }

        currentItems.add(item)
    }

    if (currentHeader != null) {
        groups += CardGroup(
            header = currentHeader,
            items = currentItems
        )
    }

    return groups
}

fun <T : Any> createCategoryHeader(
    previous: T?,
    next: T,
    sortOrder: List<String>,
    spoiler: Boolean,
    getCard: (T) -> CardListItem,
): CardListItemUiModel.CategoryHeader? {
    val previousCard = previous?.let(getCard)
    val nextCard = getCard(next)

    val headerOptions = getHeaderOptions(
        sortOrder = sortOrder,
        spoiler = spoiler,
        previousItem = previousCard,
        nextItem = nextCard
    )

    if (!headerOptions.first) return null

    val value = with(nextCard) {
        //Show all cycles made just for data integrity as packs, not cycles
        val resolvedPackName = if (cyclePosition != 13 && cyclePosition < 50) cycleName else packName

        when(headerOptions.second) {
            CardsHeaderType.TYPE -> subType?.code ?: type.code
            CardsHeaderType.TYPE_SLOT -> (subType?.code ?: type.code) to
                    (if (slotNumber in 1..100) {
                        if (slotNumber in 16..98) slot else slotNumber
                    } else null)
            CardsHeaderType.SLOT -> if (slotNumber in 16..98) slot else slotNumber
            CardsHeaderType.FACTION -> factionNumber
            CardsHeaderType.FACTION_PACK -> factionNumber to resolvedPackName
            CardsHeaderType.FACTION_LEVEL -> factionNumber to xp
            CardsHeaderType.COST -> cost
            CardsHeaderType.LEVEL -> xp
            CardsHeaderType.CYCLE -> cycleName
            CardsHeaderType.PACK -> resolvedPackName
            CardsHeaderType.PACK_ENCOUNTER_SET -> "$resolvedPackName:$encounterName"
            CardsHeaderType.POSITION -> resolvedPackName
            CardsHeaderType.ENCOUNTER_SET -> encounterName
            else -> null
        }
    }

    return CardListItemUiModel.CategoryHeader(
        key = "header_${headerOptions.second?.name ?: "all_cards"}_${value}_${nextCard.id}",
        firstCardCode = nextCard.code,
        category = headerOptions.second,
        value = value
    )
}

//Null type is 'All cards' header
private fun getHeaderOptions(
    sortOrder: List<String>,
    spoiler: Boolean,
    previousItem: CardListItem?,
    nextItem: CardListItem
): Pair<Boolean, CardsHeaderType?> {
    return when(sortOrder.first()) {
        "type" -> {
            val showType = previousItem?.typeNumber != nextItem.typeNumber

            if (sortOrder.getOrNull(1) == "slot") {
                (showType || previousItem.slotNumber != nextItem.slotNumber) to CardsHeaderType.TYPE_SLOT
            }
            else showType to CardsHeaderType.TYPE
        }
        "slot" -> {
            (previousItem?.slotNumber != nextItem.slotNumber) to CardsHeaderType.SLOT
        }
        "faction" -> {
            val showFaction = previousItem?.factionNumber != nextItem.factionNumber

            if (sortOrder.getOrNull(1) == "pack") {
                val showPack = (if (nextItem.reprintPackCode != null)
                    previousItem?.reprintPackCode != nextItem.reprintPackCode
                else previousItem?.packCode != nextItem.packCode)

                (showFaction || showPack) to CardsHeaderType.FACTION_PACK
            }
            else if (sortOrder.getOrNull(1) == "level") {
                (showFaction || previousItem.xp != nextItem.xp) to CardsHeaderType.FACTION_LEVEL
            }
            else showFaction to CardsHeaderType.FACTION
        }
        "cost" -> {
            (previousItem?.cost != nextItem.cost) to CardsHeaderType.COST
        }
        "level" -> {
            (previousItem?.xp != nextItem.xp) to CardsHeaderType.LEVEL
        }
        "cycle" -> {
            (previousItem?.cycleCode != nextItem.cycleCode) to CardsHeaderType.CYCLE
        }
        "pack" -> {
            val showPack = (if (nextItem.reprintPackCode != null)
                previousItem?.reprintPackCode != nextItem.reprintPackCode
            else previousItem?.packCode != nextItem.packCode)

            if (spoiler) {
                (showPack || previousItem?.encounterCode != nextItem.encounterCode) to CardsHeaderType.PACK_ENCOUNTER_SET
            }
            else showPack to CardsHeaderType.PACK
        }
        "name" -> {
            (previousItem == null) to null
        }
        "position" -> {
            (if (nextItem.reprintPackCode != null)
                previousItem?.reprintPackCode != nextItem.reprintPackCode
            else previousItem?.packCode != nextItem.packCode
                    ) to CardsHeaderType.POSITION
        }
        "encounter" -> {
            (previousItem?.encounterCode != nextItem.encounterCode) to CardsHeaderType.ENCOUNTER_SET
        }
        else -> false to null
    }
}