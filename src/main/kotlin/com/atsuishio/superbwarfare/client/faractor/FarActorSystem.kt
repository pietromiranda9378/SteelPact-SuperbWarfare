package com.atsuishio.superbwarfare.client.faractor

import com.atsuishio.superbwarfare.compat.SteelPactFactionBridge
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.NetworkRegistry
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import kotlinx.serialization.Serializable
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.LightTexture
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Pose
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.event.ClientPlayerNetworkEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.network.NetworkEvent
import net.minecraftforge.network.PacketDistributor
import org.joml.Matrix4f
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Supplier
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Serializable
data class FarActorEntry(
    val entityId: Int,
    val x: Double,
    val y: Double,
    val z: Double,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    val yRot: Float,
    val crouching: Boolean,
    val crawling: Boolean,
    val allied: Boolean,
    val isBot: Boolean,
)

@Serializable
data class FarActorFrameMessage(
    val entries: List<FarActorEntry>,
) : ClientPacketPayload() {
    override fun handler(context: Supplier<NetworkEvent.Context>) {
        FarActorClient.onFrame(entries)
    }
}

@Mod.EventBusSubscriber(modid = "superbwarfare")
object FarActorPublisher {
    private var tickCounter = 0
    private var soldierBotClass: Class<*>? = null
    private var soldierChecked = false

    private fun getSoldierBotClass(): Class<*>? {
        if (!soldierChecked) {
            soldierChecked = true
            soldierBotClass = runCatching {
                Class.forName("com.steelpact.mapfrontiers.entity.EntitySoldierBot")
            }.getOrNull()
        }
        return soldierBotClass
    }

    @SubscribeEvent
    fun onServerTick(event: TickEvent.ServerTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        tickCounter++
        if (tickCounter % 3 != 0) return

        val server = event.server ?: return
        val botCls = getSoldierBotClass()

        for (level in server.allLevels) {
            val viewers = level.players()
            if (viewers.isEmpty()) continue

            val actors = ArrayList<LivingEntity>(viewers.size + 16)
            for (p in viewers) {
                if (p.isAlive && !p.isSpectator) actors.add(p)
            }
            if (botCls != null) {
                for (e in level.allEntities) {
                    if (e is LivingEntity && e.isAlive && botCls.isInstance(e)) {
                        actors.add(e)
                    }
                }
            }
            if (actors.isEmpty()) continue

            for (viewer in viewers) {
                if (!viewer.isAlive) continue
                val list = ArrayList<FarActorEntry>()
                for (actor in actors) {
                    if (actor === viewer) continue
                    val distSqr = actor.distanceToSqr(viewer)
                    if (distSqr < 56.0 * 56.0 || distSqr > 4096.0 * 4096.0) continue

                    // At >= 2000m, server-side FOV pre-filter to save bandwidth
                    if (distSqr >= 2000.0 * 2000.0) {
                        val toActor = actor.eyePosition.subtract(viewer.eyePosition).normalize()
                        val dot = viewer.lookAngle.dot(toActor)
                        if (dot < 0.15) continue
                    }

                    val dm = actor.deltaMovement
                    list.add(
                        FarActorEntry(
                            entityId = actor.id,
                            x = actor.x,
                            y = actor.y,
                            z = actor.z,
                            vx = dm.x.toFloat(),
                            vy = dm.y.toFloat(),
                            vz = dm.z.toFloat(),
                            yRot = actor.yRot,
                            crouching = actor.isCrouching || actor.pose == Pose.CROUCHING,
                            crawling = actor.isVisuallyCrawling || actor.pose == Pose.SWIMMING,
                            allied = SteelPactFactionBridge.areFriendly(viewer, actor),
                            isBot = actor !is ServerPlayer,
                        )
                    )
                }
                if (list.isNotEmpty()) {
                    NetworkRegistry.PACKET_HANDLER.send(
                        PacketDistributor.PLAYER.with { viewer },
                        FarActorFrameMessage(list),
                    )
                }
            }
        }
    }
}

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = "superbwarfare", value = [Dist.CLIENT])
object FarActorClient {
    private class TrackedActor(
        var entry: FarActorEntry,
        var receivedMs: Long,
    )

    private val actors = ConcurrentHashMap<Int, TrackedActor>()
    private var voxyChecked = false
    private var voxyConfigInstance: Any? = null
    private var voxySectionRenderField: java.lang.reflect.Field? = null

    fun onFrame(entries: List<FarActorEntry>) {
        val now = System.currentTimeMillis()
        val seen = HashSet<Int>(entries.size)
        for (e in entries) {
            seen.add(e.entityId)
            actors[e.entityId] = TrackedActor(e, now)
        }
        actors.entries.removeIf { !seen.contains(it.key) && (now - it.value.receivedMs) > 2500L }
    }

    @SubscribeEvent
    fun onLogout(event: ClientPlayerNetworkEvent.LoggingOut) {
        actors.clear()
    }

    private fun resolveMaxDistanceBlocks(): Double {
        if (!voxyChecked) {
            voxyChecked = true
            runCatching {
                val cls = Class.forName("me.cortex.voxy.client.config.VoxyConfig")
                val fCfg = cls.getField("CONFIG")
                voxyConfigInstance = fCfg.get(null)
                voxySectionRenderField = cls.getField("sectionRenderDistance")
            }
        }
        val cfg = voxyConfigInstance
        val fld = voxySectionRenderField
        if (cfg != null && fld != null) {
            val sections = runCatching { (fld.get(cfg) as? Number)?.toInt() ?: 0 }.getOrDefault(0)
            if (sections > 0) {
                return sections * 32.0
            }
        }
        val mc = Minecraft.getInstance()
        val vanillaDist = mc.options.renderDistance().get() * 16.0
        return max(1536.0, vanillaDist * 4.0)
    }

    @SubscribeEvent
    fun onRenderLevel(event: RenderLevelStageEvent) {
        if (event.stage != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return
        if (actors.isEmpty()) return

        val mc = Minecraft.getInstance()
        val level = mc.level ?: return
        val player = mc.player ?: return
        val now = System.currentTimeMillis()
        actors.entries.removeIf { (now - it.value.receivedMs) > 2500L }
        if (actors.isEmpty()) return

        val camPos = event.camera.position
        val camLook = Vec3(event.camera.lookVector)
        val maxDist = resolveMaxDistanceBlocks()
        val maxDistSqr = maxDist * maxDist
        val fovHalfDeg = (mc.options.fov().get().toDouble() * 0.65) + 14.0

        val poseStack = event.poseStack
        var buf: com.mojang.blaze3d.vertex.BufferBuilder? = null
        var posePushed = false
        var matrix: Matrix4f? = null
        var completed = false

        try {
            for ((id, tracked) in actors) {
                if (level.getEntity(id) != null) continue
                val e = tracked.entry
                val dtTicks = min(6.0, (now - tracked.receivedMs) / 50.0)
                val px = e.x + e.vx * dtTicks
                val py = e.y + e.vy * dtTicks
                val pz = e.z + e.vz * dtTicks

                val dx = px - camPos.x
                val dy = (py + 1.0) - camPos.y
                val dz = pz - camPos.z
                val d2 = dx * dx + dy * dy + dz * dz
                if (d2 > maxDistSqr || d2 < 36.0 * 36.0) continue

                // Aggressive culling at >= 2000m: FOV + line-of-sight block occlusion
                if (d2 >= 2000.0 * 2000.0) {
                    val targetVec = Vec3(dx, dy, dz).normalize()
                    val angle = Math.toDegrees(acos(camLook.dot(targetVec).coerceIn(-1.0, 1.0)))
                    if (angle > fovHalfDeg) continue
                    val hit = level.clip(ClipContext(camPos, Vec3(px, py + 1.2, pz), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
                    if (hit.type == HitResult.Type.BLOCK) continue
                }

                if (buf == null) {
                    poseStack.pushPose()
                    posePushed = true
                    poseStack.translate(-camPos.x, -camPos.y, -camPos.z)
                    matrix = poseStack.last().pose()

                    RenderSystem.enableBlend()
                    RenderSystem.defaultBlendFunc()
                    RenderSystem.enableDepthTest()
                    RenderSystem.setShader { GameRenderer.getPositionColorShader() }

                    val builder = Tesselator.getInstance().builder
                    builder.begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR)
                    buf = builder
                }

                val h = if (e.crawling) 0.55f else if (e.crouching) 1.35f else 1.80f
                val r = if (e.allied) 0.22f else 0.72f
                val g = if (e.allied) 0.85f else 0.25f
                val b = if (e.allied) 0.35f else 0.22f
                emitActorBox(buf, matrix!!, px.toFloat(), py.toFloat(), pz.toFloat(), 0.32f, h, r, g, b, 0.92f)
            }
            completed = true
        } finally {
            val activeBuf = buf
            try {
                if (activeBuf != null) {
                    if (completed) {
                        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(activeBuf.end())
                    } else if (activeBuf.building()) {
                        activeBuf.end().release()
                    }
                    RenderSystem.disableBlend()
                }
            } finally {
                if (posePushed) {
                    poseStack.popPose()
                }
            }
        }
    }

    private fun emitActorBox(
        buf: com.mojang.blaze3d.vertex.BufferBuilder,
        m: Matrix4f,
        x: Float,
        y: Float,
        z: Float,
        hw: Float,
        h: Float,
        r: Float,
        g: Float,
        b: Float,
        a: Float,
    ) {
        val x0 = x - hw
        val x1 = x + hw
        val y0 = y
        val y1 = y + h
        val z0 = z - hw
        val z1 = z + hw

        // Front / Back / Left / Right / Top faces
        buf.vertex(m, x0, y0, z1).color(r, g, b, a).endVertex()
        buf.vertex(m, x1, y0, z1).color(r, g, b, a).endVertex()
        buf.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex()
        buf.vertex(m, x0, y1, z1).color(r, g, b, a).endVertex()

        buf.vertex(m, x1, y0, z0).color(r, g, b, a).endVertex()
        buf.vertex(m, x0, y0, z0).color(r, g, b, a).endVertex()
        buf.vertex(m, x0, y1, z0).color(r, g, b, a).endVertex()
        buf.vertex(m, x1, y1, z0).color(r, g, b, a).endVertex()

        buf.vertex(m, x0, y0, z0).color(r, g, b, a).endVertex()
        buf.vertex(m, x0, y0, z1).color(r, g, b, a).endVertex()
        buf.vertex(m, x0, y1, z1).color(r, g, b, a).endVertex()
        buf.vertex(m, x0, y1, z0).color(r, g, b, a).endVertex()

        buf.vertex(m, x1, y0, z1).color(r, g, b, a).endVertex()
        buf.vertex(m, x1, y0, z0).color(r, g, b, a).endVertex()
        buf.vertex(m, x1, y1, z0).color(r, g, b, a).endVertex()
        buf.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex()

        buf.vertex(m, x0, y1, z1).color(r, g, b, a).endVertex()
        buf.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex()
        buf.vertex(m, x1, y1, z0).color(r, g, b, a).endVertex()
        buf.vertex(m, x0, y1, z0).color(r, g, b, a).endVertex()
    }
}
