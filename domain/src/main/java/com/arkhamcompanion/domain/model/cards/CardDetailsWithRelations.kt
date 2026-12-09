package com.arkhamcompanion.domain.model.cards

import com.arkhamcompanion.domain.model.settings.ArkhamCollection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

data class CardDetailsWithRelations(
    val card: RelatedCard,
    val cardRelations: CardRelations,
)

data class CardRelations(

    val bound: ImmutableList<RelatedCard> = persistentListOf(),
    val bonded: ImmutableList<RelatedCard> = persistentListOf(),

    val restrictedTo: ImmutableList<RelatedCard> = persistentListOf(),

    val parallel: RelatedCard? = null,
    val base: RelatedCard? = null,

    val advanced: ImmutableList<RelatedCard> = persistentListOf(),
    val replacement: ImmutableList<RelatedCard> = persistentListOf(),
    val requiredCards: ImmutableList<RelatedCard> = persistentListOf(),
    val sideDeckRequiredCards: ImmutableList<RelatedCard> = persistentListOf(),
    val parallelCards: ImmutableList<RelatedCard> = persistentListOf(),
    val otherVersions: ImmutableList<RelatedCard> = persistentListOf(),
    val level: ImmutableList<RelatedCard> = persistentListOf(),
    val otherSignatures: ImmutableList<RelatedCard> = persistentListOf(),
)

data class RelatedCard(
    val details: CardDetailsWithPackInfo,
    val backDetails: CardDetailsWithPackInfo? = null,
)

data class CardDetailsWithPackInfo(
    val cardDetails: CardDetails,
    val duplicates: ImmutableList<CardPackInfo> = persistentListOf(),
    val reprints: ImmutableList<CardPackInfo> = persistentListOf(),
    val reprintDuplicates: ImmutableList<CardPackInfo> = persistentListOf(),
) {
    val allPacks: ImmutableList<CardPack> by lazy(LazyThreadSafetyMode.NONE) {
        buildList {
            addAll(packsWithoutReprints)
            reprintDuplicates.sortedBy { it.reprintCode ?: it.code }.forEach(::addPackInfo)
            reprints.sortedBy { it.reprintCode ?: it.code }.forEach(::addPackInfo)
        }.toImmutableList()
    }

    private val packsWithoutReprints: ImmutableList<CardPack> by lazy(LazyThreadSafetyMode.NONE) {
        buildList {
            addCard(cardDetails)
            duplicates.sortedBy { it.reprintCode ?: it.code }.forEach(::addPackInfo)
        }.toImmutableList()
    }

    fun firstPackIn(collection: ArkhamCollection): CardPack? =
        allPacks.firstOrNull { it.code in collection.packs || it.code in collection.reprintPacks }

    fun firstPackInWithoutReprints(collection: ArkhamCollection): CardPack? =
        packsWithoutReprints.firstOrNull { it.code in collection.packs || it.code in collection.reprintPacks }
}

data class CardPack(
    val code: String,
    val name: String,
    val quantity: Int,
    val position: Int,
    val iconUrl: String?,
)

private fun MutableList<CardPack>.addCard(card: CardDetails) {
    card.reprintPackCode?.let { code ->
        add(
            CardPack(
                code = code,
                name = card.reprintPackName!!,
                quantity = card.quantity,
                position = card.packPosition,
                iconUrl = null,
            )
        )
    }

    add(
        CardPack(
            code = card.packCode,
            name = card.packName,
            quantity = card.quantity,
            position = card.packPosition,
            iconUrl = card.packIconUrl,
        )
    )
}

private fun MutableList<CardPack>.addPackInfo(info: CardPackInfo) {
    info.reprintCode?.let { code ->
        add(
            CardPack(
                code = code,
                name = info.reprintName!!,
                quantity = info.quantity,
                position = info.position,
                iconUrl = null,
            )
        )
    }

    add(
        CardPack(
            code = info.code,
            name = info.name,
            quantity = info.quantity,
            position = info.position,
            iconUrl = info.iconUrl,
        )
    )
}