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

package net.nonliquid.features.module.modules.combat

import net.nonliquid.config.types.list.Tagged
import net.nonliquid.event.computedOn
import net.nonliquid.event.events.GameTickEvent
import net.nonliquid.event.events.RotationUpdateEvent
import net.nonliquid.event.handler
import net.nonliquid.event.tickConditional
import net.nonliquid.event.tickHandler
import net.nonliquid.event.waitTicks
import net.nonliquid.features.module.ClientModule
import net.nonliquid.features.module.ModuleCategories
import net.nonliquid.features.module.modules.combat.killaura.KillAuraRequirements
import net.nonliquid.features.module.modules.movement.ModuleFreeze
import net.nonliquid.features.module.modules.player.ModuleBlink
import net.nonliquid.features.module.modules.render.ModuleDebug.debugParameter
import net.nonliquid.features.module.modules.world.scaffold.ModuleScaffold
import net.nonliquid.utils.aiming.RotationManager
import net.nonliquid.utils.aiming.RotationsValueGroup
import net.nonliquid.utils.aiming.data.Rotation
import net.nonliquid.utils.aiming.point.PointTracker
import net.nonliquid.utils.aiming.projectiles.SituationalProjectileAngleCalculator
import net.nonliquid.utils.block.SwingMode
import net.nonliquid.utils.client.SilentHotbar
import net.nonliquid.utils.client.releaseUsingItemInTickLoop
import net.nonliquid.utils.collection.itemSortedSetOf
import net.nonliquid.utils.combat.TargetPriority
import net.nonliquid.utils.combat.TargetTracker
import net.nonliquid.utils.entity.getActualHealth
import net.nonliquid.utils.inventory.HotbarItemSlot
import net.nonliquid.utils.inventory.InventoryManager
import net.nonliquid.utils.inventory.Slots
import net.nonliquid.utils.inventory.useHotbarSlotOrOffhand
import net.nonliquid.utils.item.isConsumable
import net.nonliquid.utils.kotlin.EventPriorityConvention.FIRST_PRIORITY
import net.nonliquid.utils.kotlin.Priority
import net.nonliquid.utils.kotlin.random
import net.nonliquid.utils.math.sq
import net.nonliquid.utils.render.TargetRenderer
import net.nonliquid.utils.render.trajectory.TrajectoryInfo
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.Items
import net.minecraft.world.phys.Vec3
import java.util.function.BooleanSupplier
import java.util.function.Function

/**
 * Auto use fishing rod for combat.
 */
object ModuleAutoRod : ClientModule("AutoRod", ModuleCategories.COMBAT) {

    private val gravityType by enumChoice("GravityType", GravityType.LINEAR)
    private val range by floatRange("Range", 3.5f..5f, 2f..10f)
    private val scanExtraRange by floatRange("ScanExtraRange", 0.0f..0.0f, 0.0f..5.0f).onChanged { range ->
        currentScanExtraRange = range.random()
    }
    private var currentScanExtraRange: Float = scanExtraRange.random()

    // Requirements
    private val maxEnemiesNearby by int("MaxEnemiesNearby", 1, 0..10) // 0 = no limit
    private val minHealth by float("MinHealth", 10f, 1f..20f)
    private val minTargetHealth by float("MinTargetHealth", 4f, 1f..20f)
    private val requires by multiEnumChoice<KillAuraRequirements>("Requires")
    private val ignores by multiEnumChoice<Ignore>("Ignore")
    private val holdingItemsForIgnore by items(
        "HoldingItemsForIgnore",
        itemSortedSetOf(Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.FIRE_CHARGE, Items.ENDER_PEARL)
    )
    private val targetTracker = tree(TargetTracker(TargetPriority.DISTANCE))
    private val pointTracker = tree(PointTracker(this))

    private val rotations = tree(RotationsValueGroup(this))
    private val aimOffThreshold by float("AimOffThreshold", 5f, 2f..10f)

    private val swingMode by enumChoice("SwingMode", SwingMode.DO_NOT_HIDE)

    init {
        tree(TargetRenderer(this, targetTracker))
    }

    private val hitTimeout by int("HitTimeout", 30, 5..200, "ticks")
    private val pullOnOutOfRange by boolean("PullOnOutOfRange", true)
    private val slotResetDelay by intRange("SlotResetDelay", 0..0, 0..20, "ticks")
    private val cooldown by intRange("Cooldown", 4..8, 1..50, "ticks")

    private val requirementsMet
        get() = requires.all { it.asBoolean }
            && !ignores.any { it.asBoolean }
            && player.health > minHealth
            && availableRodSlot != null
            && player.mainHandItem.item !in holdingItemsForIgnore
            && !ModuleBlink.running
            && !ModuleScaffold.running
            && !ModuleFreeze.running
            && maxEnemiesNearby == 0 || targetTracker.countTargets() <= maxEnemiesNearby

    private var fishingBobberEntity by computedOn<GameTickEvent, FishingHook?>(
        priority = FIRST_PRIORITY,
        initialValue = null,
    ) { _, _ ->
        world.entitiesForRendering().firstOrNull { entity ->
            entity is FishingHook && entity.playerOwner === player
        } as FishingHook?
    }

    private var availableRodSlot by computedOn<GameTickEvent, HotbarItemSlot?>(
        priority = FIRST_PRIORITY,
        initialValue = null,
    ) { _, old ->
        old?.takeIf {
            it.isSelected && it.itemStack.`is`(Items.FISHING_ROD)
        } ?: Slots.OffhandWithHotbar.findSlot(Items.FISHING_ROD)
    }

    @Suppress("unused")
    private val rotationUpdateHandler = handler<RotationUpdateEvent> {
        if (!requirementsMet) {
            targetTracker.reset()
            return@handler
        }

        val maxRangeSq = (range.endInclusive + currentScanExtraRange).sq()
        val minRangeSq = range.start.sq()

        val target = targetTracker.selectFirst { enemy ->
            player.distanceToSqr(enemy) in minRangeSq..maxRangeSq && player.hasLineOfSight(enemy)
                && enemy.getActualHealth() > minTargetHealth
        } ?: return@handler

        val rotation = gravityType.apply(target) ?: return@handler
        RotationManager.setRotationTarget(
            rotations.toRotationTarget(rotation, considerInventory = false),
            Priority.IMPORTANT_FOR_USAGE_1,
            this
        )
    }

    @Suppress("unused")
    private val handleAutoRod = tickHandler {
        debugParameter("fishingBobberEntity.hookedEntity") { fishingBobberEntity?.hookedIn }

        if (!requirementsMet) {
            return@tickHandler
        }

        val slot = availableRodSlot ?: return@tickHandler

        val target = targetTracker.target ?: return@tickHandler

        val rotation = gravityType.apply(target) ?: return@tickHandler
        val rotationDifference = RotationManager.serverRotation.angleTo(rotation)
        if (rotationDifference > aimOffThreshold) return@tickHandler

        // If the player used rod manually, skip use
        if (fishingBobberEntity == null) {
            // 1. select rod
            // 2. push
            if (!useHotbarSlotOrOffhand(
                    slot,
                    // The player should hold the rod util pulling
                    ticksUntilReset = slotResetDelay.last + hitTimeout,
                    swingMode = swingMode
                ).consumesAction()
            ) {
                // Action failed
                return@tickHandler
            }
            currentScanExtraRange = scanExtraRange.random()
        }

        val maxRangeSq = (range.endInclusive + currentScanExtraRange).sq()
        val minRangeSq = range.start.sq()

        // 3. timeout / hit entity / no movement / out of range
        tickConditional(hitTimeout) {
            fishingBobberEntity?.hookedIn != null ||
                fishingBobberEntity?.knownMovement == Vec3.ZERO ||
                pullOnOutOfRange && player.distanceToSqr(target) !in minRangeSq..maxRangeSq
        }

        // 4. pull
        // 5. reset slot (this ticksUntilReset will override prev action)
        useHotbarSlotOrOffhand(slot, slotResetDelay.random(), swingMode = swingMode)

        waitTicks(cooldown.random())
    }

    override fun onDisabled() {
        targetTracker.reset()
        fishingBobberEntity?.let {
            interaction.releaseUsingItemInTickLoop()
            fishingBobberEntity = null
        }
        availableRodSlot = null
        SilentHotbar.resetSlot(this)
    }

    private enum class GravityType(override val tag: String) : Tagged, Function<LivingEntity, Rotation?> {
        LINEAR("Linear"),
        PROJECTILE("Projectile");

        override fun apply(target: LivingEntity): Rotation? = when (this) {
            LINEAR -> {
                val eyes = player.eyePosition
                val point = pointTracker.findPoint(eyes, target, 1)
                Rotation.lookingAt(point.pos, eyes)
            }

            PROJECTILE -> {
                SituationalProjectileAngleCalculator.calculateAngleForEntity(
                    TrajectoryInfo.FISHING_ROD, target
                )
            }
        }
    }

    private enum class Ignore(override val tag: String) : Tagged, BooleanSupplier {
        OPEN_INVENTORY("OpenInventory"),
        USING_ITEM("UsingItem"),
        HOLDING_CONSUMABLE("HoldingConsumable");

        override fun getAsBoolean(): Boolean = when (this) {
            OPEN_INVENTORY -> InventoryManager.isInventoryOpen || mc.screen is AbstractContainerScreen<*>
            USING_ITEM -> player.isUsingItem
            HOLDING_CONSUMABLE -> player.mainHandItem.isConsumable || player.offhandItem.isConsumable
        }
    }

}
