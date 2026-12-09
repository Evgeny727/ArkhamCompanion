package com.arkhamcompanion.data.mapper.domain.cards

import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.arkhamcompanion.data.local.cards.CardListItemEntity
import com.arkhamcompanion.domain.enums.CardSubType
import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.cards.CardListItemUiModel
import com.arkhamcompanion.domain.utils.createCategoryHeader
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

fun CardListItemEntity.toDomain() = CardListItem(
    id = id,
    code = code,
    uuid = uuid,
    thumbnailUrl = thumbnailurl,
    realCost = cost.realCardCost(typeCode, permanent),
    cost = cost,
    xp = xp,
    permanent = permanent,
    tabooXp = tabooXp,
    tabooSetId = tabooSetId,
    tabooPlaceholder = tabooPlaceholder,
    type = CardType.byType(typeCode),
    typeNumber = typeNumber,
    subType = subTypeCode?.let { CardSubType.bySubType(subTypeCode) },
    faction = Faction.byFaction(factionCode),
    faction2 = faction2Code?.let { Faction.byFaction(faction2Code) },
    faction3 = faction3Code?.let { Faction.byFaction(faction3Code) },
    factionNumber = factionNumber,
    slot = slot,
    slotNumber = slotNumber,
    packCode = packCode,
    packPosition = packPosition,
    packName = packName,
    packIconUrl = packIconUrl,
    cycleCode = cycleCode,
    cycleName = cycleName,
    cyclePosition = cyclePosition,
    encounterCode = encounterCode,
    encounterName = encounterName,
    reprintPackCode = reprintPackCode,
    name = name,
    subname = subname,
    skillWillpower = skills.skillWillpower,
    skillIntellect = skills.skillIntellect,
    skillCombat = skills.skillCombat,
    skillAgility = skills.skillAgility,
    skillWild = skills.skillWild,
    attachments = attachments?.jsonObject?.toAttachments(code, name),
    parallel = parallel,
    isUnique = isUnique,
    stage = stage,
    alternateOfCode = alternateOfCode,
    duplicateOfCode = duplicateOfCode,
    realTraits = realTraits?.split(".")?.map { it.trim().lowercase() }.orEmpty().toSet(),
    customizationOptions = customizationOptions?.jsonArray?.toCustomizationOptions(),
    deckOptions = deckOptions?.jsonArray?.toDeckOptions(),
    deckRequirements = deckRequirements?.jsonObject?.toDeckRequirements(),
    sideDeckOptions = sideDeckOptions?.jsonArray?.toDeckOptions(),
    sideDeckRequirements = sideDeckRequirements?.jsonObject?.toDeckRequirements(),
    restrictions = restrictions?.jsonObject?.toRestrictions(),
    realText = realText,
    realBackText = realBackText,
    realCustomizationText = realCustomizationText?.split("\n")
        ?.filter(String::isNotBlank)?.toImmutableList(),
    deckLimit = deckLimit,
    realSlot = realSlot,
    tags = tags?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty().toImmutableSet(),
    realCustomizationChange = realCustomizationChange?.split("\n")
        ?.filter(String::isNotBlank)?.toImmutableList(),
    quantity = quantity,
    exceptional = exceptional,
)

internal fun Int?.realCardCost(typeCode: String?, permanent: Boolean): String? {
    if (typeCode != "asset" && typeCode != "event") return null
    if (this == -2) return "X"
    if (permanent || this == null) return "-"
    return this.toString()
}

internal fun <T : Any> Flow<PagingData<T>>.withCategoryHeaders(
    sortOrder: List<String>,
    spoiler: Boolean,
    getCard: (T) -> CardListItem
): Flow<PagingData<CardListItemUiModel<T>>> = map { pagingData ->
    pagingData
        .map { CardListItemUiModel.CardItem(it) }
        .insertSeparators { before, after ->
            val next = after?.item ?: return@insertSeparators null

            createCategoryHeader(
                previous = before?.item,
                next = next,
                sortOrder = sortOrder,
                spoiler = spoiler,
                getCard = getCard
            )
        }
}