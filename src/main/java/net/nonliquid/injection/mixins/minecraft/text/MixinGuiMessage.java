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
package net.nonliquid.injection.mixins.minecraft.text;

import net.nonliquid.interfaces.GuiMessageAddition;
import net.nonliquid.interfaces.GuiMessageLineAddition;
import net.minecraft.client.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiMessage.class)
public abstract class MixinGuiMessage implements GuiMessageLineAddition, GuiMessageAddition {

    @Unique
    private String non_liquid$id = null;

    @Unique
    int non_liquid$count = 1;

    @Unique
    @Override
    public void non_liquid$setId(String id) {
        this.non_liquid$id = id;
    }

    @Unique
    @Override
    public String non_liquid$getId() {
        return non_liquid$id;
    }

    @Unique
    @Override
    public void non_liquid$setCount(int count) {
        this.non_liquid$count = count;
    }

    @Unique
    @Override
    public int non_liquid$getCount() {
        return non_liquid$count;
    }

}
