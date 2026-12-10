package com.arkhamcompanion.data.mapper.domain.decks

import com.arkhamcompanion.data.local.decks.DeckDetailsEntity
import com.arkhamcompanion.data.mapper.domain.cards.realCardCost
import com.arkhamcompanion.data.mapper.domain.cards.toAttachments
import com.arkhamcompanion.data.mapper.domain.cards.toCustomizationOptions
import com.arkhamcompanion.data.mapper.domain.cards.toDeckOptions
import com.arkhamcompanion.data.mapper.domain.cards.toDeckRequirements
import com.arkhamcompanion.data.mapper.domain.cards.toRestrictions
import com.arkhamcompanion.domain.enums.CardBackType
import com.arkhamcompanion.domain.enums.CardSubType
import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.enums.DeckSource
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.enums.MulliganAttribute
import com.arkhamcompanion.domain.model.cards.CardBackInfo
import com.arkhamcompanion.domain.model.cards.FullFanMadeCard
import com.arkhamcompanion.domain.model.cards.OptionSelect
import com.arkhamcompanion.domain.model.decks.Customization
import com.arkhamcompanion.domain.model.decks.DeckDetails
import com.arkhamcompanion.domain.model.decks.DeckMeta
import com.arkhamcompanion.domain.model.decks.DeckSlots
import com.arkhamcompanion.domain.model.decks.Selection
import com.arkhamcompanion.domain.model.decks.Selections
import com.arkhamcompanion.domain.model.meta.Cycle
import com.arkhamcompanion.domain.model.meta.EncounterSet
import com.arkhamcompanion.domain.model.meta.Pack
import com.arkhamcompanion.domain.objects.CardSortOrder.sortByFactionOrder
import com.arkhamcompanion.domain.objects.CardSortOrder.sortBySlotOrder
import com.arkhamcompanion.domain.objects.CardSortOrder.sortByTypeOrder
import com.arkhamcompanion.domain.objects.CardTextParser
import com.arkhamcompanion.domain.objects.splitToWords
import com.arkhamcompanion.domain.utils.orEmpty
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal fun DeckDetailsEntity.toDomain(): DeckDetails = DeckDetails(
    id = id,
    name = name,
    description = descriptionMd,
    exiledCards = exileString.orEmpty().toDeckSlots(),
    ignoreDeckLimitSlots = ignoreDeckLimitSlots?.jsonObject?.toDeckSlots().orEmpty(),
    investigatorCode = investigatorCode,
    meta = meta.jsonObject.toDeckMeta(
        alternateFrontCode = alternateFrontCode,
        alternateBackCode = alternateBackCode,
        transformInto = transformInto,
        cardPool = cardPool,
        extraDeck = extraDeck
    ),
    nextDeckId = nextDeck,
    previousDeckId = previousDeck,
    sideSlots = sideSlots?.jsonObject?.toDeckSlots().orEmpty(),
    slots = slots.jsonObject.toDeckSlots(),
    problem = problem,
    source = DeckSource.valueOf(source),
    tabooId = tabooId,
    tags = tags.splitToWords().toImmutableList(),
    version = version,
    xpAdjustment = xpAdjustment,
    xpSpent = xpSpent,
    xp = xp,
    totalXp = totalXp,
    createdAt = dateCreation,
    updatedAt = dateUpdate
)

private fun String.toDeckSlots(): DeckSlots =
    split(",")
        .map { it.trim() }
        .filter(String::isNotBlank)
        .groupingBy { it }
        .eachCount()
        .toImmutableMap()

internal fun JsonObject.toDeckSlots(): DeckSlots =
    mapNotNull { (key, value) ->
        key to (value.jsonPrimitive.intOrNull ?: return@mapNotNull null)
    }.toMap().toImmutableMap()

private fun JsonObject.toDeckMeta(
    alternateFrontCode: String?,
    alternateBackCode: String?,
    transformInto: String?,
    cardPool: String?,
    extraDeck: String?
) = DeckMeta(
    alternateFrontCode = alternateFrontCode,
    alternateBackCode = alternateBackCode,
    transformInto = transformInto,
    cardPool = cardPool?.split(",")?.toImmutableList().orEmpty(),
    selections = toSelections(extractStringMap("deck_option:")),
    extraDeck = extraDeck.orEmpty().toDeckSlots(),
    customizations = extractStringMap("cus_").toCustomizations(),
    attachments = extractStringMap("attachments_").mapValues { (_, value) ->
        value.toDeckSlots()
    }.filterValues { it.isNotEmpty() }.toImmutableMap(),
    fanmadeContent = get("fan_made_content")?.jsonObject?.toFanMadeContent().orEmpty()
)

private fun JsonObject.extractStringMap(prefix: String): Map<String, String> =
    filterKeys { it.startsWith(prefix) }
        .mapValues { (_, value) ->
            value.jsonPrimitive.contentOrNull.orEmpty()
        }

private fun JsonObject.toSelections(
    additionalMap: Map<String, String>
): Selections = buildMap {
    this@toSelections["deck_size_selected"]?.let {
        this@buildMap["deck_size_selected"] = Selection.DeckSizeSelection(
            value = it.jsonPrimitive.intOrNull ?: 0,
            options = emptyList(),
            name = ""
        )
    }

    this@toSelections["faction_1"]?.let {
        this@buildMap["faction_1"] = Selection.FactionSelection(
            value = it.jsonPrimitive.contentOrNull.orEmpty(),
            options = emptyList(),
            name = ""
        )
    }

    this@toSelections["faction_2"]?.let {
        this@buildMap["faction_2"] = Selection.FactionSelection(
            value = it.jsonPrimitive.contentOrNull.orEmpty(),
            options = emptyList(),
            name = ""
        )
    }

    this@toSelections["faction_selected"]?.let {
        this@buildMap["faction_selected"] = Selection.FactionSelection(
            value = it.jsonPrimitive.contentOrNull.orEmpty(),
            options = emptyList(),
            name = ""
        )
    }

    this@toSelections["option_selected"]?.let {
        this@buildMap["option_selected"] = Selection.OptionSelection(
            value = OptionSelect(
                id = it.jsonPrimitive.contentOrNull.orEmpty(),
                name = ""
            ),
            options = emptyList(),
            name = ""
        )
    }

    additionalMap.forEach { (key, value) ->
        this@buildMap[key] = Selection.OptionSelection(
            value = OptionSelect(
                id = value,
                name = ""
            ),
            options = emptyList(),
            name = ""
        )
    }
}

private fun Map<String, String>.toCustomizations() =
    mapValues { (_, value) ->
        val changes = value.split(",")
        buildList {
            changes.forEach {
                val parsed = it.split("|", limit = 3)
                add(Customization(
                    index = parsed.firstOrNull()?.toIntOrNull() ?: 0,
                    xp = parsed.getOrNull(1)?.toIntOrNull() ?: 0,
                    choiceValue = parsed.getOrNull(2)
                ))
            }
        }.toImmutableList()
    }.toImmutableMap()

private fun JsonObject.toFanMadeContent(): ImmutableMap<String, FullFanMadeCard> {
    val cards = get("cards")?.jsonObject?.mapValues { (_, value) -> value.jsonObject }.orEmpty()
    val cycles = get("cycles")?.jsonObject?.mapValues { (_, value) -> value.jsonObject }.orEmpty()
    val packs = get("packs")?.jsonObject?.mapValues { (_, value) -> value.jsonObject }.orEmpty()
    val encounterSets = get("encounter_sets")?.jsonObject?.mapValues { (_, value) -> value.jsonObject }.orEmpty()

    return cards.mapNotNull { (key, value) ->
        val doubleSided = value["double_sided"]?.jsonPrimitive?.booleanOrNull ?: false
        val backLinkId = value["back_link_id"]?.jsonPrimitive?.contentOrNull
        val factionCode = value["faction_code"]?.jsonPrimitive?.contentOrNull!!
        val encounterCode = value["encounter_code"]?.jsonPrimitive?.contentOrNull
        val deckLimit = value["deck_limit"]?.jsonPrimitive?.intOrNull
        var backType = value["back_type"]?.jsonPrimitive?.contentOrNull

        backType = when {
            backType != null -> backType
            doubleSided || backLinkId != null -> "card"
            factionCode == "mythos" || (encounterCode != null && deckLimit == null) -> "encounter"
            else -> "player"
        }

        val encounterSet = encounterSets[encounterCode]?.toEncounterSet()

        val packCode = value["pack_code"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val jsonPack = packs[packCode]

        val cycleCode = jsonPack?.get("cycle_code")?.jsonPrimitive?.contentOrNull.orEmpty()
        val cycle = cycles[cycleCode]?.toCycle() ?: return@mapNotNull null

        val pack = jsonPack?.toPack(cycle) ?: return@mapNotNull null

        val code = value["code"]!!.jsonPrimitive.content
        val name = value["name"]!!.jsonPrimitive.content

        //For sorting
        val subType = value["subtype_code"]?.jsonPrimitive?.contentOrNull
        val type = value["type_code"]!!.jsonPrimitive.content
        val faction2 = value["faction2_code"]?.jsonPrimitive?.contentOrNull
        val realSlot = value["real_slot"]?.jsonPrimitive?.contentOrNull
        val permanent = value["permanent"]?.jsonPrimitive?.booleanOrNull ?: false

        val cost = value["cost"]?.jsonPrimitive?.intOrNull

        key to FullFanMadeCard(
            id = value["id"]!!.jsonPrimitive.content,
            code = code,
            backName = value["back_name"]?.jsonPrimitive?.contentOrNull,
            backSubname = value["back_subname"]?.jsonPrimitive?.contentOrNull,
            backTraits = value["back_traits"]?.jsonPrimitive?.contentOrNull,
            name = name,
            slot = value["slot"]?.jsonPrimitive?.contentOrNull,
            subname = value["subname"]?.jsonPrimitive?.contentOrNull,
            traits = value["traits"]?.jsonPrimitive?.contentOrNull,
            backIllustrator = value["back_illustrator"]?.jsonPrimitive?.contentOrNull,
            backType = CardBackType.byType(backType),
            clues = value["clues"]?.jsonPrimitive?.intOrNull,
            cluesFixed = value["clues_fixed"]?.jsonPrimitive?.booleanOrNull ?: false,
            cost = cost,
            realCost = cost.realCardCost(type, permanent),
            doom = value["doom"]?.jsonPrimitive?.intOrNull,
            doomPerInvestigator = value["doom_per_investigator"]?.jsonPrimitive?.booleanOrNull ?: false,
            doubleSided = doubleSided,
            duplicateOfCode = value["duplicate_of_code"]?.jsonPrimitive?.contentOrNull,
            deckLimit = deckLimit,
            encounterCode = encounterCode,
            encounterSet = encounterSet,
            enemyDamage = value["enemy_damage"]?.jsonPrimitive?.intOrNull,
            enemyHorror = value["enemy_horror"]?.jsonPrimitive?.intOrNull,
            enemyFight = value["enemy_horror"]?.jsonPrimitive?.intOrNull,
            enemyFightPerInvestigator = value["enemy_fight_per_investigator"]?.jsonPrimitive?.booleanOrNull ?: false,
            enemyEvade = value["enemy_evade"]?.jsonPrimitive?.intOrNull,
            enemyEvadePerInvestigator = value["enemy_evade_per_investigator"]?.jsonPrimitive?.booleanOrNull ?: false,
            faction = Faction.byFaction(factionCode),
            faction2 = faction2?.let { Faction.byFaction(it) },
            faction3 = value["faction3_code"]?.jsonPrimitive?.contentOrNull?.let {
                Faction.byFaction(it)
            },
            health = value["health"]?.jsonPrimitive?.intOrNull,
            healthPerInvestigator = value["health_per_investigator"]?.jsonPrimitive?.booleanOrNull ?: false,
            illustrator = value["illustrator"]?.jsonPrimitive?.contentOrNull,
            isUnique = value["is_unique"]?.jsonPrimitive?.booleanOrNull ?: false,
            official = false,
            pack = pack,
            parallel = value["parallel"]?.jsonPrimitive?.booleanOrNull ?: false,
            permanent = permanent,
            realSlot = realSlot,
            realTraits = value["real_traits"]?.jsonPrimitive?.contentOrNull
                ?.split(".")?.map { it.trim().lowercase() }.orEmpty().toImmutableSet(),
            sanity = value["sanity"]?.jsonPrimitive?.intOrNull,
            shroud = value["shroud"]?.jsonPrimitive?.intOrNull,
            shroudPerInvestigator = value["shroud_per_investigator"]?.jsonPrimitive?.booleanOrNull ?: false,
            skillWillpower = value["skill_willpower"]?.jsonPrimitive?.intOrNull,
            skillIntellect = value["skill_intellect"]?.jsonPrimitive?.intOrNull,
            skillCombat = value["skill_combat"]?.jsonPrimitive?.intOrNull,
            skillAgility = value["skill_agility"]?.jsonPrimitive?.intOrNull,
            skillWild = value["skill_wild"]?.jsonPrimitive?.intOrNull,
            stage = value["stage"]?.jsonPrimitive?.intOrNull,
            subType = subType?.let { CardSubType.bySubType(it) },
            xp = value["xp"]?.jsonPrimitive?.intOrNull,
            vengeance = value["vengeance"]?.jsonPrimitive?.intOrNull,
            victory = value["victory"]?.jsonPrimitive?.intOrNull,
            quantity = value["quantity"]?.jsonPrimitive?.intOrNull ?: 2,
            type = CardType.byType(type),
            thumbnailUrl = value["thumbnail_url"]?.jsonPrimitive?.contentOrNull,
            backThumbnailUrl = value["back_thumbnail_url"]?.jsonPrimitive?.contentOrNull,
            imageUrl = value["image_url"]?.jsonPrimitive?.contentOrNull,
            backImageUrl = value["back_image_url"]?.jsonPrimitive?.contentOrNull,
            parsedBackFlavor = value["back_flavor"]?.jsonPrimitive?.contentOrNull?.let {
                CardTextParser.parse(it)
            },
            parsedBackText = value["back_text"]?.jsonPrimitive?.contentOrNull?.let {
                CardTextParser.parse(it)
            },
            parsedFlavor = value["flavor"]?.jsonPrimitive?.contentOrNull?.let {
                CardTextParser.parse(it)
            },
            parsedText = value["text"]?.jsonPrimitive?.contentOrNull?.let { CardTextParser.parse(it) },
            parsedCustomizationText = value["customization_text"]?.jsonPrimitive?.contentOrNull?.let {
                CardTextParser.parse(it)
            },
            backInfo = cards[backLinkId]?.let {
                CardBackInfo(
                    code = it["code"]!!.jsonPrimitive.content,
                    type = CardType.byType(it["type_code"]!!.jsonPrimitive.content),
                    tabooSetId = null,
                    tabooPlaceholder = false,
                    imageUrl = it["image_url"]?.jsonPrimitive?.contentOrNull
                )
            },
            alternateOfCode = value["alternate_of_code"]?.jsonPrimitive?.contentOrNull,
            customizationOptions = value["customization_options"]?.jsonArray?.toCustomizationOptions(),
            deckOptions = value["deck_options"]?.jsonArray?.toDeckOptions(),
            deckRequirements = value["deck_requirements"]?.jsonObject?.let { jsonObject ->
                val transformedCard =
                    jsonObject["card"]?.jsonObject?.transformCard() ?: return@let jsonObject

                JsonObject(jsonObject + ("card" to transformedCard))
            }?.toDeckRequirements(),
            sideDeckOptions = value["side_deck_options"]?.jsonArray?.toDeckOptions(),
            sideDeckRequirements = value["side_deck_requirements"]?.jsonObject?.let { jsonObject ->
                val transformedCard =
                    jsonObject["card"]?.jsonObject?.transformCard() ?: return@let jsonObject

                JsonObject(jsonObject + ("card" to transformedCard))
            }?.toDeckRequirements(),
            restrictions = value["restrictions"]?.jsonObject?.toRestrictions(),
            realText = value["real_text"]?.jsonPrimitive?.contentOrNull,
            realBackText = value["real_back_text"]?.jsonPrimitive?.contentOrNull,
            realCustomizationText = value["real_customization_text"]?.jsonPrimitive?.contentOrNull
                ?.split("\n")?.filter(String::isNotBlank)?.toImmutableList(),
            cycle = cycle,
            attachments = value["attachments"]?.jsonObject?.toAttachments(code, name),
            exceptional = value["exceptional"]?.jsonPrimitive?.booleanOrNull ?: false,
            exile = value["exile"]?.jsonPrimitive?.booleanOrNull ?: false,
            gameBeginAttribute = when {
                value["starts_in_hand"]?.jsonPrimitive?.booleanOrNull == true -> MulliganAttribute.STARTS_IN_HAND
                value["starts_in_play"]?.jsonPrimitive?.booleanOrNull == true -> MulliganAttribute.STARTS_IN_PLAY
                value["sticky_mulligan"]?.jsonPrimitive?.booleanOrNull == true -> MulliganAttribute.STICKY_MULLIGAN
                else -> MulliganAttribute.NONE
            },
            myriad = value["myriad"]?.jsonPrimitive?.booleanOrNull ?: false,
            position = value["position"]!!.jsonPrimitive.int,
            realBackFlavor = value["real_back_flavor"]?.jsonPrimitive?.contentOrNull,
            realBackName = value["real_back_name"]?.jsonPrimitive?.contentOrNull,
            realBackSubname = value["real_back_subname"]?.jsonPrimitive?.contentOrNull,
            realBackTraits = value["real_back_traits"]?.jsonPrimitive?.contentOrNull,
            realCustomizationChange = value["real_customization_change"]?.jsonPrimitive?.contentOrNull
                ?.split("\n")?.filter(String::isNotBlank)?.toImmutableList(),
            realFlavor = value["real_flavor"]?.jsonPrimitive?.contentOrNull,
            realName = value["real_name"]!!.jsonPrimitive.content,
            realSubname = value["real_subname"]?.jsonPrimitive?.contentOrNull,
            reprintOfCode = value["reprint_of"]?.jsonPrimitive?.contentOrNull,
            tags = value["tags"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }?.toImmutableSet().orEmpty(),
            customizationChange = value["customization_change"]?.jsonPrimitive?.contentOrNull
                ?.split("\n")?.filter(String::isNotBlank)?.toImmutableList(),
            sortByType = sortByTypeOrder(type, subType),
            sortByFaction = sortByFactionOrder(factionCode, faction2),
            sortByPack = cycle.position * 200 + pack.position,
            sortByCycle = cycle.position,
            sortBySlot = sortBySlotOrder(realSlot, permanent, type),
        )
    }.toMap().toImmutableMap()
}

private fun JsonObject.toEncounterSet(): EncounterSet = EncounterSet(
    code = get("code")?.jsonPrimitive?.contentOrNull.orEmpty(),
    packCode = get("pack_code")?.jsonPrimitive?.contentOrNull.orEmpty(),
    position = get("position")?.jsonPrimitive?.intOrNull ?: 1,
    name = get("name")?.jsonPrimitive?.contentOrNull.orEmpty(),
    realName = get("real_name")?.jsonPrimitive?.contentOrNull.orEmpty(),
    iconUrl = get("icon_url")?.jsonPrimitive?.contentOrNull
)

private fun JsonObject.toCycle(): Cycle = Cycle(
    code = get("code")?.jsonPrimitive?.contentOrNull.orEmpty(),
    realName = get("real_name")?.jsonPrimitive?.contentOrNull.orEmpty(),
    name = get("name")?.jsonPrimitive?.contentOrNull.orEmpty(),
    position = get("position")?.jsonPrimitive?.intOrNull ?: 999,
    official = get("official")?.jsonPrimitive?.booleanOrNull ?: false,
    chapter = get("chapter")?.jsonPrimitive?.intOrNull
)

private fun JsonObject.toPack(cycle: Cycle): Pack = Pack(
    code = get("code")?.jsonPrimitive?.contentOrNull.orEmpty(),
    cycleCode = cycle.code,
    name = get("name")?.jsonPrimitive?.contentOrNull.orEmpty(),
    realName = get("real_name")?.jsonPrimitive?.contentOrNull.orEmpty(),
    cycleName = cycle.name,
    position = get("position")?.jsonPrimitive?.intOrNull ?: 1,
    cyclePosition = cycle.position,
    official = get("official")?.jsonPrimitive?.booleanOrNull ?: false,
    reprint = false,
    chapter = get("chapter")?.jsonPrimitive?.intOrNull,
    iconUrl = get("icon_url")?.jsonPrimitive?.contentOrNull
)

private fun JsonObject.transformCard(): JsonArray {
    val cards = values.map { it.jsonObject }

    return JsonArray(
        List(cards.first().keys.size) { index ->
            JsonArray(
                cards.mapNotNull { card ->
                    val element = card.keys.reversed().elementAtOrNull(index) ?: return@mapNotNull null

                    JsonPrimitive(element)
                }
            )
        }
    )
}
