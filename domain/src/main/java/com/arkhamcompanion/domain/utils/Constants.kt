package com.arkhamcompanion.domain.utils

object SpecialCardCodes {
    /** Quantity scales with signature count. */
    const val BURDEN_OF_DESTINY = "08015"
    /** Connected to parallel roland's front. */
    val DIRECTIVES = setOf("90025", "90026", "90027", "90028", "90029")
    /** Quantity of signature weakness scales with this. */
    val DISCIPLINES = setOf("08011a", "08012a", "08013a", "088014a")
    /** Has additional deck validation rule. */
    const val ELDRITCH_BRAND = "11080"
    /** Has deck size selection (and accompanying taboo). */
    const val MANDY = "06002"
    /** Scales with investigator deck size selection. */
    const val OCCULT_EVIDENCE = "06008"
    /** Fake-bonded card, should be excluded from things like draw simulator. */
    const val ON_THE_MEND = "09006"
    /** Has spirit deck. */
    const val PARALLEL_JIM = "90049"
    /** Parallel front has deckbuilding impact. */
    const val PARALLEL_ROLAND = "90024"
    /** Parallel front has deckbuilding impact. */
    const val PARALLEL_WENDY = "90037"
    /** Special case for deck limit (considers subname). */
    val PRECIOUS_MEMENTOS = arrayOf("08114", "08115")
    /** Random basic weakness placeholder. */
    const val RANDOM_BASIC_WEAKNESS = "01000"
    /** Separate upgrade path. */
    /** Should be in required cards for parallel Jim's back. */
    const val THE_BEYOND = "90052"
    /** Investigator can be transformed into this. */
    const val LOST_HOMUNCULUS = "11068b"
    /** Connected to parallel Wendy's front. */
    const val TIDAL_MEMENTO = "90038"
    /** adds deckbuilding requirements. */
    const val UNDERWORLD_SUPPORT = "08046"
    /** Exceptions for specialist logic. */
    val GENERIC_CUSTOM_INVESTIGATORS = setOf("zcu_00001", "zcu_00002", "zcu_00003", "custom_001")
}

val RETURN_TO_CYCLES = mapOf(
        "core" to "rtnotz",
        "dwl" to "rtdwl",
        "ptc" to "rtptc",
        "tfa" to "rttfa",
        "tcu" to "rttcu",
    )

val REPRINT_CYCLE_CODES = setOf("dwl", "ptc", "tfa", "tcu", "tde", "tic")

const val SECOND_CORE_CODE = "core2"