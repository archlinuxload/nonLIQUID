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
package net.nonliquid.features.command.commands.client.marketplace.item

import net.nonliquid.api.models.marketplace.MarketplaceItemType
import net.nonliquid.api.services.marketplace.MarketplaceApi
import net.nonliquid.features.command.CommandExecutor.suspendHandler
import net.nonliquid.features.command.builder.ParameterBuilder
import net.nonliquid.features.command.builder.enumChoice
import net.nonliquid.features.command.dsl.addParam
import net.nonliquid.features.command.dsl.buildCommand
import net.nonliquid.features.command.dsl.cast
import net.nonliquid.features.command.dsl.castVararg
import net.nonliquid.features.command.preset.accountOrException
import net.nonliquid.features.cosmetic.ClientAccountManager
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.variable

/**
 * Edit marketplace item
 */
fun marketplaceEditItemCommand() = buildCommand("edit") {

    val id = addParam("id") {
        verifiedBy(ParameterBuilder.INTEGER_VALIDATOR)
            .required()
    }

    val name = addParam("name") {
        verifiedBy(ParameterBuilder.STRING_VALIDATOR)
            .required()
    }

    val type = addParam {
        enumChoice<MarketplaceItemType>("type") { it.isListable }
            .required()
    }

    val description = addParam("description") {
        verifiedBy(ParameterBuilder.STRING_VALIDATOR)
            .required()
            .vararg()
    }

    suspendHandler {
        val clientAccount = ClientAccountManager.accountOrException()

        val id = id.cast()
        val name = name.cast()
        val type = type.cast()
        val description = description.castVararg().joinToString(" ")

        val response = MarketplaceApi.updateMarketplaceItem(
            clientAccount.takeSession(),
            id,
            name,
            type,
            description
        )

        chat(
            regular(
                command.result(
                    "success",
                    variable(response.id.toString()),
                    variable(response.name)
                )
            )
        )
    }

}
