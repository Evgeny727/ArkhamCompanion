package com.arkhamcompanion.ui.cards.filters

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.model.cards.NullableIntRange
import com.arkhamcompanion.domain.model.cards.Ownership
import com.arkhamcompanion.domain.model.settings.isEmpty
import com.arkhamcompanion.domain.model.settings.isNotEmpty
import com.arkhamcompanion.domain.utils.orEmpty
import com.arkhamcompanion.ui.cards.CardsFiltersActionsScreen
import com.arkhamcompanion.ui.cards.CardsFiltersAssetsScreen
import com.arkhamcompanion.ui.cards.CardsFiltersCardsAccessScreen
import com.arkhamcompanion.ui.cards.CardsFiltersEncountersScreen
import com.arkhamcompanion.ui.cards.CardsFiltersEnemiesScreen
import com.arkhamcompanion.ui.cards.CardsFiltersIllustratorsScreen
import com.arkhamcompanion.ui.cards.CardsFiltersInvestigatorAccessScreen
import com.arkhamcompanion.ui.cards.CardsFiltersLocationsScreen
import com.arkhamcompanion.ui.cards.CardsFiltersPacksScreen
import com.arkhamcompanion.ui.cards.CardsFiltersSubTypesScreen
import com.arkhamcompanion.ui.cards.CardsFiltersTraitsScreen
import com.arkhamcompanion.ui.cards.CardsFiltersTypesScreen
import com.arkhamcompanion.ui.cards.CardsFiltersViewModel
import com.arkhamcompanion.ui.cards.CardsViewModel
import com.arkhamcompanion.ui.cards.FilterSection
import com.arkhamcompanion.ui.cards.components.factionIcon
import com.arkhamcompanion.ui.cards.components.filters.ArkhamFiltersCheckboxOption
import com.arkhamcompanion.ui.cards.components.filters.ArkhamRangeSlider
import com.arkhamcompanion.ui.cards.components.filters.ArkhamSingleToggleButtonGroup
import com.arkhamcompanion.ui.cards.components.filters.ArkhamToggleButtonGroup
import com.arkhamcompanion.ui.cards.components.filters.CollapsableFiltersSection
import com.arkhamcompanion.ui.cards.components.filters.FilersSkillIconsSection
import com.arkhamcompanion.ui.cards.components.filters.FiltersPropertiesSectionContent
import com.arkhamcompanion.ui.cards.components.filters.NavigationFilterButton
import com.arkhamcompanion.ui.components.ArkhamButton
import com.arkhamcompanion.ui.components.ArkhamCheckboxButton
import com.arkhamcompanion.ui.components.ArkhamIconText
import com.arkhamcompanion.ui.components.ArkhamTabooDialog
import com.arkhamcompanion.ui.components.factionColor
import com.arkhamcompanion.ui.icons.AppIcon
import com.arkhamcompanion.ui.navigation.cards.AVAILABLE_CARDS_GRAPH_FILTERS
import com.arkhamcompanion.ui.navigation.cards.CardsGraphFilter
import com.arkhamcompanion.ui.navigation.cards.CardsGraphState
import com.arkhamcompanion.ui.navigation.cards.ELIGIBLE_INVESTIGATORS_GRAPH_FILTERS
import com.arkhamcompanion.ui.navigation.cards.MAIN_CARDS_GRAPH_FILTERS
import com.arkhamcompanion.ui.theme.CustomTheme
import com.arkhamcompanion.ui.theme.LocalLanguage
import com.arkhamcompanion.ui.utils.getLocalizedAction
import com.arkhamcompanion.ui.utils.getLocalizedSkill
import com.arkhamcompanion.ui.utils.getLocalizedSlot
import com.arkhamcompanion.ui.utils.getLocalizedTrait
import com.arkhamcompanion.ui.utils.getLocalizedUse
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableMap

@Composable
fun CardsFiltersScreen(
    cardsViewModel: CardsViewModel,
    cardsFiltersViewModel: CardsFiltersViewModel,
    parentConfig: CardsGraphState,
    navigateTo: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val resources = LocalResources.current
    val defaultFilters = cardsViewModel.defaultFilters
    val filters by cardsViewModel.cardFilters.collectAsState()
    val spoilerState by cardsViewModel.spoilerState.collectAsState()
    val filtersUiState by cardsFiltersViewModel.uiState.collectAsState()
    val allFactions by cardsFiltersViewModel.factions.collectAsState()
    val factions = remember(allFactions, spoilerState) {
        allFactions.filter { faction ->
            spoilerState || faction.key != Faction.Mythos
        }.toImmutableMap()
    }
    val types by cardsFiltersViewModel.types.collectAsState()
    val subtypes by cardsFiltersViewModel.subtypes.collectAsState()
    val encounterSets by cardsFiltersViewModel.encounterSets.collectAsState()
    val packsMap by cardsFiltersViewModel.packsMap.collectAsState()
    val taboos by cardsFiltersViewModel.taboos.collectAsState()
    var showTabooDialog by remember { mutableStateOf(false) }
    val availableFilters = when (parentConfig) {
        CardsGraphState.Main -> MAIN_CARDS_GRAPH_FILTERS
        is CardsGraphState.Investigator -> AVAILABLE_CARDS_GRAPH_FILTERS
        is CardsGraphState.Card, is CardsGraphState.DeckInvestigator -> ELIGIBLE_INVESTIGATORS_GRAPH_FILTERS
    }
    val environmentClassifier by cardsFiltersViewModel.environmentClassifier.collectAsState(null)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item("factions_filter", "segmented_button") {
            ArkhamToggleButtonGroup(
                values = factions.keys,
                selectedValues = filters.factions,
                onValueToggle = cardsViewModel::updateFactions,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 8.dp,
                        end = 8.dp,
                        bottom = 16.dp
                    )
            ) { faction, selected ->
                ArkhamIconText(
                    iconGlyph = factionIcon(faction),
                    size = when (faction) {
                        Faction.Mythos, Faction.Neutral -> 28.dp
                        else -> 32.dp
                    },
                    color = if (selected) factionColor(faction).text else CustomTheme.colors.m,
                    modifier = Modifier.align(
                        alignment = if (faction == Faction.Neutral || faction == Faction.Mythos) Alignment.BottomCenter
                        else Alignment.Center
                    )
                )
            }
        }

        if (filters.cardpoolFilter != null) {
            item("investigator_filter", "button") {
                ArkhamCheckboxButton(
                    title = stringResource(R.string.investigator) + CustomTheme.language.colon
                            + filters.cardpoolFilter!!.investigatorConfig.investigatorName,
                    isSelected = true,
                    isRegularText = true,
                    modifier = Modifier.padding(8.dp)
                ) { cardsViewModel.clearCardpoolFilter() }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (filters.whoCanTakeCard.orEmpty().isNotEmpty()) {
            item("cards_filter", "button") {
                ArkhamCheckboxButton(
                    title = stringResource(R.string.card_access) + CustomTheme.language.colon
                            + filters.whoCanTakeCard.run { if (this!!.size == 1) first().name else size },
                    isSelected = true,
                    isRegularText = true,
                    modifier = Modifier.padding(8.dp)
                ) { cardsViewModel.clearWhoCanTakeCardFilter() }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.LevelFilter in availableFilters) {
            item("level_section", "section") {
                val label = stringResource(R.string.level)
                val colon = LocalLanguage.current.colon
                val isCollapsed = filtersUiState.collapsedSections[FilterSection.Level] ?: true
                val range = filters.levelFilter.forcedRange ?: filters.levelFilter.range
                val isDefaultValues = range == defaultFilters.levelFilter.range
                val nullText = stringResource(R.string.none)

                CollapsableFiltersSection(
                    label = if (isDefaultValues) stringResource(R.string.label_all, label)
                    else label + colon + range.format(nullText),
                    isNotCollapsed = !isCollapsed,
                    onCollapseChange = {
                        cardsFiltersViewModel.toggleSection(FilterSection.Level)
                    },
                    onSectionClear = cardsViewModel::clearLevelFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .animateContentSize()
                ) {
                    ArkhamRangeSlider(
                        range = range,
                        maxRange = defaultFilters.levelFilter.range,
                        onUpdateRange = cardsViewModel::updateLevelRange,
                        nullText = nullText
                    )
                }

                if (!isCollapsed) HorizontalDivider(color = CustomTheme.colors.divider)
            }

            if (filtersUiState.collapsedSections[FilterSection.Level] ?: true) {
                item("level_short_filter", "segmented_button") {
                    ArkhamSingleToggleButtonGroup(
                        values = persistentListOf(
                            NullableIntRange(0, 0), NullableIntRange(1, 5)
                        ),
                        selectedValue = filters.levelFilter.forcedRange,
                        onValueToggle = cardsViewModel::toggleForcedLevelRange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) { range ->
                        val text = if (range.min == 0)
                            stringResource(R.string.level_start, range.min!!)
                        else stringResource(R.string.level_start_end, range.min!!, range.max!!)
                        Text(
                            text = text,
                            style = CustomTheme.typography.small
                        )
                    }

                    HorizontalDivider(color = CustomTheme.colors.divider)
                }
            }
        }

        if (CardsGraphFilter.TypeFilter in availableFilters) {
            item("type_navigation", "navigation") {
                val label = stringResource(R.string.types)
                val selectedTypes = filters.types.mapNotNull { types[it] }

                NavigationFilterButton(
                    label = selectedFilterLabel(label, selectedTypes),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    navigateTo(CardsFiltersTypesScreen(parentConfig))
                }
            }

            item("type_short_filter", "segmented_button") {
                ArkhamToggleButtonGroup(
                    values = persistentSetOf(
                        CardType.Asset, CardType.Event, CardType.Skill
                    ),
                    selectedValues = filters.types,
                    onValueToggle = cardsViewModel::updateTypes,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) { type, _ ->
                    Text(
                        text = types[type].toString(),
                        style = CustomTheme.typography.small
                    )
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.SubTypeFilter in availableFilters) {
            item("subtype_navigation", "navigation") {
                val label = stringResource(R.string.subtypes)
                val selectedSubTypes = filters.subTypes.mapNotNull { subtypes[it] }

                NavigationFilterButton(
                    label = selectedFilterLabel(label, selectedSubTypes),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    navigateTo(CardsFiltersSubTypesScreen(parentConfig))
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        item("favorite_button", "button") {
            ArkhamCheckboxButton(
                title = stringResource(R.string.favorites),
                isSelected = filters.favoritesOnly,
                isRegularText = true,
                onValueChange = cardsViewModel::toggleFavorites,
                modifier = Modifier.padding(8.dp)
            )

            HorizontalDivider(color = CustomTheme.colors.divider)
        }

        if (CardsGraphFilter.InvestigatorAccessFilter in availableFilters) {
            item("choose_investigator_filter", "navigation") {
                NavigationFilterButton(
                    label = stringResource(R.string.investigator) + CustomTheme.language.colon +
                            (filters.cardpoolFilter?.investigatorConfig?.investigatorName
                                ?: stringResource(R.string.none)),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    navigateTo(CardsFiltersInvestigatorAccessScreen(parentConfig))
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.CardsAccessFilter in availableFilters) {
            item("choose_cards_filter", "navigation") {
                NavigationFilterButton(
                    label = stringResource(R.string.card_access) + CustomTheme.language.colon +
                            if (filters.whoCanTakeCard.orEmpty().isEmpty()) {
                                stringResource(R.string.none)
                            } else {
                                filters.whoCanTakeCard!!.size
                            },
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    navigateTo(CardsFiltersCardsAccessScreen(parentConfig))
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.InvestigatorSkillsFilter in availableFilters) {
            item("investigator_skills_section", "section") {
                val label = stringResource(R.string.skills)
                val willpowerText = stringResource(R.string.willpower)
                val intellectText = stringResource(R.string.intellect)
                val combatText = stringResource(R.string.combat)
                val agilityText = stringResource(R.string.agility)
                val colon = LocalLanguage.current.colon
                val isCollapsed = filtersUiState.collapsedSections[FilterSection.InvestigatorSkills] ?: true
                val isDefaultValues = filters.investigatorSkillsFilter == defaultFilters.investigatorSkillsFilter
                val willpowerValues = "$willpowerText (${
                    filters.investigatorSkillsFilter.willpower.format()
                })"
                val intellectValues = "$intellectText (${
                    filters.investigatorSkillsFilter.intellect.format()
                })"
                val combatValues = "$combatText (${
                    filters.investigatorSkillsFilter.combat.format()
                })"
                val agilityValues = "$agilityText (${
                    filters.investigatorSkillsFilter.agility.format()
                })"

                CollapsableFiltersSection(
                    label = if (isDefaultValues) stringResource(R.string.label_all, label)
                    else "$label$colon$willpowerValues, $intellectValues, $combatValues, $agilityValues",
                    isNotCollapsed = !isCollapsed,
                    onCollapseChange = {
                        cardsFiltersViewModel.toggleSection(FilterSection.InvestigatorSkills)
                    },
                    onSectionClear = cardsViewModel::clearInvestigatorSkillsFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .animateContentSize()
                ) {
                    Text(
                        text = willpowerText,
                        style = CustomTheme.typography.menuText
                    )

                    ArkhamRangeSlider(
                        range = filters.investigatorSkillsFilter.willpower,
                        maxRange = defaultFilters.investigatorSkillsFilter.willpower,
                        onUpdateRange = cardsViewModel::updateWillpowerRange,
                    )

                    HorizontalDivider(color = CustomTheme.colors.divider)

                    Text(
                        text = intellectText,
                        style = CustomTheme.typography.menuText
                    )

                    ArkhamRangeSlider(
                        range = filters.investigatorSkillsFilter.intellect,
                        maxRange = defaultFilters.investigatorSkillsFilter.intellect,
                        onUpdateRange = cardsViewModel::updateIntellectRange,
                    )

                    HorizontalDivider(color = CustomTheme.colors.divider)

                    Text(
                        text = combatText,
                        style = CustomTheme.typography.menuText
                    )

                    ArkhamRangeSlider(
                        range = filters.investigatorSkillsFilter.combat,
                        maxRange = defaultFilters.investigatorSkillsFilter.combat,
                        onUpdateRange = cardsViewModel::updateCombatRange,
                    )

                    HorizontalDivider(color = CustomTheme.colors.divider)

                    Text(
                        text = agilityText,
                        style = CustomTheme.typography.menuText
                    )

                    ArkhamRangeSlider(
                        range = filters.investigatorSkillsFilter.agility,
                        maxRange = defaultFilters.investigatorSkillsFilter.agility,
                        onUpdateRange = cardsViewModel::updateAgilityRange,
                    )
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.CostFiler in availableFilters) {
            item("cost_section", "section") {
                val label = stringResource(R.string.cost)
                val colon = LocalLanguage.current.colon
                val isCollapsed = filtersUiState.collapsedSections[FilterSection.Cost] ?: true
                val isDefaultValues = filters.costFilter == defaultFilters.costFilter
                val nullText = stringResource(R.string.none)

                CollapsableFiltersSection(
                    label = if (isDefaultValues) stringResource(R.string.label_all, label)
                    else "$label$colon${filters.costFilter.range.format(nullText)}",
                    isNotCollapsed = !isCollapsed,
                    onCollapseChange = {
                        cardsFiltersViewModel.toggleSection(FilterSection.Cost)
                    },
                    onSectionClear = cardsViewModel::clearCostFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .animateContentSize()
                ) {
                    ArkhamRangeSlider(
                        range = filters.costFilter.range,
                        maxRange = defaultFilters.costFilter.range,
                        onUpdateRange = cardsViewModel::updateCostRange,
                        nullText = nullText
                    )

                    ArkhamFiltersCheckboxOption(
                        title = stringResource(R.string.even),
                        isSelected = filters.costFilter.evenCost,
                        onValueChange = cardsViewModel::toggleEvenCost
                    )

                    ArkhamFiltersCheckboxOption(
                        title = stringResource(R.string.odd),
                        isSelected = filters.costFilter.oddCost,
                        onValueChange = cardsViewModel::toggleOddCost
                    )
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.SkillsFilter in availableFilters) {
            item("skills_section", "section") {
                FilersSkillIconsSection(
                    skillsFilter = filters.skillsFilter,
                    defaultFilter = defaultFilters.skillsFilter,
                    isCollapsed = filtersUiState.collapsedSections[FilterSection.Skills] ?: true,
                    onCollapseChange = {
                        cardsFiltersViewModel.toggleSection(FilterSection.Skills)
                    },
                    onSectionClear = cardsViewModel::clearSkillsFilter,
                    onValueToggle = cardsViewModel::updateSkillsFilter
                )
            }
        }

        item("action_navigation", "navigation") {
            val label = stringResource(R.string.actions)
            val selectedActions = filters.actions.map {
                stringResource(getLocalizedAction(it))
            }

            NavigationFilterButton(
                label = selectedFilterLabel(label, selectedActions),
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                navigateTo(CardsFiltersActionsScreen(parentConfig))
            }

            HorizontalDivider(color = CustomTheme.colors.divider)
        }

        item("trait_navigation", "navigation") {
            val label = stringResource(R.string.traits)
            val selectedTraits = filters.traits.take(10).map {
                stringResource(getLocalizedTrait(it))
            }

            NavigationFilterButton(
                label = selectedFilterLabel(label, selectedTraits),
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                navigateTo(CardsFiltersTraitsScreen(parentConfig))
            }

            HorizontalDivider(color = CustomTheme.colors.divider)
        }

        item("health_sanity_section", "section") {
            val healthText = stringResource(R.string.health)
            val sanityText = stringResource(R.string.sanity)
            val label = "$healthText / $sanityText"
            val colon = LocalLanguage.current.colon
            val isCollapsed = filtersUiState.collapsedSections[FilterSection.HealthSanity] ?: true
            val isDefaultValues = filters.healthSanityFilter == defaultFilters.healthSanityFilter
            val nullText = stringResource(R.string.none)
            val healthValues = "$healthText (${
                filters.healthSanityFilter.health.format(nullText)
            })"
            val sanityValues = "$sanityText (${
                filters.healthSanityFilter.sanity.format(nullText)
            })"

            CollapsableFiltersSection(
                label = if (isDefaultValues) stringResource(R.string.label_all, label)
                    else "$label$colon$healthValues, $sanityValues",
                isNotCollapsed = !isCollapsed,
                onCollapseChange = {
                    cardsFiltersViewModel.toggleSection(FilterSection.HealthSanity)
                },
                onSectionClear = cardsViewModel::clearHealthSanityFilter,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .animateContentSize()
            ) {
                Text(
                    text = healthText,
                    style = CustomTheme.typography.menuText
                )

                ArkhamRangeSlider(
                    range = filters.healthSanityFilter.health,
                    maxRange = defaultFilters.healthSanityFilter.health,
                    onUpdateRange = cardsViewModel::updateHealthRange,
                    nullText = nullText,
                    nullAsZero = true
                )

                ArkhamFiltersCheckboxOption(
                    title = stringResource(R.string.per_investigator),
                    isSelected = filters.healthSanityFilter.healthPerInvestigator,
                    onValueChange = cardsViewModel::toggleHealthPerInvestigator
                )

                HorizontalDivider(color = CustomTheme.colors.divider)

                Text(
                    text = sanityText,
                    style = CustomTheme.typography.menuText
                )

                ArkhamRangeSlider(
                    range = filters.healthSanityFilter.sanity,
                    maxRange = defaultFilters.healthSanityFilter.sanity,
                    onUpdateRange = cardsViewModel::updateSanityRange,
                    nullText = nullText,
                    nullAsZero = true
                )

                ArkhamFiltersCheckboxOption(
                    title = stringResource(R.string.include_x_health_or_sanity),
                    isSelected = filters.healthSanityFilter.includeXHealthOrSanity,
                    onValueChange = cardsViewModel::toggleIncludeXHealthOrSanity
                )
            }

            HorizontalDivider(color = CustomTheme.colors.divider)
        }

        if (CardsGraphFilter.AssetFilter in availableFilters) {
            item("asset_navigation", "navigation") {
                val slotsText = stringResource(R.string.slots)
                val usesText = stringResource(R.string.uses)
                val boostsText = stringResource(R.string.boost)
                val parts = remember(filters.assetFilter, resources) {
                    buildList {
                        if (filters.assetFilter.slots.isNotEmpty()) {
                            add(
                                "$slotsText (" + filters.assetFilter.slots
                                    .joinToString(", ") {
                                        resources.getString(getLocalizedSlot(it))
                                    } + ")"
                            )
                        }
                        if (filters.assetFilter.uses.isNotEmpty()) {
                            add(
                                "$usesText (" + filters.assetFilter.uses
                                    .take(10)
                                    .joinToString(", ") {
                                        resources.getString(getLocalizedUse(it))
                                    } + ")"
                            )
                        }
                        if (filters.assetFilter.skillBoosts.isNotEmpty()) {
                            add(
                                "$boostsText (" + filters.assetFilter.skillBoosts
                                    .joinToString(", ") {
                                        resources.getString(getLocalizedSkill(it))
                                    } + ")"
                            )
                        }
                    }.joinToString(", ")
                }
                val label = stringResource(R.string.assets_parts, parts)
                val textAll = stringResource(R.string.assets_all)
                val text = if (parts.isNotEmpty()) label else textAll

                NavigationFilterButton(
                    label = text,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    navigateTo(CardsFiltersAssetsScreen(parentConfig))
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.PropertiesFilter in availableFilters) {
            item("properties_section", "section") {
                val label = stringResource(R.string.properties)
                val isCollapsed = filtersUiState.collapsedSections[FilterSection.Properties] ?: true

                CollapsableFiltersSection(
                    label = label,
                    isNotCollapsed = isCollapsed,
                    onCollapseChange = {
                        cardsFiltersViewModel.toggleSection(FilterSection.Properties)
                    },
                    onSectionClear = cardsViewModel::clearPropertiesFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .animateContentSize()
                ) {
                    FiltersPropertiesSectionContent(
                        propertiesFilter = filters.propertiesFilter,
                        onValueChange = cardsViewModel::updatePropertiesFilter
                    )
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.EnemyFilter in availableFilters) {
            item("enemy_navigation", "navigation") {
                val fightText = stringResource(R.string.fight)
                val evadeText = stringResource(R.string.evade)
                val damageText = stringResource(R.string.damage)
                val horrorText = stringResource(R.string.horror)
                val noValue = stringResource(R.string.none)
                val fightEvadeNoValue = "—"
                val parts = remember(filters.enemyFilter) {
                    buildList {
                        if (filters.enemyFilter.fight != defaultFilters.enemyFilter.fight) {
                            add("$fightText (${filters.enemyFilter.fight.format(fightEvadeNoValue)})")
                        }
                        if (filters.enemyFilter.evade != defaultFilters.enemyFilter.evade) {
                            add("$evadeText (${filters.enemyFilter.evade.format(fightEvadeNoValue)})")
                        }
                        if (filters.enemyFilter.damage != defaultFilters.enemyFilter.damage) {
                            add("$damageText (${filters.enemyFilter.damage.format(noValue)})")
                        }
                        if (filters.enemyFilter.horror != defaultFilters.enemyFilter.horror) {
                            add("$horrorText (${filters.enemyFilter.horror.format(noValue)})")
                        }
                    }.joinToString(", ")
                }
                val label = stringResource(R.string.enemies_parts, parts)
                val textAll = stringResource(R.string.enemies_all)
                val text = if (parts.isNotEmpty()) label else textAll

                NavigationFilterButton(
                    label = text,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    navigateTo(CardsFiltersEnemiesScreen(parentConfig))
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.LocationFilter in availableFilters) {
            item("location_navigation", "navigation") {
                val shroudText = stringResource(R.string.shroud)
                val cluesText = stringResource(R.string.clues)
                val noValue = "—"
                val parts = remember(filters.locationFilter) {
                    buildList {
                        if (filters.locationFilter.shroud != defaultFilters.locationFilter.shroud) {
                            add("$shroudText (${filters.locationFilter.shroud.format(noValue)})")
                        }
                        if (filters.locationFilter.clues != defaultFilters.locationFilter.clues) {
                            add("$cluesText (${filters.locationFilter.clues.format(noValue)})")
                        }
                    }.joinToString(", ")
                }
                val label = stringResource(R.string.locations_parts, parts)
                val textAll = stringResource(R.string.locations_all)
                val text = if (parts.isNotEmpty()) label else textAll

                NavigationFilterButton(
                    label = text,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    navigateTo(CardsFiltersLocationsScreen(parentConfig))
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        if (CardsGraphFilter.EncounterSetFilter in availableFilters) {
            item("encounter_navigation", "navigation") {
                val label = stringResource(R.string.encounter_sets)
                val selectedEncounterSets = filters.encounterSets.take(10)
                    .mapNotNull { encounterSets[it]?.first }

                NavigationFilterButton(
                    label = selectedFilterLabel(label, selectedEncounterSets),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    navigateTo(CardsFiltersEncountersScreen(parentConfig))
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        item("ownership_section", "section") {
            val ownershipAllText = stringResource(R.string.ownership_all)
            val ownershipUnavailableText = stringResource(R.string.ownership_unavailable)
            val label = stringResource(R.string.ownership_filter)
            val defaultText = stringResource(R.string.ownership_collection)
            val colon = LocalLanguage.current.colon
            val isCollapsed = filtersUiState.collapsedSections[FilterSection.Ownership] ?: true

            CollapsableFiltersSection(
                label = "$label$colon" + when (filters.ownershipFilter) {
                    Ownership.All -> ownershipAllText
                    Ownership.Collection -> defaultText
                    Ownership.Unavailable -> ownershipUnavailableText
                },
                isNotCollapsed = !isCollapsed,
                onCollapseChange = {
                    cardsFiltersViewModel.toggleSection(FilterSection.Ownership)
                },
                onSectionClear = cardsViewModel::clearOwnershipFilter,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .animateContentSize()
            ) {
                ArkhamSingleToggleButtonGroup(
                    values = persistentListOf(Ownership.All, Ownership.Unavailable),
                    selectedValue = filters.ownershipFilter,
                    onValueToggle = cardsViewModel::toggleOwnershipFilter,
                    modifier = Modifier.fillMaxWidth()
                ) { ownership ->
                    Text(
                        text = when (ownership) {
                            Ownership.All -> ownershipAllText
                            Ownership.Unavailable -> ownershipUnavailableText
                            else -> ""
                        },
                        style = CustomTheme.typography.small
                    )
                }
            }

            HorizontalDivider(color = CustomTheme.colors.divider)
        }

        if (CardsGraphFilter.RewardsFilter in availableFilters) {
            item("rewards_section", "section") {
                val allRewardsText = stringResource(R.string.all_rewards)
                val noRewardsText = stringResource(R.string.none)
                val label = stringResource(R.string.unlocked_rewards)
                val defaultText = stringResource(R.string.default_text)
                val colon = LocalLanguage.current.colon
                val isCollapsed = filtersUiState.collapsedSections[FilterSection.Rewards] ?: true
                val isDefaultValues = filters.rewardsFilter == defaultFilters.rewardsFilter

                CollapsableFiltersSection(
                    label = "$label$colon" + if (isDefaultValues) defaultText
                        else if (filters.rewardsFilter == true) allRewardsText else noRewardsText,
                    isNotCollapsed = !isCollapsed,
                    onCollapseChange = {
                        cardsFiltersViewModel.toggleSection(FilterSection.Rewards)
                    },
                    onSectionClear = cardsViewModel::clearRewardsFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .animateContentSize()
                ) {
                    ArkhamSingleToggleButtonGroup(
                        values = persistentListOf(true, false),
                        selectedValue = filters.rewardsFilter,
                        onValueToggle = cardsViewModel::toggleRewardsFilter,
                        modifier = Modifier.fillMaxWidth()
                    ) { showAll ->
                        Text(
                            text = if (showAll) allRewardsText else noRewardsText,
                            style = CustomTheme.typography.small
                        )
                    }
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        item("official_section", "section") {
            val officialOnlyText = stringResource(R.string.official_only)
            val fanmadeOnlyText = stringResource(R.string.fanmade_only)
            val label = stringResource(R.string.fanmade_content)
            val defaultText = stringResource(R.string.default_text)
            val colon = LocalLanguage.current.colon
            val isCollapsed = filtersUiState.collapsedSections[FilterSection.Official] ?: true
            val isDefaultValues = filters.officialFilter == defaultFilters.officialFilter

            CollapsableFiltersSection(
                label = "$label$colon" + if (isDefaultValues) defaultText
                    else if (filters.officialFilter == true) officialOnlyText else fanmadeOnlyText,
                isNotCollapsed = !isCollapsed,
                onCollapseChange = {
                    cardsFiltersViewModel.toggleSection(FilterSection.Official)
                },
                onSectionClear = cardsViewModel::clearOfficialFilter,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .animateContentSize()
            ) {
                ArkhamSingleToggleButtonGroup(
                    values = persistentListOf(false, true),
                    selectedValue = filters.officialFilter,
                    onValueToggle = cardsViewModel::toggleOfficialFilter,
                    modifier = Modifier.fillMaxWidth()
                ) { official ->
                    Text(
                        text = if (official) officialOnlyText else fanmadeOnlyText,
                        style = CustomTheme.typography.small
                    )
                }
            }

            HorizontalDivider(color = CustomTheme.colors.divider)
        }

        item("pack_navigation", "navigation") {
            val textAll = stringResource(R.string.packs_all)
            val selectedPacks = filters.packs.reprintPacks.take(10).mapNotNull { packsMap[it]?.name } +
                    filters.packs.packs.take(10).mapNotNull { packsMap[it]?.name }
            val label = stringResource(
                R.string.packs_value,
                selectedPacks.joinToString(", ", limit = 3)
            )
            val text = if (selectedPacks.isNotEmpty()) label else textAll

            NavigationFilterButton(
                label = text,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                navigateTo(CardsFiltersPacksScreen(parentConfig))
            }

            if (filters.packs.isNotEmpty()) HorizontalDivider(color = CustomTheme.colors.divider)
        }

        if (filters.packs.isEmpty()) {
            item("apply_current_button", "button") {
                val currentString = stringResource(R.string.current)

                ArkhamButton(
                    title = stringResource(R.string.apply_environment, currentString),
                    onClick = {
                        environmentClassifier?.let {
                            cardsViewModel.applyCurrent(it)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                ) { color ->
                    ArkhamIconText(
                        iconGlyph = AppIcon.Filter,
                        color = color,
                        size = 24.dp
                    )
                }

                HorizontalDivider(color = CustomTheme.colors.divider)
            }
        }

        item("taboo_navigation", "navigation") {
            val label = stringResource(R.string.taboo_list)
            val tabooName = if (filters.tabooSetId != null) {
                taboos.find { it.id == filters.tabooSetId }?.name ?: ""
            } else ""

            NavigationFilterButton(
                label = selectedFilterLabel(label, tabooName),
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                showTabooDialog = true
            }

            HorizontalDivider(color = CustomTheme.colors.divider)
        }

        item("illustrator_navigation", "navigation") {
            val label = stringResource(R.string.illustrators)
            val selectedIllustrators = filters.illustrators.take(10)

            NavigationFilterButton(
                label = selectedFilterLabel(label, selectedIllustrators),
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                navigateTo(CardsFiltersIllustratorsScreen(parentConfig))
            }

            HorizontalDivider(color = CustomTheme.colors.divider)
        }
    }

    if (showTabooDialog) {
        ArkhamTabooDialog(
            onDismiss = { showTabooDialog = false },
            tabooSetId = filters.tabooSetId ?: 0,
            tabooSetsList = taboos,
            onTabooSetChange = cardsViewModel::updateTabooSet
        )
    }
}

internal fun NullableIntRange.format(noValue: String = ""): String =
    if (min == max) {
        min?.toString() ?: noValue
    } else {
        "${min ?: noValue} – ${max ?: noValue}"
    }

@Composable
internal fun selectedFilterLabel(label: String, values: Collection<String>): String {
    val colon = LocalLanguage.current.colon

    return if (values.isNotEmpty()) {
        "$label$colon${values.joinToString(", ", limit = 5)}"
    } else {
        stringResource(R.string.label_all, label)
    }
}

@Composable
private fun selectedFilterLabel(label: String, value: String): String {
    val colon = LocalLanguage.current.colon

    return if (value.isNotBlank()) {
        "$label$colon$value"
    } else {
        label
    }
}