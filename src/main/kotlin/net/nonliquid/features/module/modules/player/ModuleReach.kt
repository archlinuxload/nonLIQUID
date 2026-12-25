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
package net.nonliquid.features.module.modules.player

import net.nonliquid.features.module.ClientModule
import net.nonliquid.features.module.ModuleCategories
import net.nonliquid.utils.range.RangeValueGroup

/**
 * Reach module
 *
 * Increases your reach.
 *
 * @see net.nonliquid.injection.mixins.minecraft.entity.MixinPlayer
 * @see net.nonliquid.injection.mixins.minecraft.item.MixinAttackRange
 */
object ModuleReach : ClientModule("Reach", ModuleCategories.PLAYER) {
    val entity = tree(RangeValueGroup("Entity", 1f, 0f))
    val blockRangeIncrease by float("BlockRangeIncrease", 0.5f, 0f..64f)
}
