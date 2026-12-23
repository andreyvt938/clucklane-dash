package com.digbasi9.mezloz.domain.model

enum class PlatformKind { PLAIN, STAMP, SAFE }

data class LanePlatform(
    val index: Int,
    val centre: Double,
    val height: Double,
    val kind: PlatformKind,
    val stamp: StampType?
)

data class Lane(
    val platforms: List<LanePlatform>,
    val seed: Long,
    val fallback: Boolean
)

enum class HopOutcome { PERFECT, LANDED, MISSED }

data class HopResult(
    val outcome: HopOutcome,
    val landX: Double,
    val platformIndex: Int,
    val points: Int,
    val distance: Int
)
