package com.digbasi9.mezloz.data.sample

import com.digbasi9.mezloz.domain.model.StampType

data class StampProfile(
    val type: StampType,
    val tint: Long
)

object SampleData {

    val routeBook: List<StampProfile> = listOf(
        StampProfile(StampType.RED_BARN, 0xFFC2543A),
        StampProfile(StampType.MILL_CREEK, 0xFF7FA46B),
        StampProfile(StampType.HAY_ROW, 0xFFC9A227),
        StampProfile(StampType.DUSK_FENCE, 0xFF8A4E2E),
        StampProfile(StampType.LANE_END, 0xFFD97B4D)
    )
}
