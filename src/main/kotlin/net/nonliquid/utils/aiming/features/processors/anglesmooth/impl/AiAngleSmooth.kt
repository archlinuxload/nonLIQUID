/*
 * This file is part of LiquidBounce (https://github.com/CCBlueX/LiquidBounce)
 *
 * Copyright (c) 2015 - 2026 CCBlueX
 *
 * LiquidBounce is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * LiquidBounce is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with NonLiquid. If not, see <https://www.gnu.org/licenses/>.
 */
package net.nonliquid.utils.aiming.features.processors.anglesmooth.impl

import net.nonliquid.config.types.group.ModeValueGroup
import net.nonliquid.config.types.group.ValueGroup
import net.nonliquid.deeplearn.DeepLearningEngine
import net.nonliquid.deeplearn.ModelManager.models
import net.nonliquid.deeplearn.data.CombatSample
import net.nonliquid.features.module.modules.render.ModuleDebug
import net.nonliquid.lang.translation
import net.nonliquid.utils.aiming.RotationManager
import net.nonliquid.utils.aiming.RotationTarget
import net.nonliquid.utils.aiming.data.Rotation
import net.nonliquid.utils.aiming.features.processors.anglesmooth.AngleSmooth
import net.nonliquid.utils.aiming.features.processors.anglesmooth.NoneAngleSmooth
import net.nonliquid.utils.client.Chronometer
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.markAsError
import net.nonliquid.utils.entity.lastPos
import net.nonliquid.utils.entity.lastRotation
import net.nonliquid.utils.entity.squaredBoxedDistanceTo
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.phys.Vec3
import kotlin.time.DurationUnit
import kotlin.time.measureTimedValue

/**
 * Record using
 * - [net.nonliquid.features.module.modules.misc.debugrecorder.modes.DebugCombatRecorder]
 * - [net.nonliquid.features.module.modules.misc.debugrecorder.modes.DebugCombatTrainerRecorder]
 * and then train a model - after that you will be able to use it with
 * [net.nonliquid.utils.aiming.features.processors.anglesmooth.impl.AiAngleSmooth].
 */
class AiAngleSmooth(
    parent: ModeValueGroup<*>,
    val fallback: AngleSmooth
) : AngleSmooth("AI", parent, arrayListOf("Minarai")) {

    private val choices = modes("Model", 0) { local ->
        models.onChanged { _ ->
            local.modes = models.modes
        }

        models.modes.toTypedArray()
    }

    private class OutputMultiplier : ValueGroup("OutputMultiplier") {
        var yawMultiplier by float("Yaw", 1.5f, 0.5f..2f)
        var pitchMultiplier by float("Pitch", 1f, 0.5f..2f)
    }

    private var correctionMode = modes(this, "Correction") {
        arrayOf(
            /**
             * Works best with the model, as it allows for the most natural movement.
             */
            InterpolationAngleSmooth(it, 2..5, 2..5, 95..100),
            /**
             * Not recommended to use this one, as it completely eliminates any acceleration
             * effects from the model.
             */
            LinearAngleSmooth(it,
                horizontalTurnSpeed = 5f..5f,
                verticalTurnSpeed = 5f..5f
            ),
            NoneAngleSmooth(it)
        )
    }

    private val outputMultiplier = tree(OutputMultiplier())

    companion object {
        private const val UNSUPPORTED_NOTIFICATION_TIME = 5000L
        private val notificationChronometer = Chronometer()
    }

    override fun process(
        rotationTarget: RotationTarget,
        currentRotation: Rotation,
        targetRotation: Rotation
    ): Rotation {
        if (!DeepLearningEngine.isInitialized) {
            DeepLearningEngine.initOnDemand()
            if (notificationChronometer.hasElapsed(UNSUPPORTED_NOTIFICATION_TIME)) {
                chat(markAsError(translation("nonliquid.unsupportedDeepLearning")))
                chat(markAsError(translation(
                    "nonliquid.rotationSystem.angleSmooth.ai.fallback",
                    fallback.name
                )))
                notificationChronometer.reset()
            }

            return fallback.process(rotationTarget, currentRotation, targetRotation)
        }

        val entity = rotationTarget.entity as? LivingEntity
        val prevRotation = RotationManager.previousRotation ?: player.lastRotation
        val totalDelta = currentRotation.rotationDeltaTo(targetRotation)
        val velocityDelta = prevRotation.rotationDeltaTo(currentRotation)

        ModuleDebug.debugParameter(this, "DeltaYaw", totalDelta.deltaYaw)
        ModuleDebug.debugParameter(this, "DeltaPitch", totalDelta.deltaPitch)

        val input = CombatSample(
            currentVector = currentRotation.directionVector,
            previousVector = prevRotation.directionVector,
            targetVector = targetRotation.directionVector,
            velocityDelta = velocityDelta.toVec2f(),

            playerDiff = player.position().subtract(player.lastPos),
            targetDiff = entity?.let { entity.position().subtract(entity.lastPos) } ?: Vec3.ZERO,

            hurtTime = entity?.let {entity.hurtTime } ?: 10,
            distance = entity?.let { player.squaredBoxedDistanceTo(entity).toFloat() } ?: 3f,
            age = 0
        )

        val (output, time) = measureTimedValue {
            choices.activeMode.predict(input.asInput)
        }
        ModuleDebug.debugParameter(this, "Output [0]", output[0])
        ModuleDebug.debugParameter(this, "Output [1]", output[1])
        ModuleDebug.debugParameter(this, "Time", "${time.toString(DurationUnit.MILLISECONDS, 2)} ms")

        val modelOutput = Rotation(
            currentRotation.yaw + output[0] * outputMultiplier.yawMultiplier,
            currentRotation.pitch + output[1] * outputMultiplier.pitchMultiplier
        )

        return correctionMode.activeMode.process(
            rotationTarget,
            modelOutput,
            targetRotation
        )
    }

    override fun calculateTicks(
        currentRotation: Rotation,
        targetRotation: Rotation
    ): Int {
        // TODO: Implement correctly
        return 0
    }

}
