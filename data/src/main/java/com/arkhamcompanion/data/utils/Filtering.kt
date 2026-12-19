package com.arkhamcompanion.data.utils

import com.arkhamcompanion.data.local.cards.CardSearchResultEntity
import com.arkhamcompanion.data.mapper.db.toAccessFields
import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.model.cards.CardInvestigatorAccessFields
import com.arkhamcompanion.domain.model.cards.CardpoolFilter
import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import com.arkhamcompanion.domain.model.cards.InvestigatorAccessConfig
import com.arkhamcompanion.domain.utils.canInvestigatorTakeAll
import com.arkhamcompanion.domain.utils.investigatorCardFilter
import com.arkhamcompanion.domain.utils.orEmpty

internal fun List<CardSearchResultEntity>.filterInvestigatorsByCards(
    cards: Set<CardInvestigatorAccessFields>,
    logMessage: (String) -> Unit
): List<CardSearchResultEntity> {
    return this.filter {
        val investigator = it.front.toAccessFields()

        val cardpoolFilter = CardpoolFilter(
            deckOptions = investigator.deckOptions.orEmpty(),
            requiredCardCodes = investigator.deckRequirements?.card?.flatten().orEmpty().toSet(),
            sideDeckOptions = investigator.sideDeckOptions.orEmpty(),
            sideDeckRequiredCardCodes = investigator.sideDeckRequirements?.card?.flatten().orEmpty().toSet(),
            investigatorConfig = InvestigatorAccessConfig(
                investigatorId = investigator.alternateOfCode
                    ?: investigator.duplicateOfCode
                    ?: investigator.code,
                alternateFrontCode = if (investigator.alternateOfCode != null) investigator.code else null,
                investigatorName = investigator.name,
                investigatorFaction = investigator.faction,
                investigatorTraits = investigator.realTraits,
            ),
            target = CardpoolTarget.Both,
        )

        cards.canInvestigatorTakeAll(cardpoolFilter, logMessage)
    }
}

internal fun List<CardSearchResultEntity>.filterByInvestigatorAccess(
    cardpoolFilter: CardpoolFilter,
    logMessage: (String) -> Unit
): List<CardSearchResultEntity> {
    val filter = investigatorCardFilter(cardpoolFilter, logMessage)

    return filter {
        val fields = it.front.toAccessFields()

        val showInvestigator = if (cardpoolFilter.target == CardpoolTarget.Both) {
            fields.type == CardType.Investigator
        } else false

        showInvestigator || filter(fields)
    }
}