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
import net.nonliquid.features.command.CommandManager
import net.nonliquid.features.command.builder.CommandBuilder
import net.nonliquid.features.command.preset.pagedQuery
import net.nonliquid.lang.translation
import net.nonliquid.utils.client.asPlainText
import net.nonliquid.utils.client.asText
import net.nonliquid.utils.client.bold
import net.nonliquid.utils.client.onClick
import net.nonliquid.utils.client.onHover
import net.nonliquid.utils.client.plusAssign
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.withColor
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent

/**
 * Help Command
 *
 * Provides a help page for displaying other commands.
 */
object CommandHelp : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("help")
            .pagedQuery(
                pageSize = 8,
                header = {
                    result("help").withColor(ChatFormatting.RED).bold(true)
                },
                items = {
                    CommandManager.sortedBy { it.name }
                },
                eachRow = { _, command ->
                    val commandStart = CommandManager.GlobalSettings.prefix + command.name
                    "\u2B25 ".asText()
                        .withStyle(ChatFormatting.BLUE)
                        .onHover(
                            HoverEvent.ShowText(
                                translation("nonliquid.command.${command.name}.description")
                            )
                        )
                        .append(
                            commandStart.asText()
                                .withStyle(ChatFormatting.GRAY)
                                .onClick(ClickEvent.SuggestCommand(commandStart))
                        )
                        .append(buildAliasesText(command))
                }
            )
    }

    private fun buildAliasesText(cmd: Command): Component {
        val aliasesText = Component.literal("")

        if (cmd.aliases.isNotEmpty()) {
            cmd.aliases.forEach { alias ->
                aliasesText += ", ".asPlainText(ChatFormatting.DARK_GRAY)
                aliasesText += regular(alias).withStyle(ChatFormatting.GRAY)
                    .onClick(ClickEvent.SuggestCommand(CommandManager.GlobalSettings.prefix + alias))
            }
        }

        return aliasesText
    }

}
