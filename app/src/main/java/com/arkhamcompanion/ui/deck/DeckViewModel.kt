package com.arkhamcompanion.ui.deck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.CardDetailsWithRelations
import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import com.arkhamcompanion.domain.model.cards.DeckOption
import com.arkhamcompanion.domain.model.cards.FullFanMadeCard
import com.arkhamcompanion.domain.model.cards.uuidOrCode
import com.arkhamcompanion.domain.model.decks.AttachmentInfo
import com.arkhamcompanion.domain.model.decks.AttachmentSlots
import com.arkhamcompanion.domain.model.decks.DeckCardItem
import com.arkhamcompanion.domain.model.decks.DeckValidationError
import com.arkhamcompanion.domain.model.decks.LimitedSlotOccupation
import com.arkhamcompanion.domain.model.decks.ResolvedDeck
import com.arkhamcompanion.domain.model.decks.ResolvedEnvironment
import com.arkhamcompanion.domain.model.decks.Selection
import com.arkhamcompanion.domain.model.settings.ArkhamCollection
import com.arkhamcompanion.domain.repository.AnalyticsRepository
import com.arkhamcompanion.domain.repository.CardsRepository
import com.arkhamcompanion.domain.repository.DEFAULT_PLAYER_SORT_ORDER
import com.arkhamcompanion.domain.repository.MetaRepository
import com.arkhamcompanion.domain.repository.UserPreferencesRepository
import com.arkhamcompanion.domain.usecase.GetDeckbuildingPacksFlowUseCase
import com.arkhamcompanion.domain.usecase.GetResolvedDeckByIdFlowUseCase
import com.arkhamcompanion.domain.utils.EnvironmentClassifier
import com.arkhamcompanion.domain.utils.applyCustomizations
import com.arkhamcompanion.domain.utils.deckCount
import com.arkhamcompanion.domain.utils.getSelectedCardCodes
import com.arkhamcompanion.domain.utils.mapCardsToDeckOptions
import com.arkhamcompanion.domain.utils.orEmpty
import com.arkhamcompanion.domain.utils.toCardListItem
import com.arkhamcompanion.domain.utils.toCardWithRelations
import com.arkhamcompanion.domain.utils.toListItem
import com.arkhamcompanion.domain.utils.validateDeck
import com.arkhamcompanion.domain.utils.withCategoryHeaders
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = DeckViewModel.Factory::class)
@OptIn(ExperimentalCoroutinesApi::class)
class DeckViewModel @AssistedInject constructor(
    @Assisted val deckId: String,
    getResolvedDeckByIdFlowUseCase: GetResolvedDeckByIdFlowUseCase,
    getDeckbuildingPacksFlowUseCase: GetDeckbuildingPacksFlowUseCase,
    private val metaRepository: MetaRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val cardsRepository: CardsRepository,
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    val resolvedDeck: StateFlow<ResolvedDeck?> = getResolvedDeckByIdFlowUseCase(deckId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _deckbuildingPacks = getDeckbuildingPacksFlowUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = persistentListOf()
    )

    private val _environmentClassifier = combine(
        _deckbuildingPacks,
        resolvedDeck
    ) { packs, deck -> packs + deck?.deck?.meta?.fanMadePacks.orEmpty() }.mapLatest { packs ->
        EnvironmentClassifier(packs)
    }.distinctUntilChanged()

    val resolvedEnvironment = combine(
        _environmentClassifier,
        resolvedDeck
    ) { classifier, deck ->
        classifier.resolve(deck?.deck?.meta?.cardPool.orEmpty())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ResolvedEnvironment()
    )

    private val _resolvedPacks = combine(
        _environmentClassifier,
        resolvedDeck
    ) { classifier, deck ->
        classifier.resolveLimitedPoolToCollection(deck?.deck?.meta?.cardPool.orEmpty())
    }.distinctUntilChanged().mapLatest { resolvedCollection ->
        (resolvedCollection.packs + resolvedCollection.reprintPacks).toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )


    val tabooSetIds = metaRepository.getTaboos().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val collection = userPreferencesRepository.collection.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ArkhamCollection()
    )

    val deckCardsSortOrder = userPreferencesRepository.sortOrderDeckCards.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DEFAULT_PLAYER_SORT_ORDER
    )

    fun applyNewSortOptions(newSortOptions: List<String>) {
        viewModelScope.launch {
            userPreferencesRepository.saveSortOrderDeckCardsPreference(newSortOptions)
        }
    }

    private val _cardsCount = MutableStateFlow(0)
    val cardsCount = _cardsCount.asStateFlow()

    private val _totalCardsCount = MutableStateFlow(0)
    val totalCardsCount = _totalCardsCount.asStateFlow()

    private val _slots = resolvedDeck.mapLatest { deck ->
        val slots = deck?.deck?.slots ?: return@mapLatest persistentListOf()

        var cardsCount = 0
        var totalCardsCount = 0

        val deckAttachments = deck.deck.meta.attachments.mapKeys { (key, _) ->
            key.removePrefix("attachments_")
        }.flatMap { (parentCode, attachedCards) ->
            attachedCards.map { (attachedCode, count) ->
                attachedCode to (parentCode to count)
            }
        }.groupBy(
            keySelector = { it.first },
            valueTransform = { it.second }
        )

        val resolvedSlots = slots.mapNotNull { (code, quantity) ->
            totalCardsCount += quantity

            val card = deck.deck.meta.fanmadeCards[code]?.toCardListItem()
                ?: deck.cards[code]
                ?: return@mapNotNull null

            cardsCount += card.deckCount(quantity, deck.deck.ignoreDeckLimitSlots)

            val customizations = deck.deck.meta.customizations["cus_$code"].orEmpty()

            DeckCardItem(
                card = if (customizations.isNotEmpty()) {
                    card.applyCustomizations(customizations)
                } else {
                    card
                },
                quantity = quantity,
                attachments = deckAttachments[code]?.let { codes ->
                    codes.mapNotNull { (code, count) ->
                        val attachmentCard = deck.deck.meta.fanmadeCards[code]?.toCardListItem()
                            ?: deck.cards[code]
                            ?: deck.investigator.card.details.cardDetails.takeIf { it.code == code }?.toListItem()
                            ?: return@mapNotNull null

                        AttachmentInfo(
                            icon = attachmentCard.attachments?.icon ?: return@mapNotNull null,
                            count = count
                        )
                    }
                }.orEmpty().toImmutableList()
            )
        }.toPersistentList()

        _totalCardsCount.value = totalCardsCount
        _cardsCount.value = cardsCount

        resolvedSlots
    }

    private val _sideSlots = resolvedDeck.mapLatest { deck ->
        val slots = deck?.deck?.sideSlots ?: return@mapLatest persistentListOf()

        slots.mapNotNull { (code, quantity) ->
            val card = deck.deck.meta.fanmadeCards[code]?.toCardListItem()
                ?: deck.cards[code]
                ?: return@mapNotNull null

            val customizations = deck.deck.meta.customizations["cus_$code"].orEmpty()

            DeckCardItem(
                card = if (customizations.isNotEmpty()) {
                    card.applyCustomizations(customizations)
                } else {
                    card
                },
                quantity = quantity,
            )
        }.toPersistentList()
    }

    private val _extraSlots = resolvedDeck.mapLatest { deck ->
        val slots = deck?.deck?.meta?.extraDeck ?: return@mapLatest persistentListOf()

        slots.mapNotNull { (code, quantity) ->
            val card = deck.deck.meta.fanmadeCards[code]?.toCardListItem()
                ?: deck.cards[code]
                ?: return@mapNotNull null

            val customizations = deck.deck.meta.customizations["cus_$code"].orEmpty()

            DeckCardItem(
                card = if (customizations.isNotEmpty()) {
                    card.applyCustomizations(customizations)
                } else {
                    card
                },
                quantity = quantity,
            )
        }.toPersistentList()
    }

    private val _deckOptionsAndAllocation = combine(
        resolvedDeck,
        _slots
    ) { deck, slots -> deck to slots }.mapLatest { (deck, slots) ->
        val investigatorOptions = deck?.investigator?.run {
            if (deck.deck.meta.alternateBackCode != null) {
                cardRelations.parallel?.details?.cardDetails?.deckOptions.orEmpty()
            } else {
                card.details.cardDetails.deckOptions.orEmpty()
            }
        } ?: persistentListOf()

        val cardsOptions = slots.flatMap { (card, _) ->
            card.deckOptions?.mapIndexed { index, option ->
                if (
                    option.factionSelect.isNotEmpty() ||
                    option.optionSelect.isNotEmpty()
                ) {
                    option.copy(id = "deck_option:${card.uuidOrCode()}:${index}")
                } else {
                    option
                }
            }.orEmpty()
        }

        val allOptions = (investigatorOptions + cardsOptions).toImmutableList()

        allOptions to mapCardsToDeckOptions(
            cards = slots,
            deckOptions = allOptions,
            selections = deck?.deck?.meta?.selections.orEmpty(),
            logMessage = analyticsRepository::logMessage
        )
    }.distinctUntilChanged()

    val deckOptionsWithSelection = _deckOptionsAndAllocation.mapLatest { (options, _) ->
        options.filter { option ->
            option.factionSelect.isNotEmpty() ||
            option.optionSelect.isNotEmpty()
        }.toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val deckRequirements = combine(
        resolvedDeck,
        _slots
    ) { deck, slots -> deck to slots }.mapLatest { (deck, slots) ->
        val investigatorRequirements = deck?.investigator?.run {
            if (deck.deck.meta.alternateBackCode != null) {
                cardRelations.parallel?.details?.cardDetails?.deckRequirements
            } else {
                card.details.cardDetails.deckRequirements
            }
        } ?: return@mapLatest null

        val cardsRequirements = slots.mapNotNull { (card, _) ->
            card.deckRequirements
        }

        val requiredCards = cardsRequirements.flatMap { it.card.firstOrNull().orEmpty() }.distinct()
        val allRequiredCards = investigatorRequirements.card.toPersistentList().let { outer ->
            if (outer.isEmpty()) {
                outer.adding(requiredCards.toImmutableList())
            } else {
                outer.replacingAt(
                    0,
                    outer.firstOrNull().orEmpty()
                        .toPersistentList()
                        .addingAll(requiredCards)
                )
            }
        }

        val baseSize = (deck.deck.meta.selections["deck_size_selected"] as? Selection.DeckSizeSelection)
            ?.value
            ?: investigatorRequirements.size
        val sizeChanges = cardsRequirements.sumOf { it.size }

        investigatorRequirements.copy(
            card = allRequiredCards,
            size = baseSize + sizeChanges
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _deckErrors = combine(
        resolvedDeck,
        _slots,
        _extraSlots,
        _deckOptionsAndAllocation,
        _resolvedPacks
    ) { deck, slots, extraSlots, (options, _), packCodes ->
        ValidationInput(
            deck = deck ?: return@combine null,
            slots = slots,
            extraSlots = extraSlots,
            options = options,
            packCodes = packCodes
        )
    }.distinctUntilChanged().mapLatest { input ->
        input ?: return@mapLatest persistentListOf()

        validateDeck(
            deck = input.deck,
            slots = input.slots,
            extraSlots = input.extraSlots,
            cardPoolPackCodes = input.packCodes,
            allDeckOptions = input.options,
            logMessage = analyticsRepository::logMessage
        )
    }

    val deckErrors = combine(
        _deckErrors,
        resolvedDeck
    ) { errors, deck ->
        if (deck == null) {
            return@combine persistentListOf()
        }

        errors.map { error ->
            if (error is DeckValidationError.DeckRequirementsNotMet) {
                error.copy(
                    details = error.details.mapNotNull { detail ->
                        val cardName = deck.deck.meta.fanmadeCards[detail.code]?.name
                            ?: deck.cards[detail.code]?.name
                            ?: return@mapNotNull null

                        detail.copy(name = cardName)
                    }.toImmutableList()
                )
            } else {
                error
            }
        }.toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val illegalCards = _deckErrors.mapLatest { errors ->
        buildMap {
            errors.forEach { error ->
                when (error) {
                    is DeckValidationError.CardNotInLimitedPool -> {
                        putAll(error.details.associate { it.code to CardpoolTarget.Slots })
                    }
                    is DeckValidationError.Forbidden -> {
                        putAll(error.details.associate { it.code to it.target })
                    }
                    else -> return@forEach
                }
            }
        }.toImmutableMap()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentMapOf()
    )

    val limitedSlots = _deckOptionsAndAllocation.mapLatest { (options, allocation) ->
        val limitedSlotIndexes = options.mapIndexed { index, option -> index to option }
            .filter { (_, option) -> option.limit != null }

        if (limitedSlotIndexes.isEmpty()) return@mapLatest persistentListOf()

        limitedSlotIndexes.map { (index, option) ->
            val cards = allocation[index]?.toImmutableList().orEmpty()

            LimitedSlotOccupation(
                cards = cards,
                totalCount = cards.sumOf { it.quantity },
                index = index,
                option = option,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val groupedAttachments = resolvedDeck.mapLatest { deck ->
        val attachments = deck?.deck?.meta?.attachments ?: return@mapLatest persistentListOf()

        attachments.mapNotNull { (key, attachedCards) ->
            val code = key.removePrefix("attachments_")

            val attachmentCard = deck.deck.meta.fanmadeCards[code]?.toCardListItem()
                ?: deck.cards[code]
                ?: deck.investigator.card.details.cardDetails.takeIf { it.code == code }?.toListItem()
                ?: return@mapNotNull null

            val attachment = attachmentCard.attachments ?: return@mapNotNull null

            AttachmentSlots(
                name = attachment.name,
                faction = attachmentCard.run {
                    when {
                        faction2 != null -> Faction.Dual
                        faction == Faction.Mythos -> Faction.Neutral
                        else -> faction
                    }
                },
                targetSize = attachment.targetSize,
                totalCount = attachedCards.values.sum(),
                icon = attachment.icon,
                cards = attachedCards.mapNotNull { (code, quantity) ->
                    val card = deck.deck.meta.fanmadeCards[code]?.toCardListItem()
                        ?: deck.cards[code]
                        ?: return@mapNotNull null

                    val customizations = deck.deck.meta.customizations["cus_$code"].orEmpty()

                    DeckCardItem(
                        card = if (customizations.isNotEmpty()) {
                            card.applyCustomizations(customizations)
                        } else {
                            card
                        },
                        quantity = quantity,
                    )
                }.toImmutableList()
            )
        }.toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val bondedSlots = resolvedDeck.flatMapLatest { deck ->
        val allCodes = listOfNotNull(deck?.investigator?.card?.details?.cardDetails?.code) +
                deck?.deck?.slots?.keys.orEmpty() + deck?.deck?.meta?.extraDeck?.keys.orEmpty()

        cardsRepository.getAllBondedCardsForCodes(allCodes, deck?.deck?.tabooId)
            .mapLatest { list ->
                list.map { card ->
                    DeckCardItem(
                        card = card,
                        quantity = 0,
                        attachments = persistentListOf()
                    )
                }.toImmutableList()
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    private val _comparator = deckCardsSortOrder.mapLatest { order ->
        var comparator = compareBy<DeckCardItem> { 0 }

        order.forEach { key ->
            comparator = when (key) {
                "type" -> comparator.thenBy { it.card.typeNumber }
                "slot" -> comparator.thenBy { it.card.slotNumber }
                "faction" -> comparator.thenBy { it.card.factionNumber }
                "cost" -> comparator.thenBy(nullsFirst()) { it.card.cost }
                "level" -> comparator.thenBy(nullsFirst()) { it.card.xp }
                "cycle" -> comparator.thenBy { it.card.cyclePosition }
                "pack" -> comparator.thenBy { it.card.cyclePosition * 200 + it.card.packPosition }
                "name" -> comparator.thenBy { it.card.name }
                "position" -> comparator.thenBy { it.card.packPosition }
                else -> comparator
            }
        }

        comparator
    }

    val sortedSlots = combine(
        _slots,
        _comparator
    ) { slots, comparator -> slots to comparator }.mapLatest { (slots, comparator) ->
        slots.sortedWith(comparator).toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val sortedExtraSlots = combine(
        _extraSlots,
        _comparator
    ) { slots, comparator -> slots to comparator }.mapLatest { (slots, comparator) ->
        slots.sortedWith(comparator).toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val sortedSideSlots = combine(
        _sideSlots,
        _comparator
    ) { slots, comparator -> slots to comparator }.mapLatest { (slots, comparator) ->
        slots.sortedWith(comparator).toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val groupedSlots = sortedSlots.mapLatest { slots ->
        slots.withCategoryHeaders(deckCardsSortOrder.value).toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val groupedSideSlots = sortedSideSlots.mapLatest { slots ->
        slots.withCategoryHeaders(deckCardsSortOrder.value, countXp = true).toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    val groupedExtraSlots = sortedExtraSlots.mapLatest { slots ->
        slots.withCategoryHeaders(deckCardsSortOrder.value).toImmutableList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = persistentListOf()
    )

    fun getCardDetailsWithRelations(code: String, tabooId: Int?): Flow<CardDetailsWithRelations> =
        resolvedDeck.flatMapLatest { deck ->
            val deck = deck ?: return@flatMapLatest emptyFlow()

            val customizations = deck.deck.meta.customizations["cus_$code"].orEmpty()

            val cardFlow = deck.deck.meta.fanmadeCards[code]
                ?.toCardWithRelations(
                    findCardByCode = deck.deck.meta.fanmadeCards::get
                )
                ?.let(::flowOf)
                ?: cardsRepository.getCardWithRelationsByCodeFlow(code, tabooId)

            cardFlow.flatMapLatest { card ->
                if (customizations.isEmpty()) {
                    flowOf(card)
                } else {
                    val selectedCodes = card.card.details.cardDetails.getSelectedCardCodes(customizations)

                    getCardNamesByCodeFlow(selectedCodes, deck.deck.meta.fanmadeCards).map { cardNamesByCode ->
                        card.applyCustomizations(
                            customizations = customizations,
                            cardNamesByCode = cardNamesByCode
                        )
                    }
                }
            }
        }

    private fun getCardNamesByCodeFlow(
        codes: List<String>,
        fanmadeContent: Map<String, FullFanMadeCard>
    ): Flow<Map<String, String>> {
        if (codes.isEmpty()) return flowOf(emptyMap())

        return _slots.map { slots ->
            codes.mapNotNull { code ->
                val name = fanmadeContent[code]?.name
                    ?: slots.find { it.card.code == code }?.card?.name
                    ?: return@mapNotNull null
                code to name
            }.toMap()
        }
    }

    private data class ValidationInput(
        val deck: ResolvedDeck,
        val slots: List<DeckCardItem>,
        val extraSlots: List<DeckCardItem>,
        val options: List<DeckOption>,
        val packCodes: List<String>,
    )

    @AssistedFactory
    interface Factory {
        fun create(deckId: String): DeckViewModel
    }
}
