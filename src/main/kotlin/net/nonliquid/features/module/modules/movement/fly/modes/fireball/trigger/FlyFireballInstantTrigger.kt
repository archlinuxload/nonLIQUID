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

package net.nonliquid.features.module.modules.movement.fly.modes.fireball.trigger

import net.nonliquid.config.types.group.Mode
import net.nonliquid.config.types.group.ModeValueGroup
import net.nonliquid.event.events.GameTickEvent
import net.nonliquid.event.handler
import net.nonliquid.features.module.modules.movement.fly.modes.fireball.FlyFireball

object FlyFireballInstantTrigger : Mode("Instant") {

    override val parent: ModeValueGroup<Mode>
        get() = FlyFireball.trigger

    val repeatable = handler<GameTickEvent> {
        FlyFireball.wasTriggered = true
    }

}
