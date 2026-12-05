package com.arkhamcompanion.domain.usecase

import com.arkhamcompanion.domain.repository.MetaRepository
import com.arkhamcompanion.domain.utils.REPRINT_CYCLE_CODES
import com.arkhamcompanion.domain.utils.isDeckbuildingPack
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.map

class GetDeckbuildingPacksFlowUseCase(
    private val metaRepository: MetaRepository
) {
    operator fun invoke() = metaRepository.getAllPacks().map {
        it.filter { pack ->
            isDeckbuildingPack(pack.cycleCode) &&
                    (pack.cycleCode !in REPRINT_CYCLE_CODES || pack.reprint) &&
                    pack.code != "${pack.cycleCode}c"
        }.toImmutableList()
    }
}