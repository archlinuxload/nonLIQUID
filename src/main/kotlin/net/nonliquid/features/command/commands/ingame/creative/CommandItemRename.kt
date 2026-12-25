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
package net.nonliquid.features.command.commands.ingame.creative

import net.nonliquid.features.command.Command
import net.nonliquid.features.command.CommandException
import net.nonliquid.features.command.builder.CommandBuilder
import net.nonliquid.features.command.builder.ParameterBuilder
import net.nonliquid.utils.client.asPlainText
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.mc
import net.nonliquid.utils.client.network
import net.nonliquid.utils.client.player
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.translateColorCodes
import net.nonliquid.utils.client.variable
import net.minecraft.core.component.DataComponents
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket
import net.minecraft.world.InteractionHand

/**
 * ItemRename Command
 *
 * Allows you to rename an item held in the player's hand.
 */
object CommandItemRename : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("rename")
            .requiresIngame()
            .parameter(
                ParameterBuilder
                    .begin<String>("name")
                    .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                    .optional()
                    .vararg()
                    .build()
            )
            .handler {
                if (!player.isCreative) {
                    throw CommandException(command.result("mustBeCreative"))
                }

                val itemStack = player.getItemInHand(InteractionHand.MAIN_HAND)
                if (itemStack.isEmpty) {
                    throw CommandException(command.result("mustHoldItem"))
                }

                val name = (args.getOrElse(0, defaultValue = { arrayOf("") }) as Array<*>)
                    .joinToString(" ") { it as String }
                when (name) {
                    "" -> {
                        itemStack!!.remove(DataComponents.CUSTOM_NAME)
                        chat(regular(command.result("nameReset")), command)
                    }
                    else -> {
                        itemStack!!.set(DataComponents.CUSTOM_NAME, name.translateColorCodes().asPlainText())
                        chat(regular(command.result("renamedItem", itemStack.item.name, variable(name))), command)
                    }
                }
                network.send(ServerboundSetCreativeModeSlotPacket(36 + mc.player!!.inventory.selectedSlot, itemStack))
            }
            .build()
    }

}
