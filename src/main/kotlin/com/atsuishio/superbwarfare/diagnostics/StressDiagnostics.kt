package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombLauncher
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.api.diagnostics.VehicleHitObserver
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.GsonBuilder
import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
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
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

@ForgeMod.EventBusSubscriber(modid = Mod.MODID)
object StressDiagnostics {
    private val ground = listOf(
        "t72b",
        "t90a",
        "m1a2_abrams_sep_v2",
        "leopard_2a4",
        "challenger_2",
        "leclerc_s1",
        "k2a1_black_panther",
        "ztz99a",
        "t80u_obr1985",
        "m1_abrams_elite",
        "bmp2",
        "bmp3m_elite",
        "m2_bradley",
        "cv9040_no_net",
        "marder_1a2",
        "btr80a",
        "lav25",
        "9k22_tunguska",
        "gepard",
        "zsu23_4"
    )

    private val air = listOf(
        "f_16c",
        "su_25",
        "a_10",
        "f_15c",
        "su_27",
        "fa_18e",
        "mig_29",
        "su_35",
        "heli_ah_1g",
        "heli_mi_24p"
    )

    private val softTargets = listOf(
        "bmp2",
        "btr80a",
        "m2_bradley",
        "lav25",
        "zsu23_4",
        "gepard",
        "marder_1a2",
        "9k22_tunguska",
        "heli_ah_1g",
        "f_16c"
    )

    private val armourTargets = listOf(
        "t72b",
        "m1a2_abrams_sep_v2",
        "leopard_2a4",
        "t90a",
        "challenger_2",
        "leclerc_s1",
        "k2a1_black_panther",
        "ztz99a",
        "t80u_obr1985",
        "m1_abrams_elite"
    )

    private val schedule = listOf(
        "empty" to 60,
        "warmup" to 300,
        "fleet" to 600,
        "war" to 1200,
        "ceasefire" to 2400,
        "end" to 2600
    )

    private var active: Run? = null
    private val threads: ThreadMXBean = ManagementFactory.getThreadMXBean()

    @SubscribeEvent
    fun commands(event: RegisterCommandsEvent) {
        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return
        event.dispatcher.register(
            Commands.literal("bvp_stress")
                .requires { it.hasPermission(2) }
                .then(Commands.argument("label", StringArgumentType.word()).executes { context ->
                    val label = StringArgumentType.getString(context, "label")
                    val player = context.source.playerOrException
                    if (active == null &&
                        Regex("[A-Za-z0-9_-]{1,40}").matches(label) &&
                        player.vehicle == null &&
                        player.server.isDedicatedServer &&
                        player.server.localIp == "127.0.0.1"
                    ) {
                        val run = Run(player, label)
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
        event.dispatcher.register(
            Commands.literal("bvp_stress_stop")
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
        try {
            run.hold()
        } catch (e: Exception) {
            run.finish("ERROR", e.toString())
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun tickEnd(event: ServerTickEvent) {
        val run = active ?: return
        if (event.phase != TickEvent.Phase.END || event.server != run.player.server) return
        try {
            run.tick()
        } catch (e: Exception) {
            run.finish("ERROR", e.toString())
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

    private class Phase(val name: String) {
        val wall = ArrayList<Double>()
        val cpu = ArrayList<Double>()
        val projectiles = ArrayList<Int>()
        var accepted: Int = 0
        val rejected = LinkedHashMap<String, Int>()
        val firedByType = LinkedHashMap<String, Int>()

        fun report(): Map<String, Any?> = linkedMapOf(
            "name" to name,
            "ticks" to wall.size,
            "tickWallMs" to stats(wall),
            "tickCpuMs" to stats(cpu),
            "msptMean" to if (wall.isEmpty()) 0.0 else wall.sum() / wall.size,
            "projectiles" to linkedMapOf(
                "mean" to if (projectiles.isEmpty()) 0.0 else projectiles.average(),
                "peak" to (projectiles.maxOrNull() ?: 0)
            ),
            "shotsAccepted" to accepted,
            "shotRejections" to rejected,
            "acceptedByWeapon" to firedByType
        )
    }

    private class Run(val player: ServerPlayer, val label: String) {
        val server: MinecraftServer = player.server
        val level: ServerLevel = player.serverLevel()
        val started: Long = System.nanoTime()
        val startedUtc: String = Instant.now().toString()
        val origin: Vec3 = Vec3(floor(player.x) + 8.0, floor(player.y), floor(player.z) + 8.0)
        val fleet = LinkedHashMap<VehicleEntity, Vec3>()
        val aircraft = HashSet<VehicleEntity>()
        val targets = ArrayList<Target>()
        val kills = LinkedHashMap<String, Int>()
        val hits = LinkedHashMap<String, DoubleArray>()
        val forced = LinkedHashSet<ChunkPos>()
        val phases = ArrayList<Phase>()
        val notes = ArrayList<String>()
        var phase: Phase? = null
        var age: Int = 0
        val credit = HashMap<Pair<VehicleEntity, String>, Double>()
        val cadence = HashMap<Pair<VehicleEntity, String>, Double>()
        var tickStartNanos: Long = 0L
        var tickStartCpu: Long = -1L
        var finished: Boolean = false
        var lostFixtures: Int = 0
        private val bombCursor = HashMap<VehicleEntity, Int>()

        fun prepare() {
            for (x in -10..190 step 16) {
                for (z in -110..90 step 16) {
                    force(origin.x + x, origin.z + z)
                }
            }
            fill(-10, -1, -110, 190, -1, 90, Blocks.STONE.defaultBlockState())
            for (y0 in 0..24 step 6) {
                fill(-10, y0, -110, 190, y0 + 5, 90, Blocks.AIR.defaultBlockState())
            }
            fill(-10, 0, 80, 190, 14, 80, Blocks.BEDROCK.defaultBlockState())
            fill(-10, 0, -100, 190, 14, -100, Blocks.BEDROCK.defaultBlockState())
            observe()
            player.abilities.flying = true
            player.abilities.invulnerable = true
            player.onUpdateAbilities()
            log("setup", "READY")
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
            level.getChunk(pos.x, pos.z)
        }

        fun observe() {
            player.stopRiding()
            player.teleportTo(level, origin.x + 45.0, origin.y + 26.0, origin.z - 42.0, 0.0f, 14.0f)
            player.deltaMovement = Vec3.ZERO
        }

        fun spawn() {
            ground.forEachIndexed { index, id ->
                val point = origin.add((index % 10) * 9.0 + (index / 10) * 4.5, 0.0, -(index / 10) * 14.0)
                add(id, point, null)
            }
            air.forEachIndexed { index, id ->
                val point = origin.add(index * 9.0, 30.0, 40.0 + (index % 2) * 18.0)
                add(id, point, loadout(id))
            }
            softTargets.forEachIndexed { index, id ->
                targets.add(Target(id, origin.add(index * 9.0, 0.0, 45.0)))
            }
            armourTargets.forEachIndexed { index, id ->
                targets.add(Target(id, origin.add(index * 9.0 + 4.5, 0.0, 62.0)))
            }
            log("fleet", "SPAWNED", "vehicles" to fleet.size, "aircraft" to aircraft.size)
        }

        fun add(id: String, point: Vec3, equipment: CompoundTag?) {
            val type = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation("berts_vehicle_pack", id))
            val vehicle = type?.create(level) as? VehicleEntity
            if (vehicle == null) {
                notes.add("missing fixture $id")
                return
            }
            vehicle.load(CompoundTag())
            if (equipment != null) {
                vehicle.persistentData.put("BvpAircraftArmament", equipment)
                aircraft.add(vehicle)
            }
            vehicle.moveTo(point.x, point.y, point.z, 0.0f, 0.0f)
            vehicle.isInvulnerable = true
            vehicle.addTag("bvp_stress_fixture")
            if (!level.addFreshEntity(vehicle)) {
                notes.add("insertion failed $id")
            } else {
                fleet[vehicle] = point
            }
        }

        fun loadout(id: String): CompoundTag? {
            val definition = AircraftArmamentRegistry.aircraft[ResourceLocation("berts_vehicle_pack", id)] ?: return null
            val selections = CompoundTag()
            val counts = CompoundTag()
            AircraftArmamentRegistry.mounts(definition).forEachIndexed { index, mount ->
                val key = mount.get("Id").asString
                var best: Pair<String, Int>? = null
                var bestScore = -1.0
                val allowed = mount.getAsJsonArray("AllowedStores") ?: return@forEachIndexed
                for (storeElem in allowed) {
                    val storeId = storeElem.asString
                    val store = AircraftArmamentRegistry.stores[ResourceLocation(storeId)] ?: continue
                    val copies = AircraftPylonRacks.maxCopies(definition, mount, store)
                    if (copies < 1) continue
                    val isDumbBomb = store.get("Category")?.asString == "BOMB" &&
                        store.has("Bomb") &&
                        store.getAsJsonObject("Bomb").get("Mode")?.asString != "TV"
                    val capacity = copies * (store.get("Capacity")?.asInt ?: 1)
                    val mass = store.get("MassKg")?.asDouble ?: 0.0
                    val score = capacity + mass / 100000.0 + if (isDumbBomb && index % 2 == 0) 10000.0 else 0.0
                    if (score > bestScore) {
                        bestScore = score
                        best = storeId to copies
                    }
                }
                if (best != null) {
                    selections.putString(key, best.first)
                    counts.putInt(key, best.second)
                }
            }
            if (selections.isEmpty) {
                notes.add("no stores for $id")
                return null
            }
            return CompoundTag().apply {
                put("Selections", selections)
                put("Counts", counts)
            }
        }

        fun hold() {
            for ((vehicle, point) in fleet) {
                if (!vehicle.isRemoved && !vehicle.isWreck) {
                    vehicle.setPos(point)
                    vehicle.deltaMovement = Vec3.ZERO
                    vehicle.setOnGround(true)
                    if (vehicle.health < vehicle.maxHealth) {
                        vehicle.health = vehicle.maxHealth
                    }
                }
            }
        }

        fun spawnTarget(t: Target) {
            val type = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation("berts_vehicle_pack", t.id))
            val vehicle = type?.create(level) as? VehicleEntity
            if (vehicle == null) {
                notes.add("missing target ${t.id}")
                return
            }
            vehicle.load(CompoundTag())
            vehicle.moveTo(t.point.x, t.point.y, t.point.z, 180.0f, 0.0f)
            vehicle.addTag("bvp_stress_fixture")
            vehicle.addTag("bvp_stress_target")
            if (level.addFreshEntity(vehicle)) {
                t.entity = vehicle
                t.wreckedAt = -1
            }
        }

        fun manageTargets() {
            for (t in targets) {
                val e = t.entity
                if (e == null) {
                    if (age >= t.respawnAt) {
                        spawnTarget(t)
                    }
                } else if (!e.isRemoved && !e.isWreck && e.health > 0.0f) {
                    if (e.position().distanceToSqr(t.point) > 0.25) {
                        e.setPos(t.point)
                        e.deltaMovement = Vec3.ZERO
                    }
                } else {
                    if (t.wreckedAt < 0) {
                        t.wreckedAt = age
                        kills.merge(t.id, 1, Int::plus)
                    }
                    if (age - t.wreckedAt >= 40 || e.isRemoved) {
                        if (!e.isRemoved) {
                            e.discard()
                        }
                        t.entity = null
                        t.respawnAt = age + 20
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
                        if (vehicle.tags.contains("bvp_stress_target")) {
                            val targetName = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type)?.path ?: "?"
                            val sourceName = source.directEntity?.let { ForgeRegistries.ENTITY_TYPES.getKey(it.type)?.toString() }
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

        fun rearm() {
            for (vehicle in fleet.keys) {
                for (name in vehicle.gunDataMap.keys) {
                    vehicle.modifyGunData(name) { data ->
                        data.resetStatus()
                        data.reload.setPendingProgressPercent(0)
                        data.ammo.set(500)
                        data.virtualAmmo.set(0)
                        data.heat.set(0.0)
                        data.overHeat.set(false)
                    }
                }
            }
        }

        fun dropBomb(vehicle: VehicleEntity, current: Phase) {
            val definition = AircraftArmamentManager.definition(vehicle) ?: return
            val chosen = vehicle.persistentData.getCompound("BvpAircraftArmament").getCompound("Selections")
            val bombs = AircraftArmamentRegistry.mounts(definition).mapNotNull { pair ->
                val storeId = chosen.getString(pair.get("Id").asString).takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val store = AircraftArmamentRegistry.stores[ResourceLocation.tryParse(storeId)] ?: return@mapNotNull null
                val isDumbBomb = store.get("Category")?.asString == "BOMB" &&
                    store.has("Bomb") &&
                    store.getAsJsonObject("Bomb").get("Mode")?.asString != "TV"
                if (isDumbBomb) Triple(pair, store, storeId) else null
            }
            if (bombs.isEmpty()) return
            val cursor = bombCursor.merge(vehicle, 1, Int::plus)!!
            val (pair, store, storeId) = bombs[cursor % bombs.size]
            val pos = AircraftArmamentRegistry.mountPositions(pair).firstOrNull() ?: return
            val label = "${ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type)?.path}/bomb:${storeId.substringAfter(':')}"
            if (AircraftBombLauncher.launch(vehicle, player, pos, store, null, Vec3(0.0, -2.5, 0.0))) {
                current.accepted++
                current.firedByType.merge(label, 1, Int::plus)
            } else {
                current.rejected.merge("BOMB_RELEASE_FAILED", 1, Int::plus)
            }
        }

        fun fire() {
            val current = phase ?: return
            for (vehicle in fleet.keys) {
                if (vehicle.isRemoved || vehicle.isWreck) continue
                val natives = vehicle.gunDataMap.keys.toList()
                val weaponNames = if (aircraft.contains(vehicle) && (age + fleet.keys.indexOf(vehicle) * 4) % 40 == 0) {
                    dropBomb(vehicle, current)
                    AircraftStoreWeapons.ids(vehicle, 0, natives)
                } else {
                    natives
                }

                for (name in weaponNames) {
                    val key = vehicle to name
                    val perTick = cadence.getOrPut(key) {
                        val gun = vehicle.getGunData(name)
                        if (gun == null) {
                            1.0
                        } else {
                            val rpm = gun.get(GunProp.RPM).coerceAtLeast(1)
                            val reload = max(gun.get(GunProp.EMPTY_RELOAD_TIME), gun.get(GunProp.NORMAL_RELOAD_TIME))
                            if (gun.get(GunProp.MAGAZINE) <= 1 && reload > 0) {
                                min(rpm / 1200.0, 1.0 / reload)
                            } else {
                                rpm / 1200.0
                            }
                        }
                    }

                    var creditValue = if (name !in natives) {
                        1.0
                    } else {
                        credit.getOrPut(key) {
                            ((fleet.keys.indexOf(vehicle) * 0.37 + name.length * 0.11) % 1.0)
                        } + perTick
                    }

                    var firedCount = 0
                    while (creditValue >= 1.0 && firedCount < 3) {
                        creditValue -= 1.0
                        firedCount++
                        val result = vehicle.vehicleShootResult(null, name)
                        if (result.accepted) {
                            current.accepted++
                            val vehiclePath = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type)?.path
                            current.firedByType.merge("$vehiclePath/$name", 1, Int::plus)
                        } else {
                            current.rejected.merge(result.reason.toString(), 1, Int::plus)
                        }
                    }
                    credit[key] = creditValue.coerceAtMost(3.0)
                }
            }
        }

        fun tick() {
            val next = schedule.firstOrNull { it.second == age }
            if (next != null) {
                phase?.let { log(it.name, "END") }
                when (next.first) {
                    "warmup" -> {
                        spawn()
                        phase = null
                    }
                    "end" -> {
                        finish("COMPLETE", null)
                        return
                    }
                    "war" -> {
                        rearm()
                        targets.forEach { spawnTarget(it) }
                        observeHits(true)
                    }
                    "ceasefire" -> observeHits(false)
                }
                if (next.first != "warmup") {
                    val created = Phase(next.first)
                    phases.add(created)
                    phase = created
                    log(next.first, "START")
                }
            }

            val current = phase
            if (current != null) {
                if (current.name == "war") {
                    if (age % 20 == 0) rearm()
                    manageTargets()
                    fire()
                }
                if (age % 10 == 0) {
                    current.projectiles.add(level.allEntities.count { it is Projectile })
                }
                current.wall.add((System.nanoTime() - tickStartNanos) / 1_000_000.0)
                val cpuNow = cpu()
                if (cpuNow >= 0L && tickStartCpu >= 0L) {
                    current.cpu.add((cpuNow - tickStartCpu) / 1_000_000.0)
                }
            }

            lostFixtures = fleet.keys.count { it.isRemoved || it.isWreck }
            age++
        }

        fun log(phase: String, event: String, vararg extra: Pair<String, Any>) {
            Mod.LOGGER.info(
                "BVP_STRESS {} {} {} {}",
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
                "startedUtc" to startedUtc,
                "completedUtc" to Instant.now().toString(),
                "wallSeconds" to (System.nanoTime() - started) / 1.0e9,
                "ticks" to age,
                "ground" to ground,
                "aircraft" to air,
                "lostFixtures" to lostFixtures,
                "notes" to notes,
                "phases" to phases.map { it.report() },
                "warKills" to kills,
                "warHits" to hits.entries
                    .sortedByDescending { it.value[2] }
                    .associate { (k, v) ->
                        k to linkedMapOf(
                            "hits" to v[0].toInt(),
                            "noDamage" to v[1].toInt(),
                            "damage" to v[2]
                        )
                    }
            )

            try {
                val dir = Path.of("logs", "bvp-stress")
                Files.createDirectories(dir)
                Files.writeString(
                    dir.resolve("$label.json"),
                    GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(report)
                )
            } catch (e: Exception) {
                Mod.LOGGER.error("BVP_STRESS report failed", e)
            } finally {
                observeHits(false)
                for (entity in level.allEntities.toList()) {
                    if (entity is Projectile || entity.tags.contains("bvp_stress_fixture")) {
                        entity.discard()
                    }
                }
                fleet.clear()
                for (pos in forced) {
                    level.setChunkForced(pos.x, pos.z, false)
                }
                forced.clear()
                player.abilities.invulnerable = player.isCreative
                player.onUpdateAbilities()
                log("run", status, "error" to (error ?: "none"))
                player.sendSystemMessage(Component.literal("Stress run $label: $status"))
                active = null
            }
        }

        inner class Target(val id: String, val point: Vec3) {
            var entity: VehicleEntity? = null
            var wreckedAt: Int = -1
            var respawnAt: Int = 0
        }
    }
}
