package com.arkhamcompanion.domain.model.settings

import com.arkhamcompanion.domain.objects.ImmutableStringSetSerializer
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.serialization.Serializable

@Serializable
data class ArkhamCollection(
    @Serializable(with = ImmutableStringSetSerializer::class)
    val packs: ImmutableSet<String> = persistentSetOf(),
    @Serializable(with = ImmutableStringSetSerializer::class)
    val reprintPacks: ImmutableSet<String> = persistentSetOf(),
)

fun ArkhamCollection.isEmpty(): Boolean = packs.isEmpty() && reprintPacks.isEmpty()
fun ArkhamCollection.isNotEmpty(): Boolean = !isEmpty()
operator fun ArkhamCollection.contains(other: ArkhamCollection): Boolean =
    packs.containsAll(other.packs) && reprintPacks.containsAll(other.reprintPacks)