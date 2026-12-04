package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombLauncher
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombTargeting
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData
import com.atsuishio.superbwarfare.api.aircraft.AircraftLaserLauncher
import com.atsuishio.superbwarfare.api.aircraft.AircraftMissileLauncher
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.api.diagnostics.VehicleHitObserver
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInputContext
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightTickResult
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.angleTo
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod as ForgeMod
import net.minecraftforge.registries.ForgeRegistries
import java.lang.management.ManagementFactory
import java.lang.management.ThreadMXBean
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.IdentityHashMap
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

@ForgeMod.EventBusSubscriber(modid = Mod.MODID)
object WarDiagnostics {
    private val blueGround = listOf(
        "m1a2_abrams_sep_v2",
        "m2_bradley",
        "gepard",
        "leopard_2a4",
        "lav25",
        "challenger_2",
        "cv9040_no_net",
        "marder_1a5",
        "leclerc_s1",
        "k2a1_black_panther",
        "m1_abrams_elite",
        "marder_1a2",
        "type_90",
        "m2_bradley",
        "gepard",
        "leopard_2a4",
        "lav25",
        "m1a2_abrams_sep_v2"
    )

    private val redGround = listOf(
        "t72b",
        "bmp2",
        "9k22_tunguska",
        "9p149_shturm",
        "t90a",
        "btr80a",
        "t80u_obr1985",
        "bmp3m_elite",
        "zsu23_4",
        "9p148",
        "ztz99a",
        "bmp2m",
        "zbd_09",
        "btr_90",
        "t72b3",
        "bmp_1am",
        "t90m",
        "bmd_1"
    )

    private val blueJets = listOf("a_10", "f_16c", "fa_18e", "f_15e", "f_111f", "f_16b", "a_7d", "f_15c")
    private val redJets = listOf("su_25", "su_24", "su_35", "j_10a", "su_17", "j_11a", "mig_29", "su_39", "q_5", "j_15d")
    private val blueHelis = listOf(
        "heli_ah_1g",
        "heli_ah_1f",
        "heli_ah_1w",
        "heli_ah_1z",
        "heli_ah_6c",
        "heli_rah_66e",
        "heli_ah_64d",
        "heli_apache_ah1"
    )
    private val redHelis = listOf("heli_mi_24p", "heli_mi_2urn", "heli_mi_24d", "heli_mi_24a", "heli_mi_35", "heli_mi_28n")
    private val airDefence = setOf("gepard", "9k22_tunguska", "zsu23_4")
    private val schedule = listOf("war" to 300, "end" to 2300)

    private const val WARMUP = 40
    private const val LANE_HALF = 16.0
    private const val FRONT = 40.0

    private var active: Run? = null
    private var anchor: Vec3? = null
    private val threads: ThreadMXBean = ManagementFactory.getThreadMXBean()

    @JvmStatic
    fun flightStrategy(vehicle: VehicleEntity): VehicleFlightStrategy? {
        val run = active ?: return null
        return if (!vehicle.level().isClientSide && !vehicle.isWreck) run.flights[vehicle] else null
    }

    @SubscribeEvent
    fun commands(event: RegisterCommandsEvent) {
        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return
        event.dispatcher.register(
            Commands.literal("bvp_war")
                .requires { it.hasPermission(2) }
                .then(
                    Commands.argument("label", StringArgumentType.word())
                        .then(Commands.argument("size", StringArgumentType.word()).executes { context ->
                            val label = StringArgumentType.getString(context, "label")
                            val parsedSize = runCatching {
                                Size.valueOf(StringArgumentType.getString(context, "size").uppercase(Locale.ROOT))
                            }.getOrNull() ?: return@executes 0
                            val player = context.source.playerOrException
                            if (active == null &&
                                Regex("[A-Za-z0-9_-]{1,40}").matches(label) &&
                                player.vehicle == null &&
                                player.server.isDedicatedServer &&
                                player.server.localIp == "127.0.0.1"
                            ) {
                                val run = Run(player, label, parsedSize)
                                active = run
                                try {
                                    run.prepare()
                                } catch (e: Exception) {
                                    run.finish("ERROR", e.toString())
                                }
                                if (active != null) 1 else 0
                            } else {
                                0
                            }
                        })
                )
        )
        event.dispatcher.register(
            Commands.literal("bvp_war_stop")
                .requires { it.hasPermission(2) }
                .executes {
                    active?.finish("STOPPED", "Operator request")
                    1
                }
        )
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun tickStart(event: ServerTickEvent) {
        val run = active ?: return
        if (event.phase != TickEvent.Phase.START || event.server != run.player.server) return
        run.tickStartNanos = System.nanoTime()
        run.tickStartCpu = cpu()
        run.harnessNanos = 0L
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun tickEnd(event: ServerTickEvent) {
        val run = active ?: return
        if (event.phase != TickEvent.Phase.END || event.server != run.player.server) return
        try {
            run.tick()
        } catch (e: Exception) {
            run.finish("ERROR", e.stackTraceToString().take(2000))
        }
    }

    @SubscribeEvent
    fun stopping(event: ServerStoppingEvent) {
        val run = active ?: return
        if (run.player.server === event.server) {
            run.finish("STOPPED", "Server stopping")
        }
    }

    private fun cpu(): Long =
        if (threads.isCurrentThreadCpuTimeSupported && threads.isThreadCpuTimeEnabled) {
            threads.currentThreadCpuTime
        } else {
            -1L
        }

    private fun stats(samples: List<Double>): Map<String, Double> {
        if (samples.isEmpty()) return emptyMap()
        val sorted = samples.sorted()
        fun pct(p: Double): Double = sorted[(p * sorted.size).toInt().coerceIn(0, sorted.size - 1)]
        return linkedMapOf(
            "mean" to sorted.average(),
            "p50" to pct(0.5),
            "p95" to pct(0.95),
            "p99" to pct(0.99),
            "max" to sorted.last()
        )
    }

    enum class Kind {
        GROUND,
        JET,
        HELI
    }

    private class Phase(val name: String) {
        val wall = ArrayList<Double>()
        val cpu = ArrayList<Double>()
        val harness = ArrayList<Double>()
        val projectiles = ArrayList<Int>()
        val entitySamples = LinkedHashMap<String, Long>()
        var entitySampleCount: Int = 0
        var accepted: Int = 0
        val rejected = LinkedHashMap<String, Int>()
        val firedByWeapon = LinkedHashMap<String, Int>()
        val releasesByGuidance = LinkedHashMap<String, Int>()
        val liveVehicles = ArrayList<Int>()

        fun report(): Map<String, Any?> = linkedMapOf(
            "name" to name,
            "ticks" to wall.size,
            "tickWallMs" to stats(wall),
            "tickCpuMs" to stats(cpu),
            "harnessMs" to stats(harness),
            "msptMean" to if (wall.isEmpty()) 0.0 else wall.sum() / wall.size,
            "msptWithoutHarnessMean" to if (wall.isEmpty()) 0.0 else (wall.sum() - harness.sum()) / wall.size,
            "projectiles" to linkedMapOf(
                "mean" to if (projectiles.isEmpty()) 0.0 else projectiles.average(),
                "peak" to (projectiles.maxOrNull() ?: 0)
            ),
            "liveVehiclesMean" to if (liveVehicles.isEmpty()) 0.0 else liveVehicles.average(),
            "entitiesByTypeMean" to entitySamples.entries
                .sortedByDescending { it.value }
                .take(30)
                .associate { (k, v) -> k to v.toDouble() / max(1, entitySampleCount) },
            "shotsAccepted" to accepted,
            "shotRejections" to rejected,
            "releasesByGuidance" to releasesByGuidance,
            "acceptedByWeapon" to firedByWeapon.entries
                .sortedByDescending { it.value }
                .associate { (k, v) -> k to v }
        )
    }

    private class Run(val player: ServerPlayer, val label: String, val size: Size) {
        val server: MinecraftServer = player.server
        val level: ServerLevel = player.serverLevel()
        val started: Long = System.nanoTime()
        val startedUtc: String = Instant.now().toString()
        val origin: Vec3 = anchor ?: Vec3(floor(player.x) + 8.0, floor(player.y), floor(player.z) + 8.0).also { anchor = it }
        val units = ArrayList<Unit>()
        val byVehicle = IdentityHashMap<VehicleEntity, Unit>()
        val flights = IdentityHashMap<VehicleEntity, WarFlight>()
        val forced = LinkedHashSet<ChunkPos>()
        val phases = ArrayList<Phase>()
        val notes = ArrayList<String>()
        val kills = LinkedHashMap<String, Int>()
        val hits = LinkedHashMap<String, DoubleArray>()
        var phase: Phase? = null
        var age: Int = 0
        var tickStartNanos: Long = 0L
        var tickStartCpu: Long = -1L
        var harnessNanos: Long = 0L
        var finished: Boolean = false

        fun prepare() {
            for (x in -130..130 step 16) {
                for (z in -170..170 step 16) {
                    force(origin.x + x, origin.z + z)
                }
            }
            fill(-130, -1, -170, 130, -1, 170, Blocks.STONE.defaultBlockState())
            for (y0 in 0..24 step 6) {
                fill(-130, y0, -170, 130, y0 + 5, 170, Blocks.AIR.defaultBlockState())
            }
            player.stopRiding()
            player.teleportTo(level, origin.x, origin.y + 48.0, origin.z - 150.0, 0.0f, 16.0f)
            player.deltaMovement = Vec3.ZERO
            player.abilities.flying = true
            player.abilities.invulnerable = true
            player.onUpdateAbilities()
            log("setup", "READY", "size" to size.name.lowercase(Locale.ROOT), "fpsGoal" to size.fpsGoal)
        }

        fun fill(x0: Int, y0: Int, z0: Int, x1: Int, y1: Int, z1: Int, state: BlockState) {
            val base = BlockPos.containing(origin)
            for (pos in BlockPos.betweenClosed(base.offset(x0, y0, z0), base.offset(x1, y1, z1))) {
                if (level.getBlockState(pos) != state) {
                    level.setBlock(pos, state, 2)
                }
            }
        }

        fun force(x: Double, z: Double) {
            val pos = ChunkPos(floor(x).toInt() shr 4, floor(z).toInt() shr 4)
            if (level.setChunkForced(pos.x, pos.z, true)) {
                forced.add(pos)
            }
        }

        fun roster() {
            val perSide = size.ground / 2
            for (team in 0 until 2) {
                val pool = if (team == 0) blueGround else redGround
                val sign = if (team == 0) -1.0 else 1.0
                for (i in 0 until perSide) {
                    val x = (i % 6 - 2.5) * FRONT + (i / 6 % 2) * 12.0
                    val z = sign * (FRONT + (i / 6) * 14.0)
                    units.add(Unit(pool[i % pool.size], team, Kind.GROUND, origin.add(x, 0.0, z), i))
                }
            }
            for (i in 0 until size.planes) {
                val pool = if (i % 2 == 0) blueJets else redJets
                units.add(Unit(pool[(i / 2) % pool.size], i % 2, Kind.JET, origin, i))
            }
            for (i in 0 until size.helis) {
                val team = i % 2
                val pool = if (team == 0) blueHelis else redHelis
                val sign = if (team == 0) -1.0 else 1.0
                units.add(Unit(pool[(i / 2) % pool.size], team, Kind.HELI, origin.add((i - 1) * 45.0, 22.0, sign * 85.0), i))
            }
        }

        fun spawn(unit: Unit) {
            val type = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation("berts_vehicle_pack", unit.id))
            val vehicle = type?.create(level) as? VehicleEntity
            if (vehicle == null) {
                notes.add("missing ${unit.id}")
                unit.respawnAt = Int.MAX_VALUE
                return
            }
            vehicle.load(CompoundTag())
            val facing = if (unit.team == 0) 0.0f else 180.0f
            var at = unit.home
            if (unit.kind == Kind.JET) {
                val center = origin.add(0.0, 56.0 + unit.slot * 5.0, (if (unit.team == 0) 1.0 else -1.0) * 50.0)
                val radius = 70.0 + (unit.slot % 3) * 12.0
                val start = unit.slot * 1.3
                val flight = WarFlight(
                    center,
                    radius,
                    3.2 + (unit.slot % 3) * 0.4,
                    if (unit.slot % 2 == 0) 1 else -1,
                    heli = false,
                    face = null,
                    start = start
                )
                at = Vec3(center.x + radius * cos(start), center.y, center.z + radius * sin(start))
                flights[vehicle] = flight
                loadout(unit, vehicle)
            } else if (unit.kind == Kind.HELI) {
                val flight = WarFlight(
                    unit.home,
                    14.0,
                    0.5,
                    1,
                    heli = true,
                    face = origin.add(0.0, 0.0, (if (unit.team == 0) 1.0 else -1.0) * 40.0),
                    start = unit.slot * 2.0
                )
                at = Vec3(unit.home.x + 14.0 * cos(flight.angle), unit.home.y, unit.home.z + 14.0 * sin(flight.angle))
                flights[vehicle] = flight
                loadout(unit, vehicle)
            }

            vehicle.moveTo(at.x, at.y, at.z, facing, 0.0f)
            runCatching { vehicle.setEnergy(vehicle.maxEnergy) }
            vehicle.addTag("bvp_war_fixture")
            if (!level.addFreshEntity(vehicle)) {
                notes.add("insertion failed ${unit.id}")
                unit.respawnAt = age + 200
                return
            }
            unit.vehicle = vehicle
            unit.wreckedAt = -1
            unit.target = null
            byVehicle[vehicle] = unit
            if (unit.kind == Kind.GROUND) {
                crew(unit, vehicle)
            }
        }

        fun crew(unit: Unit, vehicle: VehicleEntity) {
            unit.crew.forEach { it.discard() }
            unit.crew.clear()
            val seats = vehicle.computed().seats().size
            var seatIndex = 0
            if (vehicle.hasTurret()) {
                seatIndex = max(0, vehicle.turretControllerIndex)
            }
            if (vehicle.hasPassengerWeaponStation()) {
                seatIndex = max(seatIndex, vehicle.passengerWeaponStationControllerIndex)
            }
            seatIndex = seatIndex.coerceIn(0, max(0, seats - 1))
            for (i in 0..seatIndex) {
                val mob = EntityType.COW.create(level) ?: break
                mob.isNoAi = true
                mob.isInvulnerable = true
                mob.isSilent = true
                mob.setPos(vehicle.position())
                mob.addTag("bvp_war_fixture")
                if (!level.addFreshEntity(mob)) break
                if (!mob.startRiding(vehicle, true)) {
                    mob.discard()
                    break
                }
                unit.crew.add(mob)
            }
            val turretEntity = if (vehicle.hasTurret()) vehicle.getNthEntity(vehicle.turretControllerIndex) as? Mob else null
            unit.gunner = turretEntity ?: unit.crew.firstOrNull()
        }

        fun loadout(unit: Unit, vehicle: VehicleEntity) {
            val definition = AircraftArmamentRegistry.aircraft[ResourceLocation("berts_vehicle_pack", unit.id)]
            if (definition == null) {
                notes.add("no armament ${unit.id}")
                return
            }
            val selections = CompoundTag()
            val counts = CompoundTag()
            AircraftArmamentRegistry.mounts(definition).forEachIndexed { index, mount ->
                val allowed = mount.getAsJsonArray("AllowedStores") ?: return@forEachIndexed
                val options = allowed.mapNotNull { elem ->
                    val storeId = elem.asString
                    val store = AircraftArmamentRegistry.stores[ResourceLocation(storeId)] ?: return@mapNotNull null
                    val copies = AircraftPylonRacks.maxCopies(definition, mount, store)
                    if (copies >= 1 && guidance(store) != "OTHER") Triple(storeId, store, copies) else null
                }
                if (options.isEmpty()) return@forEachIndexed
                val kinds = options.map { guidance(it.second) }.distinct()
                val nextKind = kinds[(index + unit.slot) % kinds.size]
                val chosen = options.first { guidance(it.second) == nextKind }
                selections.putString(mount.get("Id").asString, chosen.first)
                counts.putInt(mount.get("Id").asString, chosen.third)
            }
            if (selections.isEmpty) {
                notes.add("no stores for ${unit.id}")
            } else {
                vehicle.persistentData.put(
                    "BvpAircraftArmament",
                    CompoundTag().apply {
                        put("Selections", selections)
                        put("Counts", counts)
                    }
                )
            }
        }

        fun guidance(store: JsonObject): String {
            val category = store.get("Category")?.asString ?: return "OTHER"
            val result = when (category) {
                "LASER_GUIDED" -> "MISSILE_LASER"
                "COMMAND_GUIDED" -> {
                    val mode = store.getAsJsonObject("CommandGuidance")?.get("Mode")?.asString ?: "?"
                    "MISSILE_$mode"
                }
                "AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION" -> {
                    val mode = store.getAsJsonObject("Guidance")?.get("Mode")?.asString ?: category
                    "FFA_$mode"
                }
                "BOMB" -> {
                    val bomb = store.getAsJsonObject("Bomb")
                    val mode = bomb?.get("Mode")?.asString ?: "DUMB"
                    val cluster = if (bomb != null && bomb.has("Cluster")) "_CLUSTER" else ""
                    "BOMB_$mode$cluster"
                }
                "ROCKET_POD" -> "ROCKETS"
                "GUN_POD" -> "GUN_POD"
                else -> "OTHER"
            }
            return if (result == "MISSILE_MCLOS" || result == "MISSILE_SACLOS") "OTHER" else result
        }

        fun enemies(unit: Unit): List<Unit> = units.filter {
            it.team != unit.team && it.vehicle?.let { v -> !v.isRemoved && !v.isWreck } == true
        }

        fun retarget(unit: Unit, vehicle: VehicleEntity) {
            val foes = enemies(unit)
            val isAirDef = unit.id in airDefence
            val candidates = when {
                unit.kind == Kind.JET -> foes.filter { it.kind == Kind.GROUND }
                isAirDef -> foes.filter { it.kind != Kind.GROUND }.ifEmpty { foes.filter { it.kind == Kind.GROUND } }
                unit.kind == Kind.HELI -> foes.filter { it.kind == Kind.GROUND }
                else -> foes.filter { it.kind != Kind.JET }
            }
            val chosen = candidates.minByOrNull { it.vehicle!!.distanceToSqr(vehicle) }?.vehicle
            unit.target = chosen
            if (unit.kind == Kind.GROUND && chosen != null) {
                vehicle.aiTurretTargetUUID = chosen.uuid.toString()
                if (vehicle.hasPassengerWeaponStation()) {
                    vehicle.aiPassengerWeaponTargetUUID = chosen.uuid.toString()
                }
            }
            if (unit.kind == Kind.HELI) {
                flights[vehicle]?.face = chosen?.position()
            }
        }

        fun drive(unit: Unit, vehicle: VehicleEntity, moving: Boolean) {
            val end = unit.home.add(if (unit.waypoint == 0) -LANE_HALF else LANE_HALF, 0.0, 0.0)
            val dx = end.x - vehicle.x
            val dz = end.z - vehicle.z
            val distance = sqrt(dx * dx + dz * dz)
            if (distance < 5.0) {
                unit.waypoint = 1 - unit.waypoint
                unit.bestDistance = Double.MAX_VALUE
                unit.progressAt = age
            }
            if (distance < unit.bestDistance - 1.0) {
                unit.bestDistance = distance
                unit.progressAt = age
            } else if (age - unit.progressAt > 160) {
                unit.steerSign = -unit.steerSign
                unit.progressAt = age
                unit.bestDistance = distance
            }
            val error = Mth.wrapDegrees(Math.toDegrees(atan2(-dx, dz)).toFloat() - vehicle.yRot) * unit.steerSign
            vehicle.setForwardInputDown(moving && abs(error) < 100.0f)
            vehicle.setBackInputDown(false)
            vehicle.setLeftInputDown(moving && error < -6.0f)
            vehicle.setRightInputDown(moving && error > 6.0f)
            vehicle.setUpInputDown(false)
            vehicle.setSprintInputDown(false)
        }

        fun weapons(vehicle: VehicleEntity): List<String> = vehicle.gunDataMap.keys.toList()

        fun perTick(unit: Unit, vehicle: VehicleEntity, name: String): Double = unit.cadence.getOrPut(name) {
            val data = vehicle.getGunData(name)
            if (data == null) {
                0.05
            } else {
                val rpm = data.get(GunProp.RPM).coerceAtLeast(1)
                val reload = max(data.get(GunProp.EMPTY_RELOAD_TIME), data.get(GunProp.NORMAL_RELOAD_TIME))
                if (data.get(GunProp.MAGAZINE) <= 1 && reload > 0) {
                    min(rpm / 1200.0, 1.0 / reload)
                } else {
                    rpm / 1200.0
                }
            }
        }

        fun fireGround(unit: Unit, vehicle: VehicleEntity, current: Phase) {
            val target = unit.target?.takeIf { !it.isRemoved && !it.isWreck } ?: return
            val gunner = unit.gunner ?: return
            if (age % 2 == 0) {
                val toTarget = target.boundingBox.center.subtract(vehicle.getShootPos(gunner, 1.0f))
                unit.aligned = toTarget.lengthSqr() < 160000.0 &&
                    vehicle.getShootDirectionForHud(gunner, 1.0f).angleTo(toTarget) < 5.0
            }
            if (!unit.aligned) return
            for (name in weapons(vehicle)) {
                shoot(unit, vehicle, name, target, current)
            }
        }

        fun shoot(unit: Unit, vehicle: VehicleEntity, name: String, target: VehicleEntity?, current: Phase) {
            var owed = unit.credit.getOrPut(name) { ((unit.slot * 0.37 + name.length * 0.11) % 1.0) } + perTick(unit, vehicle, name)
            var firedCount = 0
            while (owed >= 1.0 && firedCount < 3) {
                owed -= 1.0
                firedCount++
                val result = vehicle.vehicleShootResult(null, name, target?.uuid, null)
                if (result.accepted) {
                    current.accepted++
                    current.firedByWeapon.merge("${unit.id}/$name", 1, Int::plus)
                } else {
                    current.rejected.merge(result.reason.toString(), 1, Int::plus)
                }
            }
            unit.credit[name] = owed.coerceAtMost(3.0)
        }

        fun fireAir(unit: Unit, vehicle: VehicleEntity, current: Phase) {
            val target = unit.target?.takeIf { !it.isRemoved && !it.isWreck }
            if (target != null) {
                val delta = target.position().subtract(vehicle.position())
                if (delta.lengthSqr() < 67600.0 && vehicle.lookAngle.angleTo(delta) < (if (unit.kind == Kind.HELI) 25.0 else 12.0)) {
                    for (name in weapons(vehicle)) {
                        shoot(unit, vehicle, name, target, current)
                    }
                }
            }

            val definition = AircraftArmamentManager.definition(vehicle) ?: return
            val selections = vehicle.persistentData.getCompound("BvpAircraftArmament").getCompound("Selections")
            val mounts = AircraftArmamentRegistry.mounts(definition).filter { selections.contains(it.get("Id").asString) }
            if (mounts.isEmpty()) return

            val nextMount = mounts[unit.releaseCursor % mounts.size]
            val nextStore = AircraftArmamentRegistry.stores[ResourceLocation.tryParse(selections.getString(nextMount.get("Id").asString))] ?: return
            val nextKind = guidance(nextStore)
            val ffaTarget = if (!nextKind.startsWith("FFA")) {
                null
            } else {
                val airOnly = nextStore.get("Category")?.asString == "AIR_TO_AIR"
                enemies(unit)
                    .filter { (it.kind != Kind.GROUND) == airOnly }
                    .minByOrNull { it.vehicle!!.distanceToSqr(vehicle) }
                    ?.vehicle
            }

            if (ffaTarget != null) {
                val slotName = "AircraftStore:${nextMount.get("Id").asString}"
                val aimDir = ffaTarget.boundingBox.center.subtract(vehicle.position()).normalize()
                unit.ffaLock = AircraftMissileLauncher.updateToward(vehicle, player, slotName, aimDir, nextStore)
            } else if (nextKind.startsWith("FFA")) {
                unit.ffaLock = -1
            }

            if ((age + unit.slot * 7) % 40 != 0) return

            if (nextKind.startsWith("FFA")) {
                if (unit.ffaLock != 2) {
                    current.rejected.merge("FFA_NOT_LOCKED_$nextKind", 1, Int::plus)
                    unit.ffaWait++
                    if (unit.ffaWait >= 3) {
                        unit.ffaWait = 0
                        unit.releaseCursor++
                    }
                    return
                }
                unit.ffaWait = 0
            } else if (target == null) {
                return
            }

            val mount = mounts[unit.releaseCursor++ % mounts.size]
            val storeId = selections.getString(mount.get("Id").asString)
            val store = AircraftArmamentRegistry.stores[ResourceLocation.tryParse(storeId)] ?: return
            val storeGuidance = guidance(store)
            val releaseTarget = ffaTarget ?: target ?: return
            val mountPos = AircraftArmamentRegistry.mountPositions(mount).firstOrNull() ?: return
            val slotName = "AircraftStore:${mount.get("Id").asString}"

            if ("LASER" in storeGuidance || "TV" in storeGuidance || storeGuidance == "MISSILE_TV") {
                AircraftDesignationData.get(level).put(vehicle.uuid, releaseTarget.boundingBox.center, releaseTarget)
            }
            if (storeGuidance == "BOMB_GPS") {
                AircraftBombTargeting.setDiagnosticGpsTarget(vehicle, BlockPos.containing(releaseTarget.position()))
            }

            val released = when {
                storeGuidance.startsWith("BOMB") ->
                    AircraftBombLauncher.launch(vehicle, player, mountPos, store, null, Vec3(0.0, -2.5, 0.0))
                storeGuidance.startsWith("MISSILE") ->
                    AircraftLaserLauncher.launch(vehicle, player, mountPos, store, slotName)
                storeGuidance.startsWith("FFA") -> {
                    val launchPos = vehicle.position().add(0.0, -1.5, 0.0)
                    val aimDir = releaseTarget.boundingBox.center.subtract(launchPos).normalize()
                    AircraftMissileLauncher.launchAt(vehicle, player, slotName, launchPos, aimDir, store)
                }
                storeGuidance == "ROCKETS" || storeGuidance == "GUN_POD" -> {
                    val nativeWeapons = AircraftArmamentManager.nativeWeapons(mount, storeId)
                    for (weaponName in nativeWeapons) {
                        shoot(unit, vehicle, weaponName, releaseTarget, current)
                    }
                    nativeWeapons.isNotEmpty()
                }
                else -> false
            }

            if (released) {
                current.releasesByGuidance.merge(storeGuidance, 1, Int::plus)
                current.firedByWeapon.merge("${unit.id}/$storeId", 1, Int::plus)
            } else {
                current.rejected.merge("RELEASE_FAILED_$storeGuidance", 1, Int::plus)
            }
        }

        fun rearm(unit: Unit, vehicle: VehicleEntity) {
            if ((age + unit.slot * 13) % 100 != 0) return
            val cycle = (age / 100 + unit.slot) % 2 == 0
            for ((name, data) in vehicle.gunDataMap) {
                val magazine = data.get(GunProp.MAGAZINE).coerceAtLeast(1)
                val low = data.ammo.get() < magazine / 3 + 1 || data.overHeat.get()
                val consumers = data.get(GunProp.AMMO_CONSUMER).size
                if (low || (cycle && consumers > 1)) {
                    vehicle.modifyGunData(name) { d ->
                        if (low) {
                            d.resetStatus()
                            d.reload.setPendingProgressPercent(0)
                            d.ammo.set(max(magazine, 30))
                            d.heat.set(0.0)
                            d.overHeat.set(false)
                        }
                        if (cycle && consumers > 1) {
                            d.changeAmmoConsumerWithResult(
                                (d.selectedAmmoType.get() + 1) % consumers,
                                vehicle.getAmmoSupplier(),
                                vehicle.vehicleReloadTransitionPolicy()
                            )
                        }
                    }
                }
            }
        }

        fun observeHits(on: Boolean) {
            VehicleHitObserver.setListener(
                if (!on) {
                    null
                } else {
                    VehicleHitObserver.Listener { vehicle, source, requested, lost ->
                        if (vehicle.tags.contains("bvp_war_fixture")) {
                            val targetName = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type)?.path ?: "?"
                            val sourceName = source.directEntity?.let { ForgeRegistries.ENTITY_TYPES.getKey(it.type)?.path }
                                ?: source.type().msgId()
                            val row = hits.getOrPut("$targetName <- $sourceName") { DoubleArray(3) }
                            row[0] += 1.0
                            if (lost <= 0.01f && requested > 0.0f) {
                                row[1] += 1.0
                            }
                            row[2] += max(0.0f, lost).toDouble()
                        }
                    }
                }
            )
        }

        fun lifecycle(unit: Unit) {
            val vehicle = unit.vehicle
            if (vehicle == null) {
                if (age >= unit.respawnAt) {
                    spawn(unit)
                }
                return
            }
            if (vehicle.isRemoved || vehicle.isWreck || vehicle.health <= 0.0f) {
                if (unit.wreckedAt < 0) {
                    unit.wreckedAt = age
                    kills.merge(unit.id, 1, Int::plus)
                }
                if (age - unit.wreckedAt >= 100 || vehicle.isRemoved) {
                    byVehicle.remove(vehicle)
                    flights.remove(vehicle)
                    unit.crew.forEach {
                        it.stopRiding()
                        it.discard()
                    }
                    unit.crew.clear()
                    unit.gunner = null
                    if (!vehicle.isRemoved) {
                        vehicle.discard()
                    }
                    unit.vehicle = null
                    unit.respawnAt = age + 20
                }
            }
        }

        fun tick() {
            val t0 = System.nanoTime()
            if (age == WARMUP) {
                roster()
                units.forEach { spawn(it) }
                log("warmup", "START", "units" to units.size)
            }

            val next = schedule.firstOrNull { it.second == age }
            if (next != null) {
                phase?.let { log(it.name, "END") }
                if (next.first == "war") {
                    observeHits(true)
                } else if (next.first == "end") {
                    finish("COMPLETE", null)
                    return
                }
                val created = Phase(next.first)
                phases.add(created)
                phase = created
                log(next.first, "START")
            }

            val current = phase
            val isWar = current?.name == "war"
            if (age >= WARMUP) {
                for (unit in units) {
                    lifecycle(unit)
                    val vehicle = unit.vehicle ?: continue
                    if (vehicle.isWreck) continue
                    val target = unit.target
                    if ((age + unit.slot * 3) % 20 == 0 || target == null || target.isRemoved || target.isWreck) {
                        retarget(unit, vehicle)
                    }
                    if (unit.kind == Kind.GROUND) {
                        drive(unit, vehicle, true)
                        if (isWar && current != null) {
                            rearm(unit, vehicle)
                            fireGround(unit, vehicle, current)
                        }
                    } else if (isWar && current != null) {
                        rearm(unit, vehicle)
                        fireAir(unit, vehicle, current)
                    }
                }
            }

            if (current != null && age % 20 == 0) {
                var projectileCount = 0
                for (entity in level.allEntities) {
                    if (entity is Projectile) {
                        projectileCount++
                    }
                    if (age % 100 == 0) {
                        val key = ForgeRegistries.ENTITY_TYPES.getKey(entity.type)?.path ?: "?"
                        current.entitySamples.merge(key, 1L, Long::plus)
                    }
                }
                if (age % 100 == 0) {
                    current.entitySampleCount++
                }
                current.projectiles.add(projectileCount)
                current.liveVehicles.add(units.count { it.vehicle != null && !it.vehicle!!.isWreck })
            }

            harnessNanos += System.nanoTime() - t0
            if (current != null) {
                current.wall.add((System.nanoTime() - tickStartNanos) / 1_000_000.0)
                current.harness.add(harnessNanos / 1_000_000.0)
                val cpuNow = cpu()
                if (cpuNow >= 0L && tickStartCpu >= 0L) {
                    current.cpu.add((cpuNow - tickStartCpu) / 1_000_000.0)
                }
            }
            age++
        }

        fun log(phase: String, event: String, vararg extra: Pair<String, Any>) {
            Mod.LOGGER.info(
                "BVP_WAR {} {} {} {}",
                label,
                phase,
                event,
                extra.joinToString(" ") { "${it.first}=${it.second}" }
            )
        }

        fun finish(status: String, error: String?) {
            if (finished) return
            finished = true
            phase?.let { log(it.name, "END") }
            phase = null

            val report = linkedMapOf(
                "schema" to 1,
                "status" to status,
                "error" to error,
                "label" to label,
                "size" to size.name.lowercase(Locale.ROOT),
                "fpsGoal" to size.fpsGoal,
                "startedUtc" to startedUtc,
                "completedUtc" to Instant.now().toString(),
                "wallSeconds" to (System.nanoTime() - started) / 1.0e9,
                "ticks" to age,
                "units" to units.map { unit ->
                    val loadout = unit.vehicle?.persistentData
                        ?.getCompound("BvpAircraftArmament")
                        ?.getCompound("Selections")
                        ?.let { s -> s.allKeys.associateWith { s.getString(it) } }
                    linkedMapOf(
                        "id" to unit.id,
                        "team" to unit.team,
                        "kind" to unit.kind.name,
                        "steerSign" to unit.steerSign,
                        "loadout" to loadout
                    )
                },
                "notes" to notes,
                "phases" to phases.map { it.report() },
                "kills" to kills,
                "hits" to hits.entries
                    .sortedByDescending { it.value[2] }
                    .take(60)
                    .associate { (k, v) ->
                        k to linkedMapOf(
                            "hits" to v[0].toInt(),
                            "noDamage" to v[1].toInt(),
                            "damage" to v[2]
                        )
                    }
            )

            try {
                val dir = Path.of("logs", "bvp-war")
                Files.createDirectories(dir)
                Files.writeString(
                    dir.resolve("$label.json"),
                    GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(report)
                )
            } catch (e: Exception) {
                Mod.LOGGER.error("BVP_WAR report failed", e)
            } finally {
                observeHits(false)
                flights.clear()
                for (entity in level.allEntities.toList()) {
                    if (entity is Projectile || entity.tags.contains("bvp_war_fixture")) {
                        entity.discard()
                    }
                }
                for (unit in units) {
                    unit.crew.forEach { it.discard() }
                }
                for (pos in forced) {
                    level.setChunkForced(pos.x, pos.z, false)
                }
                forced.clear()
                player.abilities.invulnerable = player.isCreative
                player.onUpdateAbilities()
                log("run", status, "error" to (error ?: "none"))
                player.sendSystemMessage(Component.literal("War $label: $status"))
                active = null
            }
        }
    }

    enum class Size(val planes: Int, val helis: Int, val ground: Int, val fpsGoal: Int) {
        SMALL(5, 0, 8, 90),
        MEDIUM(5, 3, 12, 60),
        LARGE(10, 3, 24, 40),
        HUGE(15, 3, 36, 20)
    }

    private class Unit(
        val id: String,
        val team: Int,
        val kind: Kind,
        val home: Vec3,
        val slot: Int
    ) {
        var vehicle: VehicleEntity? = null
        val crew = ArrayList<Mob>()
        var gunner: Mob? = null
        var respawnAt: Int = 0
        var wreckedAt: Int = -1
        var waypoint: Int = 0
        var steerSign: Int = 1
        var bestDistance: Double = Double.MAX_VALUE
        var progressAt: Int = 0
        var target: VehicleEntity? = null
        var aligned: Boolean = false
        var releaseCursor: Int = 0
        var ffaLock: Int = -1
        var ffaWait: Int = 0
        val credit = HashMap<String, Double>()
        val cadence = HashMap<String, Double>()
    }

    internal class WarFlight(
        val center: Vec3,
        val radius: Double,
        val speed: Double,
        val direction: Int,
        val heli: Boolean,
        var face: Vec3?,
        start: Double
    ) : VehicleFlightStrategy {
        var angle: Double = start

        override fun tickServer(vehicle: VehicleEntity, input: VehicleFlightInputContext): VehicleFlightTickResult {
            angle += direction * speed / radius
            var motion = Vec3(center.x + radius * cos(angle), center.y, center.z + radius * sin(angle))
                .subtract(vehicle.position())
            val limit = speed * 3.0
            if (motion.lengthSqr() > limit * limit) {
                motion = motion.normalize().scale(limit)
            }
            val tangent = Vec3(-sin(angle) * direction, 0.0, cos(angle) * direction)
            val aimDir = if (heli) {
                face?.subtract(vehicle.position())?.takeIf { it.horizontalDistanceSqr() > 1.0 } ?: tangent
            } else {
                tangent
            }
            val yaw = Math.toDegrees(atan2(-aimDir.x, aimDir.z)).toFloat()
            val bank = if (heli) {
                0.0f
            } else {
                (-direction * Math.toDegrees(atan2(speed * speed, radius * 0.08))).toFloat().coerceIn(-55.0f, 55.0f)
            }
            return VehicleFlightTickResult(motion, 1.0, 0.6, 0.8, 0.8, yaw, 0.0f, bank, true, 1.0)
        }
    }
}
