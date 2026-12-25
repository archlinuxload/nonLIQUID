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
import net.nonliquid.features.module.MinecraftShortcuts
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.variable
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket

object CommandItemStack : Command.Factory, MinecraftShortcuts {

    private val amountParameter = ParameterBuilder
        .begin<Int>("amount")
        .verifiedBy(ParameterBuilder.POSITIVE_INTEGER_VALIDATOR)
        .autocompletedFrom { listOf("16", "32", "64") }
        .optional()
        .build()


    @Suppress("detekt:ThrowsCount")
    override fun createCommand(): Command {
        return CommandBuilder
            .begin("stack")
            .requiresIngame()
            .parameter(amountParameter)
            .handler {
                if (!player.isCreative) {
                    throw CommandException(command.result("mustBeCreative"))
                }

                val mainHandStack = player.mainHandItem
                if (mainHandStack.isEmpty) {
                    throw CommandException(command.result("noItem"))
                }

                val amount = (args.getOrElse(0, defaultValue = { 64 }) as Int)
                    .coerceIn(1..64)

                if (mainHandStack.count == amount) {
                    chat(regular(command.result("hasAlreadyAmount", variable(amount.toString()))), command)
                    return@handler
                }

                mainHandStack.count = amount
                player.inventory!!.setItem(player.inventory.selectedSlot, mainHandStack)
                mc.connection!!.send(
                    ServerboundSetCreativeModeSlotPacket(
                        36 + player.inventory.selectedSlot,
                        mainHandStack
                    )
                )
                chat(regular(command.result("amountChanged", variable(amount.toString()))), command)
            }
            .build()
    }

}
