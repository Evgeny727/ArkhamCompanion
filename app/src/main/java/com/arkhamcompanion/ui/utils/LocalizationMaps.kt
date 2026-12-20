package com.arkhamcompanion.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.arkhamcompanion.R
import com.arkhamcompanion.domain.arkhamql.QueryError
import com.arkhamcompanion.domain.arkhamql.lexer.QueryToken
import com.arkhamcompanion.ui.theme.language

fun getLocalizedFaction(code: String) =
    when (code) {
        "guardian" -> R.string.guardian
        "seeker" -> R.string.seeker
        "rogue" -> R.string.rogue
        "mystic" -> R.string.mystic
        "survivor" -> R.string.survivor
        "neutral" -> R.string.neutral
        else -> R.string.mythos
    }

fun getLocalizedType(code: String) =
    when (code) {
        "act" -> R.string.act
        "agenda" -> R.string.agenda
        "asset" -> R.string.asset
        "enemy" -> R.string.enemy
        "enemy_location" -> R.string.enemy_location
        "event" -> R.string.event
        "investigator" -> R.string.investigator
        "key" -> R.string.key
        "location" -> R.string.location
        "scenario" -> R.string.scenario
        "skill" -> R.string.skill
        "story" -> R.string.story
        "treachery" -> R.string.treachery
        else -> R.string.unknown
    }

fun getLocalizedSubType(code: String?) =
    when (code) {
        "basicweakness" -> R.string.basic_weakness
        "weakness" -> R.string.weakness
        else -> null
    }

fun getLocalizedAction(code: String) =
    when (code) {
        "Fight" -> R.string.fight
        "Engage" -> R.string.engage
        "Investigate" -> R.string.investigate
        "Draw" -> R.string.draw_action
        "Resource" -> R.string.resource_action
        "Move" -> R.string.move
        "Evade" -> R.string.evade
        "Parley" -> R.string.parley
        "Resign" -> R.string.resign
        else -> R.string.unknown
    }

private val traits = mapOf(
    "???" to R.string.trait_question_marks,
    "abandoned" to R.string.trait_abandoned,
    "abomination" to R.string.trait_abomination,
    "abyss" to R.string.trait_abyss,
    "access" to R.string.trait_access,
    "accursed" to R.string.trait_accursed,
    "act 1" to R.string.trait_act_1,
    "act 2" to R.string.trait_act_2,
    "adrift" to R.string.trait_adrift,
    "agency" to R.string.trait_agency,
    "ai" to R.string.trait_ai,
    "alchemy" to R.string.trait_alchemy,
    "alexandria" to R.string.trait_alexandria,
    "allied" to R.string.trait_allied,
    "ally" to R.string.trait_ally,
    "ally? creature" to R.string.trait_ally_question,
    "altered" to R.string.trait_altered,
    "ancient" to R.string.trait_ancient,
    "ancient one" to R.string.trait_ancient_one,
    "ancient one?" to R.string.trait_ancient_one_question,
    "apiary" to R.string.trait_apiary,
    "apparel" to R.string.trait_apparel,
    "arkham" to R.string.trait_arkham,
    "arkham asylum" to R.string.trait_arkham_asylum,
    "arkham?" to R.string.trait_arkham_question,
    "armor" to R.string.trait_armor,
    "artifact" to R.string.trait_artifact,
    "artist" to R.string.trait_artist,
    "assistant" to R.string.trait_assistant,
    "attack" to R.string.trait_attack,
    "augury" to R.string.trait_augury,
    "avatar" to R.string.trait_avatar,
    "basement" to R.string.trait_basement,
    "bane" to R.string.trait_bane,
    "bayou" to R.string.trait_bayou,
    "bazaar" to R.string.trait_bazaar,
    "believer" to R.string.trait_believer,
    "blessed" to R.string.trait_blessed,
    "blessed?" to R.string.trait_blessed_question,
    "blight" to R.string.trait_blight,
    "blunder" to R.string.trait_blunder,
    "boat" to R.string.trait_boat,
    "bog" to R.string.trait_bog,
    "bokor" to R.string.trait_bokor,
    "bold" to R.string.trait_bold,
    "book" to R.string.trait_book,
    "boon" to R.string.trait_boon,
    "brand" to R.string.trait_brand,
    "bridge" to R.string.trait_bridge,
    "broken" to R.string.trait_broken,
    "brotherhood" to R.string.trait_brotherhood,
    "buenos aires" to R.string.trait_buenos_aires,
    "byakhee" to R.string.trait_byakhee,
    "bystander" to R.string.trait_bystander,
    "cairo" to R.string.trait_cairo,
    "camp" to R.string.trait_camp,
    "campsite" to R.string.trait_campsite,
    "card" to R.string.trait_card,
    "carnevale" to R.string.trait_carnevale,
    "cart" to R.string.trait_cart,
    "case" to R.string.trait_case,
    "casino" to R.string.trait_casino,
    "castle" to R.string.trait_castle,
    "cave" to R.string.trait_cave,
    "central" to R.string.trait_central,
    "chair" to R.string.trait_chair,
    "charm" to R.string.trait_charm,
    "chess" to R.string.trait_chess,
    "chosen" to R.string.trait_chosen,
    "circle" to R.string.trait_circle,
    "circus train" to R.string.trait_circus_train,
    "city" to R.string.trait_city,
    "civic" to R.string.trait_civic,
    "civilian" to R.string.trait_civilian,
    "clairvoyant" to R.string.trait_clairvoyant,
    "classy" to R.string.trait_classy,
    "clearing" to R.string.trait_clearing,
    "clothing" to R.string.trait_clothing,
    "clover club" to R.string.trait_clover_club,
    "coastal" to R.string.trait_coastal,
    "collector" to R.string.trait_collector,
    "colour" to R.string.trait_colour,
    "completed" to R.string.trait_completed,
    "composure" to R.string.trait_composure,
    "condition" to R.string.trait_condition,
    "connection" to R.string.trait_connection,
    "consort" to R.string.trait_consort,
    "conspirator" to R.string.trait_conspirator,
    "construct" to R.string.trait_construct,
    "corruption" to R.string.trait_corruption,
    "corpse" to R.string.trait_corpse,
    "cosmos" to R.string.trait_cosmos,
    "coterie" to R.string.trait_coterie,
    "covenant" to R.string.trait_covenant,
    "creature" to R.string.trait_creature,
    "cretaceous" to R.string.trait_cretaceous,
    "crew" to R.string.trait_crew,
    "crime scene" to R.string.trait_crime_scene,
    "criminal" to R.string.trait_criminal,
    "cthulhu" to R.string.trait_cthulhu,
    "cultist" to R.string.trait_cultist,
    "curse" to R.string.trait_curse,
    "cursed" to R.string.trait_cursed,
    "dark" to R.string.trait_dark,
    "dark young" to R.string.trait_dark_young,
    "darkness" to R.string.trait_darkness,
    "deep one" to R.string.trait_deep_one,
    "delta" to R.string.trait_delta,
    "desert" to R.string.trait_desert,
    "depths" to R.string.trait_depths,
    "desperate" to R.string.trait_desperate,
    "detective" to R.string.trait_detective,
    "developed" to R.string.trait_developed,
    "device" to R.string.trait_device,
    "dhole" to R.string.trait_dhole,
    "dilemma" to R.string.trait_dilemma,
    "dinosaur" to R.string.trait_dinosaur,
    "distortion" to R.string.trait_distortion,
    "dormant" to R.string.trait_dormant,
    "double" to R.string.trait_double,
    "downtown" to R.string.trait_downtown,
    "dreamer" to R.string.trait_dreamer,
    "dreamlands" to R.string.trait_dreamlands,
    "drifter" to R.string.trait_drifter,
    "dunwich" to R.string.trait_dunwich,
    "eidolon" to R.string.trait_eidolon,
    "elder thing" to R.string.trait_elder_thing,
    "eldritch" to R.string.trait_eldritch,
    "elite" to R.string.trait_elite,
    "emissary" to R.string.trait_emissary,
    "endtimes" to R.string.trait_endtimes,
    "enclave" to R.string.trait_enclave,
    "enigma" to R.string.trait_enigma,
    "enraged" to R.string.trait_enraged,
    "entrance" to R.string.trait_entrance,
    "entrepreneur" to R.string.trait_entrepreneur,
    "evidence" to R.string.trait_evidence,
    "egypt" to R.string.trait_egypt,
    "exhibit" to R.string.trait_exhibit,
    "expedition" to R.string.trait_expedition,
    "expert" to R.string.trait_expert,
    "extradimensional" to R.string.trait_extradimensional,
    "extraterrestrial" to R.string.trait_extraterrestrial,
    "eztli" to R.string.trait_eztli,
    "fairy" to R.string.trait_fairy,
    "falcon point" to R.string.trait_falcon_point,
    "familiar" to R.string.trait_familiar,
    "farm" to R.string.trait_farm,
    "fated" to R.string.trait_fated,
    "favor" to R.string.trait_favor,
    "fellow dogs" to R.string.trait_fellow_dogs,
    "field" to R.string.trait_field,
    "firearm" to R.string.trait_firearm,
    "flaw" to R.string.trait_flaw,
    "flora" to R.string.trait_flora,
    "footwear" to R.string.trait_footwear,
    "footwear, but not really" to R.string.trait_footwear_but_not_really,
    "forbidden" to R.string.trait_forbidden,
    "forest" to R.string.trait_forest,
    "forgotten" to R.string.trait_forgotten,
    "fortune" to R.string.trait_fortune,
    "france" to R.string.trait_france,
    "freight car" to R.string.trait_freight_car,
    "front" to R.string.trait_front,
    "future" to R.string.trait_future,
    "gambit" to R.string.trait_gambit,
    "game" to R.string.trait_game,
    "geist" to R.string.trait_geist,
    "ghast" to R.string.trait_ghast,
    "ghoul" to R.string.trait_ghoul,
    "glacier" to R.string.trait_glacier,
    "glyph" to R.string.trait_glyph,
    "government" to R.string.trait_government,
    "grant" to R.string.trait_grant,
    "graveyard" to R.string.trait_graveyard,
    "ground floor" to R.string.trait_ground_floor,
    "gug" to R.string.trait_gug,
    "guest" to R.string.trait_guest,
    "hall" to R.string.trait_hall,
    "hardship" to R.string.trait_hardship,
    "haunted" to R.string.trait_haunted,
    "havana" to R.string.trait_havana,
    "hazard" to R.string.trait_hazard,
    "headgear" to R.string.trait_headgear,
    "headwear" to R.string.trait_headwear,
    "hemlock vale" to R.string.trait_hemlock_vale,
    "hex" to R.string.trait_hex,
    "historical society" to R.string.trait_historical_society,
    "hideout" to R.string.trait_hideout,
    "human" to R.string.trait_human,
    "humanoid" to R.string.trait_humanoid,
    "hunter" to R.string.trait_hunter,
    "hybrid" to R.string.trait_hybrid,
    "illicit" to R.string.trait_illicit,
    "improvised" to R.string.trait_improvised,
    "incomplete" to R.string.trait_incomplete,
    "inconspicuous" to R.string.trait_inconspicuous,
    "infection" to R.string.trait_infection,
    "injury" to R.string.trait_injury,
    "innate" to R.string.trait_innate,
    "innocent" to R.string.trait_innocent,
    "innsmouth" to R.string.trait_innsmouth,
    "insect" to R.string.trait_insect,
    "insight" to R.string.trait_insight,
    "instrument" to R.string.trait_instrument,
    "item" to R.string.trait_item,
    "island" to R.string.trait_island,
    "istanbul" to R.string.trait_istanbul,
    "job" to R.string.trait_job,
    "jungle" to R.string.trait_jungle,
    "kadath" to R.string.trait_kadath,
    "keeper" to R.string.trait_keeper,
    "key" to R.string.trait_key,
    "kingsport" to R.string.trait_kingsport,
    "kuala lumpur" to R.string.trait_kuala_lumpur,
    "lair" to R.string.trait_lair,
    "lantern club" to R.string.trait_lantern_club,
    "leader" to R.string.trait_leader,
    "lead" to R.string.trait_lead,
    "leng" to R.string.trait_leng,
    "liber pater" to R.string.trait_liber_pater,
    "lift" to R.string.trait_lift,
    "lit" to R.string.trait_lit,
    "local" to R.string.trait_local,
    "locus site" to R.string.trait_locus_site,
    "lodge" to R.string.trait_lodge,
    "london" to R.string.trait_london,
    "loyal" to R.string.trait_loyal,
    "lunatic" to R.string.trait_lunatic,
    "machination" to R.string.trait_machination,
    "machine" to R.string.trait_machine,
    "madness" to R.string.trait_madness,
    "madness?" to R.string.trait_madness_question,
    "mainland" to R.string.trait_mainland,
    "manor" to R.string.trait_manor,
    "manifold" to R.string.trait_manifold,
    "marrakesh" to R.string.trait_marrakesh,
    "mask" to R.string.trait_mask,
    "medical" to R.string.trait_medical,
    "medic" to R.string.trait_medic,
    "melee" to R.string.trait_melee,
    "mexico city" to R.string.trait_mexico_city,
    "miasma" to R.string.trait_miasma,
    "midtown" to R.string.trait_midtown,
    "mi-go" to R.string.trait_mi_go,
    "mirage" to R.string.trait_mirage,
    "miskatonic" to R.string.trait_miskatonic,
    "misfortune" to R.string.trait_misfortune,
    "mnar" to R.string.trait_mnar,
    "monster" to R.string.trait_monster,
    "monsters" to R.string.trait_monsters,
    "montréal" to R.string.trait_montreal,
    "mountain" to R.string.trait_mountain,
    "mountains" to R.string.trait_mountains,
    "music" to R.string.trait_music,
    "musician" to R.string.trait_musician,
    "mutated" to R.string.trait_mutated,
    "mutation" to R.string.trait_mutation,
    "mystery" to R.string.trait_mystery,
    "nest" to R.string.trait_nest,
    "new moon circus" to R.string.trait_new_moon_circus,
    "new orleans" to R.string.trait_new_orleans,
    "new york city" to R.string.trait_new_york_city,
    "nightgaunt" to R.string.trait_nightgaunt,
    "northside" to R.string.trait_northside,
    "nostalgia ii" to R.string.trait_nostalgia_ii,
    "obstacle" to R.string.trait_obstacle,
    "occult" to R.string.trait_occult,
    "ocean" to R.string.trait_ocean,
    "omen" to R.string.trait_omen,
    "ooze" to R.string.trait_ooze,
    "oozified" to R.string.trait_oozified,
    "ooth-nargai" to R.string.trait_ooth_nargai,
    "oriab" to R.string.trait_oriab,
    "otherworld" to R.string.trait_otherworld,
    "outsider" to R.string.trait_outsider,
    "oz" to R.string.trait_oz,
    "pact" to R.string.trait_pact,
    "paradox" to R.string.trait_paradox,
    "parasitic" to R.string.trait_parasitic,
    "paris" to R.string.trait_paris,
    "part 1" to R.string.trait_part_1,
    "part 2" to R.string.trait_part_2,
    "passageway" to R.string.trait_passageway,
    "past" to R.string.trait_past,
    "path" to R.string.trait_path,
    "patron" to R.string.trait_patron,
    "performer" to R.string.trait_performer,
    "pnakotus" to R.string.trait_pnakotus,
    "poison" to R.string.trait_poison,
    "police" to R.string.trait_police,
    "port" to R.string.trait_port,
    "portal" to R.string.trait_portal,
    "possessed" to R.string.trait_possessed,
    "posture" to R.string.trait_posture,
    "power" to R.string.trait_power,
    "plains" to R.string.trait_plains,
    "plot" to R.string.trait_plot,
    "practiced" to R.string.trait_practiced,
    "present" to R.string.trait_present,
    "present-day" to R.string.trait_present_day,
    "prop" to R.string.trait_prop,
    "priestess" to R.string.trait_priestess,
    "prison" to R.string.trait_prison,
    "private" to R.string.trait_private,
    "profession" to R.string.trait_profession,
    "prosthesis" to R.string.trait_prosthesis,
    "providence" to R.string.trait_providence,
    "public" to R.string.trait_public,
    "pup" to R.string.trait_pup,
    "r'lyeh" to R.string.trait_r_lyeh,
    "rail" to R.string.trait_rail,
    "ranged" to R.string.trait_ranged,
    "relic" to R.string.trait_relic,
    "reporter" to R.string.trait_reporter,
    "research" to R.string.trait_research,
    "resident" to R.string.trait_resident,
    "resolute" to R.string.trait_resolute,
    "resonant" to R.string.trait_resonant,
    "restricted" to R.string.trait_restricted,
    "retired" to R.string.trait_retired,
    "return" to R.string.trait_return,
    "rise" to R.string.trait_rise,
    "risen" to R.string.trait_risen,
    "ritual" to R.string.trait_ritual,
    "ritual site" to R.string.trait_ritual_site,
    "rival" to R.string.trait_rival,
    "river" to R.string.trait_river,
    "riverside" to R.string.trait_riverside,
    "road" to R.string.trait_road,
    "role" to R.string.trait_role,
    "rome" to R.string.trait_rome,
    "room" to R.string.trait_room,
    "rooftop" to R.string.trait_rooftop,
    "rot" to R.string.trait_rot,
    "row" to R.string.trait_row,
    "ruin" to R.string.trait_ruin,
    "ruined" to R.string.trait_ruined,
    "ruins" to R.string.trait_ruins,
    "royalty" to R.string.trait_royalty,
    "satellite" to R.string.trait_satellite,
    "saturnite" to R.string.trait_saturnite,
    "saga" to R.string.trait_saga,
    "sailor" to R.string.trait_sailor,
    "salem" to R.string.trait_salem,
    "sanctum" to R.string.trait_sanctum,
    "scheme" to R.string.trait_scheme,
    "scholar" to R.string.trait_scholar,
    "science" to R.string.trait_science,
    "scientist" to R.string.trait_scientist,
    "scion" to R.string.trait_scion,
    "script" to R.string.trait_script,
    "seafloor" to R.string.trait_seafloor,
    "second floor" to R.string.trait_second_floor,
    "sentinel hill" to R.string.trait_sentinel_hill,
    "serpent" to R.string.trait_serpent,
    "service" to R.string.trait_service,
    "servitor" to R.string.trait_servitor,
    "set" to R.string.trait_set,
    "sewer" to R.string.trait_sewer,
    "shantak" to R.string.trait_shantak,
    "shapeshifter" to R.string.trait_shapeshifter,
    "shattered" to R.string.trait_shattered,
    "shadow" to R.string.trait_shadow,
    "sheldon gang" to R.string.trait_sheldon_gang,
    "ship" to R.string.trait_ship,
    "shoggoth" to R.string.trait_shoggoth,
    "silver twilight" to R.string.trait_silver_twilight,
    "sister" to R.string.trait_sister,
    "skai" to R.string.trait_skai,
    "slope" to R.string.trait_slope,
    "socialite" to R.string.trait_socialite,
    "soldier" to R.string.trait_soldier,
    "song" to R.string.trait_song,
    "sorcerer" to R.string.trait_sorcerer,
    "special car" to R.string.trait_special_car,
    "spectral" to R.string.trait_spectral,
    "spell" to R.string.trait_spell,
    "spider" to R.string.trait_spider,
    "spirit" to R.string.trait_spirit,
    "staff" to R.string.trait_staff,
    "stable" to R.string.trait_stable,
    "star spawn" to R.string.trait_star_spawn,
    "station" to R.string.trait_station,
    "steps" to R.string.trait_steps,
    "stowaway" to R.string.trait_stowaway,
    "st mary's" to R.string.trait_st_marys,
    "student" to R.string.trait_student,
    "sub-level" to R.string.trait_sub_level,
    "summon" to R.string.trait_summon,
    "summit" to R.string.trait_summit,
    "sunken" to R.string.trait_sunken,
    "supply" to R.string.trait_supply,
    "surface" to R.string.trait_surface,
    "suspect" to R.string.trait_suspect,
    "symbiote" to R.string.trait_symbiote,
    "synergy" to R.string.trait_synergy,
    "syndicate" to R.string.trait_syndicate,
    "table" to R.string.trait_table,
    "tactic" to R.string.trait_tactic,
    "talent" to R.string.trait_talent,
    "tandem" to R.string.trait_tandem,
    "tarot" to R.string.trait_tarot,
    "task" to R.string.trait_task,
    "tatterdemalion" to R.string.trait_tatterdemalion,
    "tainted" to R.string.trait_tainted,
    "temple" to R.string.trait_temple,
    "tenochtitlán" to R.string.trait_tenochtitlan,
    "tentacle" to R.string.trait_tentacle,
    "terror" to R.string.trait_terror,
    "third floor" to R.string.trait_third_floor,
    "tindalos" to R.string.trait_tindalos,
    "tome" to R.string.trait_tome,
    "tool" to R.string.trait_tool,
    "town" to R.string.trait_town,
    "tower" to R.string.trait_tower,
    "train" to R.string.trait_train,
    "traitor" to R.string.trait_traitor,
    "trap" to R.string.trait_trap,
    "trick" to R.string.trait_trick,
    "tulgey wood" to R.string.trait_tulgey_wood,
    "unbroken" to R.string.trait_unbroken,
    "uncharted" to R.string.trait_uncharted,
    "underground" to R.string.trait_underground,
    "unhallowed" to R.string.trait_unhallowed,
    "unpracticed" to R.string.trait_unpracticed,
    "unstable" to R.string.trait_unstable,
    "upgrade" to R.string.trait_upgrade,
    "upper floor" to R.string.trait_upper_floor,
    "unlit" to R.string.trait_unlit,
    "vale" to R.string.trait_vale,
    "vault" to R.string.trait_vault,
    "vehicle" to R.string.trait_vehicle,
    "venice" to R.string.trait_venice,
    "veteran" to R.string.trait_veteran,
    "virtual" to R.string.trait_virtual,
    "void" to R.string.trait_void,
    "walkway" to R.string.trait_walkway,
    "warden" to R.string.trait_warden,
    "wastes" to R.string.trait_wastes,
    "wayfarer" to R.string.trait_wayfarer,
    "weapon" to R.string.trait_weapon,
    "weather" to R.string.trait_weather,
    "what? no" to R.string.trait_what_no,
    "stop" to R.string.trait_stop,
    "that's bad" to R.string.trait_thats_bad,
    "bad dog" to R.string.trait_bad_dog,
    "wilderness" to R.string.trait_wilderness,
    "witch" to R.string.trait_witch,
    "witch house" to R.string.trait_witch_house,
    "wonderland" to R.string.trait_wonderland,
    "woods" to R.string.trait_woods,
    "worker" to R.string.trait_worker,
    "y'ha-nthlei" to R.string.trait_y_ha_nthlei,
    "yithian" to R.string.trait_yithian,
    "yoth" to R.string.trait_yoth,
    "yuggoth" to R.string.trait_yuggoth,
    "zoog" to R.string.trait_zoog,
)

fun getLocalizedTrait(code: String) = traits[code.lowercase()] ?: R.string.unknown

fun getLocalizedSlot(code: String) =
    when (code) {
        "hand" -> R.string.hand
        "hand x2" -> R.string.hand_x2
        "accessory" -> R.string.accessory
        "ally" -> R.string.ally
        "arcane" -> R.string.arcane
        "arcane x2" -> R.string.arcane_x2
        "head" -> R.string.head
        "body" -> R.string.body
        "tarot" -> R.string.tarot
        "other" -> R.string.other
        else -> R.string.unknown
    }

fun getLocalizedUse(code: String) =
    when (code) {
        "aether" -> R.string.uses_aether
        "arrow" -> R.string.uses_arrow
        "ammo" -> R.string.uses_ammo
        "blame" -> R.string.uses_blame
        "bounties" -> R.string.uses_bounties
        "brilliance" -> R.string.uses_brilliance
        "chances" -> R.string.uses_chances
        "charges" -> R.string.uses_charges
        "doses" -> R.string.uses_doses
        "discoveries" -> R.string.uses_discoveries
        "durability" -> R.string.uses_durability
        "evidence" -> R.string.uses_evidence
        "inspiration" -> R.string.uses_inspiration
        "keys" -> R.string.uses_keys
        "leylines" -> R.string.uses_leylines
        "locks" -> R.string.uses_locks
        "obsessions" -> R.string.uses_obsessions
        "obligations" -> R.string.uses_obligations
        "offerings" -> R.string.uses_offerings
        "poems" -> R.string.uses_poems
        "portents" -> R.string.uses_portents
        "portions" -> R.string.uses_portions
        "resources" -> R.string.uses_resources
        "renown" -> R.string.uses_renown
        "rumors" -> R.string.uses_rumors
        "samples" -> R.string.uses_samples
        "secrets" -> R.string.uses_secrets
        "signs" -> R.string.uses_signs
        "supplies" -> R.string.uses_supplies
        "shards" -> R.string.uses_shards
        "shell" -> R.string.uses_shell
        "tickets" -> R.string.uses_tickets
        "time" -> R.string.uses_time
        "treats" -> R.string.uses_treats
        "tries" -> R.string.uses_tries
        "truths" -> R.string.uses_truths
        "wishes" -> R.string.uses_wishes
        "whistles" -> R.string.uses_whistles
        else -> R.string.unknown
    }

fun getLocalizedSkill(code: String) =
    when (code) {
        "agility" -> R.string.agility
        "combat" -> R.string.combat
        "intellect" -> R.string.intellect
        "willpower" -> R.string.willpower
        else -> R.string.unknown
    }

fun getLocalizedOptionSelection(name: String?) =
    when (name) {
        "Trait Choice" -> R.string.trait_choice
        else -> null
    }

fun getLocalizedOptionSelectionValue(value: String?) =
    when (value) {
        "improvised" -> R.string.trait_improvised
        "gambit" -> R.string.trait_gambit
        "fortune" -> R.string.trait_fortune
        "blessed" -> R.string.trait_blessed
        "cursed" -> R.string.trait_cursed
        "both" -> R.string.blessed_and_cursed
        else -> null
    }

fun getLocalizedAttachmentName(value: String) =
    when (value) {
        "Hunch deck" -> R.string.hunch_deck
        "Market deck" -> R.string.market_deck
        else -> null
    }

fun getLocalizedDeckOptionError(error: String) =
    when (error) {
        "Deck must have at least 10 skill cards." -> R.string.ancestral_knowledge_at_least_10_skills
        "Deck must have at least 11 Insights." -> R.string.error_at_least_11_insights
        "No permanents except story and signature permanents" -> R.string.no_permanents_except_story_and_signature_permanents
        "Too many off-class cards for Collector." -> R.string.too_many_off_class_cards_for_collector
        "Too many off-class cards for Versatile." -> R.string.too_many_offclass_cards_for_versatile
        "Too many off-class cards." -> R.string.too_many_offclass_cards
        "You cannot have assets that take up an ally slot." -> R.string.ally_slot_asset_error
        "You cannot have more than 15 level 0-1 Guardian and/or Survivor cards" -> R.string.error_more_than_15_level01_guardian_survivor_cards
        "You cannot have more than 15 level 0-1 Seeker and/or Mystic cards" -> R.string.error_more_than_15_level01_seeker_mystic_cards
        "You cannot have more than 5 Guardian and/or Mystic cards" -> R.string.error_more_than_5_guardian_mystic_cards
        "You cannot have more than 5 Mystic cards." -> R.string.error_more_than_5_mystic_cards
        "You cannot have more than 5 Rogue cards." -> R.string.error_more_than_5_rogue_cards
        "You cannot have more than 5 Seeker and/or Survivor cards" -> R.string.error_more_than_5_seeker_survivor_cards
        "You cannot have more than 5 Survivor cards." -> R.string.error_more_than_5_survivor_cards
        "You cannot have more than 5 cards that are not Guardian or Neutral" -> R.string.error_more_than_5_cards_not_guardian_neutral
        "You cannot have more than 5 cards that are not Mystic or Neutral" -> R.string.error_more_than_5_cards_not_mystic_neutral
        "You cannot have more than 5 cards that are not Rogue or Neutral" -> R.string.error_more_than_5_cards_not_rogue_neutral
        "You cannot have more than 5 cards that are not Seeker or Neutral" -> R.string.error_more_than_5_cards_not_seeker_neutral
        "You cannot have more than 5 cards that are not Survivor or Neutral" -> R.string.error_more_than_5_cards_not_survivor_neutral
        "You cannot have more than 5 level 0 Guardian cards" -> R.string.error_more_than_5_level0_guardian_cards
        "You cannot have more than 5 level 0 Mystic cards" -> R.string.error_more_than_5_level0_mystic_cards
        "You cannot have more than 5 level 0 Rogue cards" -> R.string.error_more_than_5_level0_rogue_cards
        "You cannot have more than 5 level 0 Seeker cards" -> R.string.error_more_than_5_level0_seeker_cards
        "You cannot have more than 5 level 0 Survivor cards" -> R.string.error_more_than_5_level0_survivor_cards
        "You cannot have more than one Covenant in your deck." -> R.string.limit_1_covenant_per_deck
        "You must have at least 6 cards from each faction." -> R.string.error_at_least_6_cards_from_each_faction
        "You must have at least 7 cards from 3 different factions" -> R.string.error_at_least_7_cards_from_3_different_factions
        "You must have at least 7 cards from each class" -> R.string.error_at_least_7_cards_from_each_class
        else -> null
    }

@ReadOnlyComposable
@Composable
fun QueryError.localizedMessage(): String =
    when (this) {
        QueryError.ArithmeticExpressionCannotBeEvaluatedAsBoolean -> stringResource(R.string.arithmetic_expression_cannot_be_evaluated_as_boolean)
        QueryError.CannotConvertBooleanToNumber -> stringResource(R.string.cannot_convert_boolean_to_number)
        QueryError.CannotConvertRegexToNumber -> stringResource(R.string.cannot_convert_regex_to_number)
        is QueryError.CannotConvertValueToNumber -> stringResource(R.string.cannot_convert_value_to_number, value)
        QueryError.CannotEvaluateListAsSingleValue -> stringResource(R.string.cannot_evaluate_list_as_single_value)
        QueryError.ComparisonOperatorsCannotBeChained -> stringResource(R.string.comparison_operators_cannot_be_chained)
        QueryError.DivisionByZero -> stringResource(R.string.division_by_zero)
        is QueryError.DuplicateQualifier -> stringResource(R.string.duplicate_qualifier, qualifier)
        is QueryError.EmptyFieldReference -> stringResource(R.string.empty_field_reference, position)
        QueryError.ExpectedListExpression -> stringResource(R.string.expected_list_expression)
        is QueryError.ExpectedNumberOnLeftSide -> stringResource(R.string.expected_number_on_left_side, operator)
        is QueryError.ExpectedNumberOnRightSide -> stringResource(R.string.expected_number_on_right_side, operator)
        QueryError.ExpectedSingleValueGotMultipleValues -> stringResource(R.string.expected_single_value_got_multiple_values)
        is QueryError.ExpectedType -> stringResource(R.string.expected_type, value, token.messageValue(), position)
        is QueryError.ExpectedValueOrField -> stringResource(R.string.expected_value_or_field, token.messageValue(), position)
        is QueryError.ExpressionDoesNotProduceValue -> stringResource(R.string.expression_does_not_produce_value, operator)
        QueryError.ExpressionMustContainAnOperator -> stringResource(R.string.expression_must_contain_an_operator)
        is QueryError.FieldNameIsMissing -> stringResource(R.string.field_name_is_missing, position)
        is QueryError.InvalidRegex -> stringResource(R.string.invalid_regex, pattern)
        QueryError.ModuloByZero -> stringResource(R.string.modulo_by_zero)
        is QueryError.NotArithmeticOperator -> stringResource(R.string.not_arithmetic_operator, operator)
        is QueryError.TypeMismatch -> stringResource(R.string.type_mismatch, leftType, rightType)
        is QueryError.UnexpectedCharacter -> stringResource(R.string.unexpected_character, value, position)
        is QueryError.UnexpectedToken -> stringResource(R.string.unexpected_token, token.messageValue(), position)
        is QueryError.UnknownError -> "${stringResource(R.string.unknown_error)}${language.colon}$message"
        is QueryError.UnknownField -> stringResource(R.string.unknown_field, fieldName)
        is QueryError.UnterminatedRegexLiteral -> stringResource(R.string.unterminated_regex_literal, position)
        is QueryError.UnterminatedStringLiteral -> stringResource(R.string.unterminated_string_literal, position)
    }

@ReadOnlyComposable
@Composable
private fun QueryToken.messageValue(): String =
    when (this) {
        is QueryToken.BooleanLiteral -> stringResource(R.string.boolean_type)
        is QueryToken.End -> stringResource(R.string.end_of_query)
        is QueryToken.Identifier -> stringResource(R.string.field_name, value)
        is QueryToken.NullLiteral -> "null"
        is QueryToken.NumberLiteral -> stringResource(R.string.number_type)
        is QueryToken.Operator -> stringResource(R.string.operator_value, type.value)
        is QueryToken.RegexLiteral -> stringResource(R.string.regex_type)
        is QueryToken.StringLiteral -> stringResource(R.string.string_type)
    }