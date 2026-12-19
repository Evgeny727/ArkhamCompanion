package com.arkhamcompanion.domain.model.cards

import com.arkhamcompanion.domain.enums.CardBackType
import com.arkhamcompanion.domain.enums.CardSubType
import com.arkhamcompanion.domain.enums.CardType
import com.arkhamcompanion.domain.enums.Faction
import com.arkhamcompanion.domain.enums.MulliganAttribute
import com.arkhamcompanion.domain.model.meta.Cycle
import com.arkhamcompanion.domain.model.meta.EncounterSet
import com.arkhamcompanion.domain.model.meta.Pack
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet

data class FullFanMadeCard(
    val id: String,
    override val code: String,
    //uuid is null cause id/code for fanmade cards already uses uuid
    override val uuid: String? = null,
    val attachments: Attachments?,
    override val alternateOfCode: String?,
    val backIllustrator: String?,
    val backType: CardBackType,
    val clues: Int?,
    val cluesFixed: Boolean,
    val cost: Int?,
    val realCost: String?,
    override val customizationOptions: ImmutableList<CustomizationOption>?,
    val deckLimit: Int?,
    override val deckOptions: ImmutableList<DeckOption>?,
    override val deckRequirements: DeckRequirements?,
    val doom: Int?,
    val doomPerInvestigator: Boolean,
    val doubleSided: Boolean,
    override val duplicateOfCode: String?,
    override val encounterCode: String?,
    val encounterSet: EncounterSet?,
    val enemyDamage: Int?,
    val enemyHorror: Int?,
    val enemyFight: Int?,
    val enemyFightPerInvestigator: Boolean,
    val enemyEvade: Int?,
    val enemyEvadePerInvestigator: Boolean,
    val exceptional: Boolean,
    val exile: Boolean,
    override val faction: Faction,
    override val faction2: Faction?,
    override val faction3: Faction?,
    val gameBeginAttribute: MulliganAttribute,
    val health: Int?,
    val healthPerInvestigator: Boolean,
    val illustrator: String?,
    val isUnique: Boolean,
    val myriad: Boolean,
    val official: Boolean,
    val pack: Pack,
    val parallel: Boolean,
    override val permanent: Boolean,
    val position: Int,
    val realBackFlavor: String?,
    val realBackName: String?,
    val realBackSubname: String?,
    override val realBackText: String?,
    val realBackTraits: String?,
    val realCustomizationChange: ImmutableList<String>?,
    override val realCustomizationText: ImmutableList<String>?,
    val realFlavor: String?,
    val realName: String,
    override val realSlot: String?,
    val realSubname: String?,
    override val realText: String?,
    override val realTraits: ImmutableSet<String>,
    val reprintOfCode: String?,
    override val restrictions: Restrictions?,
    val sanity: Int?,
    val shroud: Int?,
    val shroudPerInvestigator: Boolean,
    override val sideDeckOptions: ImmutableList<DeckOption>?,
    override val sideDeckRequirements: DeckRequirements?,
    val skillWillpower: Int?,
    val skillIntellect: Int?,
    val skillCombat: Int?,
    val skillAgility: Int?,
    val skillWild: Int?,
    val stage: Int?,
    override val subType: CardSubType?,
    override val tags: ImmutableSet<String>,
    override val xp: Int?,
    val vengeance: Int?,
    val victory: Int?,
    val quantity: Int,
    override val type: CardType,
    val cycle: Cycle,

    //Image fields
    val thumbnailUrl: String?,
    val backThumbnailUrl: String?,
    val imageUrl: String?,
    val backImageUrl: String?,

    //Translation
    val backName: String?,
    val backSubname: String?,
    val backTraits: String?,
    val customizationChange: ImmutableList<String>?,
    override val name: String,
    val slot: String?,
    val subname: String?,
    val traits: String?,

    //Sort fields
    val sortByType: Int,
    val sortByFaction: Int,
    val sortByPack: Int,
    val sortByCycle: Int,
    val sortBySlot: Int,

    //Parsed fields
    val parsedBackFlavor: CardText?,
    val parsedBackText: CardText?,
    val parsedFlavor: CardText?,
    val parsedText: CardText?,
    val parsedCustomizationText: CardText?,

    //Linked Back info
    val backInfo: CardBackInfo?,
) : CardInvestigatorAccessFields
