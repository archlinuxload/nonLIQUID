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
import net.nonliquid.features.command.builder.ParameterBuilder
import net.nonliquid.features.command.builder.module
import net.nonliquid.features.module.ClientModule
import net.nonliquid.utils.client.MessageMetadata
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.variable

/**
 * Toggle Command
 *
 * Allows you to enable or disable a specific module.
 */
object CommandToggle : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("toggle")
            .alias("t")
            .parameter(
                ParameterBuilder.module()
                    .required()
                    .build()
            )
            .handler {
                val module = args[0] as ClientModule

                val isEnabled = !module.enabled
                module.enabled = isEnabled
                chat(
                    regular(
                        command.result(
                            "moduleToggled",
                            variable(module.name),
                            variable(if (isEnabled) command.result("enabled") else command.result("disabled"))
                        )
                    ),
                    metadata = MessageMetadata(id = "CToggle#success${module.name}")
                )
            }
            .build()
    }

}
