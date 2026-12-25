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
package net.nonliquid.features.command.commands.client.client

import kotlinx.coroutines.suspendCancellableCoroutine
import net.nonliquid.features.command.CommandExecutor.suspendHandler
import net.nonliquid.features.command.builder.CommandBuilder
import net.nonliquid.features.cosmetic.ClientAccountManager
import net.nonliquid.features.cosmetic.CosmeticService
import net.nonliquid.utils.client.browseUrl
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.regular
import kotlin.coroutines.resume

object CommandClientCosmeticsSubcommand {
    fun cosmeticsCommand() = CommandBuilder
        .begin("cosmetics")
        .hub()
        .subcommand(refreshSubcommand())
        .subcommand(manageSubcommand())
        .build()

    private fun manageSubcommand() = CommandBuilder.begin("manage")
        .handler {
            browseUrl("https://user.liquidbounce.net/cosmetics")
        }
        .build()

    private fun refreshSubcommand() = CommandBuilder.begin("refresh")
        .suspendHandler {
            chat(
                regular(
                    "Refreshing cosmetics..."
                )
            )
            CosmeticService.carriersCosmetics.clear()
            ClientAccountManager.clientAccount.cosmetics = null

            suspendCancellableCoroutine { continuation ->
                CosmeticService.refreshCarriers(true) {
                    chat(
                        regular(
                            "Cosmetic System has been refreshed."
                        )
                    )
                    continuation.resume(Unit)
                }
            }
        }
        .build()
}
