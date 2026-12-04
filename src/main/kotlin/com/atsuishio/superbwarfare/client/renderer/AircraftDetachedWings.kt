package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingHandlingProfile
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.client.particle.AircraftCombatParticles
import com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Surface
import com.atsuishio.superbwarfare.compat.voxy.ClientDebrisTerrain
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import java.util.ArrayList
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.Random
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import kotlin.jvm.functions.Function2
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4d
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Quaternionf
import org.joml.Vector3d
import org.joml.Vector3f

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftDetachedWings {
   private final val pieces: LinkedHashMap<
      com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Key,
      com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Part
   > = LinkedHashMap()
   private final val observed: LinkedHashMap<com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Key, Long> = LinkedHashMap()
   private final var world: Any?
   private final var clock: Long
   private final var lastRenderDiagnostic: Long = java.lang.Long.MIN_VALUE
   private final val random: Random = Random()
   private const val SIBLING_OVERLAP: Double = 0.1
   private const val SAMPLE_PROBE: Double = 1.25
   private const val SECTION_SIDES: Int = 32
   private const val TURRET_SIDE: Int = -1
   private const val TURRET_CAPTURE_WINDOW: Long = 40L
   private const val TURRET_GRAVITY: Double = 0.04
   private const val TURRET_DRAG: Double = 0.98
   private final val surface: Surface = AircraftDetachedWings::surface$lambda$5

   @JvmStatic
   public fun clear() {
      pieces.clear()
      observed.clear()
      world = Minecraft.getInstance().level
      clock = 0L
      lastRenderDiagnostic = java.lang.Long.MIN_VALUE
      ClientDebrisTerrain.INSTANCE.clear()
   }

   private fun syncWorld() {
      if (world != Minecraft.getInstance().level) {
         clear()
      }
   }

   @JvmStatic
   public fun needsCapture(vehicle: VehicleEntity, side: Int): Boolean {
      INSTANCE.syncWorld()
      if (side >= 32) {
         val var3: java.util.Map = observed
         val var6: UUID = vehicle.getUUID()
         return !var3.containsKey(AircraftDetachedWings.Key(var6, side, 0L))
      } else if (side >= 4) {
         if (vehicle.getAircraftWreckImpactTime() >= 0L && vehicle.level().getGameTime() - vehicle.getAircraftWreckImpactTime() < 200L) {
            val var4: AircraftDetachedWings = INSTANCE
            val var10001: UUID = vehicle.getUUID()
            if (!var4.hasCapturedFuselage(var10001, side, vehicle.getAircraftWreckImpactTime())) {
               return true
            }
         }

         return false
      } else {
         if (vehicle.getAircraftWreckStart() >= 0L && vehicle.getAircraftWreckWings() >= 0 && (AircraftWreckBreakup.mask(vehicle) and side) != 0) {
            val var2: java.util.Map = observed
            val var10002: UUID = vehicle.getUUID()
            if (!var2.containsKey(AircraftDetachedWings.Key(var10002, side, vehicle.getAircraftWreckStart()))) {
               return true
            }
         }

         return false
      }
   }

   private fun hasCapturedFuselage(id: UUID, side: Int, impactTime: Long): Boolean {
      var var10000: java.util.Set = observed.keySet()
      var `$this$any$iv`: java.lang.Iterable = var10000
      var var21: Boolean
      if (var10000 is java.util.Collection && (var10000 as java.util.Collection).isEmpty()) {
         var21 = false
      } else {
         val var7: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var7.hasNext()) {
               var21 = false
               break
            }

            run label81@{
               val it: AircraftDetachedWings.Key = var7.next() as AircraftDetachedWings.Key
               if (it.getId() == id && it.getSide() == side) {
                  val var11: Long = it.getStarted()
                  if (0L <= var11 && var11 <= impactTime) {
                     var20 = true
                     return@label81
                  }
               }

               var20 = false
            }

            if (var20) {
               var21 = true
               break
            }
         }
      }

      if (!var21) {
         var10000 = pieces.keySet()
         `$this$any$iv` = var10000
         var var24: Boolean
         if (var10000 is java.util.Collection && (var10000 as java.util.Collection).isEmpty()) {
            var24 = false
         } else {
            val var15: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var15.hasNext()) {
                  var24 = false
                  break
               }

               run label63@{
                  val var17: AircraftDetachedWings.Key = var15.next() as AircraftDetachedWings.Key
                  if (var17.getId() == id && var17.getSide() == side) {
                     val var19: Long = var17.getStarted()
                     if (0L <= var19 && var19 <= impactTime) {
                        var23 = true
                        return@label63
                     }
                  }

                  var23 = false
               }

               if (var23) {
                  var24 = true
                  break
               }
            }
         }

         if (!var24) {
            return false
         }
      }

      return true
   }

   @JvmStatic
   public fun needsTurretCapture(vehicle: VehicleEntity): Boolean {
      INSTANCE.syncWorld()
      if (vehicle.isWreck() && vehicle.getSympatheticDetonated() && vehicle.getAircraftWreckStart() >= 0L) {
         val var1: Long = vehicle.level().getGameTime() - vehicle.getAircraftWreckStart()
         if (-20L <= var1 && var1 < 41L) {
            val var3: java.util.Map = observed
            val var10002: UUID = vehicle.getUUID()
            if (!var3.containsKey(AircraftDetachedWings.Key(var10002, -1, vehicle.getAircraftWreckStart()))) {
               return true
            }
         }
      }

      return false
   }

   @JvmStatic
   public fun launchTurret(
      vehicle: VehicleEntity,
      center: Vec3,
      orientation: Quaternionf,
      halfExtents: Vec3,
      visual: com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Visual
   ) {
      if (needsTurretCapture(vehicle)) {
         val var10002: UUID = vehicle.getUUID()
         val key: AircraftDetachedWings.Key = AircraftDetachedWings.Key(var10002, -1, vehicle.getAircraftWreckStart())
         observed.put(key, clock)
         if (observed.size() > 512) {
            val var10000: LinkedHashMap = observed
            val var10001: java.util.Set = observed.keySet()
            var10000.remove(CollectionsKt.first(var10001))
         }

         if (pieces.size() >= 64) {
            val var21: LinkedHashMap = pieces
            val var24: java.util.Set = pieces.keySet()
            var21.remove(CollectionsKt.first(var24))
         }

         var spin: Vec3
         var var22: Boolean
         run label70@{
            spin = Vec3(vehicle.getAircraftWreckMotionX(), vehicle.getAircraftWreckMotionY(), vehicle.getAircraftWreckMotionZ())
            var groundLife: Double = spin.x
            if (!java.lang.Double.isInfinite(spin.x) && !java.lang.Double.isNaN(groundLife)) {
               groundLife = spin.y
               if (!java.lang.Double.isInfinite(spin.y) && !java.lang.Double.isNaN(groundLife)) {
                  groundLife = spin.z
                  if (!java.lang.Double.isInfinite(spin.z) && !java.lang.Double.isNaN(groundLife) && spin.lengthSqr() < 10000.0) {
                     var22 = true
                     return@label70
                  }
               }
            }

            var22 = false
         }

         var var23: Vec3 = if (var22) spin else null
         if ((if (var22) spin else null) == null) {
            var23 = Vec3(0.0, 0.6, 0.0)
         }

         val seeded: Random = Random(vehicle.getUUID().getLeastSignificantBits())
         spin = Vec3(0.015 + seeded.nextDouble() * 0.03, seeded.nextDouble() * 0.04 - 0.02, seeded.nextDouble() * 0.03 - 0.015)
         val var18: Int = vehicle.computed().getDestroyInfo().getWreckLifetimeTicks()
         val part: Int = var18.toInt()
         val var19: Int = RangesKt.coerceIn(
            (if ((if (part > 0) var18 else null) != null) if (part > 0) var18 else null else 400)
               - RangesKt.coerceAtLeast.toInt()(vehicle.level().getGameTime() - vehicle.getAircraftWreckStart(), 0L),
            100,
            6000
         )
         val var25: AircraftDebrisMotion = AircraftDebrisMotion(
            center,
            var23,
            orientation,
            spin,
            seeded.nextDouble() * Math.PI * 2,
            0.04,
            0,
            halfExtents,
            WreckDebrisPhysics.Rest.FUSELAGE,
            0.55,
            0.98,
            var19,
            var19 + 400
         )
         val var10004: Double = RangesKt.coerceIn(halfExtents.length(), 0.25, 48.0)
         val var10006: UUID = vehicle.getUUID()
         val var20: AircraftDetachedWings.Part = AircraftDetachedWings.Part(var25, visual, var10004, halfExtents, var10006, false)
         AircraftDebrisMotion.placeOn$default(var20.getMotion(), surface, 0, 2, null)
         pieces.put(key, var20)
      }
   }

   private fun clip(start: Vec3, end: Vec3): BlockHitResult? {
      val var3: BlockHitResult = ClientDebrisTerrain.INSTANCE
         .clip(ClipContext(start, end, Block.COLLIDER, Fluid.ANY, Minecraft.getInstance().player as Entity))
      return if (var3.getType() != Type.MISS) var3 else null
   }

   @JvmStatic
   public fun capture(
      vehicle: VehicleEntity,
      side: Int,
      center: Vec3,
      orientation: Quaternionf,
      halfExtents: Vec3,
      visual: com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Visual
   ) {
      if (needsCapture(vehicle, side)) {
         val fuselage: Boolean = 4 <= side && side < 32
         val var10002: UUID = vehicle.getUUID()
         val key: AircraftDetachedWings.Key = AircraftDetachedWings.Key(
            var10002, side, if (side >= 32) 0L else (if (fuselage) vehicle.getAircraftWreckImpactTime() else vehicle.getAircraftWreckStart())
         )
         observed.put(key, clock)
         if (observed.size() > 512) {
            val var10000: LinkedHashMap = observed
            val var10001: java.util.Set = observed.keySet()
            var10000.remove(CollectionsKt.first(var10001))
         }

         if (pieces.size() >= 64) {
            val var38: LinkedHashMap = pieces
            val var46: java.util.Set = pieces.keySet()
            var38.remove(CollectionsKt.first(var46))
         }

         var var10: Vec3
         var var39: Boolean
         run label117@{
            var10 = Vec3(vehicle.getAircraftWreckMotionX(), vehicle.getAircraftWreckMotionY(), vehicle.getAircraftWreckMotionZ())
            var elapsed: Double = var10.x
            if (!java.lang.Double.isInfinite(var10.x) && !java.lang.Double.isNaN(elapsed)) {
               elapsed = var10.y
               if (!java.lang.Double.isInfinite(var10.y) && !java.lang.Double.isNaN(elapsed)) {
                  elapsed = var10.z
                  if (!java.lang.Double.isInfinite(var10.z) && !java.lang.Double.isNaN(elapsed) && var10.lengthSqr() < 10000.0) {
                     var39 = true
                     return@label117
                  }
               }
            }

            var39 = false
         }

         var var40: Vec3 = if (var39) var10 else null
         if ((if (var39) var10 else null) == null) {
            var40 = vehicle.getDeltaMovement()
         }

         run label96@{
            val var29: VehicleFlightStrategy = vehicle.resolveVehicleFlightStrategy()
            val friction: FixedWingFlightStrategy = var29 as? FixedWingFlightStrategy
            if ((var29 as? FixedWingFlightStrategy) != null) {
               val var30: FixedWingHandlingProfile = friction.getHandling()
               if (var30 != null) {
                  var41 = RangesKt.coerceAtLeast(var30.getGravityMps2() / 400.0, 0.024516625)
                  return@label96
               }
            }

            var41 = 0.024516625
         }

         val var28: Double = if (fuselage) 0.55 else 0.65
         val var33: Long = if (vehicle.getAircraftWreckImpactTime() >= 0L)
            RangesKt.coerceAtLeast(vehicle.level().getGameTime() - vehicle.getAircraftWreckImpactTime(), 0L)
            else
            0L
         val var42: WreckDebrisPhysics = WreckDebrisPhysics.INSTANCE
         val inherited: Vec3 = var42.lateCaptureVelocity(var40, var33, var28, var41)
         val rawForward: Vec3 = center.subtract(vehicle.getBoundingBox().getCenter())
         val away: Vec3 = Vec3(rawForward.x, rawForward.y * 0.3, rawForward.z)
         val outward: Vec3 = if (away.lengthSqr() > 1.0E-6)
            away.normalize()
            else
            Vec3(random.nextDouble() - 0.5, 0.0, random.nextDouble() - 0.5).normalize()
         val var34: Vector3d = vehicle.getVehicleTransform(1.0F).transformDirection(Vector3d(0.0, 0.0, 1.0))
         val var43: Vec3
         if (var34.lengthSquared() > 1.0E-6) {
            var43 = Vec3(var34.x, var34.y, var34.z)
         } else {
            val itx: Vector3f = vehicle.getForwardDirection()
            var43 = Vec3(itx.x, itx.y, itx.z)
         }

         val rawImpulse: Vec3 = outward.scale(0.1 * (0.7 + random.nextDouble() * 0.6))
         val var44: WreckDebrisPhysics = WreckDebrisPhysics.INSTANCE
         val var37: Vec3 = inherited.add(var44.rearSectionImpulse(side, rawImpulse, inherited, var43)).add(0.0, 0.02 + random.nextDouble() * 0.02, 0.0)
         val spin: Vec3 = Vec3(
            random.nextDouble() * 0.06 - 0.03, random.nextDouble() * 0.04 - 0.02, (if (side == 1) -1 else 1) * (0.025 + random.nextDouble() * 0.045)
         )
         val radius: Double = RangesKt.coerceIn(halfExtents.length(), 0.25, 48.0)
         val var47: AircraftDebrisMotion = AircraftDebrisMotion(
            center,
            var37,
            orientation,
            spin,
            random.nextDouble() * Math.PI * 2,
            var41,
            0,
            halfExtents,
            if (fuselage) WreckDebrisPhysics.Rest.FUSELAGE else WreckDebrisPhysics.Rest.WING,
            var28,
            0.0,
            0,
            0,
            7168,
            null
         )
         val var10006: UUID = vehicle.getUUID()
         val part: AircraftDetachedWings.Part = AircraftDetachedWings.Part(var47, visual, radius, halfExtents, var10006, fuselage)
         AircraftDebrisMotion.placeOn$default(part.getMotion(), surface, 0, 2, null)
         pieces.put(key, part)
         if (EliteDiagnostics.isClientEnabled()) {
            EliteDiagnostics.recordClient(
               vehicle.level().getGameTime(),
               "aircraft_debris",
               "CAPTURE",
               "vehicle",
               vehicle.getUUID(),
               "part",
               side,
               "wreck_speed",
               var40.length(),
               "initial_speed",
               var37.length(),
               "elapsed",
               var33,
               "half_x",
               halfExtents.x,
               "half_y",
               halfExtents.y,
               "half_z",
               halfExtents.z
            )
         }
      }
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         this.syncWorld()
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null) {
            val level: ClientLevel = mc.level
            if (!mc.isPaused()) {
               val terrain: Int = clock++
               val var28: ClientDebrisTerrain = ClientDebrisTerrain.INSTANCE
               ClientDebrisTerrain.INSTANCE.tick()
               var emissions: Int = 0
               var scrapes: Int = 0
               val camera: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
               val diagnostics: Boolean = EliteDiagnostics.isClientEnabled()
               pieces.entrySet().removeIf(AircraftDetachedWings::tick$lambda$10)

               for (Entry owners : pieces.entrySet()) {
                  val separated: AircraftDetachedWings.Key = owners.getKey() as AircraftDetachedWings.Key
                  val var12: AircraftDetachedWings.Part = owners.getValue() as AircraftDetachedWings.Part
                  val part: AircraftDebrisMotion = var12.getMotion()
                  if (!part.getGrounded()) {
                     var28.prefetch(part.getPosition())
                     val var10001: Vec3 = part.getPosition().add(part.getVelocity().scale(12.0)).add(0.0, -2.0, 0.0)
                     var28.prefetch(var10001)
                  }

                  part.tick(AircraftDetachedWings::tick$lambda$12, surface)
                  if (diagnostics && clock % 4L == 0L) {
                     EliteDiagnostics.recordClient(
                        level.getGameTime(),
                        "aircraft_debris",
                        "STEP",
                        "vehicle",
                        separated.getId(),
                        "part",
                        separated.getSide(),
                        "age",
                        part.getAge(),
                        "x",
                        part.getPosition().x,
                        "y",
                        part.getPosition().y,
                        "z",
                        part.getPosition().z,
                        "vx",
                        part.getVelocity().x,
                        "vy",
                        part.getVelocity().y,
                        "vz",
                        part.getVelocity().z,
                        "grounded",
                        part.getGrounded(),
                        "impacted",
                        part.getImpacted(),
                        "bounces",
                        part.getBounces(),
                        "slide",
                        part.getSlideDistance(),
                        "penetration",
                        part.getMaxPenetration(),
                        "pinned",
                        part.getPinnedTicks()
                     )
                  }

                  if (diagnostics && !var12.getReported() && part.getRestAge() >= 0) {
                     var12.setReported(true)
                     EliteDiagnostics.recordClient(
                        level.getGameTime(),
                        "aircraft_debris",
                        "REST",
                        "vehicle",
                        separated.getId(),
                        "part",
                        separated.getSide(),
                        "rest_age",
                        part.getRestAge(),
                        "slide",
                        part.getSlideDistance(),
                        "penetration",
                        part.getMaxPenetration(),
                        "pinned",
                        part.getPinnedTicks(),
                        "up_axis",
                        WreckDebrisPhysics.INSTANCE.verticalAxis(part.getOrientation(), Vec3(0.0, 1.0, 0.0)),
                        "fuselage",
                        var12.getFuselage()
                     )
                  }

                  val var48: Vec3 = part.getScrapePoint()
                  if (var48 != null
                     && part.getGrounded()
                     && scrapes < 72
                     && part.getVelocity().horizontalDistance() > 0.02
                     && var48.distanceToSqr(camera) < 1048576.0) {
                     scrapes += AircraftCombatParticles.INSTANCE
                        .scrape(part.getPreviousScrapePoint(), var48, part.getVelocity(), part.getScrapeRadius(), Math.min(8, 72 - scrapes), clock)
                  }

                  if (emissions < 62 && part.getPosition().distanceToSqr(camera) < 2.6843545E8F) {
                     val var54: Float = WreckDebrisPhysics.INSTANCE.flameStrength(part.getGroundedTicks().toLong(), separated.getId().hashCode().toLong())
                     val i: Vector3f = part.getOrientation().conjugate(Quaternionf()).transform(Vector3f(0.0F, 1.0F, 0.0F))
                     val `$i$f$associateWithTo`: Vec3 = var12.getHalfExtents()
                     val a: Vec3 = Vec3(i.x, i.y, i.z)
                     val frame: Vec3 = part.getPosition()
                        .add(
                           0.0,
                           RangesKt.coerceAtLeast(
                                 Math.min(
                                    if (Math.abs(a.x) > 1.0E-6) `$i$f$associateWithTo`.x / Math.abs(a.x) else java.lang.Double.POSITIVE_INFINITY,
                                    Math.min(
                                       if (Math.abs(a.y) > 1.0E-6) `$i$f$associateWithTo`.y / Math.abs(a.y) else java.lang.Double.POSITIVE_INFINITY,
                                       if (Math.abs(a.z) > 1.0E-6) `$i$f$associateWithTo`.z / Math.abs(a.z) else java.lang.Double.POSITIVE_INFINITY
                                    )
                                 ),
                                 0.0
                              )
                              + 0.08,
                           0.0
                        )
                     val local: Int = if (separated.getSide() == -1) AircraftWreckFire.smokeLod(part.getPosition().distanceToSqr(camera)) else 1
                     if (clock % (3L * local) == 0L && var54 > 0.0F) {
                        val var102: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
                        var102.wreckFlame(frame, var54)
                        emissions++
                     }

                     if (clock % (2L * local) == 0L) {
                        val var103: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
                        val var118: Vec3 = frame.add(0.0, 0.12, 0.0)
                        var103.wreckSmoke(var118, (if (part.getGrounded()) 1.5F else 2.2F) * AircraftWreckFire.smokeLodScale(local))
                        emissions++
                     }
                  }
               }

               var var104: java.util.Collection = pieces.values()
               val var30: java.lang.Iterable = var104
               val var39: java.util.Collection = ArrayList()

               for (Object element$iv$iv : $this$filter$iv) {
                  if ((var60 as AircraftDetachedWings.Part).getFuselage()) {
                     var39.add(var60)
                  }
               }

               val var29: java.util.List = var39 as java.util.List
               val var105: java.util.Map
               if ((var39 as java.util.List).isEmpty()) {
                  var105 = MapsKt.emptyMap()
               } else {
                  val var35: java.lang.Iterable = var29
                  val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var29, 10))

                  for (Object item$iv$iv : $this$map$iv) {
                     `destination$iv$ivx`.add((var73 as AircraftDetachedWings.Part).getOwner())
                  }

                  val var33: java.util.Set = CollectionsKt.toSet(`destination$iv$ivx` as java.util.List)
                  var `destination$iv$ivxx`: java.util.Collection = ArrayList()

                  for (Object element$iv$ivx : var41) {
                     if (`element$iv$ivx` is VehicleEntity) {
                        `destination$iv$ivxx`.add(`element$iv$ivx`)
                     }
                  }

                  val var42: java.lang.Iterable = `destination$iv$ivxx` as java.util.List
                  `destination$iv$ivxx` = ArrayList()

                  for (Object element$iv$ivxx : var42) {
                     if (var33.contains((`element$iv$ivxx` as VehicleEntity).getUUID())) {
                        `destination$iv$ivxx`.add(`element$iv$ivxx`)
                     }
                  }

                  val var43: java.lang.Iterable = `destination$iv$ivxx` as java.util.List
                  val `destination$iv$ivxxx`: java.util.Map = LinkedHashMap(
                     RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(`destination$iv$ivxx` as java.util.List, 10)), 16)
                  )

                  for (Object element$iv$ivxxx : var43) {
                     `destination$iv$ivxxx`.put((`element$iv$ivxxx` as VehicleEntity).getUUID(), `element$iv$ivxxx`)
                  }

                  val var36: java.util.Map = `destination$iv$ivxxx`
                  val var44: java.lang.Iterable = var33
                  val var58: LinkedHashMap = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var33, 10)), 16))

                  for (Object element$iv$ivxxx : $this$associateWith$iv) {
                     val var107: java.util.Map = var58
                     val var88: UUID = `element$iv$ivxxx` as UUID
                     var var108: VehicleEntity = var36.get(`element$iv$ivxxx` as UUID) as VehicleEntity
                     if (var108 == null) {
                        var108 = FarVehicleCopies.INSTANCE.find(var88)
                     }

                     var107.put(`element$iv$ivxxx`, var108)
                  }

                  var105 = var58
               }

               val var31: java.util.Map = var105
               val var34: HashSet = HashSet()
               val var37: Byte = 4

               for (int var45 = 0; var45 < var37; var45++) {
                  var var64: Int = 0

                  for (int var71 = fragments.size(); i < var71; i++) {
                     var104 = (java.util.Collection)var29.get(var64)
                     val var78: AircraftDetachedWings.Part = var104 as AircraftDetachedWings.Part

                     for (int j = 0; j < i; j++) {
                        var104 = (java.util.Collection)var29.get(var84)
                        val var89: AircraftDetachedWings.Part = var104 as AircraftDetachedWings.Part
                        if (var78.getOwner() == (var104 as AircraftDetachedWings.Part).getOwner()) {
                           val var111: Vec3 = AircraftDebrisContact.INSTANCE
                              .separation(
                                 var78.getMotion().getPosition(),
                                 var78.getMotion().getOrientation(),
                                 var78.getHalfExtents(),
                                 var89.getMotion().getPosition(),
                                 var89.getMotion().getOrientation(),
                                 var89.getHalfExtents(),
                                 0.1
                              )
                           if (var111 != null) {
                              val var97: Vec3 = var111.normalize()
                              val point: Vec3 = var78.getMotion().getVelocity()
                              val correction: Vec3 = var89.getMotion().getVelocity()
                              var var10002: Vec3 = var111.scale(0.5)
                              tick$push(var34, var78, var10002, var97, correction, 0.5)
                              var10002 = var111.scale(-0.5)
                              val var10003: Vec3 = var97.scale(-1.0)
                              tick$push(var34, var89, var10002, var10003, point, 0.5)
                           }
                        }
                     }

                     val var85: VehicleEntity = var31.get(var78.getOwner()) as VehicleEntity
                     if (var85 != null && var85.getAircraftWreckImpactTime() >= 0L) {
                        run label168@{
                           val var112: AircraftTerrainContact = var85.computed().getAircraftTerrainContact()
                           if (var112 != null) {
                              val var113: java.util.List = var112.getWreckSections()
                              if (var113 != null) {
                                 var114 = CollectionsKt.getOrNull(var113, 1) as AircraftTerrainBox
                                 return@label168
                              }
                           }

                           var114 = null
                        }

                        if (var114 != null) {
                           val var95: Matrix4d = var85.getVehicleTransform(1.0F)
                           val var98: Vec3 = var114.getMinimum().add(var114.getMaximum()).scale(0.5)
                           val var99: Vector3d = var95.transformPosition(Vector3d(var98.x, var98.y, var98.z))
                           val var115: AircraftDebrisContact = AircraftDebrisContact.INSTANCE
                           val var119: Vec3 = var78.getMotion().getPosition()
                           val var121: Quaternionf = var78.getMotion().getOrientation()
                           var var122: Vec3 = var78.getHalfExtents()
                           var var10004: Vec3 = Vec3(var99.x, var99.y, var99.z)
                           val var10005: Quaternionf = Quaternionf(var95.getNormalizedRotation(Quaterniond()) as Quaterniondc)
                           val var10006: Vec3 = var114.getMaximum().subtract(var114.getMinimum()).scale(0.5)
                           val var100: Vec3 = var115.separation(var119, var121, var122, var10004, var10005, var10006, 0.1)
                           if (var100 != null) {
                              var122 = var100.normalize()
                              var10004 = var85.getDeltaMovement()
                              tick$push(var34, var78, var100, var122, var10004, 1.0)
                           }
                        }
                     }
                  }
               }

               val var116: java.util.Iterator = var34.iterator()
               val var38: java.util.Iterator = var116

               while (var38.hasNext()) {
                  var104 = (java.util.Collection)var38.next()
                  val partx: AircraftDetachedWings.Part = var104 as AircraftDetachedWings.Part
                  if ((var104 as AircraftDetachedWings.Part).getMotion().getImpacted()) {
                     AircraftDebrisMotion.depenetrate$default(partx.getMotion(), surface, 0, 2, null)
                  }
               }

               pieces.entrySet().removeIf(AircraftDetachedWings::tick$lambda$20)
            }
         }
      }
   }

   @SubscribeEvent
   public fun render(event: RenderLevelStageEvent) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index -1 out of bounds for length 0
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:64)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:70)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:266)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:361)
      //   at java.base/java.util.ArrayList.remove(ArrayList.java:504)
      //   at org.jetbrains.java.decompiler.util.collections.ListStack.pop(ListStack.java:31)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processBlock(ExprProcessor.java:569)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:134)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc_w "event"
      // 004: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 007: aload 1
      // 008: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getStage ()Lnet/minecraftforge/client/event/RenderLevelStageEvent$Stage
      // 00b: getstatic net/minecraftforge/client/event/RenderLevelStageEvent$Stage.AFTER_ENTITIES Lnet/minecraftforge/client/event/RenderLevelStageEvent$Stage
      // 00e: invokestatic kotlin/jvm/internal/Intrinsics.areEqual (Ljava/lang/Object;Ljava/lang/Object;)Z
      // 011: ifeq 01d
      // 014: getstatic com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings.pieces Ljava/util/LinkedHashMap
      // 017: invokevirtual java/util/LinkedHashMap.isEmpty ()Z
      // 01a: ifeq 01e
      // 01d: return
      // 01e: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 021: astore 2
      // 022: aload 1
      // 023: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getCamera ()Lnet/minecraft/client/Camera
      // 026: invokevirtual net/minecraft/client/Camera.getPosition ()Lnet/minecraft/world/phys/Vec3
      // 029: astore 3
      // 02a: aload 2
      // 02b: invokevirtual net/minecraft/client/Minecraft.renderBuffers ()Lnet/minecraft/client/renderer/RenderBuffers
      // 02e: invokevirtual net/minecraft/client/renderer/RenderBuffers.bufferSource ()Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource
      // 031: astore 4
      // 033: aload 1
      // 034: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 037: astore 5
      // 039: invokestatic com/mojang/blaze3d/systems/RenderSystem.getShaderFogStart ()F
      // 03c: fstore 6
      // 03e: invokestatic com/mojang/blaze3d/systems/RenderSystem.getShaderFogEnd ()F
      // 041: fstore 7
      // 043: new org/joml/Matrix4f
      // 046: dup
      // 047: invokestatic com/mojang/blaze3d/systems/RenderSystem.getProjectionMatrix ()Lorg/joml/Matrix4f
      // 04a: checkcast org/joml/Matrix4fc
      // 04d: invokespecial org/joml/Matrix4f.<init> (Lorg/joml/Matrix4fc;)V
      // 050: astore 8
      // 052: new org/joml/Matrix4f
      // 055: dup
      // 056: aload 8
      // 058: checkcast org/joml/Matrix4fc
      // 05b: invokespecial org/joml/Matrix4f.<init> (Lorg/joml/Matrix4fc;)V
      // 05e: astore 9
      // 060: aload 8
      // 062: invokevirtual org/joml/Matrix4f.m32 ()F
      // 065: aload 8
      // 067: invokevirtual org/joml/Matrix4f.m22 ()F
      // 06a: bipush 1
      // 06b: i2f
      // 06c: fsub
      // 06d: fdiv
      // 06e: fstore 10
      // 070: ldc_w 20000.0
      // 073: fstore 11
      // 075: aload 9
      // 077: fload 11
      // 079: fload 10
      // 07b: fadd
      // 07c: fneg
      // 07d: fload 11
      // 07f: fload 10
      // 081: fsub
      // 082: fdiv
      // 083: invokevirtual org/joml/Matrix4f.m22 (F)Lorg/joml/Matrix4f
      // 086: bipush -2
      // 088: i2f
      // 089: fload 11
      // 08b: fmul
      // 08c: fload 10
      // 08e: fmul
      // 08f: fload 11
      // 091: fload 10
      // 093: fsub
      // 094: fdiv
      // 095: invokevirtual org/joml/Matrix4f.m32 (F)Lorg/joml/Matrix4f
      // 098: pop
      // 099: new net/minecraft/client/renderer/culling/Frustum
      // 09c: dup
      // 09d: aload 1
      // 09e: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0a1: invokevirtual com/mojang/blaze3d/vertex/PoseStack.last ()Lcom/mojang/blaze3d/vertex/PoseStack$Pose
      // 0a4: invokevirtual com/mojang/blaze3d/vertex/PoseStack$Pose.pose ()Lorg/joml/Matrix4f
      // 0a7: aload 9
      // 0a9: invokespecial net/minecraft/client/renderer/culling/Frustum.<init> (Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V
      // 0ac: astore 12
      // 0ae: aload 12
      // 0b0: aload 3
      // 0b1: getfield net/minecraft/world/phys/Vec3.x D
      // 0b4: aload 3
      // 0b5: getfield net/minecraft/world/phys/Vec3.y D
      // 0b8: aload 3
      // 0b9: getfield net/minecraft/world/phys/Vec3.z D
      // 0bc: invokevirtual net/minecraft/client/renderer/culling/Frustum.prepare (DDD)V
      // 0bf: aload 4
      // 0c1: invokevirtual net/minecraft/client/renderer/MultiBufferSource$BufferSource.endBatch ()V
      // 0c4: bipush 0
      // 0c5: istore 13
      // 0c7: bipush 0
      // 0c8: istore 14
      // 0ca: nop
      // 0cb: aload 9
      // 0cd: getstatic com/mojang/blaze3d/vertex/VertexSorting.DISTANCE_TO_ORIGIN Lcom/mojang/blaze3d/vertex/VertexSorting
      // 0d0: invokestatic com/mojang/blaze3d/systems/RenderSystem.setProjectionMatrix (Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexSorting;)V
      // 0d3: ldc_w 18000.0
      // 0d6: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderFogStart (F)V
      // 0d9: fload 11
      // 0db: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderFogEnd (F)V
      // 0de: getstatic com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings.pieces Ljava/util/LinkedHashMap
      // 0e1: invokevirtual java/util/LinkedHashMap.values ()Ljava/util/Collection
      // 0e4: invokeinterface java/util/Collection.iterator ()Ljava/util/Iterator; 1
      // 0e9: astore 15
      // 0eb: aload 15
      // 0ed: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 0f2: ifeq 1f0
      // 0f5: aload 15
      // 0f7: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 0fc: dup
      // 0fd: ldc_w "next(...)"
      // 100: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 103: checkcast com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings$Part
      // 106: astore 16
      // 108: aload 16
      // 10a: invokevirtual com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings$Part.getMotion ()Lcom/atsuishio/superbwarfare/client/renderer/AircraftDebrisMotion
      // 10d: astore 17
      // 10f: aload 17
      // 111: invokevirtual com/atsuishio/superbwarfare/client/renderer/AircraftDebrisMotion.getPreviousPosition ()Lnet/minecraft/world/phys/Vec3
      // 114: aload 17
      // 116: invokevirtual com/atsuishio/superbwarfare/client/renderer/AircraftDebrisMotion.getPosition ()Lnet/minecraft/world/phys/Vec3
      // 119: aload 1
      // 11a: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPartialTick ()F
      // 11d: f2d
      // 11e: invokevirtual net/minecraft/world/phys/Vec3.lerp (Lnet/minecraft/world/phys/Vec3;D)Lnet/minecraft/world/phys/Vec3
      // 121: astore 18
      // 123: aload 18
      // 125: aload 3
      // 126: invokevirtual net/minecraft/world/phys/Vec3.distanceToSqr (Lnet/minecraft/world/phys/Vec3;)D
      // 129: ldc2_w 2.68435456E8
      // 12c: dcmpl
      // 12d: ifgt 0eb
      // 130: new net/minecraft/world/phys/AABB
      // 133: dup
      // 134: aload 18
      // 136: aload 18
      // 138: invokespecial net/minecraft/world/phys/AABB.<init> (Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)V
      // 13b: aload 16
      // 13d: invokevirtual com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings$Part.getRadius ()D
      // 140: invokevirtual net/minecraft/world/phys/AABB.inflate (D)Lnet/minecraft/world/phys/AABB
      // 143: astore 19
      // 145: aload 12
      // 147: aload 19
      // 149: invokevirtual net/minecraft/client/renderer/culling/Frustum.isVisible (Lnet/minecraft/world/phys/AABB;)Z
      // 14c: ifeq 0eb
      // 14f: aload 5
      // 151: invokevirtual com/mojang/blaze3d/vertex/PoseStack.pushPose ()V
      // 154: nop
      // 155: aload 5
      // 157: aload 18
      // 159: getfield net/minecraft/world/phys/Vec3.x D
      // 15c: aload 3
      // 15d: getfield net/minecraft/world/phys/Vec3.x D
      // 160: dsub
      // 161: aload 18
      // 163: getfield net/minecraft/world/phys/Vec3.y D
      // 166: aload 3
      // 167: getfield net/minecraft/world/phys/Vec3.y D
      // 16a: dsub
      // 16b: aload 18
      // 16d: getfield net/minecraft/world/phys/Vec3.z D
      // 170: aload 3
      // 171: getfield net/minecraft/world/phys/Vec3.z D
      // 174: dsub
      // 175: invokevirtual com/mojang/blaze3d/vertex/PoseStack.translate (DDD)V
      // 178: aload 5
      // 17a: new org/joml/Quaternionf
      // 17d: dup
      // 17e: aload 17
      // 180: invokevirtual com/atsuishio/superbwarfare/client/renderer/AircraftDebrisMotion.getPreviousOrientation ()Lorg/joml/Quaternionf
      // 183: checkcast org/joml/Quaternionfc
      // 186: invokespecial org/joml/Quaternionf.<init> (Lorg/joml/Quaternionfc;)V
      // 189: aload 17
      // 18b: invokevirtual com/atsuishio/superbwarfare/client/renderer/AircraftDebrisMotion.getOrientation ()Lorg/joml/Quaternionf
      // 18e: checkcast org/joml/Quaternionfc
      // 191: aload 1
      // 192: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPartialTick ()F
      // 195: invokevirtual org/joml/Quaternionf.slerp (Lorg/joml/Quaternionfc;F)Lorg/joml/Quaternionf
      // 198: invokevirtual com/mojang/blaze3d/vertex/PoseStack.mulPose (Lorg/joml/Quaternionf;)V
      // 19b: aload 16
      // 19d: invokevirtual com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings$Part.getVisual ()Lcom/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings$Visual
      // 1a0: aload 5
      // 1a2: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 1a5: aload 5
      // 1a7: aload 4
      // 1a9: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 1ac: aload 4
      // 1ae: checkcast net/minecraft/client/renderer/MultiBufferSource
      // 1b1: aload 17
      // 1b3: invokevirtual com/atsuishio/superbwarfare/client/renderer/AircraftDebrisMotion.getImpacted ()Z
      // 1b6: invokeinterface com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings$Visual.render (Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Z)V 4
      // 1bb: iinc 13 1
      // 1be: aload 2
      // 1bf: getfield net/minecraft/client/Minecraft.options Lnet/minecraft/client/Options
      // 1c2: invokevirtual net/minecraft/client/Options.getEffectiveRenderDistance ()I
      // 1c5: i2d
      // 1c6: ldc2_w 16.0
      // 1c9: dmul
      // 1ca: dstore 20
      // 1cc: aload 18
      // 1ce: aload 3
      // 1cf: invokevirtual net/minecraft/world/phys/Vec3.distanceToSqr (Lnet/minecraft/world/phys/Vec3;)D
      // 1d2: dload 20
      // 1d4: dload 20
      // 1d6: dmul
      // 1d7: dcmpl
      // 1d8: ifle 1de
      // 1db: iinc 14 1
      // 1de: aload 5
      // 1e0: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 1e3: goto 0eb
      // 1e6: astore 20
      // 1e8: aload 5
      // 1ea: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 1ed: aload 20
      // 1ef: athrow
      // 1f0: aload 4
      // 1f2: invokevirtual net/minecraft/client/renderer/MultiBufferSource$BufferSource.endBatch ()V
      // 1f5: aload 8
      // 1f7: getstatic com/mojang/blaze3d/vertex/VertexSorting.DISTANCE_TO_ORIGIN Lcom/mojang/blaze3d/vertex/VertexSorting
      // 1fa: invokestatic com/mojang/blaze3d/systems/RenderSystem.setProjectionMatrix (Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexSorting;)V
      // 1fd: fload 6
      // 1ff: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderFogStart (F)V
      // 202: fload 7
      // 204: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderFogEnd (F)V
      // 207: goto 221
      // 20a: astore 15
      // 20c: aload 8
      // 20e: getstatic com/mojang/blaze3d/vertex/VertexSorting.DISTANCE_TO_ORIGIN Lcom/mojang/blaze3d/vertex/VertexSorting
      // 211: invokestatic com/mojang/blaze3d/systems/RenderSystem.setProjectionMatrix (Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexSorting;)V
      // 214: fload 6
      // 216: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderFogStart (F)V
      // 219: fload 7
      // 21b: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderFogEnd (F)V
      // 21e: aload 15
      // 220: athrow
      // 221: aload 2
      // 222: getfield net/minecraft/client/Minecraft.level Lnet/minecraft/client/multiplayer/ClientLevel
      // 225: dup
      // 226: ifnull 22f
      // 229: invokevirtual net/minecraft/client/multiplayer/ClientLevel.getGameTime ()J
      // 22c: goto 231
      // 22f: pop
      // 230: return
      // 231: lstore 15
      // 233: lload 15
      // 235: getstatic com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings.lastRenderDiagnostic J
      // 238: lcmp
      // 239: ifeq 29a
      // 23c: lload 15
      // 23e: ldc2_w 20
      // 241: lrem
      // 242: lconst_0
      // 243: lcmp
      // 244: ifne 29a
      // 247: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.isClientEnabled ()Z
      // 24a: ifeq 29a
      // 24d: lload 15
      // 24f: putstatic com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings.lastRenderDiagnostic J
      // 252: lload 15
      // 254: ldc_w "aircraft_debris"
      // 257: ldc_w "RENDER"
      // 25a: bipush 6
      // 25c: anewarray 4
      // 25f: astore 17
      // 261: aload 17
      // 263: bipush 0
      // 264: ldc_w "retained"
      // 267: aastore
      // 268: aload 17
      // 26a: bipush 1
      // 26b: getstatic com/atsuishio/superbwarfare/client/renderer/AircraftDetachedWings.pieces Ljava/util/LinkedHashMap
      // 26e: invokevirtual java/util/LinkedHashMap.size ()I
      // 271: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 274: aastore
      // 275: aload 17
      // 277: bipush 2
      // 278: ldc_w "drawn"
      // 27b: aastore
      // 27c: aload 17
      // 27e: bipush 3
      // 27f: iload 13
      // 281: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 284: aastore
      // 285: aload 17
      // 287: bipush 4
      // 288: ldc_w "beyond_view_range"
      // 28b: aastore
      // 28c: aload 17
      // 28e: bipush 5
      // 28f: iload 14
      // 291: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 294: aastore
      // 295: aload 17
      // 297: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.recordClient (JLjava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V
      // 29a: return
   }

   @JvmStatic
   fun `surface$lambda$5`(from: Vec3, depth: Double): java.lang.Double {
      return AircraftDebrisContact.INSTANCE
         .surface(
            from,
            depth,
            (
               Function2<Vec3, Vec3, BlockHitResult>(INSTANCE) {
                  {
                     super(
                        2,
                        receiver,
                        AircraftDetachedWings::class.java,
                        "clip",
                        "clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/BlockHitResult;",
                        0
                     )
                  }

                  public final BlockHitResult invoke(Vec3 p0, Vec3 p1) {
                     return AircraftDetachedWings.access$clip(this.receiver as AircraftDetachedWings, p0, p1)
                  }
               }
            ) as (Vec3?, Vec3?) -> BlockHitResult
         )
   }

   @JvmStatic
   fun `tick$lambda$9`(`$level`: ClientLevel, `$diagnostics`: Boolean, var2: Entry): Boolean {
      var var10000: Any = var2.getKey()
      val key: AircraftDetachedWings.Key = var10000 as AircraftDetachedWings.Key
      var10000 = var2.getValue()
      val part: AircraftDetachedWings.Part = var10000 as AircraftDetachedWings.Part
      val remove: Boolean = (var10000 as AircraftDetachedWings.Part).getMotion().getExpired()
         || (var10000 as AircraftDetachedWings.Part).getMotion().getPosition().y < `$level`.getMinBuildHeight() - 32
      if (remove && `$diagnostics`) {
         EliteDiagnostics.recordClient(
            `$level`.getGameTime(), "aircraft_debris", "REMOVE", "vehicle", key.getId(), "part", key.getSide(), "age", part.getMotion().getAge()
         )
      }

      return remove
   }

   @JvmStatic
   fun `tick$lambda$10`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `tick$lambda$12$lambda$11`(start: Vec3, end: Vec3): AircraftDebrisMotion.Contact {
      return AircraftDebrisContact.INSTANCE
         .relaxedSweep(
            start,
            end,
            1.25,
            (
               Function2<Vec3, Vec3, BlockHitResult>(INSTANCE) {
                  {
                     super(
                        2,
                        receiver,
                        AircraftDetachedWings::class.java,
                        "clip",
                        "clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/BlockHitResult;",
                        0
                     )
                  }

                  public final BlockHitResult invoke(Vec3 p0, Vec3 p1) {
                     return AircraftDetachedWings.access$clip(this.receiver as AircraftDetachedWings, p0, p1)
                  }
               }
            ) as (Vec3?, Vec3?) -> BlockHitResult
         )
   }

   @JvmStatic
   fun `tick$lambda$12`(`$motion`: AircraftDebrisMotion, from: Vec3, to: Vec3): AircraftDebrisMotion.Contact {
      return `$motion`.sweep(from, to, AircraftDetachedWings::tick$lambda$12$lambda$11)
   }

   @JvmStatic
   fun `tick$push`(
      separated: HashSet<AircraftDetachedWings.Part>,
      part: AircraftDetachedWings.Part,
      correction: Vec3,
      normal: Vec3,
      referenceVelocity: Vec3,
      velocityShare: Double
   ) {
      val length: Double = correction.length()
      val var10000: AircraftDebrisMotion = part.getMotion()
      val var9: Vec3 = if (length > 0.4) correction.scale(0.4 / length) else correction
      var10000.separate(var9, normal, referenceVelocity, velocityShare)
      separated.add(part)
   }

   @JvmStatic
   fun `tick$lambda$19`(`$diagnostics`: Boolean, `$level`: ClientLevel, var2: Entry): Boolean {
      var var10000: Any = var2.getKey()
      val key: AircraftDetachedWings.Key = var10000 as AircraftDetachedWings.Key
      var10000 = var2.getValue()
      val part: AircraftDetachedWings.Part = var10000 as AircraftDetachedWings.Part
      if ((var10000 as AircraftDetachedWings.Part).getMotion().getExpired() && `$diagnostics`) {
         EliteDiagnostics.recordClient(
            `$level`.getGameTime(), "aircraft_debris", "REMOVE", "vehicle", key.getId(), "part", key.getSide(), "age", part.getMotion().getAge()
         )
      }

      return part.getMotion().getExpired()
   }

   @JvmStatic
   fun `tick$lambda$20`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   private data class Key(id: UUID, side: Int, started: Long) {
      public final val id: UUID
      public final val side: Int
      public final val started: Long

      init {
         this.id = id
         this.side = side
         this.started = started
      }

      public operator fun component1(): UUID {
         return this.id
      }

      public operator fun component2(): Int {
         return this.side
      }

      public operator fun component3(): Long {
         return this.started
      }

      public fun copy(id: UUID = this.id, side: Int = this.side, started: Long = this.started): com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Key {
         return AircraftDetachedWings.Key(id, side, started)
      }

      public override fun toString(): String {
         return "Key(id=${this.id}, side=${this.side}, started=${this.started})"
      }

      public override fun hashCode(): Int {
         return (this.id.hashCode() * 31 + Integer.hashCode(this.side)) * 31 + java.lang.Long.hashCode(this.started)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftDetachedWings.Key) {
            return false
         } else {
            val var2: AircraftDetachedWings.Key = other as AircraftDetachedWings.Key
            if (!(this.id == (other as AircraftDetachedWings.Key).id)) {
               return false
            } else if (this.side != var2.side) {
               return false
            } else {
               return this.started == var2.started
            }
         }
      }
   }

   private data class Part(motion: AircraftDebrisMotion,
      visual: com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Visual,
      radius: Double,
      halfExtents: Vec3,
      owner: UUID,
      fuselage: Boolean
   ) {
      public final val motion: AircraftDebrisMotion
      public final val visual: com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Visual
      public final val radius: Double
      public final val halfExtents: Vec3
      public final val owner: UUID
      public final val fuselage: Boolean

      public final var reported: Boolean
         internal set

      init {
         this.motion = motion
         this.visual = visual
         this.radius = radius
         this.halfExtents = halfExtents
         this.owner = owner
         this.fuselage = fuselage
      }

      public operator fun component1(): AircraftDebrisMotion {
         return this.motion
      }

      public operator fun component2(): com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Visual {
         return this.visual
      }

      public operator fun component3(): Double {
         return this.radius
      }

      public operator fun component4(): Vec3 {
         return this.halfExtents
      }

      public operator fun component5(): UUID {
         return this.owner
      }

      public operator fun component6(): Boolean {
         return this.fuselage
      }

      public fun copy(
         motion: AircraftDebrisMotion = this.motion,
         visual: com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Visual = this.visual,
         radius: Double = this.radius,
         halfExtents: Vec3 = this.halfExtents,
         owner: UUID = this.owner,
         fuselage: Boolean = this.fuselage
      ): com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings.Part {
         return AircraftDetachedWings.Part(motion, visual, radius, halfExtents, owner, fuselage)
      }

      public override fun toString(): String {
         return "Part(motion=${this.motion}, visual=${this.visual}, radius=${this.radius}, halfExtents=${this.halfExtents}, owner=${this.owner}, fuselage=${this.fuselage})"
      }

      public override fun hashCode(): Int {
         return (
                  (((this.motion.hashCode() * 31 + this.visual.hashCode()) * 31 + java.lang.Double.hashCode(this.radius)) * 31 + this.halfExtents.hashCode())
                        * 31
                     + this.owner.hashCode()
               )
               * 31
            + java.lang.Boolean.hashCode(this.fuselage)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftDetachedWings.Part) {
            return false
         } else {
            val var2: AircraftDetachedWings.Part = other as AircraftDetachedWings.Part
            if (!(this.motion == (other as AircraftDetachedWings.Part).motion)) {
               return false
            } else if (!(this.visual == var2.visual)) {
               return false
            } else if (java.lang.Double.compare(this.radius, var2.radius) != 0) {
               return false
            } else if (!(this.halfExtents == var2.halfExtents)) {
               return false
            } else if (!(this.owner == var2.owner)) {
               return false
            } else {
               return this.fuselage == var2.fuselage
            }
         }
      }
   }

   public fun interface Visual {
      public abstract fun render(pose: PoseStack, buffers: MultiBufferSource, blackened: Boolean) {
      }
   }
}
