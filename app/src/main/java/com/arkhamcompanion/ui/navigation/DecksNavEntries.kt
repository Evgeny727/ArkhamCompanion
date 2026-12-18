package com.arkhamcompanion.ui.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.arkhamcompanion.AppViewModel
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.CardSearchResultItem
import com.arkhamcompanion.domain.repository.DEFAULT_PLAYER_SORT_ORDER
import com.arkhamcompanion.domain.utils.orEmpty
import com.arkhamcompanion.ui.cards.CardDetailsScreen
import com.arkhamcompanion.ui.cards.CardDetailsViewModel
import com.arkhamcompanion.ui.cards.CardFaqScreen
import com.arkhamcompanion.ui.cards.CardTabooHistoryScreen
import com.arkhamcompanion.ui.cards.CardsSortDialog
import com.arkhamcompanion.ui.cards.StandaloneCardDetailsScreen
import com.arkhamcompanion.ui.components.CardPoolSelectionScreen
import com.arkhamcompanion.ui.components.factionColor
import com.arkhamcompanion.ui.deck.DeckCardDetailsScreen
import com.arkhamcompanion.ui.deck.DeckCardType
import com.arkhamcompanion.ui.deck.DeckScreen
import com.arkhamcompanion.ui.deck.DeckViewModel
import com.arkhamcompanion.ui.decks.DeckCreationScreen
import com.arkhamcompanion.ui.decks.DeckDestination
import com.arkhamcompanion.ui.decks.DecksCreationViewModel
import com.arkhamcompanion.ui.decks.DecksDeckCreationCardPoolSelection
import com.arkhamcompanion.ui.decks.DecksDeckCreationScreen
import com.arkhamcompanion.ui.decks.DecksFilersTagsScreen
import com.arkhamcompanion.ui.decks.DecksFiltersCardsScreen
import com.arkhamcompanion.ui.decks.DecksFiltersCardsSelectionScreen
import com.arkhamcompanion.ui.decks.DecksFiltersScreen
import com.arkhamcompanion.ui.decks.DecksFiltersTagsSelectionScreen
import com.arkhamcompanion.ui.decks.DecksScreen
import com.arkhamcompanion.ui.decks.DecksSortDialog
import com.arkhamcompanion.ui.decks.DecksViewModel
import com.arkhamcompanion.ui.icons.AppIcon
import com.arkhamcompanion.ui.navigation.cards.CardsGraphState
import com.arkhamcompanion.ui.objects.CardsSortOptions.getSortOptions
import com.arkhamcompanion.ui.theme.CustomTheme
import com.arkhamcompanion.ui.utils.applyNavigationBarInsets
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

fun EntryProviderScope<NavKey>.decksEntries(
    navigator: Navigator,
    viewModel: AppViewModel
) {
    entry<TopLevelRoute.Decks>(
        clazzContentKey = { key -> key.toContentKey() }
    ) { backStackEntry ->
        val topAppBarState = LocalTopAppBarState.current

        val decksViewModel = hiltViewModel<DecksViewModel>()

        LaunchedEffect(Unit) {
            decksViewModel.errors.collect {
                viewModel.emitError(it.exception)
            }
        }

        val userState by viewModel.userState.collectAsState()
        val appState by viewModel.appState.collectAsState()
        val isFilterActive by decksViewModel.isFiltersActive.collectAsState()
        val selectedSort by decksViewModel.selectedSort.collectAsState()
        var showSortDialog by rememberSaveable { mutableStateOf(false) }
        val createNewDeckNavigation = {
            navigator.navigateSingleTop(
                route = TopLevelRoute.Cards(CardsGraphState.DeckInvestigator),
            )
        }

        DecksScreen(
            userId = userState.arkhamBuildUser?.id,
            userLoading = appState.isUserLoading(),
            onUserConnect = viewModel::oAuthLogIn,
            navigateToDeck = { deckId ->
                navigator.navigateSingleTop(DeckDestination(deckId))
            },
            onCreateNewDeck = createNewDeckNavigation,
            decksViewModel = decksViewModel,
        )

        if (showSortDialog) {
            DecksSortDialog(
                selectedSortOption = selectedSort,
                onApply = { newSort -> decksViewModel.applyNewSort(newSort) },
                onDismiss = { showSortDialog = false }
            )
        }

        topAppBarState.update(
            entryKey = backStackEntry,
            activeEntryKey = LocalTopAppBarActiveEntry.current,
            title = stringResource(TopLevelRoute.Decks.label),
            subtitle = null,
            color = null,
            contentColor = null,
            rightActions = {
                ArkhamAppBarAction(
                    contentColor = CustomTheme.colors.m,
                    onClick = createNewDeckNavigation,
                    iconGlyph = AppIcon.PlusButton,
                )

                ArkhamAppBarAction(
                    contentColor = CustomTheme.colors.m,
                    onClick = { navigator.navigateSingleTop(DecksFiltersScreen) },
                    iconGlyph = AppIcon.Filter,
                    isActive = isFilterActive
                )

                ArkhamAppBarAction(
                    contentColor = CustomTheme.colors.m,
                    onClick = { showSortDialog = true },
                    iconGlyph = AppIcon.Sort,
                )
            },
            leftAction = null,
        )
    }

    entry<DecksFiltersScreen>(
        metadata = { SharedViewModelStoreNavEntryDecorator.parent(
            TopLevelRoute.Decks.toContentKey()
        )}
    ) { backStackEntry ->
        val topAppBarState = LocalTopAppBarState.current
        val decksViewModel = hiltViewModel<DecksViewModel>(
            LocalSharedViewModelStoreOwner.current
        )

        DecksFiltersScreen(
            decksViewModel = decksViewModel,
            navigateTo = { navKey -> navigator.navigateSingleTop(navKey) }
        )

        topAppBarState.update(
            entryKey = backStackEntry,
            activeEntryKey = LocalTopAppBarActiveEntry.current,
            title = stringResource(R.string.filters),
            subtitle = null,
            color = null,
            contentColor = null,
            rightActions = {
                ArkhamAppBarAction(
                    contentColor = CustomTheme.colors.m,
                    onClick = decksViewModel::clearFilters,
                    iconGlyph = AppIcon.Trash,
                )
            },
            leftAction = { color ->
                ArkhamAppBarAction(
                    contentColor = color,
                    onClick = {
                        decksViewModel.clearCardSearchQuery()
                        navigator.goBack()
                    },
                    iconGlyph = AppIcon.ArrowBack,
                )
            },
            ignoreErrorState = true,
        )
    }

    entry<DecksFiltersTagsSelectionScreen>(
        metadata = { SharedViewModelStoreNavEntryDecorator.parent(
            TopLevelRoute.Decks.toContentKey()
        )}
    ) { backStackEntry ->
        val topAppBarState = LocalTopAppBarState.current
        val decksViewModel = hiltViewModel<DecksViewModel>(
            LocalSharedViewModelStoreOwner.current
        )
        val filters by decksViewModel.deckFilters.collectAsState()
        val allTags by decksViewModel.allTags.collectAsState()
        val localizedFactions by decksViewModel.localizedFactions.collectAsState()

        DecksFilersTagsScreen(
            selectedTags = filters.tags,
            allTags = allTags,
            onTagToggle = decksViewModel::toggleDeckTags,
            resolveFactionTag = { tag ->
                localizedFactions[tag.lowercase()] ?: tag
            },
        )

        topAppBarState.update(
            entryKey = backStackEntry,
            activeEntryKey = LocalTopAppBarActiveEntry.current,
            title = stringResource(R.string.tags),
            subtitle = null,
            color = null,
            contentColor = null,
            rightActions = {
                ArkhamAppBarAction(
                    contentColor = CustomTheme.colors.m,
                    onClick = decksViewModel::clearTagsFilter,
                    iconGlyph = AppIcon.Trash,
                )
            },
            leftAction = { color ->
                ArkhamAppBarAction(
                    contentColor = color,
                    onClick = navigator::goBack,
                    iconGlyph = AppIcon.ArrowBack,
                )
            },
            ignoreErrorState = true,
        )
    }

    entry<DecksFiltersCardsSelectionScreen>(
        metadata = { SharedViewModelStoreNavEntryDecorator.parent(
            TopLevelRoute.Decks.toContentKey()
        )}
    ) { backStackEntry ->
        val topAppBarState = LocalTopAppBarState.current
        val decksViewModel = hiltViewModel<DecksViewModel>(
            LocalSharedViewModelStoreOwner.current
        )
        val filters by decksViewModel.deckFilters.collectAsState()

        DecksFiltersCardsScreen(
            decksViewModel = decksViewModel,
            selectedCards = filters.cardsInDeck,
            onCardToggle = decksViewModel::toggleDeckCardsFilter,
            onCardClick = { code, tabooSetId ->
                navigator.navigateSingleTop(
                    StandaloneCardDetailsScreen(code, tabooSetId)
                )
            }
        )

        topAppBarState.update(
            entryKey = backStackEntry,
            activeEntryKey = LocalTopAppBarActiveEntry.current,
            title = stringResource(R.string.deck_cards),
            subtitle = null,
            color = null,
            contentColor = null,
            rightActions = {
                ArkhamAppBarAction(
                    contentColor = CustomTheme.colors.m,
                    onClick = decksViewModel::clearDeckCardsFilter,
                    iconGlyph = AppIcon.Trash,
                )
            },
            leftAction = { color ->
                ArkhamAppBarAction(
                    contentColor = color,
                    onClick = navigator::goBack,
                    iconGlyph = AppIcon.ArrowBack,
                )
            },
            ignoreErrorState = true,
        )
    }

    entry<DecksDeckCreationScreen>(
        clazzContentKey = { key -> key.toContentKey() }
    ) { backStackEntry ->
        val topAppBarState = LocalTopAppBarState.current
        val decksCreationViewModel = hiltAssistedViewModel<
            DecksCreationViewModel,
            DecksCreationViewModel.Factory,
            Pair<String, Boolean>
        >(backStackEntry.code to backStackEntry.parallel) {
            create(it.first, it.second)
        }
        val userState by viewModel.userState.collectAsState()
        val investigator by decksCreationViewModel.investigatorFlow.collectAsState()

        val factionColor = investigator?.card?.details?.cardDetails?.run {
            factionColor(
                when {
                    faction2 != null -> Faction.Dual
                    else -> faction
                }
            )
        }

        LaunchedEffect(Unit) {
            decksCreationViewModel.errors.collect {
                viewModel.emitError(it.exception)
            }
        }

        DeckCreationScreen(
            userState = userState,
            investigator = investigator,
            decksCreationViewModel = decksCreationViewModel,
            onDismiss = { navigator.goBack() },
            onNavigateToCardPool = {
                navigator.navigateSingleTop(
                    DecksDeckCreationCardPoolSelection(backStackEntry)
                )
            },
            onNavigateToCardDetails = { code, tabooSetId ->
                navigator.navigateSingleTop(
                    StandaloneCardDetailsScreen(code, tabooSetId),
                )
            },
            onNavigateToNewDeck = { id ->
                navigator.navigateSingleTop(
                    DeckDestination(id),
                    goBackTimes = 2 //From creation -> choosing investigator -> parent screen
                )
            }
        )

        topAppBarState.update(
            entryKey = backStackEntry,
            activeEntryKey = LocalTopAppBarActiveEntry.current,
            title = investigator?.card?.details?.cardDetails?.name.orEmpty(),
            subtitle = stringResource(R.string.new_deck),
            color = factionColor?.background,
            contentColor = Color.White,
            rightActions = null,
            leftAction = { color ->
                ArkhamAppBarAction(
                    contentColor = color,
                    onClick = navigator::goBack,
                    iconGlyph = AppIcon.ArrowBack,
                )
            }
        )
    }

    entry<DecksDeckCreationCardPoolSelection>(
        metadata = { SharedViewModelStoreNavEntryDecorator.parent(
            it.creationState.toContentKey()
        )}
    ) { backStackEntry ->
        val topAppBarState = LocalTopAppBarState.current
        val decksCreationViewModel = hiltAssistedViewModel<
            DecksCreationViewModel,
            DecksCreationViewModel.Factory,
            Pair<String, Boolean>
        >(
            key = backStackEntry.creationState.code to backStackEntry.creationState.parallel,
            viewModelStoreOwner = LocalSharedViewModelStoreOwner.current
        ) {
            create(it.first, it.second)
        }
        val selectedPacks by decksCreationViewModel.cardPoolState.collectAsState()
        val deckbuildingPacks by decksCreationViewModel.deckbuildingPacks.collectAsState()
        val investigator by decksCreationViewModel.investigatorFlow.collectAsState()

        val factionColor = investigator?.card?.details?.cardDetails?.run {
            factionColor(
                when {
                    faction2 != null -> Faction.Dual
                    else -> faction
                }
            )
        }

        CardPoolSelectionScreen(
            selectedPacks = selectedPacks,
            deckbuildingPacks = deckbuildingPacks,
            onPackAdd = decksCreationViewModel::addPackInCardPool,
            onPackRemove = decksCreationViewModel::removePackFromCardPool,
            applyCurrent = decksCreationViewModel::applyCurrentCardPool,
            applyLegacy = decksCreationViewModel::clearCardPool,
            applyLimited = decksCreationViewModel::applyLimitedCardPool,
            applyChapter = decksCreationViewModel::applyChapterCardPool,
            applyCPA = decksCreationViewModel::applyCPACardPool,
            applyCollection = decksCreationViewModel::applyCollectionCardPool,
        )

        topAppBarState.update(
            entryKey = backStackEntry,
            activeEntryKey = LocalTopAppBarActiveEntry.current,
            title = investigator?.card?.details?.cardDetails?.name.orEmpty(),
            subtitle = stringResource(R.string.card_pool),
            color = factionColor?.background,
            contentColor = Color.White,
            rightActions = {
                ArkhamAppBarAction(
                    contentColor = Color.White,
                    onClick = decksCreationViewModel::clearCardPool,
                    iconGlyph = AppIcon.Trash,
                )
            },
            leftAction = { color ->
                ArkhamAppBarAction(
                    contentColor = color,
                    onClick = navigator::goBack,
                    iconGlyph = AppIcon.ArrowBack,
                )
            }
        )
    }

    entry<DeckDestination>(
        clazzContentKey = { key -> key.toContentKey() }
    ) { backStackEntry ->
        val topAppBarState = LocalTopAppBarState.current

        val deckViewModel = hiltAssistedViewModel<DeckViewModel, DeckViewModel.Factory, String>(
            backStackEntry.id
        ) { create(it) }
        val resolvedDeck by deckViewModel.resolvedDeck.collectAsState()
        var showSortDialog by rememberSaveable { mutableStateOf(false) }

        val factionColor = resolvedDeck?.investigator?.card?.details?.cardDetails?.run {
            factionColor(when {
                faction2 != null -> Faction.Dual

                faction == Faction.Mythos -> Faction.Neutral

                else -> faction
            })
        }

        resolvedDeck?.let {
            DeckScreen(
                resolvedDeck = it,
                factionColor = factionColor ?: CustomTheme.colors.faction.neutral,
                deckViewModel = deckViewModel,
                onCardClick = { code, tabooId, slotsType ->
                    navigator.navigateSingleTop(
                        DeckCardDetailsScreen(
                            backStackEntry.id,
                            code,
                            tabooId,
                            slotsType
                        )
                    )
                }
            )
        }

        if (showSortDialog) {
            val sortOrder by deckViewModel.deckCardsSortOrder.collectAsState()

            CardsSortDialog(
                selectedSortOptions = sortOrder,
                defaultSelection = DEFAULT_PLAYER_SORT_ORDER,
                sortOptions = getSortOptions(),
                onApply = { newSortOptions ->
                    deckViewModel.applyNewSortOptions(newSortOptions)
                    showSortDialog = false
                },
                onDismiss = { showSortDialog = false },
            )
        }

        topAppBarState.update(
            entryKey = backStackEntry,
            activeEntryKey = LocalTopAppBarActiveEntry.current,
            title = resolvedDeck?.investigator?.card?.details?.cardDetails?.name.orEmpty(),
            subtitle = resolvedDeck?.deck?.name.orEmpty(),
            color = factionColor?.background,
            contentColor = Color.White,
            rightActions = { color ->
                ArkhamAppBarAction(
                    contentColor = color,
                    onClick = { showSortDialog = true },
                    iconGlyph = AppIcon.Sort,
                )
            },
            leftAction = { color ->
                ArkhamAppBarAction(
                    contentColor = color,
                    onClick = navigator::goBack,
                    iconGlyph = AppIcon.ArrowBack,
                )
            }
        )
    }

    entry<DeckCardDetailsScreen>(
        metadata = { key -> SharedViewModelStoreNavEntryDecorator.parent(
            DeckDestination(key.deckId).toContentKey()
        )}
    ) { backStackEntry ->
        val topAppBarState = LocalTopAppBarState.current

        val deckViewModel = hiltAssistedViewModel<DeckViewModel, DeckViewModel.Factory, String>(
            backStackEntry.deckId,
            LocalSharedViewModelStoreOwner.current
        ) { create(it) }

        val resolvedDeck by deckViewModel.resolvedDeck.collectAsState()
        val factionColor = resolvedDeck?.investigator?.card?.details?.cardDetails?.run {
            factionColor(when {
                faction2 != null -> Faction.Dual

                faction == Faction.Mythos -> Faction.Neutral

                else -> faction
            })
        }

        val slots by deckViewModel.sortedSlots.collectAsState()
        val sideSlots by deckViewModel.sortedSideSlots.collectAsState()
        val extraSlots by deckViewModel.sortedExtraSlots.collectAsState()
        val attachmentSlots by deckViewModel.groupedAttachments.collectAsState()
        val bondedSlots by deckViewModel.bondedSlots.collectAsState()
        val limitedSlots by deckViewModel.limitedSlots.collectAsState()

        val isInvestigator = backStackEntry.cardType is DeckCardType.Investigator

        val cards = remember(
            backStackEntry.cardType,
            attachmentSlots,
            limitedSlots,
            bondedSlots,
            extraSlots,
            sideSlots,
            slots
        ) {
            when (val type = backStackEntry.cardType) {
                is DeckCardType.AttachmentSlots -> attachmentSlots.getOrNull(type.index)?.cards.orEmpty()
                DeckCardType.Bonded -> bondedSlots
                DeckCardType.ExtraSlots -> extraSlots
                DeckCardType.SideSlots -> sideSlots
                DeckCardType.Slots -> slots
                is DeckCardType.LimitedSlots -> limitedSlots.getOrNull(type.index)?.cards.orEmpty()
                else -> persistentListOf()
            }
        }

        val cardDetailsViewModel: CardDetailsViewModel = hiltViewModel()
        val codes = remember(cards, backStackEntry) {
            if (isInvestigator) {
                persistentListOf(
                    CardSearchResultItem(
                        backStackEntry.code,
                        backStackEntry.code,
                        backStackEntry.tabooSetId
                    )
                )
            } else {
                cards.map { card ->
                    CardSearchResultItem(
                        card.card.code,
                        card.card.code,
                        backStackEntry.tabooSetId
                    )
                }.toImmutableList()
            }
        }

        CardDetailsScreen(
            cardCode = backStackEntry.code,
            cardCodes = codes,
            filteredCollection = null,
            cardDetailsViewModel = cardDetailsViewModel,
            getCardFlow = deckViewModel::getCardDetailsWithRelations,
            onCurrentCardCodeChanged = { _ -> },
            onFaqNavigation = { code, name, tabooSetId ->
                navigator.navigateSingleTop(
                    CardFaqScreen(code, name, tabooSetId)
                )
            },
            onTabooNavigation = { code, name ->
                navigator.navigateSingleTop(
                    CardTabooHistoryScreen( code, name)
                )
            },
            onShowInvestigatorCardpool = { _, _ -> },
            onShowWhoCanTakeCard = { _ -> },
            onCreateNewDeckNavigation = { _, _ -> },
            modifier = Modifier.applyNavigationBarInsets(),
            isDeckView = true,
            deckCardsInfo = cards
        )

        topAppBarState.update(
            entryKey = backStackEntry,
            activeEntryKey = LocalTopAppBarActiveEntry.current,
            title = when (val type = backStackEntry.cardType) {
                is DeckCardType.AttachmentSlots -> attachmentSlots.getOrNull(type.index)?.name.orEmpty()
                DeckCardType.Bonded -> stringResource(R.string.bonded)
                DeckCardType.ExtraSlots -> stringResource(R.string.extra_deck)
                DeckCardType.SideSlots -> stringResource(R.string.side_deck)
                DeckCardType.Slots -> stringResource(R.string.deck_cards)
                DeckCardType.Investigator -> stringResource(R.string.investigator)
                is DeckCardType.LimitedSlots -> {
                    limitedSlots.getOrNull(type.index)?.option?.name
                        ?: stringResource(R.string.limited_slots)
                }
            },
            subtitle = null,
            color = factionColor?.background,
            contentColor = Color.White,
            leftAction = { color ->
                ArkhamAppBarAction(
                    contentColor = color,
                    onClick = navigator::goBack,
                    iconGlyph = AppIcon.ArrowBack,
                )
            },
            rightActions = null
        )
    }
}