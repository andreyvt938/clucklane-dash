package com.digbasi9.mezloz.domain.model

enum class StampType { RED_BARN, MILL_CREEK, HAY_ROW, DUSK_FENCE, LANE_END }

data class RouteBookEntry(
    val type: StampType,
    val count: Int
)

data class ProgressSnapshot(
    val bestLane: Int,
    val totalRuns: Int,
    val routeBook: List<RouteBookEntry>
)
