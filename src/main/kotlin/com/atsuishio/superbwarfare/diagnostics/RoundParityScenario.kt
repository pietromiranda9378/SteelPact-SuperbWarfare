package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.api.diagnostics.VehicleHitObserver
import com.atsuishio.superbwarfare.api.projectile.RoundManager
import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.mixins.EntityRandomAccessor
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.living.LivingDamageEvent
import net.minecraftforge.event.entity.living.LivingDeathEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries
import java.io.File
import java.lang.reflect.Field
import java.security.MessageDigest
import java.util.IdentityHashMap
import java.util.Random
import java.util.UUID
import kotlin.math.max

@EventBusSubscriber(modid = "superbwarfare")
object RoundParityScenario {
    private val SHOOTERS: List<String> = listOf(
        "berts_vehicle_pack:zsu23_4",
        "superbwarfare:bmp_2",
        "superbwarfare:bradley",
        "superbwarfare:lav_25",
        "berts_vehicle_pack:zsu23_4"
    )
    private val TARGETS: List<String> = listOf(
        "superbwarfare:bmp_2",
        "superbwarfare:bradley",
        "berts_vehicle_pack:zsu23_4",
        "superbwarfare:lav_150",
        "superbwarfare:lav_25",
        "superbwarfare:bmp_2"
    )
    private val GUN_ROUNDS: Set<String> = setOf("superbwarfare:projectile", "superbwarfare:small_cannon_shell")
    private const val SETTLE: Int = 40
    private const val TAIL: Int = 200
    private const val SEED: Long = 5978641L
    private var run: Run? = null
    private var spawned: Int = 0

    @SubscribeEvent
    fun commands(event: RegisterCommandsEvent) {
        if (!DebugFeaturePolicy.allowsDebugTools() || System.getProperty("sbw.lagbot") != "true") return
        event.dispatcher.register(
            Commands.literal("sbw_round_parity")
                .requires { it.hasPermission(2) }
                .then(
                    Commands.argument("label", StringArgumentType.word())
                        .then(
                            Commands.argument("mode", StringArgumentType.word())
                                .executes {
                                    start(
                                        it.source,
                                        StringArgumentType.getString(it, "label"),
                                        StringArgumentType.getString(it, "mode"),
                                        100
                                    )
                                }
                                .then(
                                    Commands.argument("fire", IntegerArgumentType.integer(1, 2000))
                                        .executes {
                                            start(
                                                it.source,
                                                StringArgumentType.getString(it, "label"),
                                                StringArgumentType.getString(it, "mode"),
                                                IntegerArgumentType.getInteger(it, "fire")
                                            )
                                        }
                                )
                        )
                )
        )
    }

    private fun start(source: CommandSourceStack, label: String, mode: String, fire: Int): Int {
        if (run != null) {
            source.sendFailure(Component.literal("PARITY already running"))
            return 0
        }
        val level = source.level
        val detached = mode == "on"
        ProjectileConfig.DETACHED_GUN_ROUNDS.set(detached)
        val rules = level.gameRules
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.server)
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, level.server)
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, level.server)
        rules.getRule(GameRules.RULE_RANDOMTICKING).set(0, level.server)

        val origin = BlockPos.containing(source.position)
        spawned = 0
        val r = Run(level, label, detached, fire, origin)

        for (cx in (origin.x - 72) shr 4..(origin.x + 72) shr 4) {
            for (cz in (origin.z - 16) shr 4..(origin.z + 224) shr 4) {
                level.setChunkForced(cx, cz, true)
            }
        }

        val bedrock = Blocks.BEDROCK.defaultBlockState()
        for (x in -64..64) {
            for (z in -8..204) {
                level.setBlock(origin.offset(x, -1, z), bedrock, 2)
            }
        }
        for (x in -64..64) {
            for (y in 0..48) {
                level.setBlock(origin.offset(x, y, 205), bedrock, 2)
            }
        }

        SHOOTERS.forEachIndexed { i, id ->
            val vehicle = spawn(
                level,
                id,
                Vec3(origin.x + (i - 2) * 9.0, origin.y.toDouble(), origin.z.toDouble())
            ) as? VehicleEntity
            if (vehicle != null) {
                vehicle.isInvulnerable = true
                r.shooters.add(vehicle)
                slot(r, vehicle, "S$i")
            }
        }

        TARGETS.forEachIndexed { i, id ->
            spawn(
                level,
                id,
                Vec3(origin.x + (i % 3 - 1) * 12.0, origin.y.toDouble(), origin.z + 60.0 + (i / 3) * 70.0)
            )?.let { entity ->
                r.targets.add(entity)
                slot(r, entity, "T$i")
            }
        }

        for (i in 0 until 3) {
            EntityType.IRON_GOLEM.create(level)?.let { golem ->
                golem.moveTo(origin.x + (i - 1) * 6.0, origin.y.toDouble(), origin.z + 100.0, 0.0f, 0.0f)
                golem.isNoAi = true
                golem.setPersistenceRequired()
                golem.uuid = UUID(5978642L, (spawned++).toLong())
                if (level.addFreshEntity(golem)) {
                    r.targets.add(golem)
                    slot(r, golem, "L$i")
                }
            }
        }

        run = r
        observe(r)
        source.sendSuccess(
            { Component.literal("PARITY $label started, ${r.shooters.size} shooters, ${r.targets.size} targets") },
            true
        )
        return 1
    }

    private fun spawn(level: ServerLevel, id: String, at: Vec3): Entity? {
        val type = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation(id)) ?: return null
        val entity = type.create(level) ?: return null
        entity.moveTo(at.x, at.y, at.z, 0.0f, 0.0f)
        entity.uuid = UUID(5978642L, (spawned++).toLong())
        return if (level.addFreshEntity(entity)) entity else null
    }

    private fun slot(r: Run, entity: Entity, name: String) {
        r.slots[entity] = name
        r.ordered.add(entity)
    }

    private fun name(r: Run, entity: Entity?): String {
        if (entity == null) return "-"
        r.slots[entity]?.let { return it }
        return if (entity in r.shots) {
            "#${r.shots[entity]}"
        } else {
            ForgeRegistries.ENTITY_TYPES.getKey(entity.type).toString()
        }
    }

    private fun log(r: Run, line: String) {
        r.lines.add("${r.age} $line")
    }

    private fun observe(r: Run) {
        VehicleHitObserver.setListener { vehicle, source, requested, lost ->
            val direct = source.directEntity
            log(
                r,
                "vhit ${name(r, vehicle)} by ${name(r, direct)} src=${source.msgId} req=$requested lost=$lost hp=${vehicle.health} at=${direct?.position()} v=${direct?.deltaMovement}"
            )
        }
        ProjectileHitDiagnostics.listener = ProjectileHitDiagnostics.Listener { projectile, target, path, hit ->
            if (hit != null) {
                log(r, "contact ${name(r, projectile)} -> ${name(r, target)} $path part=${hit.part()} point=${hit.point()}")
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun joined(event: EntityJoinLevelEvent) {
        val r = run ?: return
        val entity = event.entity
        if (event.level === r.level && !event.isCanceled && (entity is ProjectileEntity || entity is SmallCannonShellEntity)) {
            val id = r.shotCount++
            r.shots[entity] = id
            r.rounds.add(entity)
            seed(entity, 185337871L + id)
            entity.uuid = UUID(SEED, id.toLong())
            if (r.capturing) {
                aim(r, entity, id)
            }
            log(r, "spawn #$id ${ForgeRegistries.ENTITY_TYPES.getKey(entity.type)} at=${entity.position()} v=${entity.deltaMovement}")
        }
    }

    private fun aim(r: Run, round: Entity, shot: Int) {
        val alive = r.targets.filter { !it.isRemoved }
        if (alive.isEmpty()) return
        val target = alive[shot % alive.size]
        val sub = (shot / alive.size) % 9
        val box = target.boundingBox
        var aim = box.center.add((sub % 3 - 1) * 0.4 * box.xsize, (sub / 3 - 1) * 0.4 * box.ysize, 0.0)
        if (shot % 7 == 6) {
            aim = aim.add(0.0, 3.0, 0.0)
        }
        val speed = if (r.speed > 0.0) r.speed else round.deltaMovement.length().coerceAtLeast(1.0)
        val gravity = when (round) {
            is ProjectileEntity -> round.gravityPerTick().toDouble()
            is FastThrowableProjectile -> round.gravity.toDouble()
            else -> 0.0
        }
        val flight = aim.distanceTo(round.position()) / speed
        aim = aim.add(0.0, 0.5 * gravity * flight * flight, 0.0)
        val velocity = aim.subtract(round.position()).normalize().scale(speed)
        round.deltaMovement = velocity
        round.yRot = (-Mth.atan2(velocity.x, velocity.z) * (180.0 / Math.PI)).toFloat()
        round.xRot = (-Mth.atan2(velocity.y, velocity.horizontalDistance()) * (180.0 / Math.PI)).toFloat()
        round.yRotO = round.yRot
        round.xRotO = round.xRot
    }

    @SubscribeEvent
    fun damaged(event: LivingDamageEvent) {
        val r = run ?: return
        if (event.entity in r.slots) {
            val direct = event.source.directEntity
            log(
                r,
                "lhit ${name(r, event.entity)} by ${name(r, direct)} src=${event.source.msgId} amount=${event.amount} hp=${event.entity.health} at=${direct?.position()}"
            )
        }
    }

    @SubscribeEvent
    fun died(event: LivingDeathEvent) {
        val r = run ?: return
        if (event.entity in r.slots) {
            log(r, "death ${name(r, event.entity)} by ${name(r, event.source.directEntity)}")
        }
    }

    @SubscribeEvent
    fun tick(event: ServerTickEvent) {
        val r = run ?: return
        if (event.phase == Phase.START) {
            reseed(r)
            if (r.age >= SETTLE && r.age < SETTLE + r.fireTicks) {
                fire(r)
            }
            return
        }

        for (round in r.rounds) {
            val id = r.shots[round] ?: continue
            if (round.isRemoved && r.ended.add(id)) {
                log(
                    r,
                    "end #$id reason=${round.removalReason} at=${round.position()} v=${round.deltaMovement} age=${round.tickCount}"
                )
            }
        }

        for (entity in r.ordered) {
            val hp = when (entity) {
                is VehicleEntity -> entity.health
                is LivingEntity -> entity.health
                else -> continue
            }
            if (r.health.put(entity, hp) != hp) {
                log(r, "hp ${name(r, entity)} $hp")
            }
        }

        if (r.age % 20 == 0) {
            for (entity in r.ordered) {
                val hp = (entity as? VehicleEntity)?.health ?: (entity as? LivingEntity)?.health
                log(r, "state ${name(r, entity)} removed=${entity.isRemoved} at=${entity.position()} hp=$hp")
            }
        }

        r.peakDetached = max(r.peakDetached, RoundManager.count(r.level))
        r.peakStored = max(
            r.peakStored,
            r.rounds.count { !it.isRemoved && r.level.entities.get(it.id) === it }
        )

        r.age++
        if (r.age > SETTLE + r.fireTicks + TAIL) {
            finish(r)
        }
    }

    private fun seed(entity: Entity, seed: Long) {
        (entity as EntityRandomAccessor).`sbw$random`().setSeed(seed)
    }

    private fun reseed(r: Run) {
        val tick = r.age.toLong()
        r.level.random.setSeed(5978658935923L + tick)
        r.ordered.forEachIndexed { i, entity ->
            if (!entity.isRemoved) {
                seed(entity, SEED + i * 7919L + tick)
            }
        }
        runCatching {
            Math.random()
            val field = Class.forName("java.lang.Math\$RandomNumberGeneratorHolder").getDeclaredField("randomNumberGenerator")
            val unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe").also { it.isAccessible = true }
            val unsafe = unsafeField.get(null)
            val type = unsafe.javaClass
            val base = type.getMethod("staticFieldBase", Field::class.java).invoke(unsafe, field)
            val offset = type.getMethod("staticFieldOffset", Field::class.java).invoke(unsafe, field) as Long
            val random = type.getMethod("getObject", Any::class.java, Long::class.javaPrimitiveType).invoke(unsafe, base, offset) as Random
            random.setSeed(101636897L + tick)
            val seedField = Thread::class.java.getDeclaredField("threadLocalRandomSeed")
            val seedOffset = type.getMethod("objectFieldOffset", Field::class.java).invoke(unsafe, seedField) as Long
            type.getMethod("putLong", Any::class.java, Long::class.javaPrimitiveType, Long::class.javaPrimitiveType)
                .invoke(unsafe, Thread.currentThread(), seedOffset, 77722333L + tick)
        }.onFailure { error ->
            if (r.age == 0) {
                log(r, "math_random_reseed_failed $error")
            }
        }
    }

    private fun fire(r: Run) {
        r.capturing = true
        try {
            r.shooters.forEachIndexed { s, vehicle ->
                if (vehicle.isRemoved) return@forEachIndexed
                for ((name, data) in vehicle.gunDataMap) {
                    if (data.get(GunProp.PROJECTILE).itemId !in GUN_ROUNDS) continue
                    vehicle.modifyGunData(name) {
                        it.ammo.set(max(it.get(GunProp.MAGAZINE), 30))
                        it.heat.set(0.0)
                        it.overHeat.set(false)
                    }
                    r.speed = (data.get(GunProp.VELOCITY) as Number).toDouble()
                    val key = "$s/$name"
                    var owed = (r.credit[key] ?: 0.0) + data.get(GunProp.RPM).coerceAtLeast(1) / 1200.0
                    var fired = 0
                    while (owed >= 1.0 && fired < 3) {
                        owed--
                        fired++
                        val result = vehicle.vehicleShootResult(null, name, null, null)
                        log(r, "fire ${this.name(r, vehicle)} $name accepted=${result.isAccepted}")
                    }
                    r.credit[key] = owed.coerceAtMost(3.0)
                }
            }
        } finally {
            r.capturing = false
        }
    }

    private fun finish(r: Run) {
        log(r, "finish rounds=${r.shotCount} ended=${r.ended.size} detached_now=${RoundManager.count(r.level)}")
        for (entity in r.ordered) {
            val hp = (entity as? VehicleEntity)?.health ?: (entity as? LivingEntity)?.health
            log(r, "final ${name(r, entity)} removed=${entity.isRemoved} at=${entity.position()} hp=$hp")
        }

        VehicleHitObserver.setListener(null)
        ProjectileHitDiagnostics.listener = null
        run = null

        val text = r.lines.joinToString("\n", postfix = "\n")
        val file = File("parity", "${r.label}.txt")
        file.parentFile.mkdirs()
        file.writeText(text)

        val hash = MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val counts = r.lines.groupingBy { it.split(' ').getOrElse(1) { "" } }.eachCount()

        Mod.LOGGER.info(
            "PARITY {} mode={} rounds={} peak_detached={} peak_in_level={} counts={} sha256={}",
            r.label,
            if (r.detached) "on" else "off",
            r.shotCount,
            r.peakDetached,
            r.peakStored,
            counts,
            hash
        )
    }

    private class Run(
        val level: ServerLevel,
        val label: String,
        val detached: Boolean,
        val fireTicks: Int,
        val origin: BlockPos
    ) {
        val slots = IdentityHashMap<Entity, String>()
        val ordered = ArrayList<Entity>()
        val shooters = ArrayList<VehicleEntity>()
        val targets = ArrayList<Entity>()
        val credit = HashMap<String, Double>()
        val shots = IdentityHashMap<Entity, Int>()
        val rounds = ArrayList<Entity>()
        val ended = HashSet<Int>()
        val lines = ArrayList<String>()
        var shotCount: Int = 0
        var age: Int = 0
        var capturing: Boolean = false
        var speed: Double = 0.0
        var peakDetached: Int = 0
        var peakStored: Int = 0
        val health = IdentityHashMap<Entity, Float>()
    }
}
