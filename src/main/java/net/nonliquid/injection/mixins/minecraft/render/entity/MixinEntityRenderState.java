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
package net.nonliquid.injection.mixins.minecraft.render.entity;

import net.nonliquid.interfaces.EntityRenderStateAddition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;


@Mixin(EntityRenderState.class)
public abstract class MixinEntityRenderState implements EntityRenderStateAddition {

    @Unique
    private Entity non_liquid$entity;

    @Unique
    private boolean non_liquid$isCustom = false;

    @Unique
    @Override
    public void non_liquid$setEntity(@NotNull Entity entity) {
        this.non_liquid$entity = entity;
    }

    @Unique
    @Override
    public Entity non_liquid$getEntity() {
        return non_liquid$entity;
    }

    @Override
    public boolean non_liquid$isCustom() {
        return non_liquid$isCustom;
    }

    @Override
    public void non_liquid$setCustom(boolean custom) {
        non_liquid$isCustom = custom;
    }
}
