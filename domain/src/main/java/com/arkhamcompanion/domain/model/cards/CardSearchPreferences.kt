package com.arkhamcompanion.domain.model.cards

import com.arkhamcompanion.domain.model.settings.ArkhamCollection
import com.arkhamcompanion.domain.repository.DEFAULT_INVESTIGATOR_SORT_ORDER
import com.arkhamcompanion.domain.repository.DEFAULT_MYTHOS_SORT_ORDER
import com.arkhamcompanion.domain.repository.DEFAULT_PLAYER_SORT_ORDER

data class CardSearchPreferences(
    val includeEnglish: Boolean = false,
    val showFanMade: Boolean = false,
    val showPreview: Boolean = false,
    val tabooSetId: Int = 0,
    val playerSortOrder: List<String> = DEFAULT_PLAYER_SORT_ORDER,
    val mythosSortOrder: List<String> = DEFAULT_MYTHOS_SORT_ORDER,
    val investigatorSortOrder: String = DEFAULT_INVESTIGATOR_SORT_ORDER,
    val ignoreCollection: Boolean = true,
    val collection: ArkhamCollection = ArkhamCollection(),
    val unlockAllRewards: Boolean = true,
    val unlockedRewards: Set<String> = emptySet()
)
