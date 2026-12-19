package com.arkhamcompanion.data.mapper.db

import com.arkhamcompanion.data.local.cards.CardSearchQLFields
import com.arkhamcompanion.data.local.cards.InvestigatorAccessFields
import com.arkhamcompanion.data.mapper.domain.cards.toCustomizationOptions
import com.arkhamcompanion.data.mapper.domain.cards.toDeckOptions
import com.arkhamcompanion.data.mapper.domain.cards.toDeckRequirements
import com.arkhamcompanion.data.mapper.domain.cards.toRestrictions
import com.arkhamcompanion.domain.enums.CardSubType
import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.enums.Faction
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal fun CardSearchQLFields.toAccessFields(): InvestigatorAccessFields = InvestigatorAccessFields(
    uuid = uuid,
    code = code,
    alternateOfCode = alternateOfCode,
    duplicateOfCode = duplicateOfCode,
    name = translation.name,
    realTraits = realTraits?.split(".")?.map { it.trim().lowercase() }.orEmpty().toSet(),
    customizationOptions = customizationOptions?.jsonArray?.toCustomizationOptions(),
    deckOptions = deckOptions?.jsonArray?.toDeckOptions(),
    deckRequirements = deckRequirements?.jsonObject?.toDeckRequirements(),
    sideDeckOptions = sideDeckOptions?.jsonArray?.toDeckOptions(),
    sideDeckRequirements = sideDeckRequirements?.jsonObject?.toDeckRequirements(),
    restrictions = restrictions?.jsonObject?.toRestrictions(),
    faction = Faction.byFaction(factionCode),
    faction2 = faction2Code?.let { Faction.byFaction(it) },
    faction3 = faction3Code?.let { Faction.byFaction(it) },
    encounterCode = encounterCode,
    type = CardType.byType(typeCode),
    subType = subTypeCode?.let { CardSubType.bySubType(it) },
    xp = xp,
    permanent = permanent,
    realText = realText,
    realBackText = realBackText,
    realCustomizationText = realCustomizationText?.split("\n")
        ?.filter(String::isNotBlank)?.toImmutableList(),
    realSlot = realSlot,
    tags = tags?.jsonArray?.map { it.jsonPrimitive.content }?.toSet().orEmpty()
)