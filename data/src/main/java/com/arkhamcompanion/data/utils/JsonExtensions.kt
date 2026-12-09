package com.arkhamcompanion.data.utils

import com.arkhamcompanion.data.local.cards.FullFanMadeCardEntity
import com.arkhamcompanion.data.local.meta.CycleEntity
import com.arkhamcompanion.data.local.meta.EncounterSetEntity
import com.arkhamcompanion.data.local.meta.PackEntity
import com.arkhamcompanion.domain.enums.MulliganAttribute
import com.arkhamcompanion.domain.model.cards.Attachments
import com.arkhamcompanion.domain.model.decks.DeckSlots
import com.arkhamcompanion.domain.model.decks.Selection
import com.arkhamcompanion.domain.model.decks.Selections
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

fun JsonObjectBuilder.putAlternateFront(code: String) = put("alternate_front", code)

fun JsonObjectBuilder.putAlternateBack(code: String) = put("alternate_back", code)

fun JsonObjectBuilder.putCardPool(pool: String) = put("card_pool", pool)

fun JsonObjectBuilder.putSelections(selections: Selections) = selections.forEach { (key, selection) ->
    put(key, when (selection) {
        is Selection.DeckSizeSelection -> selection.value.toString()
        is Selection.FactionSelection -> selection.value
        is Selection.OptionSelection -> selection.value.id
    })
}

fun JsonObjectBuilder.putExtraDeck(extraDeck: List<String>) =
    put("extra_deck", extraDeck.joinToString(","))

fun JsonObjectBuilder.putAttachments(attachments: List<Attachments>) =
    attachments.forEach { attachment ->
        put("attachments_${attachment.code}", attachment.requiredCards.flatMap { (key, value) ->
            List(value) { key }
        }.joinToString(","))
    }

fun JsonObjectBuilder.putTransformInto(code: String) = put("transform_into", code)

fun JsonObjectBuilder.putSlots(slots: DeckSlots) = slots.forEach { put(it.key, it.value) }

fun JsonObjectBuilder.putLocalFanMadeContent(cards: List<FullFanMadeCardEntity>) {
    val encounterSets = mutableSetOf<Pair<EncounterSetEntity, Pair<String, Int>>>()
    val packs = mutableSetOf<PackEntity>()
    val cycles = mutableSetOf<CycleEntity>()
    val cardsByCode = cards.associateBy { it.code }

    put("fan_made_content", buildJsonObject {
        put("cards", buildJsonObject {
            cards.forEach { card ->
                put(card.uuid ?: card.code, buildJsonObject {
                    put("id", card.uuid ?: card.id)
                    put("code", card.uuid ?: card.code)
                    card.attachments?.let {
                        put("attachments", buildJsonObject {
                            var haveName = false

                            it.jsonObject.forEach { (key, value) ->
                                if (key == "name") haveName = true

                                put(
                                    key,
                                    if (key == "traits") {
                                        buildJsonArray {
                                            value.jsonArray.forEach { trait ->
                                                add("${trait.jsonPrimitive.content}.")
                                            }
                                        }
                                    } else {
                                        value
                                    }
                                )
                            }

                            put("code", card.uuid ?: card.code)
                            if (!haveName) put("name", card.realName)
                        })
                    }
                    put("alternate_of_code", card.alternateOfCode)
                    put("back_link_id", card.backLinkId)
                    put("back_illustrator", card.backIllustrator)
                    put("back_type", card.backType)
                    put("clues", card.clues)
                    put("clues_fixed", card.cluesFixed)
                    put("cost", card.cost)
                    card.customizationOptions?.let { put("customization_options", it) }
                    put("deck_limit", card.deckLimit)
                    card.deckOptions?.let { put("deck_options", it) }
                    card.deckRequirements?.let { requirements ->
                        put("deck_requirements", buildJsonObject {
                            requirements.jsonObject.forEach { (key, value) ->
                                put(
                                    key,
                                    if (key == "card") {
                                        value.jsonArray.transformCardRequirements(
                                            newCode = { cardsByCode[it]?.uuid }
                                        )
                                    } else {
                                        value
                                    }
                                )
                            }
                        })
                    }
                    put("doom", card.doom)
                    put("doom_per_investigator", card.doomPerInvestigator)
                    put("double_sided", card.doubleSided)
                    put("duplicate_of_code", card.duplicateOfCode)
                    put("encounter_code", card.encounterSet?.uuid ?: card.encounterSet?.code)
                    put("encounter_position", card.encounterSet?.let { card.position })
                    card.encounterSet?.let { encounterSets.add(it to (card.pack.code to card.position)) }
                    put("enemy_damage", card.enemyDamage)
                    put("enemy_horror", card.enemyHorror)
                    put("enemy_fight", card.enemyFight)
                    put("enemy_fight_per_investigator", card.enemyFightPerInvestigator)
                    put("enemy_evade", card.enemyEvade)
                    put("enemy_evade_per_investigator", card.enemyEvadePerInvestigator)
                    put("exceptional", card.exceptional)
                    put("exile", card.exile)
                    put("faction_code", card.factionCode)
                    put("faction2_code", card.faction2Code)
                    put("faction3_code", card.faction3Code)
                    put("game_begin_attribute", card.gameBeginAttribute)
                    val mulliganAttribute = MulliganAttribute.valueByCode(card.gameBeginAttribute)
                    when (mulliganAttribute) {
                        MulliganAttribute.STARTS_IN_HAND -> put("starts_in_hand", true)
                        MulliganAttribute.STARTS_IN_PLAY -> put("starts_in_play", true)
                        MulliganAttribute.STICKY_MULLIGAN -> put("sticky_mulligan", true)
                        MulliganAttribute.NONE -> {}
                    }
                    put("health", card.health)
                    put("health_per_investigator", card.healthPerInvestigator)
                    put("illustrator", card.illustrator)
                    put("is_unique", card.isUnique)
                    put("myriad", card.myriad)
                    put("official", card.official)
                    put("pack_code", card.pack.uuid ?: card.pack.code)
                    packs.add(card.pack)

                    put("parallel", card.parallel)
                    put("permanent", card.permanent)
                    put("position", card.position)
                    put("real_back_flavor", card.realBackFlavor)
                    put("real_back_name", card.realBackName)
                    put("real_back_subname", card.realBackSubname)
                    put("real_back_text", card.realBackText)
                    put("real_back_traits", card.realBackTraits)
                    put("real_customization_change", card.realCustomizationChange)
                    put("real_customization_text", card.realCustomizationText)
                    put("real_flavor", card.realFlavor)
                    put("real_name", card.realName)
                    put("real_slot", card.realSlot)
                    put("real_subname", card.realSubname)
                    put("real_text", card.realText)
                    put("real_traits", card.realTraits)
                    put("reprint_of", card.reprintOfCode)
                    card.restrictions?.let { put("restrictions", buildJsonObject {
                        it.jsonObject.forEach { (key, value) ->
                            put(
                                key,
                                if (key == "investigator") {
                                    buildJsonObject {
                                        value.jsonObject.forEach { (key, _) ->
                                            val newCode = cardsByCode[key]?.uuid ?: key

                                            put(newCode, newCode)
                                        }
                                    }
                                } else {
                                    value
                                }
                            )
                        }
                    }) }
                    put("sanity", card.sanity)
                    put("shroud", card.shroud)
                    put("shroud_per_investigator", card.shroudPerInvestigator)
                    card.sideDeckOptions?.let { put("side_deck_options", it) }
                    card.sideDeckRequirements?.let { requirements ->
                        put("side_deck_requirements", buildJsonObject {
                            requirements.jsonObject.forEach { (key, value) ->
                                put(
                                    key,
                                    if (key == "card") {
                                        value.jsonArray.transformCardRequirements(
                                            newCode = { cardsByCode[it]?.uuid }
                                        )
                                    } else {
                                        value
                                    }
                                )
                            }
                        })
                    }
                    put("skill_willpower", card.skills.skillWillpower)
                    put("skill_intellect", card.skills.skillIntellect)
                    put("skill_combat", card.skills.skillCombat)
                    put("skill_agility", card.skills.skillAgility)
                    put("skill_wild", card.skills.skillWild)
                    put("stage", card.stage)
                    put("subtype_code", card.subType)
                    card.tags?.let { put("tags", it) }
                    put("xp", card.xp)
                    put("vengeance", card.vengeance)
                    put("victory", card.victory)
                    put("quantity", card.quantity)
                    put("type_code", card.type)
                    cycles.add(card.cycle)

                    //Image fields
                    put("thumbnail_url", card.thumbnailurl)
                    put("back_thumbnail_url", card.backthumbnailurl)
                    put("image_url", card.imageurl)
                    put("back_image_url", card.backimageurl)

                    //Translation
                    put("back_flavor", card.translation.backFlavor)
                    put("back_name", card.translation.backName)
                    put("back_subname", card.translation.backSubname)
                    put("back_text", card.translation.backText)
                    put("back_traits", card.translation.backTraits)
                    put("customization_change", card.translation.customizationChange)
                    put("customization_text", card.translation.customizationText)
                    put("flavor", card.translation.flavor)
                    put("name", card.translation.name)
                    put("slot", card.translation.slot)
                    put("subname", card.translation.subname)
                    put("text", card.translation.text)
                    put("traits", card.translation.traits)
                })
            }
        })

        put("packs", buildJsonObject {
            packs.forEach { pack ->
                put(pack.uuid ?: pack.code, buildJsonObject {
                    put("code", pack.uuid ?: pack.code)
                    put("name", pack.name)
                    put("real_name", pack.realName)
                    pack.iconUrl?.let { put("icon_url", it) }
                    put("position", pack.position)
                    put("cycle_code", pack.cycleCode)
                })
            }
        })

        put("cycles", buildJsonObject {
            cycles.forEach { cycle ->
                put(cycle.code, buildJsonObject {
                    put("code", cycle.code)
                    put("name", cycle.name)
                    put("real_name", cycle.realName)
                    put("position", cycle.position)
                })
            }
        })

        put("encounter_sets", buildJsonObject {
            encounterSets.forEach { (encounterSet, packCodeWithPosition) ->
                val (packCode, position) = packCodeWithPosition

                put(encounterSet.uuid ?: encounterSet.code, buildJsonObject {
                    put("code", encounterSet.uuid ?: encounterSet.code)
                    put("name", encounterSet.name)
                    put("real_name", encounterSet.realName)
                    put("pack_code", packCode)
                    encounterSet.iconUrl?.let { put("icon_url", it) }
                    put("position", position)
                })
            }
        })
    })
}

private fun JsonArray.transformCardRequirements(
    newCode: (String) -> String?
): JsonObject {
    val values = map { array -> array.jsonArray.map { it.jsonPrimitive.content } }

    return buildJsonObject {
        values.firstOrNull().orEmpty().forEachIndexed { index, key ->
            val key = newCode(key) ?: key
            put(key, buildJsonObject {
                values.reversed().forEach { value ->
                    value.getOrNull(index)?.let {
                        val newValue = newCode(it) ?: it
                        put(newValue, newValue)
                    }
                }
            })
        }
    }
}