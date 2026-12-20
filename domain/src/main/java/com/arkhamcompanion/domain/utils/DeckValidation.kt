package com.arkhamcompanion.domain.utils

import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.CardDetails
import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import com.arkhamcompanion.domain.model.cards.DeckOption
import com.arkhamcompanion.domain.model.cards.DeckRequirements
import com.arkhamcompanion.domain.model.decks.DeckCardItem
import com.arkhamcompanion.domain.model.decks.DeckMeta
import com.arkhamcompanion.domain.model.decks.DeckSlots
import com.arkhamcompanion.domain.model.decks.DeckValidationError
import com.arkhamcompanion.domain.model.decks.ResolvedDeck
import com.arkhamcompanion.domain.model.decks.Selection
import com.arkhamcompanion.domain.model.decks.validators.DeckLimitsValidator
import com.arkhamcompanion.domain.model.decks.validators.DeckOptionsValidator
import com.arkhamcompanion.domain.model.decks.validators.DeckRequiredCardsValidator
import com.arkhamcompanion.domain.model.decks.validators.DeckSlotValidator
import com.arkhamcompanion.domain.model.decks.validators.SideDeckLimitsValidator
import com.arkhamcompanion.domain.utils.SpecialCardCodes.PARALLEL_JIM
import com.arkhamcompanion.domain.utils.SpecialCardCodes.RANDOM_BASIC_WEAKNESS
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList

fun validateDeck(
    deck: ResolvedDeck,
    slots: List<DeckCardItem>,
    extraSlots: List<DeckCardItem>,
    cardPoolPackCodes: List<String>,
    allDeckOptions: List<DeckOption>,
    logMessage: (String) -> Unit,
    target: CardpoolTarget = CardpoolTarget.Both,
): ImmutableList<DeckValidationError> {
    val investigatorFront = deck.deck.meta.alternateFrontCode?.let {
        deck.investigator.cardRelations.parallel?.details?.cardDetails
    } ?: deck.investigator.card.details.cardDetails

    val investigatorBack = deck.deck.meta.alternateBackCode?.let {
        deck.investigator.cardRelations.parallel?.details?.cardDetails
    } ?: deck.investigator.card.details.cardDetails

    // A static investigator is one that can not build decks. (Y'thian, Lost Homunculus)
    if (investigatorBack.type == CardType.Investigator && investigatorBack.deckOptions.orEmpty().isEmpty()) {
        return persistentListOf()
    }

    if (!validateInvestigator(deck.deck.meta, investigatorBack)) {
        return persistentListOf(DeckValidationError.InvalidInvestigator)
    }

    val errors: MutableList<DeckValidationError> = if (target == CardpoolTarget.ExtraSlots) {
        mutableListOf()
    } else {
        validateDeckSize(
            investigatorBack,
            deck.deck.meta,
            slots,
            deck.deck.ignoreDeckLimitSlots
        ).toMutableList()
    }

    errors.addAll(validateRewardCardLimit(slots))

    if (target != CardpoolTarget.ExtraSlots) {
        errors.addAll(
            validateSlots(
                deck,
                slots,
                investigatorFront,
                investigatorBack,
                investigatorBack.deckRequirements,
                logMessage,
                allDeckOptions,
            )
        )
    }

    if (target != CardpoolTarget.Slots && investigatorBack.sideDeckOptions.orEmpty().isNotEmpty()) {
        errors.addAll(
            validateExtraDeckSize(
                investigatorBack,
                deck.deck.meta,
                extraSlots
            )
        )

        errors.addAll(
            validateSlots(
                deck,
                extraSlots,
                investigatorFront,
                investigatorBack,
                investigatorBack.sideDeckRequirements,
                logMessage,
                isExtraSlots = true
            )
        )
    }

    if (deck.deck.meta.cardPool.isNotEmpty()) {
        errors.addAll(validateLimitedCardPool(cardPoolPackCodes, slots, extraSlots))
    }

    return errors.toImmutableList()
}

private fun validateInvestigator(
    deckMeta: DeckMeta,
    backInvestigator: CardDetails
): Boolean {
    if (
        backInvestigator.type != CardType.Investigator ||
        backInvestigator.deckOptions.orEmpty().isEmpty() ||
        backInvestigator.deckRequirements == null
    ) {
        return false
    }

    var valid = true

    backInvestigator.deckOptions!!.forEach { option ->
        when {
            option.deckSizeSelect.isNotEmpty() -> {
                valid = deckMeta.selections.containsKey("deck_size_selected")
            }

            option.factionSelect.isNotEmpty() -> {
                valid = deckMeta.selections.containsKey("faction_selected") ||
                        (deckMeta.selections.containsKey("faction_1") &&
                                deckMeta.selections.containsKey("faction_2"))
            }

            option.optionSelect.isNotEmpty() -> {
                val id = option.id ?: "option_selected"
                valid = deckMeta.selections.containsKey(id)
            }
        }

        if (!valid) return false
    }

    return true
}

private fun validateDeckSize(
    backInvestigator: CardDetails,
    deckMeta: DeckMeta,
    slots: List<DeckCardItem>,
    ignoreDeckLimitSlots: DeckSlots
): List<DeckValidationError> {
    var investigatorDeckSize = backInvestigator.deckRequirements?.size ?: 0

    // special case: deck size selection.
    deckMeta.selections["deck_size_selected"]?.let {
        investigatorDeckSize = (it as Selection.DeckSizeSelection).value
    }

    // special case: option selection.
    val optionSelect = backInvestigator.deckOptions.orEmpty().find {
        it.optionSelect.isNotEmpty()
    }
    val selectedOption = optionSelect?.optionSelect?.find {
        it.id == (deckMeta.selections["option_selected"] as? Selection.OptionSelection)?.value?.id
    }
    investigatorDeckSize += selectedOption?.size.orZero()

    var computedDeckSize = 0

    val adjustment = slots.fold(0) { acc, (card, quantity, _) ->
        if (quantity == 0) return@fold acc

        computedDeckSize += card.deckCount(quantity, ignoreDeckLimitSlots)

        acc + card.deckRequirements?.size.orZero() * quantity
    }

    val targetDeckSize = investigatorDeckSize + adjustment

    return when {
        computedDeckSize > targetDeckSize -> listOf(DeckValidationError.TooManyCards(
            target = CardpoolTarget.Slots,
            count = computedDeckSize,
            countRequired = targetDeckSize
        ))

        computedDeckSize < targetDeckSize -> listOf(DeckValidationError.TooFewCards(
            target = CardpoolTarget.Slots,
            count = computedDeckSize,
            countRequired = targetDeckSize
        ))

        else -> emptyList()
    }
}

private fun validateRewardCardLimit(slots: List<DeckCardItem>): List<DeckValidationError> {
    val limit = 1
    val count = slots.fold(0) { total, (card, quantity, _) ->
        if (quantity <= 0) return@fold total

        if (card.permanent && card.isRewardCard()) {
            total + quantity
        } else {
            total
        }
    }

    return if (count > limit) {
        listOf(
            DeckValidationError.InvalidDeckOption(
                count = "($count / $limit)",
                error = "A deck cannot include more than one reward card with the permanent keyword.",
            )
        )
    } else emptyList()
}

private fun validateExtraDeckSize(
    backInvestigator: CardDetails,
    deckMeta: DeckMeta,
    slots: List<DeckCardItem>,
    ignoreDeckLimitSlots: DeckSlots = persistentMapOf()
): List<DeckValidationError> {
    val hasSideDeckSizeOption = backInvestigator.sideDeckOptions.orEmpty().any { it.deckSizeSelect.isNotEmpty() }

    val targetDeckSize = if (hasSideDeckSizeOption && deckMeta.selections.containsKey("deck_size_selected")) {
        (deckMeta.selections["deck_size_selected"] as? Selection.DeckSizeSelection)?.value.orZero()
    } else {
        backInvestigator.sideDeckRequirements?.size.orZero()
    }

    val computedDeckSize = slots.fold(0) { acc, (card, quantity, _) ->
        acc + card.deckCount(quantity, ignoreDeckLimitSlots)
    }

    return when {
        computedDeckSize > targetDeckSize -> listOf(DeckValidationError.TooManyCards(
            target = CardpoolTarget.ExtraSlots,
            count = computedDeckSize,
            countRequired = targetDeckSize
        ))

        computedDeckSize < targetDeckSize -> listOf(DeckValidationError.TooFewCards(
            target = CardpoolTarget.ExtraSlots,
            count = computedDeckSize,
            countRequired = targetDeckSize
        ))

        else -> emptyList()
    }
}

private fun validateLimitedCardPool(
    packCodes: List<String>,
    slots: List<DeckCardItem>,
    extraSlots: List<DeckCardItem>,
): List<DeckValidationError> {
    val cardPoolFilter = filterCardPool(packCodes.toSet()) ?: return emptyList()

    val limitedPoolViolation: List<CardListItem> = (slots + extraSlots).map { it.card }
        .filter { card -> !cardPoolFilter(card) }

    return if (limitedPoolViolation.isNotEmpty()) {
        listOf(
            DeckValidationError.CardNotInLimitedPool(
                limitedPoolViolation.map {
                    DeckValidationError.CardNotInLimitedPool.Detail(
                        code = it.code,
                        realName = it.name,
                        xp = it.xp.orZero()
                    )
                }.toImmutableList()
            )
        )
    } else emptyList()
}

private fun filterCardPool(packCodes: Set<String>): Filter<CardListItem>? {
    if (packCodes.isEmpty()) return null

    return or(
        //Rewards not limited by card pool
        { card -> card.isRewardCard() },
        //Story cards not limited by card pool
        { card -> card.encounterCode != null && card.xp == null && card.faction != Faction.Mythos },
        //Don't count signatures and weaknesses to card pool
        { card -> card.subType != null || card.xp == null },
        { card -> card.packCode in packCodes || card.reprintPackCode in packCodes }
    )
}

private fun validateSlots(
    deck: ResolvedDeck,
    slots: List<DeckCardItem>,
    frontInvestigator: CardDetails,
    backInvestigator: CardDetails,
    deckRequirements: DeckRequirements?,
    logMessage: (String) -> Unit,
    allDeckOptions: List<DeckOption> = emptyList(),
    isExtraSlots: Boolean = false,
): List<DeckValidationError> {
    val validators = buildList {
        if (!isExtraSlots) {
            add(
                DeckLimitsValidator(
                    deck.deck.ignoreDeckLimitSlots,
                    deck.deck.slots,
                    deck.deck.meta
                )
            )
        } else {
            add(
                SideDeckLimitsValidator(
                    limitOverride = PARALLEL_JIM.takeIf { backInvestigator.code == it }?.let { 1 }
                )
            )
        }

        deckRequirements?.let {
            add(
                DeckRequiredCardsValidator(
                    frontInvestigator,
                    backInvestigator,
                    it,
                    deck.deck.meta
                )
            )
        }

        add(
            DeckOptionsValidator(
                frontInvestigator = frontInvestigator,
                backInvestigator = backInvestigator,
                allDeckOptions = allDeckOptions,
                selections = deck.deck.meta.selections,
                isExtraSlots = isExtraSlots,
                logMessage = logMessage
            )
        )
    }

    slots.forEach { (card, quantity, _) ->
        val isStoryAsset =
            card.encounterCode != null && card.faction != Faction.Mythos && !card.isRewardCard()

        if (isStoryAsset || quantity == 0) {
            return@forEach
        }

        validators.forEach { validator ->
            validator.add(card, quantity)
        }
    }

    return validators.flatMap(DeckSlotValidator::validate)
}
