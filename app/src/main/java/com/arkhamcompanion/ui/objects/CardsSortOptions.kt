package com.arkhamcompanion.ui.objects

import androidx.annotation.StringRes
import com.arkhamcompanion.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap

data class SortOption(
    val id: String,
    @StringRes val resId: Int,
    val isActive: Boolean = false
)

object CardsSortOptions {

    fun getSortOptions(spoiler: Boolean = false): ImmutableList<String> = buildList {
        add("type")
        add("slot")
        add("faction")
        add("cost")
        add("level")
        add("cycle")
        add("pack")
        add("name")
        add("position")
        if (spoiler) add("encounter")
    }.toImmutableList()

    fun getSortOptionsMap(options: Collection<String>): ImmutableMap<String, Int> =
        options.mapNotNull {
            it to when (it) {
                "type" -> R.string.sort_by_type
                "slot" -> R.string.sort_by_slot
                "faction" -> R.string.sort_by_faction
                "cost" -> R.string.sort_by_cost
                "level" -> R.string.sort_by_level
                "cycle" -> R.string.sort_by_cycle
                "pack" -> R.string.sort_by_pack
                "name" -> R.string.sort_by_name
                "position" -> R.string.sort_by_position
                "encounter" -> R.string.sort_by_encounter
                else -> return@mapNotNull null
            }
        }.toMap().toImmutableMap()
}