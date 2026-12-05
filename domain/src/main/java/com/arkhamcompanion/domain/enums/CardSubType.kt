package com.arkhamcompanion.domain.enums

enum class CardSubType(val code: String) {
    BasicWeakness("basicweakness"),
    Weakness("weakness"),
    Unknown("unknown");

    companion object {
        fun bySubType(subType: String) = CardSubType.entries.find { it.code == subType } ?: Unknown
    }
}