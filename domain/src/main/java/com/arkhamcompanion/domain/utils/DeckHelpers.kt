package com.arkhamcompanion.domain.utils

import com.arkhamcompanion.domain.model.cards.CardDetails
import com.arkhamcompanion.domain.model.cards.CardDetailsWithRelations
import com.arkhamcompanion.domain.model.cards.CardInvestigatorAccessFields
import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.cards.CustomizationChoice
import com.arkhamcompanion.domain.model.cards.CustomizationTextChange
import com.arkhamcompanion.domain.model.decks.Customization
import com.arkhamcompanion.domain.model.decks.CustomizationChoiceValue
import com.arkhamcompanion.domain.model.decks.CustomizationUpgrade
import com.arkhamcompanion.domain.model.decks.DeckSlots
import com.arkhamcompanion.domain.objects.CardSortOrder.sortBySlotOrder
import com.arkhamcompanion.domain.objects.CardTextParser
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlin.math.roundToInt

private fun CardInvestigatorAccessFields.countsTowardDeckSize(): Boolean =
    (encounterCode == null || isRewardCard()) &&
            subType == null &&
            !permanent &&
            xp != null

fun CardInvestigatorAccessFields.isRewardCard(): Boolean =
    encounterCode != null && xp != null

fun CardInvestigatorAccessFields.deckCount(quantity: Int, ignoreDeckLimitSlots: DeckSlots): Int {
    val invertedQuantity = maxOf(
        0,
        minOf(quantity, ignoreDeckLimitSlots[code] ?: 0),
    )

    return if (countsTowardDeckSize()) {
        maxOf(quantity - invertedQuantity, 0)
    } else {
        invertedQuantity
    }
}

private data class Insert(
    val edit: String,
    val position: Int,
    val index: Int,
)

fun CardListItem.applyCustomizations(customizations: List<Customization>): CardListItem {
    if (
        customizationOptions == null ||
        realCustomizationText == null ||
        realCustomizationChange == null
    ) return this

    var xpValue = 0

    var deckLimit = deckLimit ?: 0
    var realSlot = realSlot
    var realTraits = realTraits
    var cost = cost
    val tags: MutableSet<String> = tags.toMutableSet()

    val lines: MutableList<String> = (realText?.split("\n") ?: emptyList()).toMutableList()
    val toInsert: MutableList<Insert> = mutableListOf()

    customizations.forEach{ (index, xp, choiceValue) ->
        val option = customizationOptions.getOrNull(index) ?: return@forEach

        xpValue += xp

        if (xp >= option.xp) {
            option.deckLimit?.let {
                deckLimit = it
            }

            option.realSlot?.let {
                realSlot = it
            }

            option.realTraits?.let { traits ->
                realTraits = traits.split(".").map { it.trim().lowercase() }.toSet()
            }

            option.cost?.let {
                cost = cost.orZero() + it
            }

            tags += option.tags

            option.choice?.let { choice ->
                when (choice) {
                    CustomizationChoice.RemoveSlot -> {
                        val slotIndexToRemove = choiceValue?.toIntOrNull()

                        slotIndexToRemove?.let { index ->
                            realSlot = realSlot.orEmpty()
                                .split(".")
                                .filterIndexed { i, _ -> i != index }
                                .joinToString(". ") { it.trim() }
                        }
                    }

                    else -> Unit
                }
            }

            val edit = realCustomizationChange.getOrNull(index) ?: return@forEach

            if (option.textChange == CustomizationTextChange.Append) {
                lines.add(edit)
            }

            if (option.textChange == CustomizationTextChange.Replace) {
                val position = option.position ?: 0
                if (position in lines.indices) {
                    lines[position] = edit
                }
            }

            if (option.textChange == CustomizationTextChange.Insert) {
                toInsert.add(
                    Insert(
                        edit = edit,
                        position = option.position ?: 0,
                        index = index,
                    )
                )
            }
        }
    }

    toInsert.sortWith(
        compareByDescending<Insert> { it.position }
            .thenByDescending { it.index }
    )

    toInsert.forEach { (edit, position) ->
        val insertIndex = (position + 1).coerceIn(0, lines.size)
        lines.add(insertIndex, edit)
    }

    return copy(
        xp = (xpValue / 2.0).roundToInt().coerceIn(0..5),
        deckLimit = deckLimit,
        realSlot = realSlot,
        slotNumber = sortBySlotOrder(realSlot, permanent, type.code),
        realTraits = realTraits,
        realText = lines.joinToString("\n"),
        cost = cost,
        realCost = cost.realCardCost(type.code, permanent),
        tags = tags.toImmutableSet(),
    )
}

fun CardDetails.getSelectedCardCodes(
    customizations: List<Customization>
): List<String> {
    return customizations.flatMap { (index, _, choiceValue) ->
        val option = customizationOptions?.getOrNull(index)

        if (option?.choice == CustomizationChoice.ChooseCard) {
            choiceValue.orEmpty()
                .split("^")
                .filter(String::isNotBlank)
        } else {
            emptyList()
        }
    }.distinct()
}

fun CardDetailsWithRelations.applyCustomizations(
    customizations: List<Customization>,
    cardNamesByCode: Map<String, String>
): CardDetailsWithRelations =
    copy(
        card = card.copy(
            details = card.details.copy(
                cardDetails = card.details.cardDetails.applyCustomizations(customizations, cardNamesByCode)
            )
        )
    )

private fun CardDetails.applyCustomizations(
    customizations: List<Customization>,
    cardNamesByCode: Map<String, String>
): CardDetails {
    if (
        customizationOptions == null ||
        realCustomizationText == null ||
        realCustomizationChange == null ||
        customizationChange == null
    ) return this

    var xpValue = 0

    var health = health
    var sanity = sanity
    var deckLimit = deckLimit ?: 0
    var realSlot = realSlot
    var realTraits = realTraits
    var isTraitsChanged = false
    var cost = cost
    val customizationUpgrades = mutableListOf<CustomizationUpgrade>()

    val lines = (realText?.split("\n") ?: emptyList()).toMutableList()
    var displayLines = (parsedText?.text?.split("\n") ?: emptyList()).toMutableList()
    val toInsert: MutableList<Insert> = mutableListOf()
    val displayToInsert: MutableList<Insert> = mutableListOf()

    val displayCustomizationChange = if (customizationChange.size != realCustomizationChange.size) {
        realCustomizationChange
    } else {
        customizationChange
    }

    if (lines.size != displayLines.size) {
        displayLines = lines
    }

    val customizationsByIndex = customizations.associateBy { it.index }

    customizationOptions.forEachIndexed { index, option ->
        val customization = customizationsByIndex[index]

        if (customization == null) {
            customizationUpgrades.add(CustomizationUpgrade(xp = 0, maxXp = option.xp))

            return@forEachIndexed
        }

        val (index, xp, choiceValue) = customization

        xpValue += xp

        if (xp >= option.xp) {
            option.health?.let {
                health = health.orZero() + it
            }

            option.sanity?.let {
                sanity = sanity.orZero() + it
            }

            option.deckLimit?.let {
                deckLimit = it
            }

            option.realSlot?.let {
                realSlot = it
            }

            option.realTraits?.let { traits ->
                realTraits = traits.split(".").map { it.trim().lowercase() }.toSet()
                isTraitsChanged = true
            }

            option.cost?.let {
                cost = cost.orZero() + it
            }

            var edit = realCustomizationChange.getOrNull(index) ?: return@forEachIndexed
            var displayEdit = displayCustomizationChange.getOrNull(index) ?: return@forEachIndexed

            option.choice.let { choice ->
                when (choice) {
                    null -> customizationUpgrades.add(CustomizationUpgrade(xp = xp, maxXp = option.xp))

                    CustomizationChoice.RemoveSlot -> {
                        val slotIndexToRemove = choiceValue?.toIntOrNull()

                        slotIndexToRemove?.let { index ->
                            val slots = realSlot.orEmpty().split(".")
                            val removedSlot = slots.getOrNull(index) ?: return@let

                            realSlot = slots.filterIndexed { i, _ -> i != index }
                                .joinToString(". ") { it.trim() }

                            customizationUpgrades.add(
                                CustomizationUpgrade(
                                    xp = xp,
                                    maxXp = option.xp,
                                    choiceValue = CustomizationChoiceValue.RemovedSlot(
                                        removedSlot.lowercase().trim()
                                    ),
                                )
                            )
                        }
                    }

                    CustomizationChoice.ChooseCard -> {
                        val cardNames = choiceValue
                            ?.split("^")
                            ?.mapNotNull { code ->
                                if (code.isEmpty()) return@mapNotNull null

                                cardNamesByCode[code]
                            }

                        val cards = cardNames
                            ?.joinToString(", ") { "<u>$it</u>" }
                            .orEmpty()

                        edit = "$edit $cards"
                        displayEdit = "$displayEdit $cards"

                        customizationUpgrades.add(
                            CustomizationUpgrade(
                                xp = xp,
                                maxXp = option.xp,
                                choiceValue = CustomizationChoiceValue.ChosenCards(
                                    cardNames.orEmpty().toImmutableList()
                                ),
                                choiceQuantity = option.quantity
                            )
                        )
                    }

                    CustomizationChoice.ChooseTrait -> {
                        val traitCodes = choiceValue
                            ?.split("^")
                            ?.mapNotNull { trait ->
                                if (trait.isEmpty()) return@mapNotNull null

                                trait
                            }.orEmpty()

                        if (traitCodes.isNotEmpty()) {
                            val traits = traitCodes.joinToString(separator = ", ", prefix = "[", postfix = "](/translation)")

                            edit = edit.replace("_____", traits)
                            displayEdit = displayEdit.replace("_____", traits)

                            customizationUpgrades.add(
                                CustomizationUpgrade(
                                    xp = xp,
                                    maxXp = option.xp,
                                    choiceValue = CustomizationChoiceValue.ChosenTraits(
                                        traitCodes.toImmutableList()
                                    ),
                                    choiceQuantity = option.quantity
                                )
                            )
                        }
                    }

                    CustomizationChoice.ChooseSkill -> {
                        val skill = choiceValue.orEmpty()

                        if (skill.isNotEmpty()) {
                            val formatted = "[$skill]"
                            edit = edit.replace("_____", formatted)
                            displayEdit = displayEdit.replace("_____", formatted)

                            customizationUpgrades.add(
                                CustomizationUpgrade(
                                    xp = xp,
                                    maxXp = option.xp,
                                    choiceValue = CustomizationChoiceValue.ChosenSkill(skill),
                                )
                            )
                        }
                    }
                }
            }

            if (option.textChange == CustomizationTextChange.Append) {
                lines.add(edit)
                displayLines.add(displayEdit)
            }

            if (option.textChange == CustomizationTextChange.Replace) {
                val position = option.position ?: 0

                if (position in lines.indices) {
                    lines[position] = edit
                }

                if (position in displayLines.indices) {
                    displayLines[position] = displayEdit
                }
            }

            if (option.textChange == CustomizationTextChange.Insert) {
                toInsert.add(
                    Insert(
                        edit = edit,
                        position = option.position ?: 0,
                        index = index,
                    )
                )

                displayToInsert.add(
                    Insert(
                        edit = displayEdit,
                        position = option.position ?: 0,
                        index = index,
                    )
                )
            }
        } else {
            customizationUpgrades.add(CustomizationUpgrade(xp = xp, maxXp = option.xp))
        }
    }

    toInsert.sortWith(
        compareByDescending<Insert> { it.position }
            .thenByDescending { it.index }
    )
    displayToInsert.sortWith(
        compareByDescending<Insert> { it.position }
            .thenByDescending { it.index }
    )

    toInsert.forEach { (edit, position) ->
        val insertIndex = (position + 1).coerceIn(0, lines.size)
        lines.add(insertIndex, edit)
    }
    displayToInsert.forEach { (edit, position) ->
        val insertIndex = (position + 1).coerceIn(0, displayLines.size)
        displayLines.add(insertIndex, edit)
    }

    val newCustomizationText = parsedCustomizationText?.text?.split("\n").orEmpty()
        .mapIndexed { index, it ->
            val upgrade = customizationUpgrades.getOrNull(index) ?: return@mapIndexed it

            it.drop(upgrade.maxXp).trim()
        }.joinToString("<p>")

    return copy(
        xp = (xpValue / 2.0).roundToInt().coerceIn(0..5),
        health = health,
        sanity = sanity,
        deckLimit = deckLimit,
        realSlot = realSlot,
        realTraits = realTraits,
        traits = if (isTraitsChanged) null else traits,
        realText = lines.joinToString("\n"),
        realCost = cost.realCardCost(type.code, permanent),
        parsedText = displayLines.joinToString("\n").let { CardTextParser.parse(it) },
        cost = cost,
        customizationUpgrades = customizationUpgrades.toImmutableList(),
        parsedCustomizationText = if (customizationUpgrades.isNotEmpty()) {
            CardTextParser.parse(newCustomizationText)
        } else parsedCustomizationText
    )
}
