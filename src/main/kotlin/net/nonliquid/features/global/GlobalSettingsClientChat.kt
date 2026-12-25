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

package net.nonliquid.features.global

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import net.nonliquid.config.types.group.ToggleableValueGroup
import net.nonliquid.event.SuspendHandlerBehavior.CancelPrevious
import net.nonliquid.event.eventListenerScope
import net.nonliquid.event.events.ClientChatJwtTokenEvent
import net.nonliquid.event.events.ClientChatMessageEvent
import net.nonliquid.event.events.ClientChatStateChange
import net.nonliquid.event.events.ClientShutdownEvent
import net.nonliquid.event.events.NotificationEvent
import net.nonliquid.event.events.SessionEvent
import net.nonliquid.event.handler
import net.nonliquid.event.suspendHandler
import net.nonliquid.event.tickHandler
import net.nonliquid.features.chat.AxochatClient
import net.nonliquid.features.chat.packet.C2SRequestJWTPacket
import net.nonliquid.features.command.CommandManager
import net.nonliquid.features.command.builder.CommandBuilder
import net.nonliquid.features.command.builder.ParameterBuilder
import net.nonliquid.features.misc.HideAppearance.isDestructed
import net.nonliquid.lang.translation
import net.nonliquid.utils.client.MessageMetadata
import net.nonliquid.utils.client.asPlainText
import net.nonliquid.utils.client.asText
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.copyable
import net.nonliquid.utils.client.inGame
import net.nonliquid.utils.client.logger
import net.nonliquid.utils.client.notification
import net.nonliquid.utils.client.plus
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.textOf
import net.nonliquid.utils.client.withColor
import net.nonliquid.utils.text.PlainText
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.contents.ObjectContents
import net.minecraft.network.chat.contents.objects.PlayerSprite
import net.minecraft.world.item.component.ResolvableProfile
import kotlin.time.Duration.Companion.seconds

object GlobalSettingsClientChat : ToggleableValueGroup(
    name = "ClientChat",
    enabled = false,
    aliases = listOf("GlobalChat", "IRC")
) {

    private var jwtToken by text("JwtToken", "")

    private val autoTranslate by multiEnumChoice<ClientChatMessageEvent.ChatGroup>("AutoTranslate")

    private val chatClient = AxochatClient()
    private val prefix: Component = "".asText()
        .withStyle(ChatFormatting.RESET).withStyle(ChatFormatting.GRAY)
        .append(this.name.asPlainText(ChatFormatting.BLUE))
        .withStyle(ChatFormatting.BOLD)
        .append(" ▸ ".asText().withStyle(ChatFormatting.RESET).withColor(ChatFormatting.DARK_GRAY))
    private val exceptionData = MessageMetadata(prefix = false, id = "LiquidChat#exception")
    private val messageData = MessageMetadata(prefix = false)

    private fun createChatWriteCommand() = CommandBuilder
        .begin("chat")
        .parameter(
            ParameterBuilder
                .begin<String>("message")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .required()
                .vararg()
                .build()
        )
        .handler {
            if (!chatClient.isConnected) {
                chat(
                    prefix, translation("nonliquid.liquidchat.notConnected").withStyle(ChatFormatting.GRAY),
                    metadata = exceptionData
                )
                return@handler
            }

            if (!chatClient.isLoggedIn) {
                chat(
                    prefix, translation("nonliquid.liquidchat.notLoggedIn").withStyle(ChatFormatting.GRAY),
                    metadata = exceptionData
                )
                return@handler
            }

            chatClient.sendMessage((args[0] as Array<*>).joinToString(" ") { it as String })
        }
        .build()

    private fun createChatJwtCommand() = CommandBuilder
        .begin("chatjwt")
        .handler {
            if (!chatClient.isConnected) {
                chat(
                    prefix, translation("nonliquid.liquidchat.notConnected").withStyle(ChatFormatting.GRAY),
                    metadata = exceptionData
                )
                return@handler
            }

            chatClient.sendPacket(C2SRequestJWTPacket())
            chat(
                prefix, translation("nonliquid.liquidchat.jwtTokenRequested").withStyle(ChatFormatting.GRAY),
                metadata = exceptionData
            )
        }
        .build()

    init {
        CommandManager.addCommand(createChatWriteCommand())
        CommandManager.addCommand(createChatJwtCommand())
    }

    override fun onEnabled() {
        eventListenerScope.launch {
            chatClient.connect()
        }
    }

    override fun onDisabled() {
        chatClient.disconnect()
    }

    @Suppress("unused")
    private val shutdownHandler = handler<ClientShutdownEvent> {
        chatClient.disconnect()
    }

    @Suppress("unused")
    private val repeatable = tickHandler(Dispatchers.IO) {
        if (!chatClient.isConnected) {
            chatClient.connect()
        } else {
            // Wait 5 seconds before retrying
            delay(5.seconds)
        }
    }

    @Suppress("unused")
    private val sessionChange = suspendHandler<SessionEvent>(behavior = CancelPrevious) {
        chatClient.reconnect()
    }

    @Suppress("unused")
    private val handleChatMessage = suspendHandler<ClientChatMessageEvent> { event ->
        val resolvableProfile = ResolvableProfile.createUnresolved(event.user.uuid)
        withTimeoutOrNull(5000L) {
            resolvableProfile.resolveProfile(mc.services().profileResolver).await()
        }

        val playerSpritePart = MutableComponent.create(ObjectContents(PlayerSprite(resolvableProfile, false)))
            .copyable(copyContent = event.user.uuid.toString())

        fun namePart(formatting: ChatFormatting) =
            event.user.name.asPlainText(
                Style.EMPTY + formatting +
                    ClickEvent.CopyToClipboard(event.user.name) +
                    HoverEvent.ShowText(event.user.name.asPlainText())
            )

        val prefix = when (event.chatGroup) {
            ClientChatMessageEvent.ChatGroup.PUBLIC_CHAT ->
                textOf(
                    playerSpritePart,
                    PlainText.SPACE,
                    namePart(ChatFormatting.GRAY),
                    " ▸ ".asPlainText(ChatFormatting.DARK_GRAY),
                )
            ClientChatMessageEvent.ChatGroup.PRIVATE_CHAT ->
                textOf(
                    "[".asPlainText(ChatFormatting.DARK_GRAY),
                    playerSpritePart,
                    PlainText.SPACE,
                    namePart(ChatFormatting.BLUE),
                    "] ".asPlainText(ChatFormatting.DARK_GRAY),
                )
        }

        writeChat(prefix, regular(event.message).copyable(copyContent = event.message))

        if (event.chatGroup !in autoTranslate) {
            return@suspendHandler
        }

        val result = GlobalSettingsAutoTranslate.translate(text = event.message)
        if (result.isValid) {
            writeChat(prefix, result.toResultText())
        }
    }

    @Suppress("unused")
    private val handleIncomingJwtToken = suspendHandler<ClientChatJwtTokenEvent>(behavior = CancelPrevious) { event ->
        jwtToken = event.jwt
        chatClient.reconnect()
    }

    @Suppress("unused")
    private val handleStateChange = handler<ClientChatStateChange> {
        when (it.state) {
            ClientChatStateChange.State.CONNECTED -> {
                notification(
                    "LiquidChat",
                    translation("nonliquid.liquidchat.states.connected"),
                    NotificationEvent.Severity.INFO
                )

                // When the token is not empty, we can try to login via JWT
                if (jwtToken.isNotEmpty()) {
                    logger.info("Logging in via JWT...")
                    chatClient.loginViaJwt(jwtToken)
                } else {
                    logger.info("Requesting to login into Mojang...")
                    chatClient.requestMojangLogin()
                }
            }
            ClientChatStateChange.State.LOGGED_IN -> {
                notification(
                    "LiquidChat",
                    translation("nonliquid.liquidchat.states.loggedIn"),
                    NotificationEvent.Severity.INFO
                )
            }
            ClientChatStateChange.State.DISCONNECTED -> {
                notification(
                    "LiquidChat",
                    translation("nonliquid.liquidchat.states.disconnected"),
                    NotificationEvent.Severity.INFO
                )
            }
            ClientChatStateChange.State.AUTHENTICATION_FAILED -> {
                notification(
                    "LiquidChat",
                    translation("nonliquid.liquidchat.authenticationFailed"),
                    NotificationEvent.Severity.ERROR
                )
                logger.warn("Failed authentication to LiquidChat")
            }

            else -> {} // do not bother
        }
    }

    private fun writeChat(playerPrefix: Component, message: Component) {
        if (!inGame) {
            logger.info("[Chat] ${playerPrefix.string} ${message.string}")
        } else {
            chat(prefix, playerPrefix, message, metadata = messageData)
        }
    }

    /**
     * Overwrites the condition requirement for being in-game
     */
    override val running
        get() = !isDestructed && enabled

}
