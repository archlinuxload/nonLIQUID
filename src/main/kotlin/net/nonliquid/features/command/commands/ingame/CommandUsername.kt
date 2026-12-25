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
package net.nonliquid.features.command.commands.ingame

import net.nonliquid.features.command.Command
import net.nonliquid.features.command.builder.CommandBuilder
import net.nonliquid.features.module.MinecraftShortcuts
import net.nonliquid.utils.client.bypassNameProtection
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.copyable
import net.nonliquid.utils.client.italic
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.underline
import net.nonliquid.utils.client.variable
import org.lwjgl.glfw.GLFW

/**
 * CommandUsername
 *
 * Displays the current username.
 */
object CommandUsername : Command.Factory, MinecraftShortcuts {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("username")
            .requiresIngame()
            .handler {
                val username = player.name.string
                val formattedUsernameWithEvents = variable(username)
                    .bypassNameProtection()
                    .copyable(copyContent = username)
                    .italic(true)
                    .underline(true)

                chat(regular(command.result("username", formattedUsernameWithEvents)), command)
                GLFW.glfwSetClipboardString(mc.window.handle(), username)
            }
            .build()
    }

}
