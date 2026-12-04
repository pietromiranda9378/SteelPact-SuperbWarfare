package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore
import com.atsuishio.superbwarfare.client.FarVehicleClient
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.common.collect.ImmutableList
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.ArrayList
import java.util.HashSet
import kotlin.enums.EnumEntries
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public data class RwrDisplayState @JvmOverloads  public constructor(threats: List<com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Threat>,
   locked: Boolean,
   launch: Boolean,
   live: Boolean,
   flares: Int? = null,
   chaff: Int? = null,
   cmProgram: String = "",
   ecmActive: Boolean = false
) {
   public final val threats: List<com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Threat>
   public final val locked: Boolean
   public final val launch: Boolean
   public final val live: Boolean
   public final val flares: Int?
   public final val chaff: Int?
   public final val cmProgram: String
   public final val ecmActive: Boolean

   init {
      this.threats = threats
      this.locked = locked
      this.launch = launch
      this.live = live
      this.flares = flares
      this.chaff = chaff
      this.cmProgram = cmProgram
      this.ecmActive = ecmActive
   }

   public operator fun component1(): List<com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Threat> {
      return this.threats
   }

   public operator fun component2(): Boolean {
      return this.locked
   }

   public operator fun component3(): Boolean {
      return this.launch
   }

   public operator fun component4(): Boolean {
      return this.live
   }

   public operator fun component5(): Int? {
      return this.flares
   }

   public operator fun component6(): Int? {
      return this.chaff
   }

   public operator fun component7(): String {
      return this.cmProgram
   }

   public operator fun component8(): Boolean {
      return this.ecmActive
   }

   public fun copy(
      threats: List<com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Threat> = this.threats,
      locked: Boolean = this.locked,
      launch: Boolean = this.launch,
      live: Boolean = this.live,
      flares: Int? = this.flares,
      chaff: Int? = this.chaff,
      cmProgram: String = this.cmProgram,
      ecmActive: Boolean = this.ecmActive
   ): RwrDisplayState {
      return RwrDisplayState(threats, locked, launch, live, flares, chaff, cmProgram, ecmActive)
   }

   public override fun toString(): String {
      return "RwrDisplayState(threats=${this.threats}, locked=${this.locked}, launch=${this.launch}, live=${this.live}, flares=${this.flares}, chaff=${this.chaff}, cmProgram=${this.cmProgram}, ecmActive=${this.ecmActive})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 (
                                          (
                                                   (this.threats.hashCode() * 31 + java.lang.Boolean.hashCode(this.locked)) * 31
                                                      + java.lang.Boolean.hashCode(this.launch)
                                                )
                                                * 31
                                             + java.lang.Boolean.hashCode(this.live)
                                       )
                                       * 31
                                    + (if (this.flares == null) 0 else this.flares.hashCode())
                              )
                              * 31
                           + (if (this.chaff == null) 0 else this.chaff.hashCode())
                     )
                     * 31
                  + this.cmProgram.hashCode()
            )
            * 31
         + java.lang.Boolean.hashCode(this.ecmActive)
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is RwrDisplayState) {
         return false
      } else {
         val var2: RwrDisplayState = other as RwrDisplayState
         if (!(this.threats == (other as RwrDisplayState).threats)) {
            return false
         } else if (this.locked != var2.locked) {
            return false
         } else if (this.launch != var2.launch) {
            return false
         } else if (this.live != var2.live) {
            return false
         } else if (!(this.flares == var2.flares)) {
            return false
         } else if (!(this.chaff == var2.chaff)) {
            return false
         } else if (!(this.cmProgram == var2.cmProgram)) {
            return false
         } else {
            return this.ecmActive == var2.ecmActive
         }
      }
   }

   @JvmOverloads
   fun RwrDisplayState(
      threats: MutableList<RwrDisplayState.Threat>, locked: Boolean, launch: Boolean, live: Boolean, flares: Int?, chaff: Int?, cmProgram: java.lang.String
   ) {
      this(threats, locked, launch, live, flares, chaff, cmProgram, false, 128, null)
   }

   @JvmOverloads
   fun RwrDisplayState(threats: MutableList<RwrDisplayState.Threat>, locked: Boolean, launch: Boolean, live: Boolean, flares: Int?, chaff: Int?) {
      this(threats, locked, launch, live, flares, chaff, null, false, 192, null)
   }

   @JvmOverloads
   fun RwrDisplayState(threats: MutableList<RwrDisplayState.Threat>, locked: Boolean, launch: Boolean, live: Boolean, flares: Int?) {
      this(threats, locked, launch, live, flares, null, null, false, 224, null)
   }

   @JvmOverloads
   fun RwrDisplayState(threats: MutableList<RwrDisplayState.Threat>, locked: Boolean, launch: Boolean, live: Boolean) {
      this(threats, locked, launch, live, null, null, null, false, 240, null)
   }

      public companion object {
      public final val STILL: RwrDisplayState
      private const val AIR_RANGE: Double
      private const val GROUND_RANGE: Double
      private const val MISSILE_RANGE: Double
      private const val NOSE_CONE_COS: Double
      private const val MISSILE_CONE_COS: Double
      private const val MAX_THREATS: Int
      private const val MIN_GROUND_BELOW: Double
      private final var serverFeed: com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Companion.ServerFeed?
      private final var serverFeedLevel: ClientLevel?
      private const val SERVER_FEED_STALE_TICKS: Long

      public fun receiveServerThreats(vehicle: VehicleEntity, json: JsonObject) {
         val list: Level = vehicle.level()
         val var10000: ClientLevel = list as? ClientLevel
         if ((list as? ClientLevel) != null) {
            val var28: JsonArray = json.getAsJsonArray("RwrThreats")
            if (var28 != null) {
               val var27: ArrayList = ArrayList(var28.size())
               val var29: java.util.Iterator = var28.iterator()
               val var6: java.util.Iterator = var29

               while (var6.hasNext()) {
                  val elem: JsonElement = var6.next() as JsonElement
                  if (elem.isJsonObject()) {
                     val obj: JsonObject = elem.getAsJsonObject()
                     val var30: JsonElement = obj.get("X")
                     if (var30 != null) {
                        val x: Double = var30.getAsDouble()
                        val var31: JsonElement = obj.get("Y")
                        if (var31 != null) {
                           val y: Double = var31.getAsDouble()
                           val var32: JsonElement = obj.get("Z")
                           if (var32 != null) {
                              val z: Double = var32.getAsDouble()
                              if (!java.lang.Double.isInfinite(x)
                                 && !java.lang.Double.isNaN(x)
                                 && !java.lang.Double.isInfinite(y)
                                 && !java.lang.Double.isNaN(y)
                                 && !java.lang.Double.isInfinite(z)
                                 && !java.lang.Double.isNaN(z)) {
                                 run label111@{
                                    val var33: JsonElement = obj.get("Kind")
                                    if (var33 != null) {
                                       var34 = var33.getAsString()
                                       if (var34 != null) {
                                          return@label111
                                       }
                                    }

                                    var34 = ""
                                 }

                                 run label106@{
                                    val var35: JsonElement = obj.get("Mode")
                                    if (var35 != null) {
                                       var36 = var35.getAsString()
                                       if (var36 != null) {
                                          return@label106
                                       }
                                    }

                                    var36 = ""
                                 }

                                 var pitbull: Boolean
                                 var entityId: Int
                                 run label100@{
                                    val var37: JsonElement = obj.get("ActivePitbull")
                                    pitbull = var37 != null && var37.getAsBoolean()
                                    val var38: JsonElement = obj.get("EntityId")
                                    entityId = if (var38 != null) var38.getAsInt() else 0
                                    val var39: JsonElement = obj.get("Range")
                                    if (var39 != null) {
                                       val var21: java.lang.Double = var39.getAsDouble()
                                       val it: Double = var21.toDouble()
                                       val var40: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it) && it > 0.0)
                                          var21
                                          else
                                          null
                                       if (var40 != null) {
                                          var41 = var40
                                          return@label100
                                       }
                                    }

                                    var41 = 0.0
                                 }

                                 var27.add(RwrDisplayState.Companion.ServerThreat(var34, var36, pitbull, Vec3(x, y, z), entityId, var41))
                              }
                           }
                        }
                     }
                  }
               }

               RwrDisplayState.access$setServerFeedLevel$cp(var10000)
               RwrDisplayState.access$setServerFeed$cp(RwrDisplayState.Companion.ServerFeed(vehicle.getId(), var10000.getGameTime(), var27))
            }
         }
      }

      internal fun isGroundThreatBelow(offsetY: Double): Boolean {
         return -offsetY >= 8.0
      }

      public fun sample(vehicle: VehicleEntity, partialTick: Float): RwrDisplayState {
         val lockLevel: Level = vehicle.level()
         val var10000: ClientLevel = lockLevel as? ClientLevel
         if ((lockLevel as? ClientLevel) == null) {
            return RwrDisplayState.STILL
         } else {
            var flags: Int
            var self: Vec3
            run label457@{
               flags = vehicle.getIncomingMissileWarning()
               var31 = vehicle.getAircraftThreatLevel()
               self = vehicle.getPosition(partialTick)
               val var100: LocalPlayer = Minecraft.getInstance().player
               if (var100 != null) {
                  val var101: LocalPlayer = if (var100.getVehicle() === vehicle) var100 else null
                  if (var101 != null) {
                     var102 = var101 as Entity
                     return@label457
                  }
               }

               var102 = vehicle.getFirstPassenger()
            }

            val selfCrew: Entity = var102
            val candidates: ArrayList = ArrayList()
            val seen: HashSet = HashSet()
            val var32: HashSet = HashSet()
            seen.add(vehicle.getUUID().toString())
            var32.add(vehicle.getId())
            val var103: RwrDisplayState.Companion.ServerFeed = RwrDisplayState.access$getServerFeed$cp()
            val var105: RwrDisplayState.Companion.ServerFeed
            if (var103 != null) {
               run label449@{
                  if (RwrDisplayState.access$getServerFeedLevel$cp() === var10000 && var103.getVehicleId() == vehicle.getId()) {
                     val ecmOn: Long = var10000.getGameTime() - var103.getReceivedAt()
                     if (0L <= ecmOn && ecmOn < 41L) {
                        var104 = true
                        return@label449
                     }
                  }

                  var104 = false
               }

               var105 = if (var104) var103 else null
            } else {
               var105 = null
            }

            var var33: Boolean = false
            if (var105 != null) {
               for (RwrDisplayState.Companion.ServerThreat st : var105.getThreats()) {
                  if (cm.getEntityId() != 0) {
                     var32.add(cm.getEntityId())
                  }

                  val var48: Vec3 = cm.getPos().subtract(self)
                  val var56: Double = var48.length()
                  if (!java.lang.Double.isInfinite(var56) && !java.lang.Double.isNaN(var56) && !(var56 < 1.0)) {
                     val `e$iv`: java.lang.String = cm.getKind()
                     var var106: Triple
                     switch (e$iv.hashCode()) {
                        case 1190677793:
                           if (!`e$iv`.equals("RADAR_SEARCH")) {
                              continue
                           }

                           val var80: Boolean = cm.getEntityId() == 0 || this.isGroundThreatBelow$superbwarfare(var48.y)
                           var106 = Triple(
                              if (var80) RwrDisplayState.Type.GROUND else RwrDisplayState.Type.AIR,
                              if (cm.getRange() > 0.0) cm.getRange() else (if (var80) 1500.0 else 3000.0),
                              false
                           )
                           break
                        case 1787432198:
                           if (!`e$iv`.equals("MISSILE")) {
                              continue
                           }

                           var33 = true
                           var106 = Triple(RwrDisplayState.Type.MISSILE, 2000.0, true)
                           break
                        case 2088188644:
                           if (`e$iv`.equals("RADAR_LOCK")) {
                              val `item$iv$iv`: Boolean = cm.getEntityId() == 0 || this.isGroundThreatBelow$superbwarfare(var48.y)
                              var106 = Triple(
                                 if (`item$iv$iv`) RwrDisplayState.Type.GROUND else RwrDisplayState.Type.AIR,
                                 if (cm.getRange() > 0.0) cm.getRange() else (if (`item$iv$iv`) 1500.0 else 3000.0),
                                 true
                              )
                              break
                           }
                        default:
                           continue
                     }

                     val var72: RwrDisplayState.Type = var106.component1() as RwrDisplayState.Type
                     val var81: Double = (var106.component2() as java.lang.Number).toDouble()
                     val var24: Boolean = var106.component3() as java.lang.Boolean
                     val local: Vec3 = vehicle.worldDirectionToVehicleLocal(var48, partialTick)
                     candidates.add(
                        RwrDisplayState.Companion.Candidate(
                           RwrDisplayState.Threat(
                              Math.toDegrees(Math.atan2(-local.x, local.z)), RangesKt.coerceIn(1.0 - var56 / var81, 0.05, 1.0), var72, var24
                           ),
                           false
                        )
                     )
                  }
               }
            }

            for (Entity e : var10000.entitiesForRendering()) {
               if (var40 != vehicle && !var40.isRemoved() && var40.isAlive()) {
                  if (var32.contains(var40.getId())) {
                     if (var40 is VehicleEntity) {
                        seen.add((var40 as VehicleEntity).getUUID().toString())
                     }
                  } else {
                     if (var40 is VehicleEntity) {
                        if (FarVehicleClient.INSTANCE.shouldUseRenderCopy(var40 as VehicleEntity)) {
                           continue
                        }

                        seen.add((var40 as VehicleEntity).getUUID().toString())
                     }

                     val var49: Vec3 = var40.getPosition(partialTick).subtract(self)
                     val var57: Double = var49.length()
                     if (!(var57 < 2.0)) {
                        run label498@{
                           label394@
                           if (var40 !is MissileProjectile) {
                              if (var40 is Projectile) {
                                 val var107: java.lang.String = var40.getClass().getSimpleName()
                                 if (StringsKt.contains(var107, "missile", true)) {
                                    break@label394
                                 }
                              }

                              if (var40 is VehicleEntity
                                 && !(var40 as VehicleEntity).isWreck()
                                 && (var40 as VehicleEntity).isRadarEmitting()
                                 && (
                                    (var40 as VehicleEntity).isFixedWingFlightVehicle()
                                       || (var40 as VehicleEntity).getVehicleType() === VehicleType.HELICOPTER && !(var40 as VehicleEntity).onGround()
                                 )) {
                                 if (var57 > 3000.0 || (var40 as VehicleEntity).getPassengers().isEmpty()) {
                                    continue
                                 }

                                 val var10001: VehicleEntity = var40 as VehicleEntity
                                 val var10002: Vec3 = var49.reverse()
                                 if (!this.noseOn(var10001, var10002, var57, partialTick)) {
                                    continue
                                 }

                                 var109 = TuplesKt.to(RwrDisplayState.Type.AIR, var57 / 3000.0)
                                 return@label498
                              }

                              if (var40 !is VehicleEntity || (var40 as VehicleEntity).isWreck() || !(var40 as VehicleEntity).isRadarEmitting()) {
                                 continue
                              }

                              val var108: java.util.List = (var40 as VehicleEntity).getPassengers()
                              if (var108.isEmpty()
                                 || !(var40 as VehicleEntity).onGround()
                                 || var57 > 1500.0
                                 || !this.isGroundThreatBelow$superbwarfare(var49.y)) {
                                 continue
                              }

                              var109 = TuplesKt.to(RwrDisplayState.Type.GROUND, var57 / 1500.0)
                              return@label498
                           }

                           if (var57 > 2000.0) {
                              continue
                           }

                           val var73: Vec3 = (var40 as Projectile).getDeltaMovement()
                           val var82: Double = var73.length()
                           if (var82 < 0.5 || var73.dot(var49) / (var82 * var57) > -0.9) {
                              continue
                           }

                           var109 = TuplesKt.to(RwrDisplayState.Type.MISSILE, var57 / 2000.0)
                        }

                        val var74: Vec3 = vehicle.worldDirectionToVehicleLocal(var49, partialTick)
                        candidates.add(
                           RwrDisplayState.Companion.Candidate(
                              RwrDisplayState.Threat(
                                 Math.toDegrees(Math.atan2(-var74.x, var74.z)),
                                 RangesKt.coerceIn(1.0 - (var109.getSecond() as java.lang.Number).toDouble(), 0.0, 1.0),
                                 var109.getFirst() as RwrDisplayState.Type,
                                 var109.getFirst() === RwrDisplayState.Type.MISSILE
                              ),
                              var40 is VehicleEntity && this.isSameTeam(vehicle, selfCrew, var40 as VehicleEntity)
                           )
                        )
                     }
                  }
               }
            }

            if (FarVehicleClient.INSTANCE.currentLevel() === var10000) {
               for (FarVehicleStore.Entry entry : FarVehicleClient.INSTANCE.getStore().values()) {
                  val var50: FarVehicleSnapshot = var41.getCurrent()
                  if (!var50.getWreck()
                     && var50.getOccupied()
                     && seen.add(var50.getUuid())
                     && !var32.contains(var50.getId())
                     && FarVehicleCopies.isRadarEmitting(var50)) {
                     val var58: Vec3 = Vec3(var50.getX() - self.x, var50.getY() - self.y, var50.getZ() - self.z)
                     val `destination$iv$iv`: Double = var58.length()
                     if (!java.lang.Double.isInfinite(`destination$iv$iv`) && !java.lang.Double.isNaN(`destination$iv$iv`) && !(`destination$iv$iv` < 2.0)) {
                        val var75: Vec3 = var58.reverse()
                        val var110: Pair
                        if (!var50.getGrounded()) {
                           if (`destination$iv$iv` > 3000.0) {
                              continue
                           }

                           if (!this.farNoseOn(var50, var75, `destination$iv$iv`)) {
                              continue
                           }

                           var110 = TuplesKt.to(RwrDisplayState.Type.AIR, `destination$iv$iv` / 3000.0)
                        } else {
                           if (`destination$iv$iv` > 1500.0 || !this.isGroundThreatBelow$superbwarfare(var58.y)) {
                              continue
                           }

                           var110 = TuplesKt.to(RwrDisplayState.Type.GROUND, `destination$iv$iv` / 1500.0)
                        }

                        val var90: Vec3 = vehicle.worldDirectionToVehicleLocal(var58, partialTick)
                        candidates.add(
                           RwrDisplayState.Companion.Candidate(
                              RwrDisplayState.Threat(
                                 Math.toDegrees(Math.atan2(-var90.x, var90.z)),
                                 RangesKt.coerceIn(1.0 - (var110.getSecond() as java.lang.Number).toDouble(), 0.0, 1.0),
                                 var110.getFirst() as RwrDisplayState.Type,
                                 false
                              ),
                              false
                           )
                        )
                     }
                  }
               }
            }

            if (var31 > 0) {
               val var37: java.lang.Iterable = candidates
               var var111: Boolean
               if (candidates is java.util.Collection && (candidates as java.util.Collection).isEmpty()) {
                  var111 = true
               } else {
                  val var51: java.util.Iterator = var37.iterator()

                  while (true) {
                     if (!var51.hasNext()) {
                        var111 = true
                        break
                     }

                     val var62: RwrDisplayState.Companion.Candidate = var51.next() as RwrDisplayState.Companion.Candidate
                     if (var62.getThreat().getType() != RwrDisplayState.Type.MISSILE && var62.getThreat().getTracking()) {
                        var111 = false
                        break
                     }
                  }
               }

               if (var111) {
                  val var43: java.lang.Iterable = candidates
                  val var63: java.util.Collection = ArrayList()

                  for (Object element$iv$iv : $this$filter$iv) {
                     if ((var85 as RwrDisplayState.Companion.Candidate).getThreat().getType() != RwrDisplayState.Type.MISSILE
                        && !(var85 as RwrDisplayState.Companion.Candidate).getFriendly()) {
                        var63.add(var85)
                     }
                  }

                  val var60: java.util.Iterator = (var63 as java.util.List).iterator()
                  val var112: Any
                  if (!var60.hasNext()) {
                     var112 = null
                  } else {
                     var var64: Any = var60.next()
                     if (!var60.hasNext()) {
                        var112 = var64
                     } else {
                        var var70: Double = (var64 as RwrDisplayState.Companion.Candidate).getThreat().getProximity()

                        do {
                           val var78: Any = var60.next()
                           val var87: Double = (var78 as RwrDisplayState.Companion.Candidate).getThreat().getProximity()
                           if (java.lang.Double.compare(var70, var87) < 0) {
                              var64 = var78
                              var70 = var87
                           }
                        } while (iterator$iv.hasNext())

                        var112 = var64
                     }
                  }

                  val var38: RwrDisplayState.Companion.Candidate = var112 as RwrDisplayState.Companion.Candidate
                  if (var112 as RwrDisplayState.Companion.Candidate != null) {
                     var38.setThreat(RwrDisplayState.Threat.copy$default(var38.getThreat(), 0.0, 0.0, null, true, 7, null))
                  }
               }
            }

            val var45: java.lang.Iterable = candidates
            val var65: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(candidates, 10))

            for (Object item$iv$iv : $this$map$iv) {
               var65.add((var88 as RwrDisplayState.Companion.Candidate).getThreat())
            }

            val var39: java.util.List = CollectionsKt.sortedWith(
               var65 as java.util.List,
               new RwrDisplayState$Companion$sample$$inlined$thenByDescending$1(new RwrDisplayState$Companion$sample$$inlined$compareByDescending$1())
            )
            val var47: Pair = vehicle.getCountermeasureCartridges()
            return RwrDisplayState(
               CollectionsKt.take(var39, 12),
               var31 > 0,
               (flags and 1) != 0 || var33 || var31 >= 2,
               true,
               if (var47 != null) var47.getFirst() as Int else null,
               if (var47 != null) var47.getSecond() as Int else null,
               vehicle.getCountermeasureProgram().getShortLabel(),
               vehicle.isChaffEmitting() || vehicle.getChaffLevel() > 0
            )
         }
      }

      private fun isSameTeam(selfVehicle: VehicleEntity, selfCrew: Entity?, other: VehicleEntity): Boolean {
         if (selfVehicle.getTeam() != null && other.isAlliedTo(selfVehicle)) {
            return true
         } else {
            if (selfCrew != null && selfCrew.getTeam() != null) {
               if (other.isAlliedTo(selfCrew)) {
                  return true
               }

               val var10000: ImmutableList = other.passengers
               val `$this$any$iv`: java.lang.Iterable = var10000 as java.lang.Iterable
               var var10: Boolean
               if (var10000 as java.lang.Iterable is java.util.Collection && ((var10000 as java.lang.Iterable) as java.util.Collection).isEmpty()) {
                  var10 = false
               } else {
                  val var6: java.util.Iterator = `$this$any$iv`.iterator()

                  while (true) {
                     if (!var6.hasNext()) {
                        var10 = false
                        break
                     }

                     if ((var6.next() as Entity).isAlliedTo(selfCrew)) {
                        var10 = true
                        break
                     }
                  }
               }

               if (var10) {
                  return true
               }
            }

            return false
         }
      }

      private fun noseOn(aircraft: VehicleEntity, toTarget: Vec3, distance: Double, partialTick: Float): Boolean {
         return aircraft.worldDirectionToVehicleLocal(toTarget, partialTick).z / distance > 0.5
      }

      private fun turretOn(ground: VehicleEntity, toTarget: Vec3, distance: Double, partialTick: Float): Boolean {
         val look: Vec3 = ground.getViewVector(partialTick)
         val horizontal: Double = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z)
         if (horizontal < 0.001) {
            return true
         } else {
            val lookH: Double = Math.sqrt(look.x * look.x + look.z * look.z)
            if (lookH < 0.001) {
               return false
            } else {
               return (look.x * toTarget.x + look.z * toTarget.z) / (lookH * horizontal) > 0.5 && distance > 0.0
            }
         }
      }

      private fun farNoseOn(snap: FarVehicleSnapshot, toTarget: Vec3, distance: Double): Boolean {
         val yr: Double = Math.toRadians(snap.getYaw().toDouble())
         val pr: Double = Math.toRadians(snap.getPitch().toDouble())
         val cp: Double = Math.cos(pr)
         return (-Math.sin(yr) * cp * toTarget.x + -Math.sin(pr) * toTarget.y + Math.cos(yr) * cp * toTarget.z) / distance > 0.5
      }

      private fun farTurretOn(snap: FarVehicleSnapshot, toTarget: Vec3, distance: Double): Boolean {
         val horizontal: Double = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z)
         if (horizontal < 0.001) {
            return true
         } else {
            var var10000: Double
            run label33@{
               if (snap.getParts().getAimPresentationValid()) {
                  val rad: Float = snap.getParts().getTurretWorldYawDegrees()
                  if (!java.lang.Float.isInfinite(rad) && !java.lang.Float.isNaN(rad)) {
                     var10000 = snap.getParts().getTurretWorldYawDegrees()
                     return@label33
                  }
               }

               var10000 = snap.getYaw()
            }

            val var15: Double = Math.toRadians(var10000)
            return (-Math.sin(var15) * toTarget.x + Math.cos(var15) * toTarget.z) / horizontal > 0.5 && distance > 0.0
         }
      }

      private class Candidate(threat: com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Threat, friendly: Boolean) {
         public final var threat: com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Threat
            internal set

         public final val friendly: Boolean

         init {
            this.threat = threat
            this.friendly = friendly
         }
      }

      private data class ServerFeed(vehicleId: Int,
         receivedAt: Long,
         threats: List<com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Companion.ServerThreat>
      ) {
         public final val vehicleId: Int
         public final val receivedAt: Long
         public final val threats: List<com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Companion.ServerThreat>

         init {
            this.vehicleId = vehicleId
            this.receivedAt = receivedAt
            this.threats = threats
         }

         public operator fun component1(): Int {
            return this.vehicleId
         }

         public operator fun component2(): Long {
            return this.receivedAt
         }

         public operator fun component3(): List<com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Companion.ServerThreat> {
            return this.threats
         }

         public fun copy(
            vehicleId: Int = this.vehicleId,
            receivedAt: Long = this.receivedAt,
            threats: List<com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Companion.ServerThreat> = this.threats
         ): com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Companion.ServerFeed {
            return RwrDisplayState.Companion.ServerFeed(vehicleId, receivedAt, threats)
         }

         public override fun toString(): String {
            return "ServerFeed(vehicleId=${this.vehicleId}, receivedAt=${this.receivedAt}, threats=${this.threats})"
         }

         public override fun hashCode(): Int {
            return (Integer.hashCode(this.vehicleId) * 31 + java.lang.Long.hashCode(this.receivedAt)) * 31 + this.threats.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is RwrDisplayState.Companion.ServerFeed) {
               return false
            } else {
               val var2: RwrDisplayState.Companion.ServerFeed = other as RwrDisplayState.Companion.ServerFeed
               if (this.vehicleId != (other as RwrDisplayState.Companion.ServerFeed).vehicleId) {
                  return false
               } else if (this.receivedAt != var2.receivedAt) {
                  return false
               } else {
                  return this.threats == var2.threats
               }
            }
         }
      }

      private data class ServerThreat(kind: String, mode: String, pitbull: Boolean, pos: Vec3, entityId: Int, range: Double) {
         public final val kind: String
         public final val mode: String
         public final val pitbull: Boolean
         public final val pos: Vec3
         public final val entityId: Int
         public final val range: Double

         init {
            this.kind = kind
            this.mode = mode
            this.pitbull = pitbull
            this.pos = pos
            this.entityId = entityId
            this.range = range
         }

         public operator fun component1(): String {
            return this.kind
         }

         public operator fun component2(): String {
            return this.mode
         }

         public operator fun component3(): Boolean {
            return this.pitbull
         }

         public operator fun component4(): Vec3 {
            return this.pos
         }

         public operator fun component5(): Int {
            return this.entityId
         }

         public operator fun component6(): Double {
            return this.range
         }

         public fun copy(
            kind: String = this.kind,
            mode: String = this.mode,
            pitbull: Boolean = this.pitbull,
            pos: Vec3 = this.pos,
            entityId: Int = this.entityId,
            range: Double = this.range
         ): com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Companion.ServerThreat {
            return RwrDisplayState.Companion.ServerThreat(kind, mode, pitbull, pos, entityId, range)
         }

         public override fun toString(): String {
            return "ServerThreat(kind=${this.kind}, mode=${this.mode}, pitbull=${this.pitbull}, pos=${this.pos}, entityId=${this.entityId}, range=${this.range})"
         }

         public override fun hashCode(): Int {
            return (
                     (((this.kind.hashCode() * 31 + this.mode.hashCode()) * 31 + java.lang.Boolean.hashCode(this.pitbull)) * 31 + this.pos.hashCode()) * 31
                        + Integer.hashCode(this.entityId)
                  )
                  * 31
               + java.lang.Double.hashCode(this.range)
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is RwrDisplayState.Companion.ServerThreat) {
               return false
            } else {
               val var2: RwrDisplayState.Companion.ServerThreat = other as RwrDisplayState.Companion.ServerThreat
               if (!(this.kind == (other as RwrDisplayState.Companion.ServerThreat).kind)) {
                  return false
               } else if (!(this.mode == var2.mode)) {
                  return false
               } else if (this.pitbull != var2.pitbull) {
                  return false
               } else if (!(this.pos == var2.pos)) {
                  return false
               } else if (this.entityId != var2.entityId) {
                  return false
               } else {
                  return java.lang.Double.compare(this.range, var2.range) == 0
               }
            }
         }
      }
   }

   public data class Threat(bearing: Double, proximity: Double, type: com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Type, tracking: Boolean) {
      public final val bearing: Double
      public final val proximity: Double
      public final val type: com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Type
      public final val tracking: Boolean

      init {
         this.bearing = bearing
         this.proximity = proximity
         this.type = type
         this.tracking = tracking
      }

      public operator fun component1(): Double {
         return this.bearing
      }

      public operator fun component2(): Double {
         return this.proximity
      }

      public operator fun component3(): com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Type {
         return this.type
      }

      public operator fun component4(): Boolean {
         return this.tracking
      }

      public fun copy(
         bearing: Double = this.bearing,
         proximity: Double = this.proximity,
         type: com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Type = this.type,
         tracking: Boolean = this.tracking
      ): com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState.Threat {
         return RwrDisplayState.Threat(bearing, proximity, type, tracking)
      }

      public override fun toString(): String {
         return "Threat(bearing=${this.bearing}, proximity=${this.proximity}, type=${this.type}, tracking=${this.tracking})"
      }

      public override fun hashCode(): Int {
         return ((java.lang.Double.hashCode(this.bearing) * 31 + java.lang.Double.hashCode(this.proximity)) * 31 + this.type.hashCode()) * 31
            + java.lang.Boolean.hashCode(this.tracking)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is RwrDisplayState.Threat) {
            return false
         } else {
            val var2: RwrDisplayState.Threat = other as RwrDisplayState.Threat
            if (java.lang.Double.compare(this.bearing, (other as RwrDisplayState.Threat).bearing) != 0) {
               return false
            } else if (java.lang.Double.compare(this.proximity, var2.proximity) != 0) {
               return false
            } else if (this.type != var2.type) {
               return false
            } else {
               return this.tracking == var2.tracking
            }
         }
      }
   }

   public enum class Type {
      MISSILE,
      AIR,
      GROUND
      @JvmStatic
      fun getEntries(): EnumEntries<RwrDisplayState.Type> {
         return $ENTRIES;
      }
   }
}
