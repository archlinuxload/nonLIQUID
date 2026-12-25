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
package net.nonliquid.features.command.commands.translate

import net.nonliquid.config.types.group.ValueGroup
import net.nonliquid.features.command.Command
import net.nonliquid.features.command.CommandException
import net.nonliquid.features.command.builder.CommandBuilder
import net.nonliquid.features.command.builder.ParameterBuilder
import net.nonliquid.utils.client.chat

object CommandAutoTranslate : ValueGroup("AutoTranslate"), Command.Factory {

    var languageCode by text("LanguageCode", "en")
        private set

    override fun createCommand() = CommandBuilder.begin("autotranslate")
        .hub()
        .subcommand(languageCommand())
        .build()

    private fun languageCommand() = CommandBuilder.begin("language")
        .handler {
            chat(command.result("code", languageCode, languageCodes[languageCode]?.displayName ?: "Unknown"), command)
        }
        .subcommand(setLanguageCommand())
        .build()

    private fun setLanguageCommand() = CommandBuilder.begin("set")
        .parameter(
            ParameterBuilder.begin<String>("languageCode")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .autocompletedFrom { languageCodes.keys }
                .required()
                .build()
        )
        .handler {
            val code = args[0] as String
            val name = languageCodes[code]?.displayName ?: throw CommandException(command.result("unrecognized", code))
            languageCode = code
            chat(command.result("set", code, name), command)
        }
        .build()

}
