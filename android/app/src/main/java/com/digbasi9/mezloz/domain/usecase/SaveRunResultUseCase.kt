package com.digbasi9.mezloz.domain.usecase

import com.digbasi9.mezloz.domain.model.StampType
import com.digbasi9.mezloz.domain.repository.ProgressRepository

class SaveRunResultUseCase(private val progressRepository: ProgressRepository) {

    operator fun invoke(score: Int, stamps: Map<StampType, Int>): Boolean =
        progressRepository.recordRun(score, stamps)
}
