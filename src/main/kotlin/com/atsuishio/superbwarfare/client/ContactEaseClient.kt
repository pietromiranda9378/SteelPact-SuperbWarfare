package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.BulletHitBox
import com.atsuishio.superbwarfare.api.projectile.ContactEase
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

internal object ContactEaseClient {
   private final val seen: <unrepresentable> = LinkedHashMap<Integer, ContactEaseClient.Seen>() {
      {
         super(256, 0.75F, false)
      }

      @Override
      protected boolean removeEldestEntry(Entry<Integer, ContactEaseClient.Seen> eldest) {
         return this.size() > 4096
      }
   }

   private final val latencyUnknown: HashSet<UUID> = HashSet()
   private const val BODY_REACH: Double = 1.5

   @JvmStatic
   public fun predictionArrived(level: Level, round: Entity, sync: SmoothedBallisticProjectile, step: Int, point: Vec3) {
      val body: Entity = INSTANCE.bodyAt(level, round, sync, point)
      val serverStep: Int = sync.clientServerStep()
      if (body != null && serverStep != null) {
         seen.put(round.getId(), ContactEaseClient.Seen(step, body.getId(), INSTANCE.lastMove(body), Math.max(1, step - (serverStep + 1))))
      } else {
         seen.remove(round.getId())
      }
   }

   @JvmStatic
   public fun exactPointArrived(level: Level, round: Entity, sync: SmoothedBallisticProjectile) {
      val prediction: ContactEaseClient.Seen = seen.remove(round.getId()) as ContactEaseClient.Seen
      val var10000: ContactEase.Stop = sync.clientContactStop()
      if (var10000 != null) {
         val atPrediction: ContactEaseClient.Seen = if (prediction != null)
            (if (var10000.fromPrediction && prediction.getStep() == var10000.step) prediction else null)
            else
            null
         val body: Entity = if (var10000.fromPrediction)
            (if (atPrediction != null) level.getEntity(atPrediction.getBodyId()) else null)
            else
            level.getEntity(var10000.entityId)
         val var16: Vec3 = if (body != null) INSTANCE.lastMove(body) else null
         val var17: ContactEase.Allowance = ContactEase.allowance(
            var10000,
            round is ProjectileEntity,
            INSTANCE.otherPlayerPingTicks(level, sync),
            if (var16 != null) var16.length() else 0.0,
            if (atPrediction != null) atPrediction.getVelocity() else null,
            var16,
            if (atPrediction != null) atPrediction.getTicksAhead() else 1
         )
         if (var17 != null) {
            val var18: ProjectileDrawReport = ProjectileDrawReport.INSTANCE
            val var10001: UUID = round.getUUID()
            var18.expectEase(var10001, var17, System.nanoTime())
         }
      }
   }

   @JvmStatic
   public fun clear() {
      seen.clear()
      latencyUnknown.clear()
   }

   private fun otherPlayerPingTicks(level: Level, sync: SmoothedBallisticProjectile): Int? {
      val var10000: Int = sync.clientShooterId()
      val var9: Entity = if (var10000 != null) level.getEntity(var10000.intValue()) else null
      val var10: Player = var9 as? Player
      if ((var9 as? Player) == null) {
         return null
      } else {
         val minecraft: Minecraft = Minecraft.getInstance()
         if (var10 === minecraft.player) {
            return null
         } else {
            val var11: ClientPacketListener = minecraft.getConnection()
            val var8: PlayerInfo = if (var11 != null) var11.getPlayerInfo(var10.getUUID()) else null
            if (var8 == null) {
               if (latencyUnknown.add(var10.getUUID())) {
                  Mod.LOGGER
                     .warn(
                        "[SBW PROJECTILE] No tab-list entry for player {} ({}): its latency is unknown, its shots get no lag-compensation allowance (moves back stay the ERROR)",
                        var10.getName().getString(),
                        var10.getUUID()
                     )
               }

               return null
            } else {
               return BulletHitBox.pingTicks(var8.getLatency())
            }
         }
      }
   }

   private fun bodyAt(level: Level, round: Entity, sync: SmoothedBallisticProjectile, point: Vec3): Entity? {
      val shooterId: Int = sync.clientShooterId()
      var best: Entity = null
      var bestDistance: Double = 1.5

      for (Entity e : level.getEntities(round, AABB(point, point).inflate(3.5), ContactEaseClient::bodyAt$lambda$4)) {
         val var10000: Int = e.getId()
         if (shooterId != null) {
            if (var10000 == shooterId) {
               continue
            }
         }

         val var10001: AABB = e.getBoundingBox()
         val d: Double = this.distanceToBox(var10001, point)
         if (d <= bestDistance) {
            best = e
            bestDistance = d
         }
      }

      return best
   }

   private fun distanceToBox(box: AABB, p: Vec3): Double {
      val dx: Double = Math.max(box.minX - p.x, Math.max(0.0, p.x - box.maxX))
      val dy: Double = Math.max(box.minY - p.y, Math.max(0.0, p.y - box.maxY))
      val dz: Double = Math.max(box.minZ - p.z, Math.max(0.0, p.z - box.maxZ))
      return Math.sqrt(dx * dx + dy * dy + dz * dz)
   }

   private fun lastMove(e: Entity): Vec3 {
      return Vec3(e.getX() - e.xOld, e.getY() - e.yOld, e.getZ() - e.zOld)
   }

   @JvmStatic
   fun `bodyAt$lambda$3`(it: Entity): Boolean {
      return it.isPickable() && !it.isSpectator() && it.isAlive()
   }

   @JvmStatic
   fun `bodyAt$lambda$4`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   private class Seen(step: Int, bodyId: Int, velocity: Vec3, ticksAhead: Int) {
      public final val step: Int
      public final val bodyId: Int
      public final val velocity: Vec3
      public final val ticksAhead: Int

      init {
         this.step = step
         this.bodyId = bodyId
         this.velocity = velocity
         this.ticksAhead = ticksAhead
      }
   }
}
