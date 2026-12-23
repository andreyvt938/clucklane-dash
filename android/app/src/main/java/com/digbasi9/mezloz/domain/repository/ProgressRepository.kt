package com.digbasi9.mezloz.domain.repository

import com.digbasi9.mezloz.domain.model.ProgressSnapshot
import com.digbasi9.mezloz.domain.model.StampType

interface ProgressRepository {
    fun snapshot(): ProgressSnapshot
    fun bestLane(): Int
    fun recordRun(score: Int, stamps: Map<StampType, Int>): Boolean
    fun resetRouteBook()
}
