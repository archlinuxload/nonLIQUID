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
import net.nonliquid.features.marketplace.MarketplaceManager
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.onClick
import net.nonliquid.utils.client.onHover
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.variable
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.HoverEvent

/**
 * List marketplace items
 */
@Suppress("CognitiveComplexMethod")
fun marketplaceListCommand() = buildCommand("list") {

    val type = addParam {
        enumChoice<MarketplaceItemType>("type") { it.isListable }
            .required()
    }

    val page = addParam("page") {
        verifiedBy(ParameterBuilder.INTEGER_VALIDATOR)
            .optional(1)
    }

    val featured = addParam("featured") {
        verifiedBy(ParameterBuilder.BOOLEAN_VALIDATOR)
            .optional(false)
    }

    suspendHandler {
        val type = type.cast()
        val page = page.cast()
        val featured = featured.cast()

        val response = MarketplaceApi.getMarketplaceItems(page, 10, type = type, featured = featured)

        if (response.items.isEmpty()) {
            chat(regular(command.result("noItems")))
            return@suspendHandler
        }

        chat(regular(command.result("header",
            variable(page.toString()),
            variable(response.pagination.pages.toString())
        )))

        for (item in response.items) {
            val isSubscribed = MarketplaceManager.isSubscribed(item.id)
            val action = if (isSubscribed) "unsubscribe" else "subscribe"
            chat(
                regular(
                    command.result(
                        "item",
                        variable(item.id.toString()),
                        variable("${item.name}${if (isSubscribed) "*" else ""}"),
                        variable(item.type.toString().lowercase()),
                        variable(if (item.featured) "★" else "")
                    ).onClick(
                        ClickEvent.SuggestCommand(
                            ".marketplace $action ${item.id}"
                        )
                    ).onHover(
                        HoverEvent.ShowText(
                            variable(command.result("hover", variable(action), item.id))
                        )
                    )
                )
            )
        }
    }

}
