package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics
import com.atsuishio.superbwarfare.client.particle.AircraftCombatParticles
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.NoSuchElementException
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4d
import org.joml.Vector3d

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftWreckFire {
   private final val seen: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.renderer.AircraftWreckFire.Seen> = LinkedHashMap()
   private final var level: Any?
   private final var tick: Long

   private fun broken(vehicle: VehicleEntity): Boolean {
      return vehicle.isWreck() || AircraftWreckBreakup.mask(vehicle) != 0
   }

   public fun observe(vehicle: VehicleEntity) {
      val mc: Minecraft = Minecraft.getInstance()
      if (level != mc.level) {
         seen.clear()
         level = mc.level
         tick = 0L
      }

      if (vehicle.level() === mc.level && this.broken(vehicle)) {
         val old: AircraftWreckFire.Seen = seen.get(vehicle.getUUID())
         if (old != null) {
            old.setVehicle(vehicle)
            old.setObserved(tick)
         } else {
            if (seen.size() >= 32) {
               val var10000: LinkedHashMap = seen
               val var10001: java.util.Set = seen.keySet()
               var10000.remove(CollectionsKt.first(var10001))
            }

            seen.put(vehicle.getUUID(), AircraftWreckFire.Seen(vehicle, tick, null, null, 12, null))
         }
      }
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         if (level != mc.level) {
            seen.clear()
            level = mc.level
            tick = 0L
         }

         if (mc.level != null && !mc.isPaused()) {
            var budget: Int = tick++
            seen.entrySet().removeIf(AircraftWreckFire::tick$lambda$1)
            budget = 64

            for (Entry var5 : seen.entrySet()) {
               val uuid: UUID = var5.getKey() as UUID
               val value: AircraftWreckFire.Seen = var5.getValue() as AircraftWreckFire.Seen
               val vehicle: VehicleEntity = value.getVehicle()
               if (vehicle.isWreck()
                  && (
                     vehicle.onGround()
                        || vehicle.isInFluidType()
                        || vehicle.getAircraftWreckImpactTime() >= 0L
                        || !CollectionsKt.contains(SetsKt.setOf(new VehicleType[]{VehicleType.AIRPLANE, VehicleType.HELICOPTER}), vehicle.getVehicleType())
                  )) {
                  var var35: Float
                  var var66: AircraftTerrainBox
                  run label212@{
                     var35 = WreckDebrisPhysics.INSTANCE
                        .flameStrength(
                           RangesKt.coerceAtLeast(vehicle.level().getGameTime() - vehicle.getAircraftWreckStart(), 0L), uuid.getLeastSignificantBits()
                        )
                     val var64: AircraftTerrainContact = vehicle.computed().getAircraftTerrainContact()
                     if (var64 != null) {
                        val var65: java.util.List = var64.getWreckSections()
                        if (var65 != null) {
                           var66 = CollectionsKt.getOrNull(var65, 1) as AircraftTerrainBox
                           return@label212
                        }
                     }

                     var66 = null
                  }

                  val var36: AircraftTerrainBox = var66
                  val var37: Double = Math.floorMod(tick + uuid.getLeastSignificantBits(), 7L) / 6.0
                  val var39: Vec3 = if (var66 != null)
                     Vec3(
                        var66.getMinimum().x + (var66.getMaximum().x - var66.getMinimum().x) * var37,
                        (var66.getMinimum().y + var66.getMaximum().y) * 0.5,
                        var66.getMinimum().z + (var66.getMaximum().z - var66.getMinimum().z) * (1 - var37)
                     )
                     else
                     Vec3((var37 - 0.5) * vehicle.getBbWidth() * 0.6, vehicle.getBbHeight() * 0.5, (0.5 - var37) * vehicle.getBbWidth() * 0.6)
                  val var41: Vector3d = vehicle.getVehicleTransform(1.0F).transformPosition(Vector3d(var39.x, var39.y, var39.z))
                  val var67: Double
                  if (var66 == null) {
                     var67 = vehicle.getBoundingBox().maxY
                  } else {
                     val var47: Matrix4d = vehicle.getVehicleTransform(1.0F)
                     val var52: java.util.Iterator = ((IntRange(0, 7)) as java.lang.Iterable).iterator()
                     if (!var52.hasNext()) {
                        throw NoSuchElementException()
                     }

                     val it: Int = (var52 as IntIterator).nextInt()
                     var travel: Double = var47.transformPosition(
                           Vector3d(
                              if ((it and 1) == 0) var66.getMinimum().x else var66.getMaximum().x,
                              if ((it and 2) == 0) var66.getMinimum().y else var66.getMaximum().y,
                              if ((it and 4) == 0) var66.getMinimum().z else var66.getMaximum().z
                           )
                        )
                        .y

                     while (var52.hasNext()) {
                        val bitsx: Int = (var52 as IntIterator).nextInt()
                        travel = Math.max(
                           travel,
                           var47.transformPosition(
                                 Vector3d(
                                    if ((bitsx and 1) == 0) var36.getMinimum().x else var36.getMaximum().x,
                                    if ((bitsx and 2) == 0) var36.getMinimum().y else var36.getMaximum().y,
                                    if ((bitsx and 4) == 0) var36.getMinimum().z else var36.getMaximum().z
                                 )
                              )
                              .y
                        )
                     }

                     var67 = travel
                  }

                  val var48: Vec3 = Vec3(var41.x, Math.max(var41.y, var67 + 0.08), var41.z)
                  val var49: Long = tick + uuid.getLeastSignificantBits()
                  val var53: Boolean = !CollectionsKt.contains(
                     SetsKt.setOf(new VehicleType[]{VehicleType.AIRPLANE, VehicleType.HELICOPTER}), vehicle.getVehicleType()
                  )
                  val var56: Int = if (var53) smokeLod(var48.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition())) else 1
                  if (budget > 0 && Math.floorMod(var49, 3L * var56.toLong()) == 0L && var35 > 0.01F) {
                     AircraftCombatParticles.INSTANCE.wreckFlame(var48, var35)
                     budget += -1
                  }

                  if (budget > 0 && Math.floorMod(var49, 2L * var56.toLong()) == 0L) {
                     val var57: Float = if (var53) 2.7F + (1 - var35) * 1.2F else 1.8F + (1 - var35) * 0.8F
                     val var68: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
                     val var69: Vec3 = var48.add(0.0, 0.2, 0.0)
                     var68.wreckSmoke(var69, var57 * smokeLodScale(var56))
                     budget += -1
                  }

                  val var58: Vec3 = Vec3(vehicle.getX() - vehicle.xo, 0.0, vehicle.getZ() - vehicle.zo)
                  val motion: Vec3 = if (vehicle.getDeltaMovement().horizontalDistance() >= var58.horizontalDistance()) vehicle.getDeltaMovement() else var58
                  val var59: Pair = if (var36 != null && vehicle.onGround() && budget > 0 && motion.horizontalDistance() > 0.02)
                     this.belly(vehicle, var36.getMinimum(), var36.getMaximum())
                     else
                     null
                  if (var59 != null) {
                     val var70: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
                     val var10002: Vec3 = value.getScrape()
                     val var10003: Vec3 = var59.getFirst() as Vec3
                     budget -= var70.scrape(var10002, var10003, motion, (var59.getSecond() as java.lang.Number).toDouble(), Math.min(8, budget), tick)
                  }

                  value.setScrape(if (var59 != null) var59.getFirst() as Vec3 else null)
               } else {
                  val var33: Double = AircraftWreckFlightStrategy.Companion.noseDownIntensity$superbwarfare(vehicle.getXRot().toDouble())
                  val flameScale: Float = (1 + var33 * 0.8).toFloat()
                  val segments: Int = 2 + var33.toInt()
                  val points: java.util.List = if (vehicle.isWreck()) this.engines(vehicle) else CollectionsKt.emptyList()
                  val phase: java.util.Iterator = points.iterator()
                  var local: Int = 0

                  while (phase.hasNext()) {
                     var pointx: Vec3
                     var var61: Vec3
                     run label197@{
                        val indexx: Int = local++
                        pointx = phase.next() as Vec3
                        var61 = CollectionsKt.getOrNull(value.getPrevious(), indexx) as Vec3
                        if (var61 != null) {
                           var61 = if (var61.distanceToSqr(pointx) < 256.0) var61 else null
                           if (var61 != null) {
                              return@label197
                           }
                        }

                        var61 = pointx
                     }

                     val previous: Vec3 = var61

                     for (int index = 0; index < segments; index++) {
                        if (budget > 0) {
                           val var62: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
                           val var10001: Vec3 = previous.lerp(pointx, (index + 1).toDouble() / segments.toDouble())
                           var62.fire(var10001, 1.4F * flameScale, false)
                           budget += -1
                        }
                     }

                     if (budget > 0) {
                        AircraftCombatParticles.INSTANCE.fire(pointx, 2.8F * (float)(1.toDouble() + var33 * 0.25), true)
                        budget += -1
                     }
                  }

                  value.setPrevious(points)
                  val phasex: Long = (tick + (uuid.getLeastSignificantBits() and 15L)) % 16
                  val var40: Int = AircraftWreckBreakup.mask(vehicle)
                  val var42: java.util.Iterator = CollectionsKt.listOf(
                        new ResourceLocation[]{AircraftSurfaceModules.WING_LEFT, AircraftSurfaceModules.WING_RIGHT}
                     )
                     .iterator()
                  var var45: Int = 0

                  while (var42.hasNext()) {
                     val indexx: Int = var45++
                     val id: ResourceLocation = var42.next() as ResourceLocation
                     if ((vehicle.isWreck() || (var40 and 1 shl indexx) != 0) && ((var40 and 1 shl indexx) != 0 || phasex < 7 + (var33 * 7).toInt())) {
                        val var63: Vec3 = AircraftSurfaceModules.INSTANCE.wreckFirePosition(vehicle, id, 1.0F)
                        if (var63 != null) {
                           if (budget > 1) {
                              AircraftCombatParticles.INSTANCE.fire(var63, 1.1F * flameScale, false)
                              if (tick % 2L == 0L) {
                                 AircraftCombatParticles.INSTANCE.fire(var63, 2.1F * (float)(1.toDouble() + var33 * 0.25), true)
                              }

                              budget -= 2
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun smokeLod(distanceSqr: Double): Int {
      return if (distanceSqr < 4096.0) 1 else (if (distanceSqr < 25600.0) 2 else 4)
   }

   @JvmStatic
   public fun smokeLodScale(lod: Int): Float {
      return Math.sqrt.toFloat()((double)(lod.toFloat()))
   }

   private fun belly(vehicle: VehicleEntity, minimum: Vec3, maximum: Vec3): Pair<Vec3, Double> {
      val transform: Matrix4d = vehicle.getVehicleTransform(1.0F)
      val low: java.lang.Iterable = (IntRange(0, 7)) as java.lang.Iterable
      val center: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(low, 10))
      val `initial$iv`: java.util.Iterator = low.iterator()

      while (initial$iv.hasNext()) {
         val `$i$f$fold`: Int = (`initial$iv` as IntIterator).nextInt()
         val var15: Vector3d = transform.transformPosition(
            Vector3d(
               if ((`$i$f$fold` and 1) == 0) minimum.x else maximum.x,
               if ((`$i$f$fold` and 2) == 0) minimum.y else maximum.y,
               if ((`$i$f$fold` and 4) == 0) minimum.z else maximum.z
            )
         )
         center.add(Vec3(var15.x, var15.y, var15.z))
      }

      val corners: java.util.List = center as java.util.List
      val var24: java.util.Iterator = (center as java.util.List).iterator()
      if (!var24.hasNext()) {
         throw NoSuchElementException()
      } else {
         var var32: Double = (var24.next() as Vec3).y

         while (var24.hasNext()) {
            var32 = Math.min(var32, (var24.next() as Vec3).y)
         }

         val var23: Double = var32
         val var25: java.lang.Iterable = corners
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filter$iv) {
            if ((var42 as Vec3).y <= var23 + 0.2) {
               `destination$iv$ivx`.add(var42)
            }
         }

         val touching: java.util.List = `destination$iv$ivx` as java.util.List
         val var29: java.lang.Iterable = `destination$iv$ivx` as java.util.List
         var var35: Any = Vec3.ZERO

         for (Object element$iv : var29) {
            var35 = var35.add(var43 as Vec3)
         }

         val var26: Vec3 = var35.scale(1.0 / touching.size().toDouble())
         val var36: java.util.Iterator = touching.iterator()
         if (!var36.hasNext()) {
            throw NoSuchElementException()
         } else {
            val var40: Vec3 = var36.next() as Vec3
            var var47: Double = Math.hypot(var40.x - var26.x, var40.z - var26.z)

            while (var36.hasNext()) {
               val itx: Vec3 = var36.next() as Vec3
               var47 = Math.max(var47, Math.hypot(itx.x - var26.x, itx.z - var26.z))
            }

            return TuplesKt.to(Vec3(var26.x, var23 + 0.06, var26.z), var47)
         }
      }
   }

   private fun engines(vehicle: VehicleEntity): List<Vec3> {
      val resource: DefaultVehicleResource = VehicleResource.getDefault(vehicle)
      val afterburner: DefaultVehicleResource.AfterburnerResource = resource.getAfterburnerPresentation()
      var var47: java.util.List
      if ((if (afterburner != null) afterburner.frame else null) == "VEHICLE_LOCAL_BLOCKS") {
         var47 = afterburner.outlets
         if (afterburner.outlets == null) {
            var47 = new DefaultVehicleResource.AfterburnerResource.Outlet[0]
         }

         val var21: java.lang.Iterable = ArraysKt.take(var47, 4)
         val `$this$mapTo$iv$iv`: java.util.Collection = ArrayList()

         for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            val var46: Vec3 = INSTANCE.vector((it as DefaultVehicleResource.AfterburnerResource.Outlet).position, false)
            if (var46 != null) {
               `$this$mapTo$iv$iv`.add(var46)
            }
         }

         var47 = `$this$mapTo$iv$iv` as java.util.List
      } else {
         var47 = CollectionsKt.emptyList()
      }

      var locals: java.util.List = var47
      if (var47.isEmpty()) {
         run label69@{
            val var48: DefaultVehicleResource.EngineExhaustResource = resource.getEngineExhaust()
            if (var48 != null) {
               val var49: DefaultVehicleResource.EngineExhaustResource = if (var48.getParent() == "HULL") var48 else null
               if (var49 != null) {
                  var50 = var49.getOrigins()
                  return@label69
               }
            }

            var50 = null
         }

         var47 = var50
         if (var50 == null) {
            var47 = new DefaultVehicleResource.EngineExhaustResource.Origin[0]
         }

         val var23: java.lang.Iterable = ArraysKt.take(var47, 4)
         val var30: java.util.Collection = ArrayList()

         for (Object element$iv$iv$ivx : $this$mapNotNull$iv) {
            val var52: Vec3 = INSTANCE.vector((`element$iv$iv$ivx` as DefaultVehicleResource.EngineExhaustResource.Origin).getPosition(), true)
            if (var52 != null) {
               var30.add(var52)
            }
         }

         locals = var30 as java.util.List
      }

      if (locals.isEmpty()) {
         locals = CollectionsKt.listOf(Vec3(0.0, vehicle.getBbHeight().toDouble() * 0.45, (double)(-vehicle.getBbWidth()) * 0.35))
      }

      val var24: Matrix4d = vehicle.getVehicleTransform(1.0F)
      val var28: java.lang.Iterable = locals
      val var33: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(locals, 10))

      for (Object item$iv$iv : $this$map$iv) {
         val var41: Vector3d = var24.transformPosition(Vector3d((var37 as Vec3).x, (var37 as Vec3).y, (var37 as Vec3).z))
         var33.add(Vec3(var41.x, var41.y, var41.z))
      }

      return var33 as MutableList<Vec3>
   }

   private fun vector(values: DoubleArray?, flipZ: Boolean): Vec3? {
      if (values != null) {
         var var19: Boolean
         run label61@{
            if (values.length == 3) {
               val `$this$all$iv`: DoubleArray = values
               var var9: Int = 0
               val var10: Int = values.length

               while (true) {
                  if (var9 >= var10) {
                     var19 = true
                     break
                  }

                  val `element$iv`: Double = `$this$all$iv`[var9]
                  if (java.lang.Double.isInfinite(`$this$all$iv`[var9])
                     || java.lang.Double.isNaN(`$this$all$iv`[var9])
                     || !(Math.abs(`$this$all$iv`[var9]) <= 64.0)) {
                     var19 = false
                     break
                  }

                  var9++
               }

               if (var19) {
                  var19 = true
                  return@label61
               }
            }

            var19 = false
         }

         val var3: DoubleArray = if (var19) values else null
         if ((if (var19) values else null) != null) {
            return Vec3(var3[0], var3[1], var3[2] * (if (flipZ) -1 else 1))
         }
      }

      return null
   }

   @JvmStatic
   fun `tick$lambda$0`(var0: Entry): Boolean {
      val var10000: Any = var0.getValue()
      return (var10000 as AircraftWreckFire.Seen).getVehicle().isRemoved()
         || !INSTANCE.broken((var10000 as AircraftWreckFire.Seen).getVehicle())
         || tick - (var10000 as AircraftWreckFire.Seen).getObserved() > 4L
   }

   @JvmStatic
   fun `tick$lambda$1`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   private data class Seen(vehicle: VehicleEntity, observed: Long, previous: List<Vec3> = CollectionsKt.emptyList(), scrape: Vec3? = null) {
      public final var vehicle: VehicleEntity
         internal set

      public final var observed: Long
         internal set

      public final var previous: List<Vec3>
         internal set

      public final var scrape: Vec3?
         internal set

      init {
         this.vehicle = vehicle
         this.observed = observed
         this.previous = previous
         this.scrape = scrape
      }

      public operator fun component1(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component2(): Long {
         return this.observed
      }

      public operator fun component3(): List<Vec3> {
         return this.previous
      }

      public operator fun component4(): Vec3? {
         return this.scrape
      }

      public fun copy(vehicle: VehicleEntity = this.vehicle, observed: Long = this.observed, previous: List<Vec3> = this.previous, scrape: Vec3? = this.scrape): com.atsuishio.superbwarfare.client.renderer.AircraftWreckFire.Seen {
         return AircraftWreckFire.Seen(vehicle, observed, previous, scrape)
      }

      public override fun toString(): String {
         return "Seen(vehicle=${this.vehicle}, observed=${this.observed}, previous=${this.previous}, scrape=${this.scrape})"
      }

      public override fun hashCode(): Int {
         return ((this.vehicle.hashCode() * 31 + java.lang.Long.hashCode(this.observed)) * 31 + this.previous.hashCode()) * 31
            + (if (this.scrape == null) 0 else this.scrape.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftWreckFire.Seen) {
            return false
         } else {
            val var2: AircraftWreckFire.Seen = other as AircraftWreckFire.Seen
            if (!(this.vehicle == (other as AircraftWreckFire.Seen).vehicle)) {
               return false
            } else if (this.observed != var2.observed) {
               return false
            } else if (!(this.previous == var2.previous)) {
               return false
            } else {
               return this.scrape == var2.scrape
            }
         }
      }
   }
}
