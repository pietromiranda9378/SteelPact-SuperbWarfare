package com.atsuishio.superbwarfare.client.debug

import com.atsuishio.superbwarfare.tools.blast.BlastModel
import com.atsuishio.superbwarfare.tools.blast.BlastParameters
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.RenderType
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientCommandsEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix3f
import org.joml.Matrix4f
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object BlastRadiusDebug {
    private const val SHOW_TICKS: Int = 160
    private const val SEGMENTS: Int = 48

    var enabled: Boolean = false
        private set

    private val blasts = ArrayList<Blast>()

    private fun isAuthorized(mc: Minecraft = Minecraft.getInstance()): Boolean {
        return (mc.hasSingleplayerServer() && mc.isLocalServer()) ||
            (mc.player != null && mc.player!!.hasPermissions(2))
    }

    @SubscribeEvent
    fun onRegisterClientCommands(event: RegisterClientCommandsEvent) {
        event.dispatcher.register(
            Commands.literal("blastradius")
                .requires { isAuthorized() }
                .executes {
                    toggle(!enabled)
                    1
                }
                .then(
                    Commands.argument("state", StringArgumentType.word())
                        .suggests { _, b -> b.suggest("on").suggest("off").buildFuture() }
                        .executes { ctx ->
                            toggle(StringArgumentType.getString(ctx, "state").equals("on", ignoreCase = true))
                            1
                        }
                )
        )
    }

    private fun toggle(on: Boolean) {
        val mc = Minecraft.getInstance()
        if (on && !isAuthorized(mc)) {
            enabled = false
            synchronized(blasts) {
                blasts.clear()
            }
            mc.player?.displayClientMessage(
                Component.literal("Blast radius display requires operator permission (level 2) on multiplayer servers."),
                false
            )
            return
        }

        enabled = on
        if (!on) {
            synchronized(blasts) {
                blasts.clear()
            }
        }

        mc.player?.displayClientMessage(
            Component.literal(
                if (on) {
                    "Blast radius display ON: detonations show the inner (fireball) radius in red, infantry radius in orange"
                } else {
                    "Blast radius display OFF"
                }
            ),
            false
        )
    }

    @JvmStatic
    fun record(position: Vec3, fireballRadius: Double) {
        if (!enabled) return
        val mc = Minecraft.getInstance()
        if (!isAuthorized(mc)) {
            enabled = false
            synchronized(blasts) {
                blasts.clear()
            }
            return
        }
        val level = mc.level ?: return
        val p = BlastParameters.DEFAULT
        val severe = fireballRadius * p.severeK / p.fireballK
        val kg = BlastModel.chargeForRadius(fireballRadius, p.fireballK)
        synchronized(blasts) {
            blasts.add(Blast(position, fireballRadius, severe, level.gameTime + SHOW_TICKS))
        }
        val player = mc.player ?: return
        if (player.position().distanceTo(position) < 512.0) {
            val message = String.format(
                "Blast %.1f kg TNT: inner radius %.1f m, infantry radius %.1f m (%.0f m away)",
                kg,
                fireballRadius,
                severe,
                player.position().distanceTo(position)
            )
            player.displayClientMessage(Component.literal(message), false)
        }
    }

    @SubscribeEvent
    fun onRender(event: RenderLevelStageEvent) {
        if (event.stage != Stage.AFTER_PARTICLES || !enabled) return
        val mc = Minecraft.getInstance()
        if (!isAuthorized(mc)) {
            enabled = false
            synchronized(blasts) {
                blasts.clear()
            }
            return
        }
        val level = mc.level ?: return
        val now = level.gameTime
        val list = synchronized(blasts) {
            blasts.removeIf { it.until < now }
            blasts.toList()
        }
        if (list.isEmpty()) return

        val camera = event.camera.position
        val pose = event.poseStack
        val buffers = mc.renderBuffers().bufferSource()
        val lines = buffers.getBuffer(RenderType.lines())

        for (b in list) {
            pose.pushPose()
            pose.translate(b.position.x - camera.x, b.position.y - camera.y, b.position.z - camera.z)
            sphere(lines, pose, b.fireball.toFloat(), 1.0F, 0.15F, 0.1F, 1.0F)
            sphere(lines, pose, b.severe.toFloat(), 1.0F, 0.6F, 0.1F, 0.45F)
            pose.popPose()
        }

        buffers.endBatch(RenderType.lines())
    }

    private fun sphere(
        c: VertexConsumer,
        pose: PoseStack,
        r: Float,
        red: Float,
        green: Float,
        blue: Float,
        alpha: Float
    ) {
        val m: Matrix4f = pose.last().pose()
        val n: Matrix3f = pose.last().normal()

        fun ring(point: (Double) -> Triple<Float, Float, Float>) {
            for (i in 0 until SEGMENTS) {
                val a = point(Math.PI * 2.0 * i / SEGMENTS)
                val b = point(Math.PI * 2.0 * (i + 1) / SEGMENTS)
                val dx = b.first - a.first
                val dy = b.second - a.second
                val dz = b.third - a.third
                val len = sqrt((dx * dx + dy * dy + dz * dz).toDouble()).toFloat().coerceAtLeast(1.0E-6F)
                c.vertex(m, a.first, a.second, a.third)
                    .color(red, green, blue, alpha)
                    .normal(n, dx / len, dy / len, dz / len)
                    .endVertex()
                c.vertex(m, b.first, b.second, b.third)
                    .color(red, green, blue, alpha)
                    .normal(n, dx / len, dy / len, dz / len)
                    .endVertex()
            }
        }

        ring { t -> Triple((r * cos(t)).toFloat(), 0.0F, (r * sin(t)).toFloat()) }
        ring { t -> Triple((r * cos(t)).toFloat(), (r * sin(t)).toFloat(), 0.0F) }
        ring { t -> Triple(0.0F, (r * cos(t)).toFloat(), (r * sin(t)).toFloat()) }

        for (lat in doubleArrayOf(-0.6, -0.3, 0.3, 0.6)) {
            val y = (r * sin(lat * Math.PI / 2.0)).toFloat()
            val rr = (r * cos(lat * Math.PI / 2.0)).toFloat()
            ring { t -> Triple((rr * cos(t)).toFloat(), y, (rr * sin(t)).toFloat()) }
        }
    }

    private class Blast(
        val position: Vec3,
        val fireball: Double,
        val severe: Double,
        val until: Long
    )
}
