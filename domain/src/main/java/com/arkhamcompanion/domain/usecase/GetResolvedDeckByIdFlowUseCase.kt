package com.arkhamcompanion.domain.usecase

import com.arkhamcompanion.domain.model.cards.CardDetailsWithRelations
import com.arkhamcompanion.domain.model.cards.FullFanMadeCard
import com.arkhamcompanion.domain.model.decks.DeckDetails
import com.arkhamcompanion.domain.model.decks.ResolvedDeck
import com.arkhamcompanion.domain.repository.AnalyticsRepository
import com.arkhamcompanion.domain.repository.CardsRepository
import com.arkhamcompanion.domain.repository.DecksRepository
import com.arkhamcompanion.domain.utils.toCardWithRelations
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

class GetResolvedDeckByIdFlowUseCase(
    private val decksRepository: DecksRepository,
    private val cardsRepository: CardsRepository,
    private val analyticsRepository: AnalyticsRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(deckId: String) = decksRepository.getDeckDetails(deckId).flatMapLatest { deck ->
        flow {
            val investigatorCode = deck.meta.transformInto ?: deck.investigatorCode

            val investigator = resolveInvestigator(
                investigatorCode = investigatorCode,
                parallelCode = deck.meta.alternateFrontCode ?: deck.meta.alternateBackCode,
                fanmadeContent = deck.meta.fanmadeContent,
                tabooId = deck.tabooId
            )

            if (investigator == null) {
                analyticsRepository.logError(
                    IllegalStateException("Investigator (id: $investigatorCode) not found")
                )

                return@flow
            }

            val cardCodes = collectCardCodes(deck)

            val cards = cardsRepository.getDeckCardsByCodes(cardCodes.toList(), deck.tabooId)

            emit(
                ResolvedDeck(
                    deck = deck,
                    investigator = investigator,
                    cards = cards.associateBy { it.code }.toImmutableMap(),
                )
            )
        }
    }

    private suspend fun resolveInvestigator(
        investigatorCode: String,
        parallelCode: String?,
        fanmadeContent: Map<String, FullFanMadeCard>,
        tabooId: Int?
    ): CardDetailsWithRelations? {
        val fanmadeInvestigator = fanmadeContent[investigatorCode]

        if (fanmadeInvestigator != null) {
            val parallelInvestigator = parallelCode?.let(fanmadeContent::get)

            return fanmadeInvestigator.toCardWithRelations(
                parallelInvestigator = parallelInvestigator,
                findCardByCode = fanmadeContent::get
            )
        }

        return cardsRepository.getCardWithRelationsByCodeFlow(
            investigatorCode,
            tabooId
        ).firstOrNull()
    }

    private fun collectCardCodes(deck: DeckDetails): Set<String> =
        buildSet {
            addAll(deck.exiledCards.keys)
            addAll(deck.ignoreDeckLimitSlots.keys)
            addAll(deck.sideSlots.keys)
            addAll(deck.slots.keys)
            addAll(deck.meta.extraDeck.keys)

            removeAll(deck.meta.fanmadeContent.keys)
        }
}