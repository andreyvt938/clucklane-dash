package com.digbasi9.mezloz.domain.model

enum class RunOutcome { OFF_LANE, BANKED, FADED }

data class RunResult(
    val outcome: RunOutcome,
    val score: Int,
    val hops: Int,
    val stamps: Int,
    val banked: Int,
    val newBest: Boolean
)
