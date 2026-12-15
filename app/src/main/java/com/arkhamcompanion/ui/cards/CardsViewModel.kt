package com.arkhamcompanion.ui.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.arkhamcompanion.domain.arkhamql.QueryError
import com.arkhamcompanion.domain.enums.CardSubType
import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.enums.CardsSearchTarget
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.CardFilters
import com.arkhamcompanion.domain.model.cards.CardInvestigatorAccessFields
import com.arkhamcompanion.domain.model.cards.CardSearchConfig
import com.arkhamcompanion.domain.model.cards.CardSearchOptions
import com.arkhamcompanion.domain.model.cards.CardSearchPreferences
import com.arkhamcompanion.domain.model.cards.CardpoolFilter
import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import com.arkhamcompanion.domain.model.cards.DeckOption
import com.arkhamcompanion.domain.model.cards.EnemyFilter
import com.arkhamcompanion.domain.model.cards.InvestigatorAccessConfig
import com.arkhamcompanion.domain.model.cards.LocationFilter
import com.arkhamcompanion.domain.model.cards.NullableIntRange
import com.arkhamcompanion.domain.model.cards.Ownership
import com.arkhamcompanion.domain.model.cards.PropertiesFilter
import com.arkhamcompanion.domain.model.cards.SkillsFilter
import com.arkhamcompanion.domain.model.settings.ArkhamCollection
import com.arkhamcompanion.domain.repository.CardsRepository
import com.arkhamcompanion.domain.repository.UserPreferencesRepository
import com.arkhamcompanion.domain.utils.ArkhamEnvironments.current
import com.arkhamcompanion.domain.utils.EnvironmentClassifier
import com.arkhamcompanion.domain.utils.orEmpty
import com.arkhamcompanion.domain.utils.toggle
import com.arkhamcompanion.ui.navigation.cards.CardsGraphState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

sealed interface CardsUiState {
    object Loading : CardsUiState
    object Idle : CardsUiState

    data class Error(val error: QueryError) : CardsUiState
}

@HiltViewModel(assistedFactory = CardsViewModel.Factory::class)
class CardsViewModel @AssistedInject constructor(
    private val cardsRepository: CardsRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    @Assisted private val cardsGraphState: CardsGraphState
) : ViewModel() {

    private val _cardsUiState = MutableStateFlow<CardsUiState>(CardsUiState.Idle)
    val cardsUiState = _cardsUiState.asStateFlow()

    private val _spoilerState = MutableStateFlow(false)
    val spoilerState = _spoilerState.asStateFlow()

    fun toggleSpoiler(value: Boolean) {
        _spoilerState.value = value
    }

    private val _searchOptions = MutableStateFlow(CardSearchOptions())
    val searchOptions = _searchOptions.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchOptions.update { it.copy(searchQuery = query) }
    }

    fun clearSearchQuery() {
        _searchOptions.update { it.copy(searchQuery = "") }
    }

    fun onSearchGameTextChange(state: Boolean) {
        _searchOptions.update { it.copy(searchGame = state) }
    }

    fun onSearchFlavorTextChange(state: Boolean) {
        _searchOptions.update { it.copy(searchFlavor = state) }
    }

    fun onSearchBackTextChange(state: Boolean) {
        _searchOptions.update { it.copy(searchBack = state) }
    }

    private val _cardSearchPreferences = userPreferencesRepository.cardSearchPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CardSearchPreferences()
    )

    var defaultFilters = CardFilters()
        private set

    private val _cardFilters = MutableStateFlow(defaultFilters)
    val cardFilters = _cardFilters.asStateFlow()

    val isFiltersActive = cardFilters
        .map { it != defaultFilters }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    init {
        when (cardsGraphState) {
            is CardsGraphState.Investigator -> {
                getInitialCardFields(
                    cardsGraphState.investigatorId,
                    cardsGraphState.parallelCode
                )
            }

            is CardsGraphState.Card -> {
                getInitialCardFields(cardsGraphState.cardId)
            }

            is CardsGraphState.DeckInvestigator -> {
                defaultFilters = defaultFilters.copy(whoCanTakeCard = null)
                _cardFilters.value = defaultFilters
            }

            CardsGraphState.Main -> { /*Do nothing*/ }
        }
    }

    fun getInitialCardFields(cardId: String, parallelCode: String? = null) {
        viewModelScope.launch {
            _cardsUiState.value = CardsUiState.Loading

            val fields = cardsRepository.getInitialCardFields(parallelCode ?: cardId)

            when (cardsGraphState) {
                is CardsGraphState.Investigator -> {
                    defaultFilters = defaultFilters.copy(
                        cardpoolFilter = CardpoolFilter(
                            deckOptions = fields.deckOptions.orEmpty(),
                            requiredCardCodes = fields.deckRequirements?.card?.flatten().orEmpty().toSet(),
                            sideDeckOptions = fields.sideDeckOptions.orEmpty(),
                            sideDeckRequiredCardCodes = fields.sideDeckRequirements?.card?.flatten().orEmpty().toSet(),
                            investigatorConfig = InvestigatorAccessConfig(
                                investigatorId = fields.alternateOfCode ?: fields.duplicateOfCode ?: fields.code,
                                alternateFrontCode = parallelCode,
                                investigatorName = fields.name,
                                investigatorFaction = fields.faction,
                                investigatorTraits = fields.realTraits,
                            ),
                            target = CardpoolTarget.Both,
                        )
                    )
                }

                is CardsGraphState.Card -> {
                    defaultFilters = defaultFilters.copy(
                        whoCanTakeCard = persistentSetOf(fields)
                    )
                }

                else -> { /*Do nothing*/ }
            }

            _cardFilters.value = defaultFilters

            _cardsUiState.value = CardsUiState.Idle
        }
    }

    @OptIn(FlowPreview::class)
    private val _searchConfig = combine(
        _spoilerState,
        _searchOptions,
        _cardSearchPreferences,
        cardFilters
    ) { spoilerState, searchOptions, cardsSearchPreferences, cardFilters ->
        CardSearchConfig(
            spoilerState,
            searchOptions.copy(searchQuery = searchOptions.searchQuery.trim()),
            cardsSearchPreferences,
            cardFilters,
            searchTarget = when (cardsGraphState) {
                is CardsGraphState.DeckInvestigator -> CardsSearchTarget.DeckInvestigators
                else -> CardsSearchTarget.Cards
            }
        )
    }.debounce(200.milliseconds)
        .distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _searchCodesWithConfig = _searchConfig.flatMapLatest { config ->
        _cardsUiState.value = CardsUiState.Loading
        cardsRepository.searchCardCodesFlow(config)
            .onEach {
                if (it.error != null) {
                    _cardsUiState.value = CardsUiState.Error(it.error!!)
                } else {
                    _cardsUiState.value = CardsUiState.Idle
                }
            }
            .map { results -> config to results.cards }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults = _searchCodesWithConfig
        .distinctUntilChanged()
        .flatMapLatest { (config, codes) ->
            cardsRepository.searchPaginatedCardsFlow(codes.map { it.id }, config)
        }.cachedIn(viewModelScope)

    val searchResultCodes = _searchCodesWithConfig
        .map { (_, codes) -> codes }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = persistentListOf()
        )

    val favoriteCodes = cardsRepository.observeFavoriteCodes().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = persistentSetOf()
    )

    private fun updateCardFilters(update: (CardFilters) -> CardFilters) {
        _cardFilters.update { update(it) }
    }

    fun clearCardFilters() {
        _cardFilters.value = defaultFilters
    }

    fun setCardpoolFilter(
        investigatorConfig: InvestigatorAccessConfig,
        deckOptions: List<DeckOption>,
        deckRequirements: List<String>,
        sideDeckOptions: List<DeckOption>,
        sideDeckRequirements: List<String>,
    ) {
        updateCardFilters {
            it.copy(
                cardpoolFilter = CardpoolFilter(
                    deckOptions = deckOptions.filterNot { option -> option.virtual },
                    requiredCardCodes = deckRequirements.toSet(),
                    sideDeckOptions = sideDeckOptions,
                    sideDeckRequiredCardCodes = sideDeckRequirements.toSet(),
                    investigatorConfig = investigatorConfig,
                    target = CardpoolTarget.Both
                ),
                whoCanTakeCard = persistentSetOf()
            )
        }
    }

    fun clearCardpoolFilter() {
        updateCardFilters {
            it.copy(cardpoolFilter = defaultFilters.cardpoolFilter)
        }
    }

    fun toggleWhoCanTakeCardFilter(fields: CardInvestigatorAccessFields) {
        updateCardFilters {
            it.copy(
                cardpoolFilter = null,
                whoCanTakeCard = it.whoCanTakeCard.orEmpty().toggle(fields)
            )
        }
    }

    fun clearWhoCanTakeCardFilter() {
        updateCardFilters {
            it.copy(whoCanTakeCard = defaultFilters.whoCanTakeCard)
        }
    }

    fun updateWillpowerRange(range: NullableIntRange) {
        updateCardFilters {
            it.copy(
                investigatorSkillsFilter = it.investigatorSkillsFilter.copy(
                    willpower = range
                )
            )
        }
    }

    fun updateIntellectRange(range: NullableIntRange) {
        updateCardFilters {
            it.copy(
                investigatorSkillsFilter = it.investigatorSkillsFilter.copy(
                    intellect = range
                )
            )
        }
    }

    fun updateCombatRange(range: NullableIntRange) {
        updateCardFilters {
            it.copy(
                investigatorSkillsFilter = it.investigatorSkillsFilter.copy(
                    combat = range
                )
            )
        }
    }

    fun updateAgilityRange(range: NullableIntRange) {
        updateCardFilters {
            it.copy(
                investigatorSkillsFilter = it.investigatorSkillsFilter.copy(
                    agility = range
                )
            )
        }
    }

    fun clearInvestigatorSkillsFilter() {
        updateCardFilters {
            it.copy(investigatorSkillsFilter = defaultFilters.investigatorSkillsFilter)
        }
    }

    fun updateFactions(value: Faction) =
        updateCardFilters {
            it.copy(factions = it.factions.toggle(value))
        }

    fun updateLevelRange(range: NullableIntRange) {
        updateCardFilters {
            it.copy(
                levelFilter = it.levelFilter.copy(
                    range = range,
                    forcedRange = null,
                )
            )
        }
    }

    fun toggleForcedLevelRange(value: NullableIntRange) {
        updateCardFilters {
            val level = it.levelFilter

            it.copy(
                levelFilter = level.copy(
                    forcedRange = if (level.forcedRange == value) {
                        null
                    } else {
                        value
                    }
                )
            )
        }
    }

    fun clearLevelFilter() {
        updateCardFilters {
            it.copy(levelFilter = defaultFilters.levelFilter)
        }
    }

    fun updateTypes(value: CardType) {
        updateCardFilters {
            it.copy(types = it.types.toggle(value))
        }
    }

    fun clearTypesFilter() {
        updateCardFilters {
            it.copy(types = defaultFilters.types)
        }
    }

    fun updateSubTypes(value: CardSubType?) {
        updateCardFilters {
            it.copy(subTypes = it.subTypes.toggle(value))
        }
    }

    fun clearSubTypesFilter() {
        updateCardFilters {
            it.copy(subTypes = defaultFilters.subTypes)
        }
    }

    fun toggleFavorites(value: Boolean) {
        updateCardFilters {
            it.copy(
                favoritesOnly = value
            )
        }
    }

    fun clearCostFilter() {
        updateCardFilters {
            it.copy(costFilter = defaultFilters.costFilter)
        }
    }

    fun updateCostRange(range: NullableIntRange) {
        updateCardFilters {
            it.copy(
                costFilter = it.costFilter.copy(
                    range = range,
                )
            )
        }
    }

    fun toggleEvenCost(value: Boolean) {
        updateCardFilters {
            it.copy(
                costFilter = it.costFilter.copy(
                    evenCost = value
                )
            )
        }
    }

    fun toggleOddCost(value: Boolean) {
        updateCardFilters {
            it.copy(
                costFilter = it.costFilter.copy(
                    oddCost = value
                )
            )
        }
    }

    fun updateSkillsFilter(value: SkillsFilter) {
        updateCardFilters {
            it.copy(
                skillsFilter = value
            )
        }
    }

    fun clearSkillsFilter() {
        updateCardFilters {
            it.copy(
                skillsFilter = defaultFilters.skillsFilter
            )
        }
    }

    fun updateActions(value: String) {
        updateCardFilters {
            it.copy(actions = it.actions.toggle(value))
        }
    }

    fun clearActionsFilter() {
        updateCardFilters {
            it.copy(actions = defaultFilters.actions)
        }
    }

    fun updateTraits(value: String) {
        updateCardFilters {
            it.copy(traits = it.traits.toggle(value))
        }
    }

    fun clearTraitsFilter() {
        updateCardFilters {
            it.copy(traits = defaultFilters.traits)
        }
    }

    fun updateSkillBoostsFilter(value: String) {
        updateCardFilters {
            it.copy(assetFilter = it.assetFilter.copy(
                skillBoosts = it.assetFilter.skillBoosts.toggle(value)
            ))
        }
    }

    fun clearAssetsFilter() {
        updateCardFilters {
            it.copy(assetFilter = defaultFilters.assetFilter)
        }
    }

    fun updateSlots(value: String) {
        updateCardFilters {
            it.copy(assetFilter = it.assetFilter.copy(
                slots = it.assetFilter.slots.toggle(value)
            ))
        }
    }

    fun clearSlotsFilter() {
        updateCardFilters {
            it.copy(assetFilter = it.assetFilter.copy(
                slots = defaultFilters.assetFilter.slots
            ))
        }
    }

    fun updateUses(value: String) {
        updateCardFilters {
            it.copy(assetFilter = it.assetFilter.copy(
                uses = it.assetFilter.uses.toggle(value)
            ))
        }
    }

    fun clearUsesFilter() {
        updateCardFilters {
            it.copy(assetFilter = it.assetFilter.copy(
                uses = defaultFilters.assetFilter.uses
            ))
        }
    }

    fun clearHealthSanityFilter() {
        updateCardFilters {
            it.copy(healthSanityFilter = defaultFilters.healthSanityFilter)
        }
    }

    fun updateHealthRange(range: NullableIntRange) {
        updateCardFilters {
            it.copy(
                healthSanityFilter = it.healthSanityFilter.copy(
                    health = range,
                )
            )
        }
    }

    fun updateSanityRange(range: NullableIntRange) {
        updateCardFilters {
            it.copy(
                healthSanityFilter = it.healthSanityFilter.copy(
                    sanity = range,
                )
            )
        }
    }

    fun toggleHealthPerInvestigator(value: Boolean) {
        updateCardFilters {
            it.copy(
                healthSanityFilter = it.healthSanityFilter.copy(
                    healthPerInvestigator = value
                )
            )
        }
    }

    fun toggleIncludeXHealthOrSanity(value: Boolean) {
        updateCardFilters {
            it.copy(
                healthSanityFilter = it.healthSanityFilter.copy(
                    includeXHealthOrSanity = value
                )
            )
        }
    }

    fun updateEnemiesFilter(value: EnemyFilter) {
        updateCardFilters {
            it.copy(enemyFilter = value)
        }
    }

    fun clearEnemiesFilter() {
        updateCardFilters {
            it.copy(enemyFilter = defaultFilters.enemyFilter)
        }
    }

    fun updateLocationsFilter(value: LocationFilter) {
        updateCardFilters {
            it.copy(locationFilter = value)
        }
    }

    fun clearLocationsFilter() {
        updateCardFilters {
            it.copy(locationFilter = defaultFilters.locationFilter)
        }
    }

    fun updateEncounterSetsFilter(value: String) {
        updateCardFilters {
            it.copy(encounterSets = it.encounterSets.toggle(value))
        }
    }

    fun clearEncounterSetsFilter() {
        updateCardFilters {
            it.copy(encounterSets = defaultFilters.encounterSets)
        }
    }

    fun toggleOwnershipFilter(value: Ownership) {
        updateCardFilters {
            it.copy(
                ownershipFilter = if (it.ownershipFilter == value) defaultFilters.ownershipFilter else value
            )
        }
    }

    fun clearOwnershipFilter() {
        updateCardFilters {
            it.copy(
                ownershipFilter = defaultFilters.ownershipFilter
            )
        }
    }

    fun toggleRewardsFilter(value: Boolean) {
        updateCardFilters {
            it.copy(
                rewardsFilter = if (it.rewardsFilter == value) null else value
            )
        }
    }

    fun clearRewardsFilter() {
        updateCardFilters {
            it.copy(
                rewardsFilter = defaultFilters.rewardsFilter
            )
        }
    }

    fun toggleOfficialFilter(value: Boolean) {
        updateCardFilters {
            it.copy(
                officialFilter = if (it.officialFilter == value) null else value
            )
        }
    }

    fun clearOfficialFilter() {
        updateCardFilters {
            it.copy(
                officialFilter = defaultFilters.officialFilter
            )
        }
    }

    fun clearPropertiesFilter() {
        updateCardFilters {
            it.copy(
                propertiesFilter = defaultFilters.propertiesFilter
            )
        }
    }

    fun updatePropertiesFilter(value: PropertiesFilter) {
        updateCardFilters {
            it.copy(
                propertiesFilter = value
            )
        }
    }

    fun updatePacksFilter(value: ArkhamCollection) {
        updateCardFilters {
            it.copy(packs = value)
        }
    }

    fun applyCurrent(environmentClassifier: EnvironmentClassifier) {
        updateCardFilters {
            it.copy(
                packs = environmentClassifier.resolveLimitedPoolToCollection(current()),
            )
        }
    }

    fun clearPacksFilter() {
        updateCardFilters {
            it.copy(packs = defaultFilters.packs)
        }
    }

    fun updateTabooSet(value: Int) {
        updateCardFilters {
            it.copy(
                tabooSetId = if (value == 0) null else value
            )
        }
    }

    fun updateIllustratorsFilter(value: String) {
        updateCardFilters {
            it.copy(illustrators = it.illustrators.toggle(value))
        }
    }

    fun clearIllustratorsFilter() {
        updateCardFilters {
            it.copy(illustrators = defaultFilters.illustrators)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(cardsGraphState: CardsGraphState): CardsViewModel
    }
}