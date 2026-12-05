package com.arkhamcompanion.domain.utils

import com.arkhamcompanion.domain.model.cards.CardInvestigatorAccessFields
import com.arkhamcompanion.domain.model.cards.CardListItem
import com.arkhamcompanion.domain.model.cards.CustomizationChoice
import com.arkhamcompanion.domain.model.cards.CustomizationTextChange
import com.arkhamcompanion.domain.model.decks.Customization
import com.arkhamcompanion.domain.objects.CardSortOrder.sortBySlotOrder
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlin.math.roundToInt

fun CardInvestigatorAccessFields.countsTowardDeckSize(): Boolean =
    (encounterCode == null || xp != null) &&
            subType == null &&
            !permanent &&
            xp != null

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
                cost = it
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
        tags = tags.toImmutableSet(),
    )
}
