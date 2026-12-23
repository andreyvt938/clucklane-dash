package com.digbasi9.mezloz.domain.usecase

import com.digbasi9.mezloz.core.config.GameConfig
import com.digbasi9.mezloz.domain.model.HopOutcome
import com.digbasi9.mezloz.domain.model.HopResult
import com.digbasi9.mezloz.domain.model.LanePlatform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

class ResolveHopUseCase {

    fun reach(power: Double, angleFraction: Double, springBonus: Boolean): Double {
        val speed = GameConfig.MIN_SPEED + power.coerceIn(0.0, 1.0) * GameConfig.SPEED_RANGE
        val degrees =
            GameConfig.MIN_ANGLE + angleFraction.coerceIn(0.0, 1.0) * GameConfig.ANGLE_RANGE
        val radians = degrees * PI / 180.0
        val base = speed * speed * sin(2.0 * radians) / GameConfig.GRAVITY
        return if (springBonus) base * GameConfig.PERFECT_SPRING_BONUS else base
    }

    fun landing(
        power: Double,
        angleFraction: Double,
        springBonus: Boolean,
        originCentre: Double,
        originHeight: Double,
        targetHeight: Double
    ): Double {
        val rise = (targetHeight - originHeight).coerceAtLeast(0.0)
        val achieved = reach(power, angleFraction, springBonus) - rise * GameConfig.HEIGHT_COST
        return originCentre + achieved
    }

    operator fun invoke(
        power: Double,
        angleFraction: Double,
        springBonus: Boolean,
        originCentre: Double,
        originHeight: Double,
        target: LanePlatform
    ): HopResult {
        val landX = landing(
            power = power,
            angleFraction = angleFraction,
            springBonus = springBonus,
            originCentre = originCentre,
            originHeight = originHeight,
            targetHeight = target.height
        )
        val delta = abs(landX - target.centre)
        val distance = (target.centre - originCentre).roundToInt()
        return when {
            delta <= GameConfig.CENTRE_BAND -> HopResult(
                outcome = HopOutcome.PERFECT,
                landX = landX,
                platformIndex = target.index,
                points = (distance * GameConfig.PERFECT_MULTIPLIER).roundToInt(),
                distance = distance
            )

            delta <= GameConfig.PLATFORM_HALF -> HopResult(
                outcome = HopOutcome.LANDED,
                landX = landX,
                platformIndex = target.index,
                points = distance,
                distance = distance
            )

            else -> HopResult(
                outcome = HopOutcome.MISSED,
                landX = landX,
                platformIndex = target.index,
                points = 0,
                distance = distance
            )
        }
    }
}
