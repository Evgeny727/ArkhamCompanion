package com.arkhamcompanion.ui.cards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.model.cards.CardDetailsWithRelations
import com.arkhamcompanion.domain.model.cards.CardRelations
import com.arkhamcompanion.domain.model.cards.CardSearchResultItem
import com.arkhamcompanion.domain.model.decks.DeckCardItem
import com.arkhamcompanion.domain.model.settings.ArkhamCollection
import com.arkhamcompanion.domain.utils.SpecialCardCodes.LOST_HOMUNCULUS
import com.arkhamcompanion.ui.cards.components.details.cardDetailsDeckbuildingSection
import com.arkhamcompanion.ui.cards.components.details.cardDetailsRelationSection
import com.arkhamcompanion.ui.cards.components.details.cardDetailsRelationSectionSingle
import com.arkhamcompanion.ui.cards.components.details.cardDetailsWithLinkedBack
import com.arkhamcompanion.ui.cards.components.details.rememberCardTextStyles
import com.arkhamcompanion.ui.cards.components.details.shouldShow
import com.arkhamcompanion.ui.components.ArkhamButton
import com.arkhamcompanion.ui.components.ArkhamIconText
import com.arkhamcompanion.ui.deck.components.AttachmentButton
import com.arkhamcompanion.ui.icons.AppIcon
import com.arkhamcompanion.ui.theme.CustomTheme
import com.arkhamcompanion.ui.utils.CardTextStyleResolver
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.Flow

@Composable
fun CardDetailsScreen(
    cardCode: String,
    cardCodes: ImmutableList<CardSearchResultItem>,
    filteredCollection: ArkhamCollection?,
    cardDetailsViewModel: CardDetailsViewModel,
    getCardFlow: (String, Int?) -> Flow<CardDetailsWithRelations>,
    onCurrentCardCodeChanged: (String?) -> Unit,
    onFaqNavigation: (String,  String, Int?) -> Unit,
    onTabooNavigation: (String,  String) -> Unit,
    onShowInvestigatorCardpool: (String, String?) -> Unit,
    onShowWhoCanTakeCard: (String?) -> Unit,
    onCreateNewDeckNavigation: (
        code: String,
        parallel: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
    showFanmadeOverride: Boolean = false,
    ignoreCollectionOverride: Boolean = false,
    isDeckView: Boolean = false,
    deckCardsInfo: ImmutableList<DeckCardItem> = persistentListOf()
) {
    val collectionState by cardDetailsViewModel.collectionFlow.collectAsState()
    val ignoreCollectionState by cardDetailsViewModel.ignoreCollectionFlow.collectAsState()
    val showFanmadeState by cardDetailsViewModel.showFanmadeFlow.collectAsState()
    val collection = filteredCollection ?: collectionState
    val ignoreCollection = ignoreCollectionOverride || ignoreCollectionState
    val showFanmade = showFanmadeOverride || showFanmadeState
    var showAllRelations by rememberSaveable { mutableStateOf(false) }

    val pagerState = rememberPagerState { cardCodes.size }
    var pagerReady by rememberSaveable { mutableStateOf(false) }

    /*
     * The last cardCode for which we intentionally positioned the pager.
     * The value survives, so we don't jump back to the original cardCode.
     */
    var handledCardCode by rememberSaveable { mutableStateOf<String?>(null) }

    /*
     * Synchronize the pager with the requested cardCode.
     *
     * The effect also depends on cardCodes because the requested card might
     * not exist in the new list immediately after a spoiler change.
     *
     * We don't care how many times cardCodes changes because we only perform
     * the scroll while handledCardCode != cardCode.
     */
    LaunchedEffect(cardCode, cardCodes) {
        val targetPage = cardCodes.indexOfFirst { it.code == cardCode }

        if (targetPage < 0) {
            // Keep waiting while the result list is empty.
            if (cardCodes.isEmpty()) {
                pagerReady = false
                return@LaunchedEffect
            }

            // The list is available, but the requested card was removed.
            // Show the first available card.
            pagerReady = false

            val fallbackCode = cardCodes.first().code

            pagerState.scrollToPage(0)

            handledCardCode = fallbackCode
            pagerReady = true

            return@LaunchedEffect
        }

        if (handledCardCode != cardCode) {
            pagerReady = false

            pagerState.scrollToPage(targetPage)

            handledCardCode = cardCode
        }

        pagerReady = true
    }

    LaunchedEffect(pagerState, cardCodes) {
        snapshotFlow { pagerState.currentPage }
            .collect { page ->
                val item = cardCodes.getOrNull(page)
                onCurrentCardCodeChanged(item?.code)
            }
    }

    val styles = rememberCardTextStyles(flavorText = false)
    val flavorStyles = rememberCardTextStyles(flavorText = true)
    val styleResolver = remember(styles) {
        CardTextStyleResolver(styles)
    }
    val flavorStyleResolver = remember(flavorStyles) {
        CardTextStyleResolver(flavorStyles)
    }

    HorizontalPager(
        state = pagerState,
        key = { page -> cardCodes[page].code },
        modifier = modifier.fillMaxSize(),
        beyondViewportPageCount = 1
    ) { page ->
        val item = cardCodes[page]
        val cardDetailsWithRelations by getCardFlow(item.code, item.tabooSetId)
            .collectAsState(null)

        val hiddenCount = if (showAllRelations) 0 else {
            cardDetailsWithRelations?.cardRelations?.hiddenCount(
                collection,
                ignoreCollection,
                showFanmade
            ) ?: 0
        }

        val deckCardInfo = deckCardsInfo.getOrNull(page)

        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(visible = !pagerReady || cardDetailsWithRelations == null) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = CustomTheme.colors.m)
                }
            }

            if (pagerReady) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(
                        start = 8.dp,
                        end = 8.dp,
                        top = 8.dp,
                        bottom = 100.dp
                    )
                ) {
                    val isInvestigator = cardDetailsWithRelations?.card?.details?.cardDetails?.run {
                        type == CardType.Investigator && encounterCode == null && code != LOST_HOMUNCULUS
                    } ?: false

                    val isParallel = cardDetailsWithRelations?.cardRelations?.parallel != null
                    val isBase = cardDetailsWithRelations?.cardRelations?.base != null
                    val isAvailableForDecks = cardDetailsWithRelations?.run {
                        card.details.cardDetails.deckLimit != null &&
                                card.details.cardDetails.type != CardType.Investigator &&
                                cardRelations.bonded.isEmpty()
                    } ?: false

                    cardDetailsWithRelations?.card?.let { relatedCard ->
                        cardDetailsWithLinkedBack(
                            relatedCard,
                            "main",
                            collection,
                            styleResolver,
                            flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                        )
                    }

                    if (isInvestigator) {
                        if (isParallel) {
                            cardDetailsWithRelations?.cardRelations?.parallel?.let { relatedCard ->
                                cardDetailsRelationSectionSingle(
                                    relatedCard = relatedCard,
                                    prefix = "parallel",
                                    sectionTitleResId = R.string.parallel_investigator,
                                    collection = collection,
                                    showFanmade = showFanmade,
                                    ignoreCollection = ignoreCollection,
                                    styleResolver = styleResolver,
                                    flavorStyleResolver = flavorStyleResolver,
                                    toggleFavorite = cardDetailsViewModel::toggleFavorite,
                                    onTabooNavigation = onTabooNavigation,
                                    onFaqNavigation = onFaqNavigation,
                                    showAll = showAllRelations
                                )
                            }
                        }

                        if (isBase) {
                            cardDetailsWithRelations?.cardRelations?.base?.let { relatedCard ->
                                cardDetailsRelationSectionSingle(
                                    relatedCard = relatedCard,
                                    prefix = "base",
                                    sectionTitleResId = R.string.base_investigator,
                                    collection = collection,
                                    showFanmade = showFanmade,
                                    ignoreCollection = ignoreCollection,
                                    styleResolver = styleResolver,
                                    flavorStyleResolver = flavorStyleResolver,
                                    toggleFavorite = cardDetailsViewModel::toggleFavorite,
                                    onTabooNavigation = onTabooNavigation,
                                    onFaqNavigation = onFaqNavigation,
                                    showAll = showAllRelations
                                )
                            }
                        }

                        cardDetailsWithRelations?.cardRelations?.otherVersions.run {
                            if (isNullOrEmpty()) return@run

                            cardDetailsRelationSection(
                                relatedCards = this,
                                prefix = "other_versions",
                                sectionTitleResId = R.string.other_versions,
                                collection = collection,
                                showFanmade = showFanmade,
                                ignoreCollection = ignoreCollection,
                                styleResolver = styleResolver,
                                flavorStyleResolver = flavorStyleResolver,
                                toggleFavorite = cardDetailsViewModel::toggleFavorite,
                                onTabooNavigation = onTabooNavigation,
                                onFaqNavigation = onFaqNavigation,
                                showAll = showAllRelations
                            )
                        }
                    }

                    if (!isDeckView && (isInvestigator || isAvailableForDecks)) {
                        cardDetailsDeckbuildingSection(
                            onShowBaseInvestigatorCards = {
                                if (!isBase) {
                                    cardDetailsWithRelations?.card?.details?.cardDetails?.run {
                                        onShowInvestigatorCardpool(
                                            alternateOfCode ?: duplicateOfCode ?: code,
                                            null
                                        )
                                    }
                                } else {
                                    cardDetailsWithRelations?.cardRelations?.base?.details?.cardDetails?.run {
                                        onShowInvestigatorCardpool(
                                            alternateOfCode ?: duplicateOfCode ?: code,
                                            null
                                        )
                                    }
                                }
                            },
                            onShowParallelInvestigatorCards = if (isParallel || isBase) { {
                                if (isBase) {
                                    cardDetailsWithRelations?.card?.details?.cardDetails?.run {
                                        onShowInvestigatorCardpool(
                                            alternateOfCode ?: duplicateOfCode ?: code,
                                            code
                                        )
                                    }
                                } else {
                                    cardDetailsWithRelations?.cardRelations?.parallel?.details?.cardDetails?.run {
                                        onShowInvestigatorCardpool(
                                            alternateOfCode ?: duplicateOfCode ?: code,
                                            code
                                        )
                                    }
                                }
                            } } else null,
                            onShowWhoCanTakeCard = if (!isInvestigator) { {
                                onShowWhoCanTakeCard(
                                    cardDetailsWithRelations?.card?.details?.cardDetails?.id
                                )
                            } } else null,
                            isBase = !isBase,
                        ) {
                            cardDetailsWithRelations?.card?.run {
                                onCreateNewDeckNavigation(
                                    details.cardDetails.alternateOfCode ?: details.cardDetails.code,
                                    details.cardDetails.parallel,
                                )
                            }
                        }
                    }

                    cardDetailsWithRelations?.cardRelations?.restrictedTo.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "restricted_to",
                            sectionTitleResId = R.string.restricted_to,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations,
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.requiredCards.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "required",
                            sectionTitleResId = R.string.required_cards,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.sideDeckRequiredCards.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "side_required_to",
                            sectionTitleResId = R.string.side_required_cards,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.advanced.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "advanced",
                            sectionTitleResId = R.string.advanced_cards,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.replacement.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "replacement",
                            sectionTitleResId = R.string.replacement_cards,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.parallelCards.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "parallel_card",
                            sectionTitleResId = R.string.parallel_cards,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.otherSignatures.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "other_signature",
                            sectionTitleResId = R.string.other_signature_cards,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.bound.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "bound",
                            sectionTitleResId = R.string.bound_cards,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.bonded.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "bonded",
                            sectionTitleResId = R.string.bonded,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    cardDetailsWithRelations?.cardRelations?.level.run {
                        if (isNullOrEmpty()) return@run

                        cardDetailsRelationSection(
                            relatedCards = this,
                            prefix = "level",
                            sectionTitleResId = R.string.other_level_cards,
                            collection = collection,
                            showFanmade = showFanmade,
                            ignoreCollection = ignoreCollection,
                            styleResolver = styleResolver,
                            flavorStyleResolver = flavorStyleResolver,
                            toggleFavorite = cardDetailsViewModel::toggleFavorite,
                            onTabooNavigation = onTabooNavigation,
                            onFaqNavigation = onFaqNavigation,
                            showAll = showAllRelations
                        )
                    }

                    if (!showAllRelations && hiddenCount > 0) {
                        item("show_hidden_button", "button") {
                            ArkhamButton(
                                title = stringResource(R.string.show_all_related_cards),
                                onClick = {
                                    showAllRelations = true
                                },
                            ) { color ->
                                ArkhamIconText(
                                    iconGlyph = AppIcon.Cards,
                                    color = color,
                                    size = 24.dp
                                )
                            }
                        }
                    }
                }
            }

            deckCardInfo?.let {
                CardDeckInfo(it, modifier = Modifier.align(Alignment.BottomEnd))
            }
        }
    }
}

@Composable
private fun CardDeckInfo(
    deckCardInfo: DeckCardItem,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CustomTheme.colors.d30,
        shape = CustomTheme.shapes.circle,
        modifier = modifier.padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            deckCardInfo.attachments.forEach { attachment ->
                AttachmentButton(
                    icon = attachment.icon,
                    count = attachment.count,
                    reverseColor = true
                )
            }

            if (deckCardInfo.quantity > 0) {
                Surface(
                    color = CustomTheme.colors.l30,
                    shape = CustomTheme.shapes.small,
                ) {
                    Text(
                        text = "×${deckCardInfo.quantity}",
                        style = CustomTheme.typography.text,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

private fun CardRelations.hiddenCount(
    collection: ArkhamCollection,
    ignoreCollection: Boolean,
    showFanmade: Boolean,
): Int {
    return listOf(
        bound,
        bonded,
        restrictedTo,
        advanced,
        replacement,
        requiredCards,
        sideDeckRequiredCards,
        parallelCards,
        otherVersions,
        level,
        otherSignatures,
    ).sumOf { cards ->
        cards.count { !it.shouldShow(collection, ignoreCollection, showFanmade) }
    } + listOfNotNull(parallel, base).count { 
        !it.shouldShow(collection, ignoreCollection, showFanmade)
    }
}