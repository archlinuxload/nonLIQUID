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
package net.nonliquid.features.module.modules.world.autofarm

import net.nonliquid.config.types.group.ToggleableValueGroup
import net.nonliquid.event.events.WorldRenderEvent
import net.nonliquid.event.handler
import net.nonliquid.render.FULL_BOX
import net.nonliquid.render.WorldRenderEnvironment
import net.nonliquid.render.drawBox
import net.nonliquid.render.drawBoxSides
import net.nonliquid.render.drawLine
import net.nonliquid.render.engine.type.Color4b
import net.nonliquid.render.renderEnvironmentForWorld
import net.nonliquid.render.utils.rainbow
import net.nonliquid.render.withPositionRelativeToCamera
import net.nonliquid.utils.entity.interpolateCurrentPosition
import net.nonliquid.utils.math.toVec3f
import kotlin.math.hypot

object AutoFarmVisualizer : ToggleableValueGroup(ModuleAutoFarm, "Visualize", true) {
    private object Path : ToggleableValueGroup(this, "Path", true) {
        val color by color("PathColor", Color4b(36, 237, 0, 255))

        override val running: Boolean
            get() = super.running && AutoFarmAutoWalk.running

        @Suppress("unused")
        private val renderHandler = handler<WorldRenderEvent> { event ->
            renderEnvironmentForWorld(event.matrixStack) {
                AutoFarmAutoWalk.walkTarget?.let { target ->
                    drawLine(
                        relativeToCamera(player.interpolateCurrentPosition(event.partialTicks)).toVec3f(),
                        relativeToCamera(target).toVec3f(),
                        color.argb,
                    )
                }
            }
        }
    }

    private object Blocks : ToggleableValueGroup(this, "Blocks", true) {
        val outline by boolean("Outline", true)

        private val readyColor by color("ReadyColor", Color4b(36, 237, 0, 255))
        private val placeColor by color("PlaceColor", Color4b(191, 245, 66, 100))
        private val range by int("Range", 50, 10..128)

        private val colorRainbow by boolean("Rainbow", false)

        private val placeTargets by multiEnumChoice("PlaceTargets", AutoFarmTrackedState.Plantable.entries)

        private object CurrentTarget : ToggleableValueGroup(this.parent, "CurrentTarget", true) {
            private val color by color("Color", Color4b(66, 120, 245, 255))
            private val colorRainbow by boolean("Rainbow", false)

            fun render(renderEnvironment: WorldRenderEnvironment) {
                if (!this.enabled) return
                val target = ModuleAutoFarm.currentTarget ?: return
                with(renderEnvironment) {
                    withPositionRelativeToCamera(target) {
                        drawBox(FULL_BOX, if (colorRainbow) rainbow(alpha = 0.2f) else color.with(a = 50))
                    }
                }
            }
        }

        @Suppress("unused")
        private val renderHandler = handler<WorldRenderEvent> { event ->
            val matrixStack = event.matrixStack
            val baseColor = if (colorRainbow) rainbow() else readyColor

            val fillColor = baseColor.with(a = 50)

            renderEnvironmentForWorld(matrixStack) {
                CurrentTarget.render(this)
                for ((pos, type) in AutoFarmBlockTracker.iterate()) {
                    if (hypot(pos.x - player.x, pos.z - player.z) > range) continue

                    withPositionRelativeToCamera(pos) {
                        when (type) {
                            AutoFarmTrackedState.ReadyForHarvest -> {
                                drawBox(
                                    FULL_BOX,
                                    fillColor,
                                    if (outline) baseColor.with(a = 100) else null,
                                )
                            }

                            is AutoFarmTrackedState.Plantable -> if (type in placeTargets) {
                                val availableSides = type.findPlantableSides(pos, world.getBlockState(pos))
                                drawBoxSides(
                                    FULL_BOX,
                                    sides = availableSides,
                                    faceColor = placeColor,
                                    outlineColor = if (outline) baseColor.with(a = 100) else null,
                                )
                            }

                            AutoFarmTrackedState.Bonemealable -> {
                                // NOOP
                            }
                        }
                    }
                }
            }
        }
    }

    init {
        tree(Path)
        tree(Blocks)
    }
}
