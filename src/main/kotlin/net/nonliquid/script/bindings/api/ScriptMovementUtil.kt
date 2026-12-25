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
package net.nonliquid.script.bindings.api

import net.nonliquid.utils.client.player
import net.nonliquid.utils.entity.horizontalSpeed
import net.nonliquid.utils.entity.moving
import net.nonliquid.utils.entity.withStrafe

@Suppress("unused")
object ScriptMovementUtil {

    @JvmName("getSpeed")
    fun getSpeed(): Double = player.horizontalSpeed

    @JvmName("isMoving")
    fun isMoving(): Boolean = player.moving

    @JvmName("strafe")
    fun strafe() {
        player.deltaMovement = player.deltaMovement.withStrafe()
    }

    @JvmName("strafeWithSpeed")
    fun strafeWithSpeed(speed: Double) {
        player.deltaMovement = player.deltaMovement.withStrafe(speed = speed)
    }

    @JvmName("strafeWithStrength")
    fun strafeWithStrength(strength: Double) {
        player.deltaMovement = player.deltaMovement.withStrafe(strength = strength)
    }

    @JvmName("strafeWithSpeedAndStrength")
    fun strafeWithSpeedAndStrength(speed: Double, strength: Double) {
        player.deltaMovement = player.deltaMovement.withStrafe(speed = speed, strength = strength)
    }

}
