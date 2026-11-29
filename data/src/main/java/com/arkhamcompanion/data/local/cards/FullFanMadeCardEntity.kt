package com.arkhamcompanion.data.local.cards

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import com.arkhamcompanion.data.local.meta.CycleEntity
import com.arkhamcompanion.data.local.meta.EncounterSetEntity
import com.arkhamcompanion.data.local.meta.PackEntity
import kotlinx.serialization.json.JsonElement

data class FullFanMadeCardEntity(
    val id: String,
    val code: String,
    val uuid: String?,
    val attachments: JsonElement?,
    @ColumnInfo("alternate_of_code")
    val alternateOfCode: String?,
    @ColumnInfo("back_link_id")
    val backLinkId: String?,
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
    @ColumnInfo("deck_limit")
    val deckLimit: Int?,
    @ColumnInfo("deck_options")
    val deckOptions: JsonElement?,
    @ColumnInfo("deck_requirements")
    val deckRequirements: JsonElement?,
    val doom: Int?,
    @ColumnInfo("doom_per_investigator")
    val doomPerInvestigator: Boolean,
    @ColumnInfo("double_sided")
    val doubleSided: Boolean,
    @ColumnInfo("duplicate_of_code")
    val duplicateOfCode: String?,
    @Embedded(prefix = "encounter_set_entity_")
    val encounterSet: EncounterSetEntity?,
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
    val exceptional: Boolean,
    val exile: Boolean,
    @ColumnInfo("faction_code")
    val factionCode: String,
    @ColumnInfo("faction2_code")
    val faction2Code: String?,
    @ColumnInfo("faction3_code")
    val faction3Code: String?,
    @ColumnInfo("game_begin_attribute")
    val gameBeginAttribute: String?,
    val health: Int?,
    @ColumnInfo("health_per_investigator")
    val healthPerInvestigator: Boolean,
    val illustrator: String?,
    @ColumnInfo("is_unique")
    val isUnique: Boolean,
    val myriad: Boolean,
    val official: Boolean,
    @Embedded(prefix = "pack_entity_")
    val pack: PackEntity,
    val parallel: Boolean,
    val permanent: Boolean,
    val position: Int,
    @ColumnInfo("real_back_flavor")
    val realBackFlavor: String?,
    @ColumnInfo("real_back_name")
    val realBackName: String?,
    @ColumnInfo("real_back_subname")
    val realBackSubname: String?,
    @ColumnInfo("real_back_text")
    val realBackText: String?,
    @ColumnInfo("real_back_traits")
    val realBackTraits: String?,
    @ColumnInfo("real_customization_change")
    val realCustomizationChange: String?,
    @ColumnInfo("real_customization_text")
    val realCustomizationText: String?,
    @ColumnInfo("real_flavor")
    val realFlavor: String?,
    @ColumnInfo("real_name")
    val realName: String,
    @ColumnInfo("real_slot")
    val realSlot: String?,
    @ColumnInfo("real_subname")
    val realSubname: String?,
    @ColumnInfo("real_text")
    val realText: String?,
    @ColumnInfo("real_traits")
    val realTraits: String?,
    @ColumnInfo("reprint_of_code")
    val reprintOfCode: String?,
    val restrictions: JsonElement?,
    val sanity: Int?,
    val shroud: Int?,
    @ColumnInfo("shroud_per_investigator")
    val shroudPerInvestigator: Boolean,
    @ColumnInfo("side_deck_options")
    val sideDeckOptions: JsonElement?,
    @ColumnInfo("side_deck_requirements")
    val sideDeckRequirements: JsonElement?,
    @Embedded
    val skills: Skills,
    val stage: Int?,
    @ColumnInfo("subtype_code")
    val subType: String?,
    val tags: JsonElement?,
    val xp: Int?,
    val vengeance: Int?,
    val victory: Int?,
    val quantity: Int,
    @ColumnInfo("type_code")
    val type: String,
    @Embedded(prefix = "cycle_entity_")
    val cycle: CycleEntity,

    //Image fields
    val thumbnailurl: String?,
    val backthumbnailurl: String?,
    val imageurl: String?,
    val backimageurl: String?,

    //Translation
    @Embedded
    val translation: Translation,
)
