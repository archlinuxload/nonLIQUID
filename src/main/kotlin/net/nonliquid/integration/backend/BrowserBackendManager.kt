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
package net.nonliquid.integration.backend

import com.mojang.blaze3d.systems.RenderSystem
import net.nonliquid.NonLiquid.CLIENT_NAME
import net.nonliquid.event.EventListener
import net.nonliquid.event.EventManager
import net.nonliquid.event.events.BrowserReadyEvent
import net.nonliquid.event.events.GameRenderEvent
import net.nonliquid.event.handler
import net.nonliquid.integration.backend.backends.cef.CefBrowserBackend
import net.nonliquid.integration.backend.backends.external.ExternalSystemBrowserBackend
import net.nonliquid.integration.backend.browser.GlobalBrowserSettings
import net.nonliquid.integration.interop.persistant.PersistentLocalStorage
import net.nonliquid.integration.task.TaskManager
import net.nonliquid.utils.client.env
import net.nonliquid.utils.client.mc
import net.nonliquid.utils.kotlin.EventPriorityConvention.FIRST_PRIORITY
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object BrowserBackendManager : EventListener {

    private val logger: Logger = LogManager.getLogger("$CLIENT_NAME/BrowserBackendManager")

    val isInitialized: Boolean
        get() = backend?.isInitialized ?: false
    var backend: BrowserBackend? = null

    var isSkipping = env("LB_BROWSER_SKIP", "net.nonliquid.browser.skip")?.toBoolean()
        ?: false
    val backendName = env("LB_BROWSER_BACKEND", "net.nonliquid.browser.backend") ?: "cef"
    val disableAcceleration = env("LB_BROWSER_DISABLE_ACCELERATION",
        "net.nonliquid.browser.disableAcceleration")?.toBoolean() ?: false

    fun init() {
        PersistentLocalStorage
    }

    /**
     * Makes the browser dependencies available and initializes the browser
     * when the dependencies are available.
     */
    fun makeDependenciesAvailable(taskManager: TaskManager) {
        if (isSkipping) {
            logger.warn("Environment variable 'LB_BROWSER_SKIP' is set to 'true'.")
            return
        }

        val browserBackend = when (backendName) {
            "none" -> {
                logger.warn("Environment variable 'LB_BROWSER_BACKEND' is set to 'none'.")
                isSkipping = true
                return
            }
            "cef" -> CefBrowserBackend()
            "external" -> ExternalSystemBrowserBackend()
            else -> error("Unknown browser backend: $backendName")
        }
        this.backend = browserBackend
        browserBackend.makeDependenciesAvailable(taskManager, ::start)
    }

    /**
     * Initializes the browser.
     */
    fun start() {
        // Ensure that the browser is available
        logger.info("Initializing browser...")

        // Ensure that the browser is started on the render thread
        RenderSystem.assertOnRenderThread()

        val browserBackend = backend ?: return
        browserBackend.start()

        if (disableAcceleration) {
            logger.warn("Environment variable 'LB_BROWSER_DISABLE_ACCELERATION' is set to 'true'.")
        }
        GlobalBrowserSettings
        EventManager.callEvent(BrowserReadyEvent)
        logger.info("Successfully initialized browser.")
    }

    /**
     * Shuts down the browser.
     */
    fun stop() = runCatching {
        backend?.stop()
    }.onFailure {
        logger.error("Failed to shutdown browser.", it)
    }.onSuccess {
        logger.info("Successfully shutdown browser.")
    }

    /**
     * Causes an update of every browser by re-setting their viewport.
     */
    fun forceUpdate() = mc.execute {
        val browserBackend = backend ?: return@execute

        for (browser in browserBackend.browsers) {
            try {
                browser.viewport = browser.viewport
            } catch (e: Exception) {
                logger.error("Failed to update tab of '${browser.url}'", e)
            }
        }
    }

    @Suppress("unused")
    private val gameRenderHandler = handler<GameRenderEvent>(priority = FIRST_PRIORITY) {
        val browserBackend = backend ?: return@handler
        if (!browserBackend.isInitialized) {
            return@handler
        }

        browserBackend.update()
    }

}
