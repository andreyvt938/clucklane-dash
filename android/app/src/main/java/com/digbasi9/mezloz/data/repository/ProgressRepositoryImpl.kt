package com.digbasi9.mezloz.data.repository

import com.digbasi9.mezloz.data.local.ClucklanePreferences
import com.digbasi9.mezloz.data.sample.SampleData
import com.digbasi9.mezloz.domain.model.ProgressSnapshot
import com.digbasi9.mezloz.domain.model.RouteBookEntry
import com.digbasi9.mezloz.domain.model.StampType
import com.digbasi9.mezloz.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val preferences: ClucklanePreferences) : ProgressRepository {

    override fun snapshot(): ProgressSnapshot = ProgressSnapshot(
        bestLane = bestLane(),
        totalRuns = preferences.readInt(ClucklanePreferences.KEY_TOTAL_RUNS, 0),
        routeBook = SampleData.routeBook.map { profile ->
            RouteBookEntry(profile.type, readStamp(profile.type))
        }
    )

    override fun bestLane(): Int = preferences.readInt(ClucklanePreferences.KEY_BEST_LANE, 0)

    override fun recordRun(score: Int, stamps: Map<StampType, Int>): Boolean {
        val improved = score > bestLane()
        if (improved) {
            preferences.writeInt(ClucklanePreferences.KEY_BEST_LANE, score)
        }
        preferences.writeInt(
            ClucklanePreferences.KEY_TOTAL_RUNS,
            preferences.readInt(ClucklanePreferences.KEY_TOTAL_RUNS, 0) + 1
        )
        stamps.forEach { entry ->
            if (entry.value > 0) {
                preferences.writeInt(keyFor(entry.key), readStamp(entry.key) + entry.value)
            }
        }
        return improved
    }

    override fun resetRouteBook() {
        val keys = ArrayList<String>()
        keys.add(ClucklanePreferences.KEY_BEST_LANE)
        keys.add(ClucklanePreferences.KEY_TOTAL_RUNS)
        StampType.values().forEach { type -> keys.add(keyFor(type)) }
        preferences.remove(keys)
    }

    private fun readStamp(type: StampType): Int = preferences.readInt(keyFor(type), 0)

    private fun keyFor(type: StampType): String = ClucklanePreferences.KEY_STAMP_PREFIX + type.name
}
