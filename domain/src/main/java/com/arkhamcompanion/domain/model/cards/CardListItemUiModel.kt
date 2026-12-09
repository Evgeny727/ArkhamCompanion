package com.arkhamcompanion.domain.model.cards

sealed interface CardListItemUiModel<out T> {
    data class CardItem<T>(val item: T) : CardListItemUiModel<T>

    data class CategoryHeader(
        val key: String,
        val firstCardCode: String,
        val category: CardsHeaderType?,
        val value: Any?,
        val cardCount: Int = 0,
        val totalXp: Int? = null
    ) : CardListItemUiModel<Nothing>
}

enum class CardsHeaderType {
    TYPE, TYPE_SLOT, SLOT, FACTION, FACTION_PACK, FACTION_LEVEL, COST, LEVEL, CYCLE, PACK,
    PACK_ENCOUNTER_SET, POSITION, ENCOUNTER_SET
}