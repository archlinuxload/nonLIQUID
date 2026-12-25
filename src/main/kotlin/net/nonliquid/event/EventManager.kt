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
package net.nonliquid.event

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import net.nonliquid.event.events.AccountManagerAdditionResultEvent
import net.nonliquid.event.events.AccountManagerLoginResultEvent
import net.nonliquid.event.events.AccountManagerMessageEvent
import net.nonliquid.event.events.AccountManagerRemovalResultEvent
import net.nonliquid.event.events.AllowAutoJumpEvent
import net.nonliquid.event.events.AttackEntityEvent
import net.nonliquid.event.events.BedStateChangeEvent
import net.nonliquid.event.events.BlinkPacketEvent
import net.nonliquid.event.events.BlockAttackEvent
import net.nonliquid.event.events.BlockBreakingProgressEvent
import net.nonliquid.event.events.BlockChangeEvent
import net.nonliquid.event.events.BlockCountChangeEvent
import net.nonliquid.event.events.BlockShapeEvent
import net.nonliquid.event.events.BlockSlipperinessMultiplierEvent
import net.nonliquid.event.events.BlockVelocityMultiplierEvent
import net.nonliquid.event.events.BrowserReadyEvent
import net.nonliquid.event.events.BrowserUrlChangeEvent
import net.nonliquid.event.events.CancelBlockBreakingEvent
import net.nonliquid.event.events.ChatReceiveEvent
import net.nonliquid.event.events.ChatSendEvent
import net.nonliquid.event.events.ChunkDeltaUpdateEvent
import net.nonliquid.event.events.ChunkLoadEvent
import net.nonliquid.event.events.ChunkUnloadEvent
import net.nonliquid.event.events.ClickGuiScaleChangeEvent
import net.nonliquid.event.events.ClickGuiValueChangeEvent
import net.nonliquid.event.events.ClientChatErrorEvent
import net.nonliquid.event.events.ClientChatJwtTokenEvent
import net.nonliquid.event.events.ClientChatMessageEvent
import net.nonliquid.event.events.ClientChatStateChange
import net.nonliquid.event.events.ClientLanguageChangedEvent
import net.nonliquid.event.events.ClientPlayerDataEvent
import net.nonliquid.event.events.ClientPlayerEffectEvent
import net.nonliquid.event.events.ClientPlayerInventoryEvent
import net.nonliquid.event.events.ClientShutdownEvent
import net.nonliquid.event.events.ClientStartEvent
import net.nonliquid.event.events.ComponentsUpdateEvent
import net.nonliquid.event.events.DeathEvent
import net.nonliquid.event.events.DisconnectEvent
import net.nonliquid.event.events.DrawOutlinesEvent
import net.nonliquid.event.events.EntityEquipmentChangeEvent
import net.nonliquid.event.events.EntityHealthUpdateEvent
import net.nonliquid.event.events.EntityMarginEvent
import net.nonliquid.event.events.FluidPushEvent
import net.nonliquid.event.events.FpsChangeEvent
import net.nonliquid.event.events.FpsLimitEvent
import net.nonliquid.event.events.FramebufferResizeEvent
import net.nonliquid.event.events.GameModeChangeEvent
import net.nonliquid.event.events.GameRenderEvent
import net.nonliquid.event.events.GameRenderTaskQueueEvent
import net.nonliquid.event.events.GameTickEvent
import net.nonliquid.event.events.HealthUpdateEvent
import net.nonliquid.event.events.InputHandleEvent
import net.nonliquid.event.events.ItemLoreQueryEvent
import net.nonliquid.event.events.KeyEvent
import net.nonliquid.event.events.KeybindChangeEvent
import net.nonliquid.event.events.KeybindIsPressedEvent
import net.nonliquid.event.events.KeyboardCharEvent
import net.nonliquid.event.events.KeyboardKeyEvent
import net.nonliquid.event.events.ModuleActivationEvent
import net.nonliquid.event.events.ModuleToggleEvent
import net.nonliquid.event.events.MouseButtonEvent
import net.nonliquid.event.events.MouseCursorEvent
import net.nonliquid.event.events.MouseRotationEvent
import net.nonliquid.event.events.MouseScrollEvent
import net.nonliquid.event.events.MouseScrollInHotbarEvent
import net.nonliquid.event.events.MovementInputEvent
import net.nonliquid.event.events.NotificationEvent
import net.nonliquid.event.events.OverlayMessageEvent
import net.nonliquid.event.events.OverlayRenderEvent
import net.nonliquid.event.events.PacketEvent
import net.nonliquid.event.events.PerspectiveEvent
import net.nonliquid.event.events.PipelineEvent
import net.nonliquid.event.events.PlayerAfterJumpEvent
import net.nonliquid.event.events.PlayerFluidCollisionCheckEvent
import net.nonliquid.event.events.PlayerInteractItemEvent
import net.nonliquid.event.events.PlayerInteractedItemEvent
import net.nonliquid.event.events.PlayerJumpEvent
import net.nonliquid.event.events.PlayerMoveEvent
import net.nonliquid.event.events.PlayerMovementTickEvent
import net.nonliquid.event.events.PlayerNetworkMovementTickEvent
import net.nonliquid.event.events.PlayerPostTickEvent
import net.nonliquid.event.events.PlayerPushOutEvent
import net.nonliquid.event.events.PlayerSafeWalkEvent
import net.nonliquid.event.events.PlayerSneakMultiplier
import net.nonliquid.event.events.PlayerStepEvent
import net.nonliquid.event.events.PlayerStepSuccessEvent
import net.nonliquid.event.events.PlayerStrideEvent
import net.nonliquid.event.events.PlayerTickEvent
import net.nonliquid.event.events.PlayerUseMultiplier
import net.nonliquid.event.events.PlayerVelocityStrafe
import net.nonliquid.event.events.ProxyCheckResultEvent
import net.nonliquid.event.events.RefreshArrayListEvent
import net.nonliquid.event.events.ResourceReloadEvent
import net.nonliquid.event.events.RotationUpdateEvent
import net.nonliquid.event.events.ScaleFactorChangeEvent
import net.nonliquid.event.events.ScheduleInventoryActionEvent
import net.nonliquid.event.events.ScreenEvent
import net.nonliquid.event.events.ScreenRenderEvent
import net.nonliquid.event.events.SelectHotbarSlotSilentlyEvent
import net.nonliquid.event.events.ServerConnectEvent
import net.nonliquid.event.events.ServerPingedEvent
import net.nonliquid.event.events.SessionEvent
import net.nonliquid.event.events.SpaceSeperatedNamesChangeEvent
import net.nonliquid.event.events.SprintEvent
import net.nonliquid.event.events.TagEntityEvent
import net.nonliquid.event.events.TargetChangeEvent
import net.nonliquid.event.events.TickPacketProcessEvent
import net.nonliquid.event.events.TitleEvent
import net.nonliquid.event.events.UseCooldownEvent
import net.nonliquid.event.events.UserLoggedInEvent
import net.nonliquid.event.events.UserLoggedOutEvent
import net.nonliquid.event.events.ValueChangedEvent
import net.nonliquid.event.events.VirtualScreenEvent
import net.nonliquid.event.events.WindowResizeEvent
import net.nonliquid.event.events.WorldChangeEvent
import net.nonliquid.event.events.WorldEntityRemoveEvent
import net.nonliquid.event.events.WorldRenderEvent
import net.nonliquid.features.misc.HideAppearance.isDestructed
import net.nonliquid.utils.client.error.ErrorHandler
import net.nonliquid.utils.client.logger
import net.minecraft.ReportedException

/**
 * Contains all classes of events. Used to create lookup tables ahead of time
 */
@JvmField
internal val ALL_EVENT_CLASSES: Array<Class<out Event>> = arrayOf(
    GameTickEvent::class.java,
    GameRenderTaskQueueEvent::class.java,
    TickPacketProcessEvent::class.java,
    BlockChangeEvent::class.java,
    ChunkLoadEvent::class.java,
    ChunkDeltaUpdateEvent::class.java,
    ChunkUnloadEvent::class.java,
    DisconnectEvent::class.java,
    GameRenderEvent::class.java,
    WorldRenderEvent::class.java,
    OverlayRenderEvent::class.java,
    ScreenRenderEvent::class.java,
    WindowResizeEvent::class.java,
    FramebufferResizeEvent::class.java,
    MouseButtonEvent::class.java,
    MouseScrollEvent::class.java,
    MouseCursorEvent::class.java,
    KeyboardKeyEvent::class.java,
    KeyboardCharEvent::class.java,
    InputHandleEvent::class.java,
    MovementInputEvent::class.java,
    SprintEvent::class.java,
    KeyEvent::class.java,
    MouseRotationEvent::class.java,
    KeybindChangeEvent::class.java,
    KeybindIsPressedEvent::class.java,
    AttackEntityEvent::class.java,
    SessionEvent::class.java,
    ScreenEvent::class.java,
    ChatSendEvent::class.java,
    ChatReceiveEvent::class.java,
    UseCooldownEvent::class.java,
    BlockShapeEvent::class.java,
    BlockBreakingProgressEvent::class.java,
    BlockVelocityMultiplierEvent::class.java,
    BlockSlipperinessMultiplierEvent::class.java,
    EntityMarginEvent::class.java,
    EntityHealthUpdateEvent::class.java,
    HealthUpdateEvent::class.java,
    DeathEvent::class.java,
    PlayerTickEvent::class.java,
    PlayerPostTickEvent::class.java,
    PlayerMovementTickEvent::class.java,
    PlayerNetworkMovementTickEvent::class.java,
    PlayerPushOutEvent::class.java,
    PlayerMoveEvent::class.java,
    PlayerJumpEvent::class.java,
    PlayerAfterJumpEvent::class.java,
    PlayerUseMultiplier::class.java,
    PlayerInteractItemEvent::class.java,
    PlayerInteractedItemEvent::class.java,
    ClientPlayerInventoryEvent::class.java,
    PlayerVelocityStrafe::class.java,
    PlayerStrideEvent::class.java,
    PlayerSafeWalkEvent::class.java,
    CancelBlockBreakingEvent::class.java,
    PlayerStepEvent::class.java,
    PlayerStepSuccessEvent::class.java,
    FluidPushEvent::class.java,
    PipelineEvent::class.java,
    PacketEvent::class.java,
    ClientStartEvent::class.java,
    ClientShutdownEvent::class.java,
    ClientLanguageChangedEvent::class.java,
    ValueChangedEvent::class.java,
    ModuleActivationEvent::class.java,
    ModuleToggleEvent::class.java,
    NotificationEvent::class.java,
    ClientChatStateChange::class.java,
    ClientChatMessageEvent::class.java,
    ClientChatErrorEvent::class.java,
    ClientChatJwtTokenEvent::class.java,
    WorldChangeEvent::class.java,
    AccountManagerMessageEvent::class.java,
    AccountManagerAdditionResultEvent::class.java,
    AccountManagerRemovalResultEvent::class.java,
    AccountManagerLoginResultEvent::class.java,
    VirtualScreenEvent::class.java,
    FpsChangeEvent::class.java,
    FpsLimitEvent::class.java,
    ClientPlayerDataEvent::class.java,
    ClientPlayerEffectEvent::class.java,
    RotationUpdateEvent::class.java,
    RefreshArrayListEvent::class.java,
    BrowserReadyEvent::class.java,
    ServerConnectEvent::class.java,
    ServerPingedEvent::class.java,
    TargetChangeEvent::class.java,
    BlockCountChangeEvent::class.java,
    BedStateChangeEvent::class.java,
    GameModeChangeEvent::class.java,
    ComponentsUpdateEvent::class.java,
    ResourceReloadEvent::class.java,
    ProxyCheckResultEvent::class.java,
    ScaleFactorChangeEvent::class.java,
    DrawOutlinesEvent::class.java,
    OverlayMessageEvent::class.java,
    ScheduleInventoryActionEvent::class.java,
    SelectHotbarSlotSilentlyEvent::class.java,
    SpaceSeperatedNamesChangeEvent::class.java,
    ClickGuiScaleChangeEvent::class.java,
    BrowserUrlChangeEvent::class.java,
    TagEntityEvent::class.java,
    MouseScrollInHotbarEvent::class.java,
    PlayerFluidCollisionCheckEvent::class.java,
    PlayerSneakMultiplier::class.java,
    PerspectiveEvent::class.java,
    ItemLoreQueryEvent::class.java,
    EntityEquipmentChangeEvent::class.java,
    ClickGuiValueChangeEvent::class.java,
    BlockAttackEvent::class.java,
    BlinkPacketEvent::class.java,
    AllowAutoJumpEvent::class.java,
    WorldEntityRemoveEvent::class.java,
    TitleEvent.Title::class.java,
    TitleEvent.Subtitle::class.java,
    TitleEvent.Fade::class.java,
    TitleEvent.Clear::class.java,
    UserLoggedInEvent::class.java,
    UserLoggedOutEvent::class.java,
)

inline fun <reified E : Event> eventFlow(): SharedFlow<E> =
    EventManager.eventFlow(E::class.java)

/**
 * A modern and fast event handler using lambda handlers
 */
object EventManager {

    private val registry: Map<Class<out Event>, EventHookRegistry<in Event>> =
        ALL_EVENT_CLASSES.associateWithTo(
            Reference2ObjectOpenHashMap(ALL_EVENT_CLASSES.size)
        ) { EventHookRegistry() }

    private val flows: Map<Class<out Event>, MutableSharedFlow<Event>> =
        ALL_EVENT_CLASSES.associateWithTo(
            Reference2ObjectOpenHashMap(ALL_EVENT_CLASSES.size)
        ) { MutableSharedFlow(replay = 0, extraBufferCapacity = 0) }

    /**
     * Used by handler methods
     */
    fun <T : Event> registerEventHook(eventClass: Class<out Event>, eventHook: EventHook<T>): EventHook<T> {
        val handlers = registry[eventClass]
            ?: error("The event '${eventClass.name}' is not registered in Events.kt::ALL_EVENT_CLASSES.")

        @Suppress("UNCHECKED_CAST")
        val hook = eventHook as EventHook<in Event>

        handlers.addIfAbsent(hook)

        return eventHook
    }

    /**
     * Unregisters a handler.
     */
    fun <T : Event> unregisterEventHook(eventClass: Class<out Event>, eventHook: EventHook<T>) {
        @Suppress("UNCHECKED_CAST")
        registry[eventClass]?.remove(eventHook as EventHook<in Event>)
    }

    fun unregisterEventHandler(eventListener: EventListener) {
        registry.values.forEach {
            it.remove(eventListener)
        }
    }

    fun unregisterAll() {
        registry.values.forEach {
            it.clear()
        }
    }

    /**
     * Call event to listeners
     *
     * @param event to call
     */
    fun <T : Event> callEvent(event: T): T {
        if (isDestructed) {
            return event
        }

        val eventType = event.javaClass
        val target = registry[eventType] ?: return event

        event.isCompleted = false
        for (eventHook in target) {
            if (!eventHook.handlerClass.running) {
                continue
            }

            try {
                eventHook.handler.accept(event)
            } catch (e: ReportedException) {
                ErrorHandler.fatal(
                    error = e,
                    needToReport = true,
                    additionalMessage = "Event (${eventType.simpleName}) handler of ${eventHook.handlerClass}"
                )
            } catch (e: Throwable) {
                logger.error(
                    "Exception while executing event handler of {}, event={}",
                    eventHook.handlerClass.javaClass.simpleName,
                    event,
                    e,
                )
            }
        }
        event.isCompleted = true

        @Suppress("UNCHECKED_CAST")
        (flows[event.javaClass] as MutableSharedFlow<T>).tryEmit(event)

        return event
    }

    /**
     * Gets a [SharedFlow] for the given event class.
     * The flow receives the event instances after all [EventHook]s are executed.
     * So the [Event.isCompleted] will be true when the event is emitted.
     */
    fun <T : Event> eventFlow(eventClass: Class<T>): SharedFlow<T> {
        @Suppress("UNCHECKED_CAST")
        return flows[eventClass] as SharedFlow<T>
    }
}
