package com.arkhamcompanion.data.local.decks

import androidx.room3.ColumnInfo
import androidx.room3.PrimaryKey
import kotlinx.serialization.json.JsonElement

data class DeckDetailsEntity(
    @ColumnInfo("date_creation")
    val dateCreation: String,

    @ColumnInfo("date_update")
    val dateUpdate: String,

    @ColumnInfo("description_md")
    val descriptionMd: String,

    @ColumnInfo("exile_string")
    val exileString: String?,

    @ColumnInfo("ignore_deck_limit_slots")
    val ignoreDeckLimitSlots: JsonElement?,

    val id: String,

    @ColumnInfo("investigator_code")
    val investigatorCode: String,

    @ColumnInfo("alternate_front_code")
    val alternateFrontCode: String?,

    @ColumnInfo("alternate_back_code")
    val alternateBackCode: String?,

    @ColumnInfo("transform_into")
    val transformInto: String?,

    val meta: JsonElement,

    val name: String,

    @ColumnInfo("next_deck")
    val nextDeck: String?,

    @ColumnInfo("previous_deck")
    val previousDeck: String?,

    val problem: String?,

    @ColumnInfo("side_slots")
    val sideSlots: JsonElement?,

    val slots: JsonElement,

    @ColumnInfo("extra_deck")
    val extraDeck: String?,

    @ColumnInfo("card_pool")
    val cardPool: String?,

    val source: String?,

    @ColumnInfo("taboo_id")
    val tabooId: Int?,

    val tags: String,

    val version: String,

    @ColumnInfo("xp_adjustment")
    val xpAdjustment: Int?,

    @ColumnInfo("xp_spent")
    val xpSpent: Int?,

    val xp: Int?,

    val totalXp: Int
)
