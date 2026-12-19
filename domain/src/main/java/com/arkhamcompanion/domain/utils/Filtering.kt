package com.arkhamcompanion.domain.utils

import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.CardInvestigatorAccessFields
import com.arkhamcompanion.domain.model.cards.CardpoolFilter
import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import com.arkhamcompanion.domain.model.cards.DeckOption
import com.arkhamcompanion.domain.model.cards.InvestigatorAccessConfig
import com.arkhamcompanion.domain.model.decks.Selection
import com.arkhamcompanion.domain.model.decks.Selections
import com.arkhamcompanion.domain.utils.SpecialCardCodes.DIRECTIVES
import com.arkhamcompanion.domain.utils.SpecialCardCodes.GENERIC_CUSTOM_INVESTIGATORS
import com.arkhamcompanion.domain.utils.SpecialCardCodes.PARALLEL_ROLAND
import com.arkhamcompanion.domain.utils.SpecialCardCodes.PARALLEL_WENDY
import com.arkhamcompanion.domain.utils.SpecialCardCodes.TIDAL_MEMENTO

fun Collection<CardInvestigatorAccessFields>.canInvestigatorTakeAll(
    cardpoolFilter: CardpoolFilter,
    logMessage: (String) -> Unit
): Boolean {
    val filter = investigatorCardFilter(cardpoolFilter, logMessage)

    return all(filter)
}

fun investigatorCardFilter(
    cardpoolFilter: CardpoolFilter,
    logMessage: (String) -> Unit,
): Filter<CardInvestigatorAccessFields> {
    val playerCardsFilter = playerCardsFilter(cardpoolFilter, logMessage)

    val canAccessParallelSignatures: Filter<CardInvestigatorAccessFields> = { card ->
        cardpoolFilter.investigatorConfig.run {
            card.canAccessParallelSignatures(
                canonicalCode = alternateFrontCode ?: investigatorId
            )
        }
    }

    val requiredCardsFilter: Filter<CardInvestigatorAccessFields> = or(
        if (cardpoolFilter.target != CardpoolTarget.ExtraSlots) {
            { card -> card.code in cardpoolFilter.requiredCardCodes }
        } else {
            { false }
        },
        if (cardpoolFilter.target != CardpoolTarget.Slots) {
            { card -> card.code in cardpoolFilter.sideDeckRequiredCardCodes }
        } else {
            { false }
        },
        { card ->
            cardpoolFilter.investigatorConfig.investigatorId in
                    card.restrictions?.investigator.orEmpty()
        },
    )

    val storyCardsFilter: Filter<CardInvestigatorAccessFields> = { card ->
        card.encounterCode != null && card.xp == null && card.faction != Faction.Mythos
    }

    return and(
        canAccessParallelSignatures,
        or(requiredCardsFilter, storyCardsFilter, playerCardsFilter)
    )
}

private fun playerCardsFilter(
    cardpoolFilter: CardpoolFilter,
    logMessage: (String) -> Unit
): Filter<CardInvestigatorAccessFields> {
    val ands = mutableListOf(
        filterRestrictions(cardpoolFilter.investigatorConfig)
    )
    val ors = mutableListOf<Filter<CardInvestigatorAccessFields>>()

    if (cardpoolFilter.target != CardpoolTarget.ExtraSlots) {
        ors.add { card -> card.subType != null &&
                BONDED_REGEX.find(card.realText.orEmpty()) == null }
    }

    if (cardpoolFilter.target != CardpoolTarget.ExtraSlots) {
        cardpoolFilter.deckOptions.forEach { deckOption ->
            //Show all options when viewing allowed cards not from deck
            val isDeckOptionsShown = cardpoolFilter.ignoreLimitedAccessFilter ||
                    deckOption.isDeckOptionShown(cardpoolFilter.limitedAccessFilter)

            val filter = if (isDeckOptionsShown) {
                optionFilter(
                    deckOption,
                    cardpoolFilter.investigatorConfig.selections,
                    cardpoolFilter.isActualCustomizations,
                    logMessage
                )
            } else {
                { false }
            }

            if (filter == null) return@forEach

            if (deckOption.not) {
                // When encountering a NOT, every filter that comes before can be considered an "unless".
                val newAnd = if (ors.isNotEmpty()) {
                    notUnless(filter, ors.toList())
                } else {
                    not(filter)
                }

                ands.add(newAnd)
            } else {
                ors.add(filter)
            }
        }
    }

    if (cardpoolFilter.target != CardpoolTarget.Slots) {
        cardpoolFilter.sideDeckOptions.forEach { deckOption ->
            val filter = optionFilter(
                deckOption,
                cardpoolFilter.investigatorConfig.selections,
                cardpoolFilter.isActualCustomizations,
                logMessage
            ) ?: return@forEach

            if (deckOption.not) {
                // When encountering a NOT, every filter that comes before can be considered an "unless".
                val newAnd = if (ors.isNotEmpty()) {
                    notUnless(filter, ors.toList())
                } else {
                    not(filter)
                }

                ands.add(newAnd)
            } else {
                ors.add(filter)
            }
        }
    }

    if (cardpoolFilter.target != CardpoolTarget.ExtraSlots) {
        cardpoolFilter.additionalDeckOptions.forEach { deckOption ->
            //Show all options when viewing allowed cards not from deck
            val isDeckOptionsShown = cardpoolFilter.ignoreLimitedAccessFilter ||
                    deckOption.isDeckOptionShown(cardpoolFilter.limitedAccessFilter)

            val filter = if (isDeckOptionsShown) {
                optionFilter(
                    deckOption,
                    cardpoolFilter.investigatorConfig.selections,
                    cardpoolFilter.isActualCustomizations,
                    logMessage
                )
            } else {
                { false }
            }

            if (filter == null) return@forEach

            if (deckOption.not) {
                ands.add(not(filter))
            } else {
                ors.add(filter)
            }
        }
    }

    return and(
        *ands.toTypedArray(),
        or(*ors.toTypedArray())
    )
}

private fun filterRestrictions(
    config: InvestigatorAccessConfig
) : Filter<CardInvestigatorAccessFields> = {
    val faction = it.restrictions?.faction.orEmpty()
    val investigator = it.restrictions?.investigator.orEmpty()
    val trait = it.restrictions?.trait.orEmpty()

    when {
        investigator.isNotEmpty() -> config.investigatorId in investigator

        faction.isNotEmpty() -> {
            config.investigatorId in GENERIC_CUSTOM_INVESTIGATORS ||
                    config.investigatorFaction in faction
        }

        trait.isNotEmpty() -> {
            config.investigatorId in GENERIC_CUSTOM_INVESTIGATORS
                    || trait.any { trait -> trait.lowercase() in config.investigatorTraits }
        }

        else -> true
    }
}

private fun CardInvestigatorAccessFields.canAccessParallelSignatures(
    canonicalCode: String?
): Boolean = when (code) {
    TIDAL_MEMENTO -> canonicalCode == PARALLEL_WENDY

    in DIRECTIVES -> canonicalCode == PARALLEL_ROLAND

    else -> true
}

internal fun optionFilter(
    option: DeckOption,
    selections: Selections?,
    isActualCustomizations: Boolean,
    logMessage: (String) -> Unit
): Filter<CardInvestigatorAccessFields>? {
    // Unknown rules or duplicate rules.
    if (
        option.deckSizeSelect.isNotEmpty() || option.tag.contains("st") || option.tag.contains("uc")
    ) {
        return null
    }

    val optionFilters = mutableListOf<Filter<CardInvestigatorAccessFields>>()
    var filterCount = 0

    if (option.factionSelect.isNotEmpty()) {
        filterCount++

        val targetKey = option.id ?: "faction_selected"

        val selection = selections
            ?.get(targetKey) as? Selection.FactionSelection

        val value = selection?.value

        optionFilters += if (value is String) {
            filterFactions(listOf(Faction.byFaction(value)))
        } else {
            filterFactions(option.factionSelect)
        }
    }

    // parallel Wendy + Marion
    if (option.optionSelect.isNotEmpty()) {
        val selectFilters = mutableListOf<Filter<CardInvestigatorAccessFields>>()

        val selection = selections
            ?.get(option.id ?: "option_selected") as? Selection.OptionSelection

        val value = selection?.value?.id

        for (select in option.optionSelect) {
            if (value != null && select.id != value) {
                continue
            }

            val parsed = parseOption(
                option = DeckOption(
                    id = select.id,
                    faction = select.faction,
                    level = select.level,
                    name = select.name,
                    trait = select.trait,
                    type = select.type
                ),
                isActualCustomizations
            )

            if (parsed.filterCount <= 1) {
                logMessage("optionFilter: unknown option select $select")
            }

            selectFilters += and(*parsed.optionFilters.toTypedArray())
        }

        filterCount += selectFilters.size + 1
        optionFilters += or(*selectFilters.toTypedArray())
    }

    val parsed = parseOption(option = option, isActualCustomizations)

    optionFilters += parsed.optionFilters
    filterCount += parsed.filterCount

    if (filterCount <= 1 && option.atLeast == null) {
        logMessage("optionFilter: unknown deck requirement $option")
    }

    return if (filterCount > 1) {
        and(*optionFilters.toTypedArray())
    } else {
        null
    }
}

private data class ParsedOption(
    val filterCount: Int,
    val optionFilters: List<Filter<CardInvestigatorAccessFields>>,
)

private fun parseOption(option: DeckOption, isActualCustomizations: Boolean): ParsedOption {
    val optionFilters = mutableListOf<Filter<CardInvestigatorAccessFields>>()
    var filterCount = 0

    if (option.limit != null || option.not) {
        filterCount++
    }

    if (option.faction.isNotEmpty()) {
        filterCount++
        optionFilters += filterFactions(option.faction)
    }

    //Level
    filterCount++
    optionFilters += filterCardLevel(option.level, isActualCustomizations)

    if (option.permanent == true) {
        optionFilters += filterPermanent()
    } else if (option.permanent == false) {
        optionFilters += not(filterPermanent())
    }

    if (option.trait.isNotEmpty()) {
        filterCount++
        optionFilters += filterTraits(option.trait, isActualCustomizations)
    }

    if (option.uses.isNotEmpty()) {
        filterCount++
        optionFilters += or(
            *option.uses.map { filterUses(it) }.toTypedArray()
        )
    }

    if (option.type.isNotEmpty()) {
        filterCount++
        optionFilters += filterType(option.type)
    }

    // Tag-based access
    if (option.tag.isNotEmpty()) {
        filterCount++

        optionFilters += or(
            *option.tag.map { tag ->
                filterTag(tag, isActualCustomizations)
            }.toTypedArray()
        )
    }

    // Text-based access
    if (option.text.isNotEmpty() && option.tag.isEmpty()) {
        filterCount++

        optionFilters += or(
            *option.text.map { text ->
                filterText(text, isActualCustomizations)
            }.toTypedArray()
        )
    }

    // Slot-based access
    if (option.slot.isNotEmpty()) {
        filterCount++
        optionFilters += or(
            *option.slot.map { slot ->
                filterSlots(slot)
            }.toTypedArray()
        )
    }

    return ParsedOption(
        filterCount = filterCount,
        optionFilters = optionFilters,
    )
}

private fun filterFactions(factions: List<Faction>): Filter<CardInvestigatorAccessFields> =
    or(*factions.map { faction ->
        filterFaction(faction)
    }.toTypedArray())

private fun filterFaction(faction: Faction): Filter<CardInvestigatorAccessFields> = { card ->
    card.faction == faction || card.faction2 == faction || card.faction3 == faction
}

private fun filterUses(uses: String): Filter<CardInvestigatorAccessFields> = filter@{ card ->
    val text = card.realText ?: return@filter false
    val substring = text.substringBefore('\n', "")

    if (substring.isBlank()) return@filter false

    val usesMatch = USES_REGEX.find(substring)
        ?.groupValues
        ?.getOrNull(1)
        ?.lowercase()
        ?.let { if (it == "charge") "charges" else it }

    usesMatch == uses
}

private fun filterSlots(slot: String): Filter<CardInvestigatorAccessFields> = { card ->
    slot in card.realSlot.orEmpty().split(".").map { it.trim().lowercase() }
}

private fun filterCardLevel(
    levelRange: IntRange,
    isActualCustomizations: Boolean,
): Filter<CardInvestigatorAccessFields> = { card ->
    val level =
        if (
            !isActualCustomizations &&
            card.realCustomizationText.orEmpty().isNotEmpty()
        ) 0 else card.xp

    level in levelRange
}

private fun filterPermanent(): Filter<CardInvestigatorAccessFields> = { card -> card.permanent }

private fun filterTag(
    tag: String,
    isActualCustomizations: Boolean,
): Filter<CardInvestigatorAccessFields> = { card ->
    tag in card.tags || (!isActualCustomizations && card.customizationOptions?.any { tag in it.tags } == true)
}

private fun filterText(
    regex: Regex,
    isActualCustomizations: Boolean,
): Filter<CardInvestigatorAccessFields> = { card ->
    card.realText?.matches(regex) == true || card.realBackText?.matches(regex) == true
            || (!isActualCustomizations && card.realCustomizationText.orEmpty().any { it.matches(regex) })
}

private fun filterTraits(
    traits: List<String>,
    isActualCustomizations: Boolean,
): Filter<CardInvestigatorAccessFields> =
    or(*traits.map { trait ->
        filterTrait(trait, isActualCustomizations)
    }.toTypedArray())

private fun filterTrait(
    trait: String,
    isActualCustomizations: Boolean,
): Filter<CardInvestigatorAccessFields> = { card ->
    val customizationTraits = if (isActualCustomizations) {
        emptySet()
    } else {
        card.customizationOptions?.mapNotNull {
            option -> option.realTraits?.split(".")?.map { it.trim().lowercase() }
        }
            ?.flatten()
            ?.toSet()
            .orEmpty()
    }

    trait in card.realTraits || trait in customizationTraits
}

private fun filterType(types: List<CardType>): Filter<CardInvestigatorAccessFields> =
    { card -> card.type in types }