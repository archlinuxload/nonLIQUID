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
package net.nonliquid.script.bindings.features

import net.nonliquid.config.types.Value
import net.nonliquid.event.EVENT_NAME_TO_CLASS
import net.nonliquid.event.Event
import net.nonliquid.event.EventManager
import net.nonliquid.event.events.RefreshArrayListEvent
import net.nonliquid.event.newEventHook
import net.nonliquid.features.module.ClientModule
import net.nonliquid.features.module.ModuleCategories
import net.nonliquid.script.PolyglotScript
import net.nonliquid.utils.client.MessageMetadata
import net.nonliquid.utils.client.chat
import net.nonliquid.utils.client.highlight
import net.nonliquid.utils.client.inGame
import net.nonliquid.utils.client.markAsError
import net.nonliquid.utils.client.regular
import net.nonliquid.utils.client.variable
import net.nonliquid.utils.client.warning
import java.util.function.Supplier

class ScriptModule(val script: PolyglotScript, moduleObject: Map<String, Any>) : ClientModule(
    name = moduleObject["name"] as String,
    category = ModuleCategories.byName(moduleObject["category"] as String)!!
) {

    private val events = hashMapOf<String, org.graalvm.polyglot.Value>()
    private val _values = linkedMapOf<String, Value<*>>()
    override var tag: String? = null
        set(value) {
            field = value
            EventManager.callEvent(RefreshArrayListEvent)
        }

    private var _description: String? = null
    override var description: Supplier<String?> = Supplier { _description ?: "" }

    /**
     * Allows the user to access values by typing module.settings.<valuename>
     */
    override val settings by lazy { _values }

    init {
        if (moduleObject.containsKey("settings")) {
            val settingsObject = moduleObject["settings"] as Map<String, Value<*>>

            for ((name, value) in settingsObject) {
                _values[name] = value(value)
            }
        }

        if (moduleObject.containsKey("tag")) {
            tag = moduleObject["tag"] as String
        }

        if (moduleObject.containsKey("description")) {
            _description = moduleObject["description"] as String
        }
    }

    /**
     * Called from inside the script to register a new event handler.
     * @param eventName Name of the event.
     * @param handler JavaScript function used to handle the event.
     *   1. `() => void` (enable/disable)
     *   2. `(Event) => void` (handler<T>)
     *   3. `async (Event) => void` (sequenceHandler<T>)
     */
    fun on(eventName: String, handler: org.graalvm.polyglot.Value) {
        if (!handler.canExecute()) {
            logger.error("Invalid event handler for $eventName")
            return
        }

        events[eventName] = handler
        hookHandler(eventName)
    }

    override fun onEnabled() = callEvent("enable")

    override fun onDisabled() = callEvent("disable")

    /**
     * Calls the function of the [event] with the [payload] of the event.
     *
     * @param payload when event is "enable" or "disable", it will be null
     */
    private fun callEvent(event: String, payload: Event? = null) {
        try {
            events[event]?.executeVoid(payload)
        } catch (throwable: Throwable) {
            if (inGame) {
                chat(
                    regular("["),
                    warning(script.file.name),
                    regular("] "),
                    markAsError(script.scriptName),
                    regular("::"),
                    markAsError(name),
                    regular("::"),
                    markAsError(event),
                    regular(" threw ["),
                    highlight(throwable.javaClass.simpleName),
                    regular("]: "),
                    variable(throwable.message ?: ""),
                    metadata = MessageMetadata(prefix = false)
                )

            }

            logger.error("${script.scriptName}::$name -> Event Function $event threw an error", throwable)

            // Disable the module if an error occurs
            enabled = false
        }
    }

    /**
     * Register new event hook
     */
    private fun hookHandler(eventName: String) {
        // Get event case-insensitive
        val clazz = EVENT_NAME_TO_CLASS[eventName] ?: return

        EventManager.registerEventHook(
            clazz,
            newEventHook { callEvent(eventName, it) }
        )
    }
}
