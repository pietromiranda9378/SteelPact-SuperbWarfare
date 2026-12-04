package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.BallisticPass.Step
import com.atsuishio.superbwarfare.api.projectile.ClientImpactClip.BodyTest
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import java.util.LinkedHashMap
import java.util.WeakHashMap
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

object ServerImpactLookahead {
    private val scratch: ThreadLocal<Scratch> = ThreadLocal.withInitial(::Scratch)
    const val STEPS: Int = 9

    @JvmStatic
    var wrongPredictions: Long = 0
        private set

    private val withdrawnByCause = LinkedHashMap<String, Int>()
    private var lastWithdrawnReport: Long = Long.MIN_VALUE

    @JvmStatic
    var withdrawnPredictions: Long = 0
        private set

    private val blockClipCaches = WeakHashMap<Entity, BlockClipCache<LevelChunk>>()

    @JvmStatic
    var blockClipsReused: Long = 0
        private set

    @JvmStatic
    var blockClipsComputed: Long = 0
        private set

    private val PASS_EVERY_BODY: (Entity, Vec3, Vec3) -> Boolean = { _, _, _ -> true }

    @JvmOverloads
    @JvmStatic
    fun reportWrong(
        level: ServerLevel,
        round: Entity,
        prediction: Prediction,
        contactThisStep: Boolean,
        deviated: Boolean,
        stepStart: Vec3?,
        passDetail: String? = null
    ) {
        val cause = when {
            contactThisStep && passDetail != null -> "the round touched something and flew on: $passDetail"
            contactThisStep && deviated -> "the round touched it and was deflected (ricochet / armor deflection)"
            contactThisStep -> "the round touched something and flew on (passed through)"
            stepStart != null && stepStart.distanceToSqr(prediction.from) > 0.25 -> {
                val dist = java.lang.String.format("%.1f", stepStart.distanceTo(prediction.from))
                "the path changed before that step (it started $dist blocks from the predicted start)"
            }
            prediction.entityId >= 0 -> {
                val target = level.getEntity(prediction.entityId)
                when {
                    target == null || target.isRemoved -> "the predicted target is gone"
                    target.boundingBox.inflate(0.5).contains(prediction.point) -> "the predicted target is still there but the step did not hit it"
                    else -> {
                        val dist = java.lang.String.format("%.1f", target.boundingBox.center.distanceTo(prediction.point))
                        "the predicted target moved ($dist blocks from the point)"
                    }
                }
            }
            else -> {
                val probe = BlockPos.containing(prediction.point.add(prediction.point.subtract(prediction.from).normalize().scale(0.01)))
                if (ProjectileCollisionQueries.blockState(level, probe).isAir) "the predicted block is gone" else "terrain the step did not hit"
            }
        }

        wrongPredictions++
        val targetLabel = if (prediction.entityId >= 0) {
            val entityName = level.getEntity(prediction.entityId)?.let { EntityType.getKey(it.type) } ?: "entity ${prediction.entityId}"
            "on $entityName"
        } else {
            "on terrain"
        }
        Mod.LOGGER.warn(
            "[SBW PROJECTILE] Predicted contact did not happen: {} {} step {} at ({}, {}, {}) {}: {}",
            EntityType.getKey(round.type),
            round.stringUUID,
            prediction.step,
            java.lang.String.format("%.2f", prediction.point.x),
            java.lang.String.format("%.2f", prediction.point.y),
            java.lang.String.format("%.2f", prediction.point.z),
            targetLabel,
            cause
        )
    }

    @JvmStatic
    fun reportWithdrawn(cause: String) {
        withdrawnPredictions++
        withdrawnByCause.merge(cause, 1, Int::plus)
    }

    @JvmStatic
    fun flushWithdrawn(nowNs: Long, force: Boolean) {
        if (withdrawnByCause.isEmpty()) return
        if (!force && lastWithdrawnReport != Long.MIN_VALUE && nowNs - lastWithdrawnReport < 10_000_000_000L) return
        lastWithdrawnReport = nowNs
        val total = withdrawnByCause.values.sum()
        val detail = withdrawnByCause.entries.joinToString("; ") { "${it.value} x ${it.key}" }
        Mod.LOGGER.warn("[SBW PROJECTILE] Predicted contacts withdrawn: {} ({})", total, detail)
        withdrawnByCause.clear()
    }

    @JvmStatic
    fun tracked(level: ServerLevel, round: Entity): Boolean {
        val tracked = (level.chunkSource.chunkMap as FarProjectileChunkMapAccessor).`sbw$trackedEntities`()[round.id]
            as? FarProjectileTrackedEntityAccessor ?: return false
        return tracked.`sbw$seenBy`().isNotEmpty()
    }

    @JvmOverloads
    @JvmStatic
    fun predict(
        level: ServerLevel,
        round: Entity,
        ballistic: SmoothedBallisticProjectile,
        shooterId: Int,
        shooterRootId: Int,
        blocks: ((ClipContext) -> BlockHitResult)?,
        bodies: BodyTest,
        passes: ((Entity, Vec3, Vec3) -> Boolean)? = null
    ): Prediction? {
        if (ordinaryHorizonAbsent(level, round, ballistic)) {
            blockClipCaches.remove(round)
            return null
        }

        val reusable = scratch.get()
        val work = if (reusable.inUse) Scratch() else reusable
        work.inUse = true
        var usedCache: BlockClipCache<LevelChunk>? = null

        return try {
            ProjectileCollisionQueries.withLoadedColumns(level, round) {
                val cachedClip: ((ClipContext) -> BlockHitResult)? = blocks?.let { clipFn ->
                    { context: ClipContext ->
                        val cache = usedCache ?: blockClipCaches.getOrPut(round) {
                            BlockClipCache { chunk -> (chunk as BlockEpochHolder).`sbw$blockEpoch`() }
                        }.also { usedCache = it }

                        val before = cache.reused
                        val hit = cache.clip(
                            context.from,
                            context.to,
                            { key -> chunkAt(level, work, key) },
                            { clipFn(context) }
                        )
                        if (before == cache.reused) {
                            blockClipsComputed++
                        } else {
                            blockClipsReused++
                        }
                        hit
                    }
                }
                predictPaths(level, round, ballistic, shooterId, shooterRootId, work, cachedClip, bodies, passes)
            }
        } finally {
            if (usedCache == null) {
                blockClipCaches.remove(round)
            } else {
                usedCache!!.commit()
            }
            work.columns.clear()
            work.inUse = false
        }
    }

    private fun ordinaryHorizonAbsent(level: ServerLevel, round: Entity, ballistic: SmoothedBallisticProjectile): Boolean {
        if (ballistic !== round) return false
        if (round.javaClass === SmallCannonShellEntity::class.java) {
            val shell = round as SmallCannonShellEntity
            if (shell.hasPhysicalRocketMotor() || shell.rocketMotorFlight() != null) {
                return false
            }
        } else if (round.javaClass !== ProjectileEntity::class.java) {
            return false
        }

        val p = round.position()
        val v = round.deltaMovement
        return absentHorizon(p, v) { x0, z0, x1, z1 ->
            ProjectileColumnResidency.definitelyAbsent(level, x0, z0, x1, z1)
        }
    }

    internal inline fun absentHorizon(p: Vec3, v: Vec3, absent: (Double, Double, Double, Double) -> Boolean): Boolean {
        if (!finite(p) || !finite(v) || abs(v.x) > 4096.0 || abs(v.z) > 4096.0) {
            return false
        }
        val endX = p.x + STEPS * v.x
        val endZ = p.z + STEPS * v.z
        if (maxOf(abs(p.x), abs(endX)) > 3.0000001E7 || maxOf(abs(p.z), abs(endZ)) > 3.0000001E7) {
            return false
        }
        val pad = 2.000001
        return absent(minOf(p.x, endX) - pad, minOf(p.z, endZ) - pad, maxOf(p.x, endX) + pad, maxOf(p.z, endZ) + pad)
    }

    private fun chunkAt(level: ServerLevel, work: Scratch, key: Long): LevelChunk? {
        val columns = work.columns
        if (!columns.containsKey(key)) {
            columns.put(key, level.chunkSource.getChunkNow(ChunkPos.getX(key), ChunkPos.getZ(key)))
        }
        return columns.get(key)
    }

    private fun predictPaths(
        level: ServerLevel,
        round: Entity,
        ballistic: SmoothedBallisticProjectile,
        shooterId: Int,
        shooterRootId: Int,
        work: Scratch,
        blocks: ((ClipContext) -> BlockHitResult)?,
        bodies: BodyTest,
        passes: ((Entity, Vec3, Vec3) -> Boolean)?
    ): Prediction? {
        val excluded: (Entity) -> Boolean = { e ->
            e.id == shooterId || (shooterRootId >= 0 && e.rootVehicle.id == shooterRootId)
        }
        val standardBullet = round.javaClass === ProjectileEntity::class.java && ballistic === round
        var start = round.position()
        var velocity = round.deltaMovement
        var decided = 0
        val passed = PassedBody()
        ballistic.passedBodyExcludedOn(round.tickCount + 1).takeIf { it >= 0 }?.let {
            passed.passed(it, round.tickCount)
        }

        while (decided < STEPS) {
            val path = work.path
            val velocities = work.velocity
            val terrain = work.terrain
            path[0] = start
            var stepVelocity = velocity
            var steps = 0
            var mayHitBody = false
            var mayHitBlock = false

            while (decided + steps < STEPS) {
                val from = path[steps]!!
                val to = from.add(stepVelocity)
                if (!finite(to)) break

                val inBuild = ProjectileTerrainBounds.intersects(
                    from.y,
                    from.y,
                    stepVelocity.y,
                    0,
                    2.0,
                    level.minBuildHeight,
                    level.maxBuildHeight
                )
                val coverage = ProjectileClearTerrain.sweep(level, from, to) { key -> chunkAt(level, work, key) }

                terrain[steps] = inBuild && blocks != null && coverage === ProjectileClearTerrain.Coverage.UNKNOWN
                if (terrain[steps]) mayHitBlock = true
                if (coverage !== ProjectileClearTerrain.Coverage.NO_RESIDENT_COLUMN) mayHitBody = true

                velocities[steps] = stepVelocity
                path[++steps] = to
                val nextTick = round.tickCount + decided + steps
                stepVelocity = if (standardBullet && coverage !== ProjectileClearTerrain.Coverage.UNKNOWN) {
                    ballistic.ballisticStepAt(nextTick, stepVelocity)
                } else {
                    ballistic.ballisticStepThrough(from, to, stepVelocity, nextTick, ballistic.touchesWaterAt(from))
                }
            }

            if (steps == 0 || (!mayHitBody && !mayHitBlock)) return null

            val candidates = loadedEntities(level, round, path, steps, work.sweeps, excluded)
            if (!mayHitBlock && candidates.isEmpty()) return null

            var outcome = PathOutcome.CLEAR
            for (k in 1..steps) {
                val from = path[k - 1]!!
                val step = round.tickCount + decided + k
                val stepPasses = if (ballistic.bodiesPassOnStep(step)) PASS_EVERY_BODY else passes
                val passedId = passed.excludedOn(step)
                val stepExcluded: (Entity) -> Boolean = if (passedId < 0) excluded else { e -> excluded(e) || e.id == passedId }
                val stepBlocks = if (terrain[k - 1]) blocks else null
                if (stepBlocks != null || candidates.isNotEmpty()) {
                    val contact = ClientImpactClip.clipStep(
                        level,
                        round,
                        from,
                        path[k]!!,
                        stepExcluded,
                        stepBlocks,
                        if (candidates.isEmpty()) null else bodies,
                        { candidates },
                        stepPasses,
                        decided + k
                    )
                    if (contact != null) {
                        if (!contact.passes) {
                            outcome = PathOutcome(
                                Prediction(step, contact.point, contact.entity?.id ?: -1, from),
                                null,
                                k
                            )
                            break
                        }
                        val v = velocities[k - 1]!!
                        val factor = ballistic.contactPassVelocityFactor(contact.entity, contact.point, from, v)
                        if (factor != 1.0) {
                            passed.passed(contact.entity.id, step)
                            outcome = PathOutcome(null, BallisticPass.after(ballistic, from, v, factor, step), k)
                            break
                        }
                    }
                }
            }

            outcome.prediction?.let { return it }
            val pass = outcome.pass ?: return null
            start = pass.end
            velocity = pass.velocity
            decided += outcome.steps
        }
        return null
    }

    private fun loadedEntities(
        level: ServerLevel,
        round: Entity,
        path: Array<Vec3?>,
        steps: Int,
        sweeps: Array<AABB?>,
        excluded: (Entity) -> Boolean
    ): List<Entity> {
        for (k in 0 until steps) {
            sweeps[k] = AABB(path[k]!!, path[k + 1]!!).inflate(1.0)
        }
        var bounds = sweeps[0]!!
        for (k in 1 until steps) {
            bounds = bounds.minmax(sweeps[k]!!)
        }
        return level.getEntities(round, bounds) { entity ->
            !excluded(entity)
                && entity.isPickable
                && !entity.isSpectator
                && entity.isAlive
                && ProjectileCollisionQueries.allowsInteraction(level, entity.x, entity.z)
                && (0 until steps).any { sweeps[it]!!.intersects(entity.boundingBox) }
        }
    }

    private fun finite(v: Vec3): Boolean {
        return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
    }

    private class PathOutcome(val prediction: Prediction?, val pass: Step?, val steps: Int) {
        companion object {
            val CLEAR = PathOutcome(null, null, 0)
        }
    }

    class Prediction(val step: Int, val point: Vec3, val entityId: Int, val from: Vec3)

    private class Scratch {
        val columns = Long2ObjectOpenHashMap<LevelChunk?>()
        val path = arrayOfNulls<Vec3>(STEPS + 1)
        val velocity = arrayOfNulls<Vec3>(STEPS)
        val terrain = BooleanArray(STEPS)
        val sweeps = arrayOfNulls<AABB>(STEPS)
        var inUse: Boolean = false
    }
}
