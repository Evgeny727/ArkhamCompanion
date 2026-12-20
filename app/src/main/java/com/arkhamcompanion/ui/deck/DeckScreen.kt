package com.arkhamcompanion.ui.deck

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.model.cards.AttachmentIcon
import com.arkhamcompanion.domain.model.cards.CardListItemUiModel
import com.arkhamcompanion.domain.model.cards.CardpoolTarget
import com.arkhamcompanion.domain.model.decks.ResolvedDeck
import com.arkhamcompanion.domain.utils.SpecialCardCodes.LOST_HOMUNCULUS
import com.arkhamcompanion.domain.utils.orZero
import com.arkhamcompanion.ui.cards.components.CardListItem
import com.arkhamcompanion.ui.cards.components.buildHeaderTitle
import com.arkhamcompanion.ui.cards.components.details.rememberCardTextStyles
import com.arkhamcompanion.ui.components.ArkhamIconText
import com.arkhamcompanion.ui.components.ArkhamSurfaceButton
import com.arkhamcompanion.ui.components.ArkhamSurfaceButtonGroup
import com.arkhamcompanion.ui.components.ArkhamTabooSetButton
import com.arkhamcompanion.ui.components.CardPoolSurfaceButton
import com.arkhamcompanion.ui.components.factionColor
import com.arkhamcompanion.ui.deck.components.AttachmentButton
import com.arkhamcompanion.ui.deck.components.AttachmentIcon
import com.arkhamcompanion.ui.deck.components.DeckErrorsExpandableSurface
import com.arkhamcompanion.ui.deck.components.DeckSlotsGroupHeader
import com.arkhamcompanion.ui.deck.components.DeckSlotsHeader
import com.arkhamcompanion.ui.decks.components.DeckOptionSelectionSurfaceButton
import com.arkhamcompanion.ui.decks.components.ParallelSelectionSurfaceButton
import com.arkhamcompanion.ui.decks.components.investigatorDetailsBack
import com.arkhamcompanion.ui.decks.components.investigatorDetailsFront
import com.arkhamcompanion.ui.icons.AppIcon
import com.arkhamcompanion.ui.theme.CustomTheme
import com.arkhamcompanion.ui.theme.FactionColors
import com.arkhamcompanion.ui.utils.CardTextStyleResolver
import com.arkhamcompanion.ui.utils.applyNavigationBarInsets
import com.arkhamcompanion.ui.utils.getCardRowHeight
import com.arkhamcompanion.ui.utils.getLocalizedAttachmentName

@Composable
fun DeckScreen(
    resolvedDeck: ResolvedDeck,
    factionColor: FactionColors,
    deckViewModel: DeckViewModel,
    onCardClick: (String, Int?, DeckCardType) -> Unit,
    modifier: Modifier = Modifier
) {
    val slots by deckViewModel.groupedSlots.collectAsState()
    val sideSlots by deckViewModel.groupedSideSlots.collectAsState()
    val extraSlots by deckViewModel.groupedExtraSlots.collectAsState()
    val attachmentSlots by deckViewModel.groupedAttachments.collectAsState()
    val bondedSlots by deckViewModel.bondedSlots.collectAsState()
    val limitedSlots by deckViewModel.limitedSlots.collectAsState()
    val tabooSetsList by deckViewModel.tabooSetIds.collectAsState()
    val collection by deckViewModel.collection.collectAsState()
    val deckOptions by deckViewModel.deckOptionsWithSelection.collectAsState()
    val cardsCount by deckViewModel.cardsCount.collectAsState()
    val totalCardsCount by deckViewModel.totalCardsCount.collectAsState()

    val deckErrors by deckViewModel.deckErrors.collectAsState()
    val illegalCards by deckViewModel.illegalCards.collectAsState()

    val resolvedEnvironment by deckViewModel.resolvedEnvironment.collectAsState()

    val bondedCount = remember(bondedSlots) { bondedSlots.sumOf { it.quantity } }

    val unspentXpString = resolvedDeck.deck.xp?.let {
        val availableXp = it + (resolvedDeck.deck.xpAdjustment ?: 0)
        val unspentXp = availableXp - (resolvedDeck.deck.xpSpent ?: 0)

        pluralStringResource(R.plurals.unspent_xp, unspentXp, unspentXp)
    }

    val styles = rememberCardTextStyles(flavorText = false)
    val flavorStyles = rememberCardTextStyles(flavorText = true)
    val styleResolver = remember(styles) {
        CardTextStyleResolver(styles)
    }
    val flavorStyleResolver = remember(flavorStyles) {
        CardTextStyleResolver(flavorStyles)
    }

    val cardRowHeight = getCardRowHeight()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .applyNavigationBarInsets(),
        contentPadding = PaddingValues(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        resolvedDeck.investigator.run {
            val frontDetails = if (resolvedDeck.deck.meta.alternateFrontCode != null) {
                cardRelations.parallel?.details ?: return@run
            } else {
                card.details
            }

            investigatorDetailsFront(
                cardDetailsWithPackInfo = frontDetails,
                collection = collection,
                styleResolver = styleResolver,
                flavorStyleResolver = flavorStyleResolver,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clickable {
                        onCardClick(
                            frontDetails.cardDetails.code,
                            frontDetails.cardDetails.tabooSetId,
                            DeckCardType.Investigator
                        )
                    }
            )

            if (card.details.cardDetails.code != LOST_HOMUNCULUS) {
                val backDetails = if (resolvedDeck.deck.meta.alternateBackCode != null) {
                    cardRelations.parallel?.details ?: return@run
                } else {
                    card.details
                }

                investigatorDetailsBack(
                    cardDetailsWithPackInfo = backDetails,
                    styleResolver = styleResolver,
                    flavorStyleResolver = flavorStyleResolver,
                    modifier = Modifier
                        .clickable {
                            onCardClick(
                                backDetails.cardDetails.code,
                                backDetails.cardDetails.tabooSetId,
                                DeckCardType.Investigator
                            )
                        }
                        .padding(bottom = 8.dp)
                )
            }
        }

        if (deckErrors.isNotEmpty()) {
            item("deck_errors", "errors") {
                DeckErrorsExpandableSurface(
                    deckErrors,
                    modifier = Modifier.animateContentSize().animateItem()
                )
            }
        }

        item("cards_count", "meta_line") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
            ) {
                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ArkhamIconText(
                        iconGlyph = AppIcon.CardOutline,
                        size = 32.dp,
                        color = CustomTheme.colors.m
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.card_count),
                        color = CustomTheme.colors.d30,
                        style = CustomTheme.typography.run { smallLabel + italic },
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = pluralStringResource(
                                R.plurals.card_count_total_count,
                                totalCardsCount,
                                cardsCount, totalCardsCount
                            ),
                            color = CustomTheme.colors.d30,
                            style = CustomTheme.typography.large,
                        )

                        if (bondedCount > 0) {
                            Text(
                                text = " · ${pluralStringResource(
                                    R.plurals.bonded_card_count,
                                    bondedCount,
                                    bondedCount
                                )}",
                                color = CustomTheme.colors.m,
                                style = CustomTheme.typography.small,
                            )
                        }
                    }
                }
            }
        }

        item("total_deck_xp", "meta_line") {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                HorizontalDivider(color = CustomTheme.colors.divider)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                ) {
                    Box(
                        modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ArkhamIconText(
                            iconGlyph = AppIcon.Xp,
                            size = 32.dp,
                            color = CustomTheme.colors.m
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.experience),
                            color = CustomTheme.colors.d30,
                            style = CustomTheme.typography.run { smallLabel + italic },
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.value_xp,
                                    resolvedDeck.deck.totalXp,
                                    resolvedDeck.deck.totalXp
                                ),
                                color = CustomTheme.colors.d30,
                                style = CustomTheme.typography.large,
                            )

                            if (unspentXpString != null) {
                                Text(
                                    text = " · $unspentXpString",
                                    color = CustomTheme.colors.m,
                                    style = CustomTheme.typography.small,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "surface_buttons_group", contentType = "buttons_group") {
            ArkhamSurfaceButtonGroup {
                if (resolvedDeck.deck.xp != null && unspentXpString != null) {
                    ArkhamSurfaceButton(
                        title = stringResource(R.string.upgrade_experience),
                        icon = AppIcon.Xp,
                        valueLabel = pluralStringResource(
                            R.plurals.value_xp,
                            resolvedDeck.deck.xp.orZero(),
                            resolvedDeck.deck.xp.orZero()
                        ),
                        valueLabelDescription = unspentXpString,
                        editable = false,
                    ) {  }

                    HorizontalDivider(color = CustomTheme.colors.divider)
                }

                CardPoolSurfaceButton(
                    resolvedEnvironment = resolvedEnvironment,
                    editable = false,
                    onClick = {}
                )

                HorizontalDivider(color = CustomTheme.colors.divider)

                ArkhamTabooSetButton(
                    resolvedDeck.deck.tabooId ?: 0,
                    tabooSetsList,
                    onTabooSetChange = {},
                    editable = false
                )

                deckOptions.forEach { option ->
                    HorizontalDivider(color = CustomTheme.colors.divider)

                    DeckOptionSelectionSurfaceButton(
                        option = option,
                        selections = resolvedDeck.deck.meta.selections,
                        onClick = { _, _ -> },
                        editable = false
                    )
                }

                if (resolvedDeck.investigator.cardRelations.parallel != null) {
                    HorizontalDivider(color = CustomTheme.colors.divider)

                    resolvedDeck.deck.meta.run {
                        ParallelSelectionSurfaceButton(
                            parallelSelection = (alternateFrontCode != null) to (alternateBackCode != null),
                            onClick = {},
                            editable = false
                        )
                    }
                }
            }
        }

        item("slots_header", "header") {
            DeckSlotsHeader(
                title = stringResource(R.string.deck_cards),
                factionColor = factionColor,
            )
        }

        items(
            items = slots,
            key = {
                when (it) {
                    is CardListItemUiModel.CategoryHeader -> "slots_${it.key}"
                    is CardListItemUiModel.CardItem -> "slots_${it.item.card.id}"
                }
            },
            contentType = { "card" }
        ) { cardItem ->
            when (cardItem) {
                is CardListItemUiModel.CategoryHeader -> {
                    DeckSlotsGroupHeader(
                        title = buildHeaderTitle(cardItem.category, cardItem.value),
                        cardsCount = cardItem.cardCount,
                        totalXp = cardItem.totalXp,
                    )
                }

                is CardListItemUiModel.CardItem -> {
                    val card = cardItem.item.card
                    val illegalTarget = illegalCards[card.code]
                    val isIllegal = illegalTarget == CardpoolTarget.Slots

                    CardListItem(
                        cardListItem = card,
                        rowHeight = cardRowHeight,
                        isFavorite = false,
                        invalid = isIllegal,
                        isInLimitedSlots = resolvedDeck.deck.ignoreDeckLimitSlots[card.code] != null,
                        onClick = {
                            onCardClick(
                                card.code,
                                resolvedDeck.deck.tabooId,
                                DeckCardType.Slots
                            )
                        },
                    ) {
                        cardItem.item.attachments.forEach { attachmentInfo ->
                            AttachmentButton(
                                icon = attachmentInfo.icon,
                                count = attachmentInfo.count
                            )
                        }

                        Text(
                            text = "×${cardItem.item.quantity}",
                            style = CustomTheme.typography.text
                        )
                    }
                }
            }
        }

        if (extraSlots.isNotEmpty()) {
            item("extra_slots_header", "header") {
                DeckSlotsHeader(
                    title = stringResource(R.string.extra_deck),
                    factionColor = factionColor,
                )
            }

            items(
                items = extraSlots,
                key = {
                    when (it) {
                        is CardListItemUiModel.CategoryHeader -> "extra_slots_${it.key}"
                        is CardListItemUiModel.CardItem -> "extra_slots_${it.item.card.id}"
                    }
                },
                contentType = { "card" }
            ) { cardItem ->
                when (cardItem) {
                    is CardListItemUiModel.CategoryHeader -> {
                        DeckSlotsGroupHeader(
                            title = buildHeaderTitle(cardItem.category, cardItem.value),
                            cardsCount = cardItem.cardCount,
                            totalXp = cardItem.totalXp,
                        )
                    }

                    is CardListItemUiModel.CardItem -> {
                        val card = cardItem.item.card
                        val illegalTarget = illegalCards[card.code]
                        val isIllegal = illegalTarget == CardpoolTarget.ExtraSlots

                        CardListItem(
                            cardListItem = card,
                            rowHeight = cardRowHeight,
                            isFavorite = false,
                            invalid = isIllegal,
                            isInLimitedSlots = resolvedDeck.deck.ignoreDeckLimitSlots[card.code] != null,
                            onClick = {
                                onCardClick(
                                    card.code,
                                    resolvedDeck.deck.tabooId,
                                    DeckCardType.ExtraSlots
                                )
                            },
                        ) {
                            Text(
                                text = "×${cardItem.item.quantity}",
                                style = CustomTheme.typography.text
                            )
                        }
                    }
                }
            }
        }

        if (bondedCount > 0) {
            item("bonded_slots_header", "header") {
                DeckSlotsHeader(
                    title = stringResource(R.string.bonded_cards_count, bondedCount),
                    factionColor = factionColor,
                )
            }

            items(
                items = bondedSlots,
                key = { "bonded_slots_${it.card.id}" },
                contentType = { "card" }
            ) { (card, _, _) ->
                CardListItem(
                    cardListItem = card,
                    rowHeight = cardRowHeight,
                    isFavorite = false,
                    onClick = {
                        onCardClick(
                            card.code,
                            resolvedDeck.deck.tabooId,
                            DeckCardType.Bonded
                        )
                    },
                ) {
                    Text(
                        text = "×${card.quantity}",
                        style = CustomTheme.typography.text
                    )
                }
            }
        }

        limitedSlots.forEachIndexed { index, (entries, totalCount, _, option) ->
            item("limited_option_slots_header_${option.name}_$index", "header") {
                DeckSlotsHeader(
                    title = (option.name ?: stringResource(R.string.limited_slots)) +
                            " ($totalCount / ${option.limit.orZero()})",
                    factionColor = factionColor,
                )
            }

            items(
                items = entries,
                key = { "limited_slots_${option.name}_${index}_${it.card.id}" },
                contentType = { "card" }
            ) { (card, quantity, _) ->
                CardListItem(
                    cardListItem = card,
                    rowHeight = cardRowHeight,
                    isFavorite = false,
                    onClick = {
                        onCardClick(
                            card.code,
                            resolvedDeck.deck.tabooId,
                            DeckCardType.LimitedSlots(index)
                        )
                    },
                ) {
                    Text(
                        text = "×$quantity",
                        style = CustomTheme.typography.text
                    )
                }
            }
        }

        if (sideSlots.isNotEmpty()) {
            item("side_slots_header", "header") {
                DeckSlotsHeader(
                    title = stringResource(R.string.side_deck),
                    factionColor = factionColor,
                )
            }

            items(
                items = sideSlots,
                key = {
                    when (it) {
                        is CardListItemUiModel.CategoryHeader -> "side_slots_${it.key}"
                        is CardListItemUiModel.CardItem -> "side_slots_${it.item.card.id}"
                    }
                },
                contentType = { "card" }
            ) { cardItem ->
                when (cardItem) {
                    is CardListItemUiModel.CategoryHeader -> {
                        DeckSlotsGroupHeader(
                            title = buildHeaderTitle(cardItem.category, cardItem.value),
                            cardsCount = cardItem.cardCount,
                            totalXp = cardItem.totalXp,
                        )
                    }

                    is CardListItemUiModel.CardItem -> {
                        val card = cardItem.item.card

                        CardListItem(
                            cardListItem = card,
                            rowHeight = cardRowHeight,
                            isFavorite = false,
                            isInLimitedSlots = resolvedDeck.deck.ignoreDeckLimitSlots[card.code] != null,
                            onClick = {
                                onCardClick(
                                    card.code,
                                    resolvedDeck.deck.tabooId,
                                    DeckCardType.SideSlots
                                )
                            },
                        ) {
                            Text(
                                text = "×${cardItem.item.quantity}",
                                style = CustomTheme.typography.text
                            )
                        }
                    }
                }
            }
        }

        attachmentSlots.forEachIndexed { index, attachmentSlot ->
            item(attachmentSlot.name, "header") {
                val attachmentName = getLocalizedAttachmentName(attachmentSlot.name)?.let {
                    stringResource(it)
                } ?: attachmentSlot.name

                DeckSlotsHeader(
                    title = buildAnnotatedString {
                        if (attachmentSlot.icon !is AttachmentIcon.Link) {
                            appendInlineContent("attachment_icon")
                        }
                        append(" ")
                        append(attachmentName)
                        append(" ")
                        append("(${attachmentSlot.totalCount} / ${attachmentSlot.targetSize})")
                    },
                    factionColor = factionColor(attachmentSlot.faction),
                    inlineContent = attachmentSlot.icon.takeIf {
                        it !is AttachmentIcon.Link
                    }?.let { icon ->
                        "attachment_icon" to InlineTextContent(
                            placeholder = Placeholder(
                                width = 24.sp,
                                height = 24.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                            )
                        ) {
                            AttachmentIcon(
                                icon = icon,
                                color = Color.White
                            )
                        }
                    }
                )
            }

            items(
                items = attachmentSlot.cards,
                key = { (card, _, _) -> "${attachmentSlot.name}_${card.id}" },
                contentType = { "card" }
            ) { (card, quantity, _) ->
                CardListItem(
                    cardListItem = card,
                    rowHeight = cardRowHeight,
                    isFavorite = false,
                    onClick = {
                        onCardClick(
                            card.code,
                            resolvedDeck.deck.tabooId,
                            DeckCardType.AttachmentSlots(index)
                        )
                    },
                ) {
                    Text(
                        text = "×$quantity",
                        style = CustomTheme.typography.text
                    )
                }
            }
        }
    }
}