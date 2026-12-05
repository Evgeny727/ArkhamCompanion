package com.arkhamcompanion.domain.utils

import com.arkhamcompanion.domain.model.cards.DeckOption
import com.arkhamcompanion.domain.model.cards.LimitedAccessFilter

private const val UNNAMED_LIMITED_ACCESS_KEY = "limited_slots"
const val UNLIMITED_ACCESS_KEY = "unlimited"

fun DeckOption.limitedAccessKey(): String {
    return name ?: UNNAMED_LIMITED_ACCESS_KEY
}

fun DeckOption.isDeckOptionShown(limitedAccess: LimitedAccessFilter): Boolean {
    if (not) return true

    val key = if (limit != null) limitedAccessKey() else UNLIMITED_ACCESS_KEY

    return limitedAccess[key] == true
}