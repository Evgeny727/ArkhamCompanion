package com.arkhamcompanion.domain.model.decks.validators

import com.arkhamcompanion.domain.enums.CardSubType
import com.arkhamcompanion.domain.model.cards.CardDetails
import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.cards.DeckRequirements
import com.arkhamcompanion.domain.model.decks.DeckMeta
import com.arkhamcompanion.domain.model.decks.DeckValidationError
import com.arkhamcompanion.domain.model.decks.Selection
import com.arkhamcompanion.domain.utils.SpecialCardCodes.BURDEN_OF_DESTINY
import com.arkhamcompanion.domain.utils.SpecialCardCodes.DIRECTIVES
import com.arkhamcompanion.domain.utils.SpecialCardCodes.DISCIPLINES
import com.arkhamcompanion.domain.utils.SpecialCardCodes.OCCULT_EVIDENCE
import com.arkhamcompanion.domain.utils.SpecialCardCodes.ON_THE_MEND
import com.arkhamcompanion.domain.utils.SpecialCardCodes.PARALLEL_ROLAND
import com.arkhamcompanion.domain.utils.SpecialCardCodes.PARALLEL_WENDY
import com.arkhamcompanion.domain.utils.SpecialCardCodes.RANDOM_BASIC_WEAKNESS
import com.arkhamcompanion.domain.utils.SpecialCardCodes.TIDAL_MEMENTO
import com.arkhamcompanion.domain.utils.isRewardCard
import com.arkhamcompanion.domain.utils.orEmpty
import com.arkhamcompanion.domain.utils.orZero
import kotlinx.collections.immutable.toImmutableList

class DeckRequiredCardsValidator(
    private val frontInvestigator: CardDetails,
    private val backInvestigator: CardDetails,
    private val deckRequirements: DeckRequirements,
    deckMeta: DeckMeta
) : DeckSlotValidator {
    private val cards = mutableMapOf<String, CardListItem>()
    private val quantities = mutableMapOf<String, Int>()

    private val selectedDeckSize: Int? = run {
        val hasDeckSizeSelect = backInvestigator
            .deckOptions
            .orEmpty()
            .any { it.deckSizeSelect.isNotEmpty() }

        if (!hasDeckSizeSelect) {
            return@run null
        }

        (deckMeta.selections["deck_size_selected"] as? Selection.DeckSizeSelection)?.value
    }

    override fun add(card: CardListItem, quantity: Int) {
        if (card.xp == null) {
            //Resolve card code to original card
            val resolvedCode = card.duplicateOfCode ?: card.code

            cards[resolvedCode] = card
            quantities[resolvedCode] = quantity
        }
    }

    override fun validate(): List<DeckValidationError> {
        val errors = buildList {
            addAll(validateCardRequirements())
            validateRandomRequirements()?.let { add(it) }
            validateParallelFront()?.let { add(it) }
        }

        return if (errors.isNotEmpty()) {
            listOf(
                DeckValidationError.DeckRequirementsNotMet(
                    details = errors.toImmutableList()
                )
            )
        } else emptyList()
    }

    private fun validateCardRequirements(): List<DeckValidationError.DeckRequirementsNotMet.Detail> {
        val requiredCodes = deckRequirements.card.firstOrNull().orEmpty()
        if (requiredCodes.isEmpty()) return emptyList()

        val requirementCounts = MutableList(requiredCodes.size) { 0 }

        deckRequirements.card.forEach { codes ->
            codes.forEachIndexed { index, code ->
                val quantity = quantities[code].orZero()
                val requirementIndex = index.coerceAtMost(requiredCodes.lastIndex)

                requirementCounts[requirementIndex] += quantity
            }
        }

        return requirementCounts.mapIndexedNotNull { index, quantity ->
            val code = requiredCodes.getOrNull(index) ?: return@mapIndexedNotNull null
            var requiredCount = cards[code]?.deckLimit?.takeIf { it != 0 } ?: 1

            var exact = false

            when {
                selectedDeckSize != null && code == OCCULT_EVIDENCE -> {
                    requiredCount = (selectedDeckSize - 20) / 10
                    exact = true
                }

                code == BURDEN_OF_DESTINY -> {
                    exact = true

                    requiredCount = maxOf(
                        1,
                        cards.values.count { card ->
                            card.code in DISCIPLINES && quantities[card.code].orZero() > 0
                        }
                    )
                }

                code == ON_THE_MEND -> {
                    exact = true

                    requiredCount = maxOf(1, quantities[code].orZero())
                }
            }

            val matches = if (exact) {
                quantity == requiredCount
            } else {
                quantity >= requiredCount
            }

            if (matches) {
                null
            } else {
                DeckValidationError.DeckRequirementsNotMet.Detail(
                    code = code,
                    quantity = quantity,
                    required = requiredCount,
                )
            }
        }
    }

    /** TODO: the rbw check is currently hardcoded as it is the only random requirement
    * and the json data structure does not allow us to sufficiently handle edge cases such as
    * "The Bell Tolls", which is a "weakness" that counts as a "basicweakness". */
    private fun validateRandomRequirements(): DeckValidationError.DeckRequirementsNotMet.Detail? {
        if (deckRequirements.random.isEmpty()) return null

        val hasRandomBasicWeakness = cards.values.any { card ->
            card.subType == CardSubType.BasicWeakness ||
                (
                    card.subType == CardSubType.Weakness &&
                    (card.encounterCode == null || card.isRewardCard()) &&
                    card.restrictions?.investigator.orEmpty().isEmpty()
                )
        }

        if (hasRandomBasicWeakness) return null

        return DeckValidationError.DeckRequirementsNotMet.Detail(
            code = RANDOM_BASIC_WEAKNESS,
            quantity = 0,
            required = 1,
        )
    }

    private fun validateParallelFront(): DeckValidationError.DeckRequirementsNotMet.Detail? =
        when (frontInvestigator.code) {
            PARALLEL_WENDY if TIDAL_MEMENTO !in cards -> {
                DeckValidationError.DeckRequirementsNotMet.Detail(
                    code = TIDAL_MEMENTO,
                    quantity = 0,
                    required = 1,
                )
            }

            PARALLEL_ROLAND -> {
                val directiveQuantities = cards.values
                    .filter { it.code in DIRECTIVES }
                    .sumOf { card -> quantities[card.code] ?: 0 }

                if (directiveQuantities != 3) {
                    DeckValidationError.DeckRequirementsNotMet.Detail(
                        code = DIRECTIVES.first(),
                        quantity = directiveQuantities,
                        required = 3,
                    )
                } else null
            }

            else -> null
        }
}