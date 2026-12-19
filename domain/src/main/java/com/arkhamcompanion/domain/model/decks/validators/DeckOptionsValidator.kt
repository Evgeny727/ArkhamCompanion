package com.arkhamcompanion.domain.model.decks.validators

import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.CardDetails
import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.cards.CardpoolFilter
import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import com.arkhamcompanion.domain.model.cards.DeckOption
import com.arkhamcompanion.domain.model.cards.InvestigatorAccessConfig
import com.arkhamcompanion.domain.model.decks.DeckCompositionMinimum
import com.arkhamcompanion.domain.model.decks.DeckValidationError
import com.arkhamcompanion.domain.model.decks.Selections
import com.arkhamcompanion.domain.utils.SpecialCardCodes.ON_THE_MEND
import com.arkhamcompanion.domain.utils.investigatorCardFilter
import com.arkhamcompanion.domain.utils.mapCardsToDeckOptions
import com.arkhamcompanion.domain.utils.optionFilter
import com.arkhamcompanion.domain.utils.orEmpty
import com.arkhamcompanion.domain.utils.orZero
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap

class DeckOptionsValidator(
    private val frontInvestigator: CardDetails,
    private val backInvestigator: CardDetails,
    private val allDeckOptions: List<DeckOption>,
    private val selections: Selections,
    private val isExtraSlots: Boolean,
    private val logMessage: (String) -> Unit
) : DeckSlotValidator {
    private val cards = mutableListOf<CardListItem>()
    private val signatures = mutableListOf<CardListItem>()
    private val forbidden = mutableMapOf<String, CardListItem>()

    private val quantities = mutableMapOf<String, Int>()
    private val signatureQuantities = mutableMapOf<String, Int>()

    private val config: CardpoolFilter
    private val deckOptions: List<DeckOption>

    private val playerCardFilter: ((CardListItem) -> Boolean)?

    init {
        config = configure(isExtraSlots)

        deckOptions = if (isExtraSlots) config.sideDeckOptions else config.deckOptions

        playerCardFilter = investigatorCardFilter(config, logMessage)
    }

    private fun configure(isExtraSlots: Boolean): CardpoolFilter {
        return CardpoolFilter(
            deckOptions = allDeckOptions + DeckOption(
                trait = persistentListOf("covenant"),
                limit = 1,
                virtual = true,
                error = "You cannot have more than one Covenant in your deck.",
            ),
            requiredCardCodes = backInvestigator.deckRequirements?.card?.flatten().orEmpty().toSet(),
            sideDeckOptions = backInvestigator.sideDeckOptions.orEmpty(),
            sideDeckRequiredCardCodes = backInvestigator.sideDeckRequirements?.card?.flatten().orEmpty().toSet(),
            investigatorConfig = InvestigatorAccessConfig(
                investigatorId = frontInvestigator.alternateOfCode
                    ?: frontInvestigator.duplicateOfCode
                    ?: frontInvestigator.code,
                alternateFrontCode = if (frontInvestigator.alternateOfCode != null) frontInvestigator.code else null,
                investigatorName = frontInvestigator.name,
                investigatorFaction = if (backInvestigator.faction2 != null) Faction.Dual else backInvestigator.faction,
                investigatorTraits = frontInvestigator.realTraits,
                selections = selections
            ),
            isActualCustomizations = true,
            additionalDeckOptions = allDeckOptions - backInvestigator.deckOptions.orEmpty(),
            target = if (isExtraSlots) CardpoolTarget.ExtraSlots else CardpoolTarget.Slots,
        )
    }

    override fun add(card: CardListItem, quantity: Int) {
        val isCardAllowed = playerCardFilter?.invoke(card) == true

        when {
            card.subType != null && !isCardAllowed -> {
                forbidden[card.code] = card
            }

            card.subType == null && !isCardAllowed -> {
                forbidden[card.code] = card
            }

            card.xp.orZero() > 5 -> {
                forbidden[card.code] = card
            }

            isForbiddenByTrait(card) -> {
                forbidden[card.code] = card
            }

            // Campaign and investigator cards are not checked against regular deck options.
            card.xp == null -> {
                signatures += card
                signatureQuantities[card.code] = quantity
            }

            else -> {
                cards += card
                quantities[card.code] = quantity
            }
        }
    }

    private fun isForbiddenByTrait(card: CardListItem): Boolean {
        return card.realText?.contains("Forbidden.") == true
    }

    override fun validate(): List<DeckValidationError> {
        return buildList {
            addAll(validateAtLeast())
            addAll(validateVirtualLimit())
            addAll(validateLimit())

            if (forbidden.isNotEmpty()) {
                add(
                    DeckValidationError.Forbidden(
                        details = forbidden.values.map { card ->
                            DeckValidationError.Forbidden.Detail(
                                code = card.code,
                                realName = card.name,
                                target = if (isExtraSlots) CardpoolTarget.ExtraSlots else CardpoolTarget.Slots,
                            )
                        }.toImmutableList(),
                    )
                )
            }
        }
    }

    private fun validateAtLeast(): List<DeckValidationError> {
        val allCards = cards + signatures
        val allQuantities = quantities + signatureQuantities

        return deckOptions.mapNotNull { option ->
            val atLeast = option.atLeast ?: return@mapNotNull null

            val min = atLeast.min
            val factionCount = atLeast.factions
            val traitCount = atLeast.traits
            val typeCount = atLeast.types

            val clustered = mutableMapOf<String, Int>()

            when {
                factionCount != null -> {
                    allCards.forEach { card ->
                        val quantity = allQuantities[card.code].orZero()

                        listOfNotNull(
                            card.faction.name.lowercase(),
                            card.faction2?.name?.lowercase(),
                            card.faction3?.name?.lowercase(),
                        ).forEach { faction ->
                            clustered[faction] = clustered[faction].orZero() + quantity
                        }
                    }
                }

                typeCount != null -> {
                    allCards.forEach { card ->
                        val type = card.type.code

                        // Ruling: On the Mend does not count towards
                        // skill requirements like Ancestral Knowledge.
                        if (card.code != ON_THE_MEND) {
                            clustered[type] = clustered[type].orZero() + allQuantities[card.code].orZero()
                        }
                    }
                }

                traitCount != null -> {
                    allCards.forEach { card ->
                        val quantity = allQuantities[card.code].orZero()

                        card.realTraits.forEach { trait ->
                            clustered[trait] = clustered[trait].orZero() + quantity
                        }
                    }
                }
            }

            val targetOption = option.faction.takeIf { it.isNotEmpty() }?.map { it.name.lowercase() }
                ?: option.type.takeIf { it.isNotEmpty() }?.map { it.code }
                ?: option.trait.map { it.lowercase() }

            val targetCount = factionCount
                ?: typeCount
                ?: traitCount

            val matches = clustered.filter { (key, value) ->
                key in targetOption && value >= min
            }

            var actual = matches.size
            var required = targetCount

            if (required == 1 && targetOption.isNotEmpty()) {
                required = min

                actual = targetOption.maxOfOrNull { value ->
                    clustered[value].orZero()
                }.orZero()
            }

            if (matches.size >= targetCount.orZero()) return@mapNotNull null

            DeckValidationError.InvalidDeckOption(
                count = "($actual / $required)",
                error = option.error ?: "Atleast constraint violated.",
                minimum = DeckCompositionMinimum(
                    property = when {
                        factionCount != null -> DeckCompositionMinimum.Property.FACTION
                        typeCount != null -> DeckCompositionMinimum.Property.TYPE
                        else -> DeckCompositionMinimum.Property.TRAIT
                    },
                    count = min,
                    groups = targetCount.orZero(),
                    counts = targetOption.associateWith { clustered[it].orZero() }.toImmutableMap(),
                ),
            )
        }
    }

    /**
     * Virtual options impose independent limits and do not participate
     * in regular deck-option matching.
     */
    private fun validateVirtualLimit(): List<DeckValidationError> {
        return deckOptions.mapNotNull { option ->
            if (!option.virtual || option.atLeast != null) return@mapNotNull null

            val filter = optionFilter(
                option,
                config.investigatorConfig.selections,
                config.isActualCustomizations,
                logMessage
            ) ?: return@mapNotNull null

            val matchCount = cards
                .filter(filter)
                .sumOf { card -> quantities[card.code].orZero() }

            val limit = option.limit ?: return@mapNotNull null

            if (matchCount <= limit) return@mapNotNull null

            DeckValidationError.InvalidDeckOption(
                count = "($matchCount / $limit)",
                error = option.error.orEmpty()
            )
        }
    }

    private fun validateLimit(): List<DeckValidationError> {
        val (_, overflowByOption) = mapCardsToDeckOptions(
            cards = cards,
            quantities = quantities,
            deckOptions = deckOptions,
            selections = selections,
            logMessage = logMessage
        )

        return deckOptions.mapIndexedNotNull { index, option ->
            val limit = option.limit ?: return@mapIndexedNotNull null
            val overflow = overflowByOption[index] ?: return@mapIndexedNotNull null

            val overflowCount = overflow.values.sum()

            DeckValidationError.InvalidDeckOption(
                error = option.error ?: "Too many off-class cards.",
                count = "(${limit + overflowCount} / $limit)",
            )
        }
    }
}