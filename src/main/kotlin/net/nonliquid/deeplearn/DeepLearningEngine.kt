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
package net.nonliquid.deeplearn

import ai.djl.engine.Engine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.nonliquid.api.core.ioScope
import net.nonliquid.NonLiquid.CLIENT_NAME
import net.nonliquid.config.ConfigSystem.rootFolder
import net.nonliquid.integration.task.type.Task
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.util.Locale

object DeepLearningEngine {

    private val logger: Logger = LogManager.getLogger("$CLIENT_NAME/AI")

    var isInitialized = false
        private set

    private val deepLearningFolder = rootFolder.resolve("deeplearning").apply {
        mkdirs()
    }

    val djlCacheFolder = deepLearningFolder.resolve("djl").apply {
        mkdirs()
    }

    val enginesCacheFolder = deepLearningFolder.resolve("engines").apply {
        mkdirs()
    }

    val modelsFolder = deepLearningFolder.resolve("models").apply {
        mkdirs()
    }

    init {
        System.setProperty("DJL_CACHE_DIR", djlCacheFolder.absolutePath)
        System.setProperty("ENGINE_CACHE_DIR", enginesCacheFolder.absolutePath)

        // Disable tracking of DJL
        System.setProperty("OPT_OUT_TRACKING", "true")

        // Set the default engine to PyTorch
        System.setProperty("DJL_DEFAULT_ENGINE", "PyTorch")
        // Enforce CPU pytorch flavor (CUDA often conflicts with NVIDIA CUDA and is too large for our use case)
        System.setProperty("PYTORCH_FLAVOR", "cpu")

        ModelManager
    }

    @JvmStatic
    var task: Task? = null

    private var initJob: Job? = null

    /**
     * Boots DJL/PyTorch only when an AI feature (e.g. AI angle smoothing or the models command)
     * is actually used, keeping startup free of native library loading and engine downloads.
     */
    fun initOnDemand() {
        if (isInitialized || initJob?.isActive == true) return

        initJob = ioScope.launch {
            runCatching {
                init(null)
                ModelManager.load()
            }.onFailure { exception ->
                logger.info("Failed to initialize deep learning.", exception)
            }
        }
    }

    /**
     * DJL will automatically download engine libraries, as soon we call [Engine.getInstance()],
     * for the platform we are running on.
     *
     * This should be done here,
     * as we want to make sure that the libraries are downloaded
     * before we try to load any models.
     */
    suspend fun init(task: Task? = null) {
        this.task = task

        logger.info("Initializing engine...")
        val engine = withContext(Dispatchers.IO) {
            Engine.getInstance()
        }
        val name = engine.engineName
        val version = engine.version
        val deviceType = engine.defaultDevice().deviceType.uppercase(Locale.ENGLISH)
        logger.info("Using deep learning engine $name $version on $deviceType.")

        isInitialized = true
        this.task = null
    }

}
