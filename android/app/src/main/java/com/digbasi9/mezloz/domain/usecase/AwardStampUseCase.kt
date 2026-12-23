package com.digbasi9.mezloz.domain.usecase

import com.digbasi9.mezloz.domain.model.StampType

class AwardStampUseCase {

    operator fun invoke(collected: Map<StampType, Int>, type: StampType): Map<StampType, Int> {
        val next = LinkedHashMap(collected)
        next[type] = (collected[type] ?: 0) + 1
        return next
    }
}
