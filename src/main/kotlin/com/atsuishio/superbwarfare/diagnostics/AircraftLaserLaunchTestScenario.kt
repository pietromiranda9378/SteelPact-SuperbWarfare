package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameType
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.level.storage.LevelResource
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.registries.ForgeRegistries
import java.nio.file.Files
import java.util.UUID
import kotlin.math.min

@Mod.EventBusSubscriber(modid = com.atsuishio.superbwarfare.Mod.MODID)
object AircraftLaserLaunchTestScenario {
    private val cases = listOf(
        Case("berts_vehicle_pack:su_25", "berts_vehicle_pack:kh29l", "pylon_1"),
        Case("berts_vehicle_pack:su_25", "berts_vehicle_pack:kh25l", "pylon_1"),
        Case("berts_vehicle_pack:fa_18e", "berts_vehicle_pack:fa18e/agm65", "outer")
    )

    private val identity: UUID = UUID.nameUUIDFromBytes("OfflinePlayer:BvpDiagnostics".toByteArray(Charsets.UTF_8))
    private var active: Run? = null

    private fun allowed(player: ServerPlayer): Boolean {
        val server = player.server
        return DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios") &&
            server.isDedicatedServer &&
            !server.usesAuthentication() &&
            server.localIp == "127.0.0.1" &&
            server.port == 25579 &&
            server.playerCount == 1 &&
            player.gameProfile.name == "BvpDiagnostics" &&
            player.uuid == identity &&
            player.abilities.instabuild &&
            !player.isSpectator &&
            player.level().dimension() == Level.OVERWORLD &&
            Files.isRegularFile(server.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"))
    }

    @SubscribeEvent
    fun register(event: RegisterCommandsEvent) {
        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return
        event.dispatcher.register(
            Commands.literal("sbw_aircraft_laser_launch_test")
                .requires { it.hasPermission(2) }
                .executes { startRun(it, trajectory = false, kh29Only = false) }
                .then(Commands.literal("trajectory").executes { startRun(it, trajectory = true, kh29Only = false) })
                .then(Commands.literal("trajectory_kh29ml").executes { startRun(it, trajectory = true, kh29Only = true) })
        )
        event.dispatcher.register(
            Commands.literal("sbw_aircraft_laser_launch_cancel")
                .requires { it.hasPermission(2) }
                .executes { context ->
                    val run = active ?: return@executes 0
                    if (run.player != context.source.playerOrException) return@executes 0
                    run.finish("CANCELLED")
                    active = null
                    1
                }
        )
    }

    private fun startRun(context: CommandContext<CommandSourceStack>, trajectory: Boolean, kh29Only: Boolean): Int {
        val player = context.source.playerOrException
        if (!allowed(player) || active != null || EliteDiagnostics.isServerEnabled()) return 0
        val run = Run(player, trajectory = trajectory, kh29Only = kh29Only)
        active = run
        return try {
            run.prepare()
            1
        } catch (e: Exception) {
            run.finish("PREPARE_FAILED: ${e.message}")
            active = null
            0
        }
    }

    @SubscribeEvent
    fun tick(event: TickEvent.ServerTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val run = active ?: return
        try {
            if (run.tick()) {
                run.finish(null)
                active = null
            }
        } catch (e: Exception) {
            active?.finish("FAILED: ${e.message}")
            active = null
        }
    }

    @SubscribeEvent
    fun stopping(@Suppress("unused") event: ServerStoppingEvent) {
        active?.finish("SERVER_STOPPING")
        active = null
    }

    private data class Case(val aircraft: String, val store: String, val mount: String)

    private class Run(
        val player: ServerPlayer,
        private val trajectory: Boolean = false,
        kh29Only: Boolean = false
    ) {
        private val runCases = when {
            kh29Only -> cases.take(1)
            trajectory -> cases.take(2)
            else -> cases
        }
        private val level: ServerLevel = player.serverLevel()
        private val oldPosition: Vec3 = player.position()
        private val oldYaw: Float = player.yRot
        private val oldPitch: Float = player.xRot
        private val oldVehicle: Entity? = player.vehicle
        private val oldGameType: GameType = player.gameMode.gameModeForPlayer
        private val oldInstabuild: Boolean = player.abilities.instabuild
        private val oldFlying: Boolean = player.abilities.flying
        private val oldPresets: CompoundTag = player.persistentData.getCompound("BvpAircraftPresets").copy()
        private val output = JsonArray()
        private var index = 0
        private var age = 0
        private var aircraft: VehicleEntity? = null
        private var missile: WireGuideMissileEntity? = null
        private var row: JsonObject? = null
        private var finished = false
        private var paintedPoint: Vec3? = null
        private var previousMissilePoint: Vec3? = null
        private var closestApproach = Double.POSITIVE_INFINITY
        private var setupDelay = 5
        private val stash = mutableListOf<Pair<Int, ItemStack>>()
        private var caseAmmo: Item? = null

        fun prepare() {
            level.getChunk(273, 466)
            player.teleportTo(level, 4380.5, 260.0, 7460.5, 0.0f, 0.0f)
            player.setGameMode(GameType.SURVIVAL)
            player.abilities.instabuild = false
            player.abilities.flying = false
            player.onUpdateAbilities()
            check(!player.isCreative) { "Ammunition consumption requires non-creative admission" }
        }

        private fun ammoCount(vehicle: VehicleEntity, item: Item): Int =
            (0 until vehicle.inventory.slots).sumOf { slot ->
                vehicle.inventory.getStackInSlot(slot).takeIf { it.`is`(item) }?.count ?: 0
            }

        private fun pilotCount(item: Item): Int =
            (0 until player.inventory.containerSize).sumOf { slot ->
                player.inventory.getItem(slot).takeIf { it.`is`(item) }?.count ?: 0
            }

        private fun supplyPilot(item: Item, count: Int) {
            caseAmmo = item
            for (slot in 0 until player.inventory.containerSize) {
                val stack = player.inventory.getItem(slot)
                if (stack.`is`(item) || stack.`is`(ModItems.CREATIVE_AMMO_BOX.get())) {
                    stash.add(slot to stack.copy())
                    player.inventory.setItem(slot, ItemStack.EMPTY)
                }
            }
            check(player.inventory.add(ItemStack(item, count)) && pilotCount(item) == count) {
                "Pilot inventory rejected authored ammunition"
            }
        }

        private fun restorePilot() {
            caseAmmo?.let { item ->
                for (slot in 0 until player.inventory.containerSize) {
                    if (player.inventory.getItem(slot).`is`(item)) {
                        player.inventory.setItem(slot, ItemStack.EMPTY)
                    }
                }
            }
            caseAmmo = null
            for ((slot, stack) in stash) {
                if (player.inventory.getItem(slot).isEmpty) {
                    player.inventory.setItem(slot, stack)
                } else {
                    player.inventory.placeItemBackInInventory(stack)
                }
            }
            stash.clear()
        }

        private fun begin() {
            if (index >= runCases.size) return
            val testCase = runCases[index]
            age = 0
            paintedPoint = null
            previousMissilePoint = null
            closestApproach = Double.POSITIVE_INFINITY
            val result = JsonObject().apply {
                addProperty("Aircraft", testCase.aircraft)
                addProperty("Store", testCase.store)
                addProperty("Mount", testCase.mount)
            }
            output.add(result)
            row = result

            try {
                val store = AircraftArmamentRegistry.stores[ResourceLocation(testCase.store)]
                    ?: throw IllegalArgumentException("Authored store unavailable")
                check(store.get("Category")?.asString == "LASER_GUIDED") { "Store is not laser guided" }
                val launchGunProfile = store.get("LaunchGunProfile")?.asString
                    ?: throw IllegalStateException("No authored launch gun")
                val projectileProfileId = ResourceLocation.tryParse(store.get("ProjectileProfile")?.asString ?: "")
                    ?: throw IllegalStateException("No authored projectile profile")

                result.addProperty("LaunchGunPresent", CustomData.GUN_DATA.containsKey(launchGunProfile))
                result.addProperty("ProjectileProfilePresent", ProjectileProfiles.resolve(projectileProfileId) != null)
                check(CustomData.GUN_DATA.containsKey(launchGunProfile) && ProjectileProfiles.resolve(projectileProfileId) != null) {
                    "Authored launch gun or projectile profile missing from candidate"
                }

                val entityType = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation(testCase.aircraft))
                    ?: throw IllegalStateException("Authored aircraft entity unavailable")
                val vehicle = entityType.create(level) as? VehicleEntity
                    ?: throw IllegalStateException("Aircraft entity cannot spawn")
                aircraft = vehicle
                vehicle.moveTo(4380.5, 260.0, 7460.5, 0.0f, 0.0f)
                vehicle.isNoGravity = true
                vehicle.addTag("sbw_aircraft_laser_launch_test")
                check(level.addFreshEntity(vehicle)) { "Aircraft insertion failed" }
                check(level.getEntity(vehicle.uuid) === vehicle) { "Fixture chunk is not entity-visible yet" }
                val definition = AircraftArmamentManager.definition(vehicle)
                    ?: throw IllegalStateException("Authored aircraft definition unavailable")
                check(player.startRiding(vehicle, true)) { "Pilot seat unavailable" }

                vehicle.deltaMovement = Vec3.ZERO
                vehicle.setOnGround(true)

                val ammoId = ResourceLocation.tryParse(store.get("AmmoItem")?.asString ?: "")
                    ?: throw IllegalStateException("No authored ammunition item")
                val ammoItem = ForgeRegistries.ITEMS.getValue(ammoId)
                    ?: throw IllegalStateException("Authored ammunition item unavailable")

                val pair = AircraftArmamentRegistry.mounts(definition)
                    .firstOrNull { it.get("Id").asString == testCase.mount }
                    ?: throw IllegalStateException("Authored hardpoint unavailable")
                val required = AircraftArmamentRegistry.mountCapacity(pair, store.get("Capacity")?.asInt ?: 1)
                supplyPilot(ammoItem, required)
                check(!InventoryTool.hasCreativeAmmoBoxForVehicle(vehicle)) { "Fresh aircraft carries a creative ammo box" }

                result.addProperty("AmmoRequired", required)
                result.addProperty("AmmoBefore", pilotCount(ammoItem))

                AircraftArmamentManager.diagnosticRequest(player, vehicle, "OPEN", JsonObject())
                val apply = JsonObject().apply {
                    addProperty("Revision", AircraftArmamentManager.snapshot(vehicle).get("Revision").asLong)
                    add("Selections", JsonObject().apply { addProperty(testCase.mount, testCase.store) })
                    add("Counts", JsonObject().apply { addProperty(testCase.mount, 1) })
                }
                AircraftArmamentManager.diagnosticRequest(player, vehicle, "APPLY", apply)

                val applied = AircraftArmamentManager.snapshot(vehicle)
                    .getAsJsonObject("Selections")
                    ?.get(testCase.mount)
                    ?.asString == testCase.store
                result.addProperty("LoadoutApplied", applied)
                result.addProperty("AmmoAfterFit", pilotCount(ammoItem))
                result.addProperty("AmmoCharged", pilotCount(ammoItem) == 0 && ammoCount(vehicle, ammoItem) == 0)
                check(applied) { "Real authored APPLY did not equip the store" }

                val slotName = "AircraftStore:${testCase.mount}"
                val slotIndex = vehicle.getWeaponIds(0).indexOf(slotName)
                check(slotIndex >= 0) { "Store command slot unavailable" }
                vehicle.setWeaponIndex(0, slotIndex)
                check(vehicle.getGunName(0) == slotName) { "Store command slot not selected" }

                vehicle.setPos(vehicle.x, vehicle.y + 60.0, vehicle.z)
                vehicle.setOnGround(false)
                if (trajectory) {
                    vehicle.deltaMovement = Vec3(2.5, 0.0, 0.0)
                }

                val designation = AircraftDesignationData.get(level).get(vehicle.uuid)
                result.addProperty("NoDesignationAtLaunch", designation?.position == null)

                val fire = JsonObject().apply { addProperty("Pair", testCase.mount) }
                AircraftArmamentManager.diagnosticRequest(player, vehicle, "FIRE", fire)
                val fired = AircraftArmamentManager.snapshot(vehicle)
                    .getAsJsonObject("Fired")
                    ?.get(testCase.mount)
                    ?.asInt ?: 0
                result.addProperty("FiredAfter", fired)
                result.addProperty("AmmoAfterShot", pilotCount(ammoItem))

                val spawnedMissile = level.allEntities
                    .filterIsInstance<WireGuideMissileEntity>()
                    .firstOrNull {
                        it.persistentData.hasUUID("BvpLaserAircraft") &&
                            it.persistentData.getUUID("BvpLaserAircraft") == vehicle.uuid
                    }
                missile = spawnedMissile
                result.addProperty("MissileSpawned", spawnedMissile != null)
                result.addProperty("ProfileMatched", spawnedMissile != null && ProjectileProfiles.profileId(spawnedMissile) == projectileProfileId)
                result.addProperty("ShotAccepted", fired == 1 && pilotCount(ammoItem) == 0 && ammoCount(vehicle, ammoItem) == 0)
            } catch (e: Exception) {
                result.addProperty("Error", e.message ?: e.javaClass.simpleName)
            }
        }

        fun tick(): Boolean {
            if (index >= runCases.size) return true
            if (setupDelay > 0) {
                setupDelay--
                if (setupDelay == 0) begin()
                return false
            }
            val result = row ?: return true
            age++
            if (trajectory) {
                val vehicle = aircraft
                val currentMissile = missile
                if (age == 5 && vehicle != null && currentMissile != null) {
                    val point = Vec3(4380.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 4380, 8060).toDouble(), 8060.5)
                    paintedPoint = point
                    AircraftDesignationData.get(level).put(vehicle.uuid, point)
                    val tag = CompoundTag()
                    currentMissile.addAdditionalSaveData(tag)
                    result.addProperty("InheritedSidewaysSpeed", tag.getDouble("GuidedPropulsionInheritedX"))
                }
                if (currentMissile != null) {
                    val pos = currentMissile.position()
                    val prev = previousMissilePoint ?: pos
                    val target = paintedPoint
                    if (target != null) {
                        val segment = pos.subtract(prev)
                        val t = if (segment.lengthSqr() > 1.0e-12) {
                            (target.subtract(prev).dot(segment) / segment.lengthSqr()).coerceIn(0.0, 1.0)
                        } else {
                            0.0
                        }
                        closestApproach = min(closestApproach, prev.add(segment.scale(t)).distanceTo(target))
                    }
                    previousMissilePoint = pos
                }
            }

            if (age == 2 || age == 5) {
                val alive = missile?.let { level.getEntity(it.uuid)?.isAlive == true } ?: false
                result.addProperty(if (age == 2) "AliveAfterTwoTicks" else "AliveAfterFiveTicks", alive)
            }

            if (age < if (trajectory) 260 else 5) return false

            val checks = listOf(
                "LoadoutApplied",
                "AmmoCharged",
                "NoDesignationAtLaunch",
                "MissileSpawned",
                "ProfileMatched",
                "ShotAccepted",
                "AliveAfterTwoTicks",
                "AliveAfterFiveTicks"
            )
            var passed = checks.all { result.get(it)?.asBoolean == true }
            result.addProperty("Pass", passed)
            if (trajectory) {
                result.addProperty("ClosestApproachBlocks", if (closestApproach.isFinite()) closestApproach else -1)
                passed = passed && closestApproach < 2.5 && (result.get("InheritedSidewaysSpeed")?.asDouble ?: 0.0) > 2.0
                result.addProperty("Pass", passed)
            }

            cleanupCase()
            index++
            if (index < runCases.size) {
                setupDelay = 5
            }
            return index >= runCases.size
        }

        private fun cleanupCase() {
            restorePilot()
            if (player.vehicle === aircraft) {
                player.stopRiding()
            }
            missile?.discard()
            aircraft?.discard()
            missile = null
            aircraft = null
        }

        fun finish(reason: String?) {
            if (finished) return
            finished = true
            try {
                cleanupCase()
                player.persistentData.put("BvpAircraftPresets", oldPresets)
                player.teleportTo(level, oldPosition.x, oldPosition.y, oldPosition.z, oldYaw, oldPitch)
                oldVehicle?.takeIf { it.isAlive }?.let { player.startRiding(it, true) }
                player.setGameMode(oldGameType)
                player.abilities.instabuild = oldInstabuild
                player.abilities.flying = oldFlying
                player.onUpdateAbilities()
            } finally {
                val allPassed = reason == null &&
                    output.size() == runCases.size &&
                    output.all { it.asJsonObject.get("Pass")?.asBoolean == true }
                val report = JsonObject().apply {
                    addProperty("Status", if (allPassed) "PASS" else "FAIL")
                    if (reason != null) addProperty("Reason", reason)
                    add("Cases", output)
                }
                Files.writeString(
                    player.server.getWorldPath(LevelResource.ROOT).resolve("sbw-aircraft-laser-launch-acceptance.json"),
                    GsonBuilder().setPrettyPrinting().create().toJson(report)
                )
                player.sendSystemMessage(Component.literal("Aircraft laser launch: ${report.get("Status").asString}"))
            }
        }
    }
}
