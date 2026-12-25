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

@file:Suppress("FunctionName", "NOTHING_TO_INLINE")

package net.nonliquid.additions

import net.minecraft.world.entity.player.Inventory

interface InventoryAddition {
    /**
     * @return the actual selected slot without any modification by [net.nonliquid.utils.client.SilentHotbar]
     */
    fun `non_liquid$getRealSelectedSlot`(): Int
}

inline val Inventory.realSelectedSlot: Int
    get() = (this as InventoryAddition).`non_liquid$getRealSelectedSlot`()
