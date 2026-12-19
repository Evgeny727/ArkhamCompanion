package com.arkhamcompanion.data.local.cards

import androidx.room3.ColumnInfo
import kotlinx.serialization.json.JsonElement

data class CardDetailsEntity(
    val id: String,
    val uuid: String?,
    val code: String,

    //translated fields
    @ColumnInfo("back_flavor")
    val backFlavor: String?,
    @ColumnInfo("back_name")
    val backName: String?,
    @ColumnInfo("back_subname")
    val backSubname: String?,
    @ColumnInfo("back_text")
    val backText: String?,
    @ColumnInfo("back_traits")
    val backTraits: String?,
    @ColumnInfo("customization_text")
    val customizationText: String?,
    val flavor: String?,
    val name: String,
    val slot: String?,
    val subname: String?,
    @ColumnInfo("taboo_original_back_text")
    val tabooOriginalBackText: String?,
    @ColumnInfo("taboo_original_text")
    val tabooOriginalText: String?,
    val text: String?,
    val traits: String?,

    @ColumnInfo("alternate_of_code")
    val alternateOfCode: String?,
    @ColumnInfo("back_illustrator")
    val backIllustrator: String?,
    @ColumnInfo("back_type")
    val backType: String,
    val clues: Int?,
    @ColumnInfo("clues_fixed")
    val cluesFixed: Boolean,
    val cost: Int?,
    @ColumnInfo("customization_options")
    val customizationOptions: JsonElement?,
    val doom: Int?,
    @ColumnInfo("doom_per_investigator")
    val doomPerInvestigator: Boolean,
    @ColumnInfo("double_sided")
    val doubleSided: Boolean,
    @ColumnInfo("duplicate_of_code")
    val duplicateOfCode: String?,
    @ColumnInfo("deck_limit")
    val deckLimit: Int?,
    @ColumnInfo("deck_options")
    val deckOptions: JsonElement?,
    @ColumnInfo("deck_requirements")
    val deckRequirements: JsonElement?,
    @ColumnInfo("encounter_code")
    val encounterCode: String?,
    @ColumnInfo("encounter_position")
    val encounterPosition: Int?,
    val encounterName: String?,
    val encounterIconUrl: String?,
    @ColumnInfo("enemy_damage")
    val enemyDamage: Int?,
    @ColumnInfo("enemy_horror")
    val enemyHorror: Int?,
    @ColumnInfo("enemy_fight")
    val enemyFight: Int?,
    @ColumnInfo("enemy_fight_per_investigator")
    val enemyFightPerInvestigator: Boolean,
    @ColumnInfo("enemy_evade")
    val enemyEvade: Int?,
    @ColumnInfo("enemy_evade_per_investigator")
    val enemyEvadePerInvestigator: Boolean,
    @ColumnInfo("faction_code")
    val factionCode: String,
    @ColumnInfo("faction2_code")
    val faction2Code: String?,
    @ColumnInfo("faction3_code")
    val faction3Code: String?,
    val health: Int?,
    @ColumnInfo("health_per_investigator")
    val healthPerInvestigator: Boolean,
    val illustrator: String?,
    val isFavorite: Boolean,
    @ColumnInfo("is_unique")
    val isUnique: Boolean,
    val official: Boolean,
    @ColumnInfo("pack_code")
    val packCode: String,
    val packName: String,
    @ColumnInfo("pack_position")
    val packPosition: Int,
    val packIconUrl: String?,
    val parallel: Boolean,
    val permanent: Boolean,
    @ColumnInfo("reprint_pack_code")
    val reprintPackCode: String?,
    val reprintPackName: String?,
    @ColumnInfo("real_slot")
    val realSlot: String?,
    @ColumnInfo("real_text")
    val realText: String?,
    @ColumnInfo("real_back_text")
    val realBackText: String?,
    @ColumnInfo("real_customization_text")
    val realCustomizationText: String?,
    @ColumnInfo("real_traits")
    val realTraits: String?,
    val restrictions: JsonElement?,
    val sanity: Int?,
    val shroud: Int?,
    @ColumnInfo("shroud_per_investigator")
    val shroudPerInvestigator: Boolean,
    @ColumnInfo("side_deck_options")
    val sideDeckOptions: JsonElement?,
    @ColumnInfo("side_deck_requirements")
    val sideDeckRequirements: JsonElement?,
    @ColumnInfo("skill_willpower")
    val skillWillpower: Int?,
    @ColumnInfo("skill_intellect")
    val skillIntellect: Int?,
    @ColumnInfo("skill_combat")
    val skillCombat: Int?,
    @ColumnInfo("skill_agility")
    val skillAgility: Int?,
    @ColumnInfo("skill_wild")
    val skillWild: Int?,
    val stage: Int?,
    @ColumnInfo("subtype_code")
    val subTypeCode: String?,
    val xp: Int?,
    val vengeance: Int?,
    val victory: Int?,
    val quantity: Int,
    @ColumnInfo("type_code")
    val typeCode: String,
    val tags: JsonElement?,

    //image fields
    val thumbnailurl: String?,
    val backthumbnailurl: String?,
    val imageurl: String?,
    val backimageurl: String?,

    //Taboo fields
    @ColumnInfo("taboo_set_id")
    val tabooSetId: Int?,
    @ColumnInfo("taboo_xp")
    val tabooXp: Int?,
    @ColumnInfo("taboo_placeholder")
    val tabooPlaceholder: Boolean,

    val myriad: Boolean,
    val attachments: JsonElement?,
    val exceptional: Boolean,
    @ColumnInfo("real_customization_change")
    val realCustomizationChange: String?,
    @ColumnInfo("customization_change")
    val customizationChange: String?,
)
