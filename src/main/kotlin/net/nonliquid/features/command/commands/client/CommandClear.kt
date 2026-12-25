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
package net.nonliquid.features.command.commands.client

import net.nonliquid.features.command.Command
import net.nonliquid.features.command.builder.CommandBuilder
import net.nonliquid.features.module.modules.misc.betterchat.ModuleBetterChat
import net.nonliquid.utils.client.mc

/**
 * Clear Command
 *
 * Allow clears the chat history in the game.
 */
object CommandClear : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("clear")
            .handler {
                ModuleBetterChat.antiChatClearPaused = true
                mc.gui.chat.clearMessages(true)
                ModuleBetterChat.antiChatClearPaused = false
            }
            .build()
    }

}
