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

package net.nonliquid.features.module.modules.misc.betterchat

import net.nonliquid.config.types.group.ToggleableValueGroup
import net.nonliquid.event.events.ChatReceiveEvent
import net.nonliquid.event.handler
import net.nonliquid.interfaces.GuiMessageAddition
import net.nonliquid.interfaces.GuiMessageLineAddition
import net.nonliquid.utils.client.MessageMetadata
import net.nonliquid.utils.client.chat
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.util.StringDecomposer

object AntiSpam : ToggleableValueGroup(ModuleBetterChat, "AntiSpam", true) {

    private val stack by boolean("StackMessages", false)
    private val regexFilters by regexList("Filters", linkedSetOf())

    @Suppress("unused", "CAST_NEVER_SUCCEEDS" /* succeed with mixins */)
    val chatHandler = handler<ChatReceiveEvent> { event ->
        val string = StringDecomposer.getPlainText(event.textData)

        if (regexFilters.isNotEmpty()) {
            val content = string.subSequence(string.indexOf('>') + 1, string.length).trim()

            val shouldBeRemoved = regexFilters.any {
                it.matches(content)
            }

            if (shouldBeRemoved) {
                event.cancelEvent()
                return@handler
            }
        }

        // stacks messages so that e.g., when a message is sent twice
        // it gets replaces by a new messages that has `[2]` appended
        if (stack && event.type != ChatReceiveEvent.ChatType.DISGUISED_CHAT_MESSAGE) {
            // always cancel so each message gets an ID
            event.cancelEvent()

            // appends "external" to every message id
            // so servers can't troll users with messages that
            // imitate client messages
            val id = "$string-external"

            val literalText = Component.literal("")
            val text = event.applyChatDecoration.invoke(event.textData)
            literalText.append(text)

            val other = mc.gui.chat.allMessages.find {
                (it as GuiMessageLineAddition).`non_liquid$getId`() == id
            }

            var count = 1
            other?.let {
                count += (other as GuiMessageAddition).`non_liquid$getCount`()
                literalText.append(" ${ChatFormatting.GRAY}[$count]")
            }

            val data = MessageMetadata(prefix = false, id = id, remove = true, count = count)
            chat(literalText, data)
        }
    }

}
