package com.digbasi9.mezloz.domain.usecase

import com.digbasi9.mezloz.core.config.GameConfig
import com.digbasi9.mezloz.domain.model.Lane
import com.digbasi9.mezloz.domain.model.LanePlatform
import com.digbasi9.mezloz.domain.model.PlatformKind
import com.digbasi9.mezloz.domain.model.StampType
import kotlin.random.Random

class GenerateLaneUseCase {

    operator fun invoke(
        runIndex: Int,
        cycleIndex: Int,
        startCentre: Double,
        startHeight: Double
    ): Lane {
        var attempt = 0
        while (attempt < GameConfig.GENERATION_ATTEMPTS) {
            val seed = (runIndex * 7919L) xor ((cycleIndex * 131L + attempt + 1L) * 104729L)
            val candidate = build(seed, Random(seed), startCentre, startHeight)
            if (isClearable(candidate.platforms, startCentre, startHeight)) {
                return candidate
            }
            attempt += 1
        }
        return fallback(startCentre, startHeight)
    }

    private fun build(
        seed: Long,
        random: Random,
        startCentre: Double,
        startHeight: Double
    ): Lane {
        val raw = ArrayList<LanePlatform>(GameConfig.CYCLE_HOPS)
        var centre = startCentre
        for (index in 0 until GameConfig.CYCLE_HOPS) {
            centre += GameConfig.MIN_RAW_GAP + random.nextInt(0, GameConfig.RAW_GAP_SPREAD)
            val height =
                random.nextInt(-GameConfig.HEIGHT_SPREAD, GameConfig.HEIGHT_SPREAD + 1) / 100.0
            raw.add(LanePlatform(index, centre, height, PlatformKind.PLAIN, null))
        }

        val safeIndex = random.nextInt(0, GameConfig.CYCLE_HOPS)
        val stampCount = 1 + random.nextInt(0, 2)
        val stampIndices = LinkedHashSet<Int>()
        while (stampIndices.size < stampCount) {
            val candidate = random.nextInt(0, GameConfig.CYCLE_HOPS)
            if (candidate != safeIndex) {
                stampIndices.add(candidate)
            }
        }

        val types = StampType.values()
        val dressed = raw.map { platform ->
            when {
                platform.index == safeIndex -> platform.copy(kind = PlatformKind.SAFE)
                stampIndices.contains(platform.index) -> platform.copy(
                    kind = PlatformKind.STAMP,
                    stamp = types[random.nextInt(0, types.size)]
                )

                else -> platform
            }
        }
        return Lane(dressed, seed, false)
    }

    private fun isClearable(
        platforms: List<LanePlatform>,
        startCentre: Double,
        startHeight: Double
    ): Boolean {
        var previousCentre = startCentre
        var previousHeight = startHeight
        platforms.forEach { platform ->
            val rise = (platform.height - previousHeight).coerceAtLeast(0.0)
            val effective = (platform.centre - previousCentre) + rise * GameConfig.HEIGHT_COST
            if (effective < GameConfig.MIN_GAP || effective > GameConfig.MAX_GAP) {
                return false
            }
            previousCentre = platform.centre
            previousHeight = platform.height
        }
        return true
    }

    private fun fallback(startCentre: Double, startHeight: Double): Lane {
        val types = StampType.values()
        val platforms = (0 until GameConfig.CYCLE_HOPS).map { index ->
            val kind = when (index) {
                GameConfig.FALLBACK_SAFE_INDEX -> PlatformKind.SAFE
                0 -> PlatformKind.STAMP
                else -> PlatformKind.PLAIN
            }
            LanePlatform(
                index = index,
                centre = startCentre + GameConfig.FALLBACK_GAP * (index + 1),
                height = startHeight,
                kind = kind,
                stamp = if (kind == PlatformKind.STAMP) types[0] else null
            )
        }
        return Lane(platforms, 0L, true)
    }
}
