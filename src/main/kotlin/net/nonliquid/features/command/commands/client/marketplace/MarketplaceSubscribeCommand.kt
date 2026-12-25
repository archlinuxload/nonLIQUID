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
package net.nonliquid.features.command.commands.client.marketplace

import net.nonliquid.api.models.marketplace.MarketplaceItemStatus
import net.nonliquid.api.services.marketplace.MarketplaceApi
import net.nonliquid.features.command.Command
import net.nonliquid.features.command.CommandException
import net.nonliquid.features.command.CommandExecutor.suspendHandler
import net.nonliquid.features.command.builder.CommandBuilder
import net.nonliquid.features.command.builder.ParameterBuilder
import net.nonliquid.features.marketplace.MarketplaceManager
import net.nonliquid.lang.translation
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.logger
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.variable

/**
 * Subscribe to marketplace item
 */
object MarketplaceSubscribeCommand : Command.Factory {

    override fun createCommand() = CommandBuilder.begin("subscribe")
        .parameter(
            ParameterBuilder
                .begin<Int>("id")
                .verifiedBy(ParameterBuilder.INTEGER_VALIDATOR)
                .required()
                .build()
        )
        .suspendHandler {
            val id = args[0] as Int

            if (MarketplaceManager.isSubscribed(id)) {
                chat(regular(command.result("alreadySubscribed", variable(id.toString()))))
                return@suspendHandler
            }

            runCatching {
                // Verify the item exists and is not pending
                val item = MarketplaceApi.getMarketplaceItem(id)
                if (item.status != MarketplaceItemStatus.ACTIVE) {
                    throw CommandException(translation("nonliquid.command.marketplace.error.itemPending"))
                }

                MarketplaceManager.subscribe(item)
                chat(regular(command.result("success", variable(id.toString()))))
            }.onFailure { e ->
                logger.error("Failed to subscribe to marketplace item", e)
                throw CommandException(
                    translation(
                        "nonliquid.command.marketplace.error.installFailed",
                        id,
                        e.message ?: "Unknown error"
                    )
                )
            }
        }
        .build()

}
