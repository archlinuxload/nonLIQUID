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
package net.nonliquid.features.module.modules.world.nuker

import net.nonliquid.features.module.ClientModule
import net.nonliquid.features.module.ModuleCategories
import net.nonliquid.features.module.modules.world.nuker.area.FloorNukerArea
import net.nonliquid.features.module.modules.world.nuker.area.SphereNukerArea
import net.nonliquid.features.module.modules.world.nuker.mode.InstantNukerMode
import net.nonliquid.features.module.modules.world.nuker.mode.LegitNukerMode
import net.nonliquid.utils.block.SwingMode
import net.nonliquid.utils.collection.Filter
import net.nonliquid.utils.collection.blockSortedSetOf
import net.nonliquid.utils.render.placement.PlacementRenderer
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState

/**
 * Nuker module
 *
 * Destroys blocks around you.
 */
object ModuleNuker : ClientModule("Nuker", ModuleCategories.WORLD, disableOnQuit = true) {

    val mode =
        choices("Mode", LegitNukerMode, arrayOf(LegitNukerMode, InstantNukerMode))
    val areaMode = choices(
        "AreaMode",
        SphereNukerArea,
        arrayOf(SphereNukerArea, FloorNukerArea)
    )
    private val filter by enumChoice("Filter", Filter.BLACKLIST)
    private val blocks by blocks("Blocks", blockSortedSetOf())

    val swingMode by enumChoice("Swing", SwingMode.DO_NOT_HIDE)
    val ignoreOpenInventory by boolean("IgnoreOpenInventory", true)

    private val targetRenderer = tree(
        PlacementRenderer("TargetRendering", true, this, keep = false)
    )

    /**
     * The last target block that was hit. Does not mean it was destroyed.
     */
    var wasTarget: BlockPos? = null
        set(value) {
            field = value
            targetRenderer.addBlock(value ?: return)
        }

    fun isValid(blockState: BlockState): Boolean {
        return filter.invoke(blockState.block, blocks)
    }

    override fun onDisabled() {
        wasTarget = null
        targetRenderer.clearSilently()
    }

}
