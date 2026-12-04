package com.atsuishio.superbwarfare.client.aircraft

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.LinkedHashMap
import java.util.UUID
import net.minecraft.world.phys.Vec3

internal class AircraftArmamentStateCache {
   private final val entries: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.Entry> = LinkedHashMap()

   public final val size: Int
      public final get() {
         return this.entries.size()
      }


   public fun get(id: UUID): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.Entry? {
      return this.entries.get(id)
   }

   public fun clear() {
      this.entries.clear()
   }

   public fun receive(json: JsonObject): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.Entry? {
      val var2: AircraftArmamentStateCache.ReceiveResult = this.receiveResult(json)
      return if ((var2 as? AircraftArmamentStateCache.ReceiveResult.Accepted) != null)
         (var2 as? AircraftArmamentStateCache.ReceiveResult.Accepted).getEntry()
         else
         null
   }

   public fun receiveResult(json: JsonObject): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.ReceiveResult {
      var vehicleId: UUID = null

      try {
         var var40: JsonElement = json.get("Vehicle")
         if (var40 != null) {
            var40 = if (var40.isJsonPrimitive() && var40.getAsJsonPrimitive().isString()) var40 else null
            if (var40 != null) {
               val var42: java.lang.String = var40.getAsString()
               if (var42 != null) {
                  val e: UUID = UUID.fromString(var42)
                  vehicleId = e
                  val var23: AircraftArmamentStateCache.Entry = this.entries.get(e)
                  val var50: AircraftArmamentStateCache.Entry
                  if (json.has("Definition")) {
                     val entityId: AircraftArmamentSnapshot.DecodeResult = AircraftArmamentSnapshot.Companion.decodeResult(json)
                     if (entityId is AircraftArmamentSnapshot.DecodeResult.Invalid) {
                        return AircraftArmamentStateCache.ReceiveResult.Rejected(e, (entityId as AircraftArmamentSnapshot.DecodeResult.Invalid).getReason())
                     }

                     var var27: AircraftArmamentSnapshot = (entityId as AircraftArmamentSnapshot.DecodeResult.Ok).getSnapshot()
                     val var43: java.lang.Long = this.revision(json, "CatalogueRevision")
                     val it: Long = var43 ?: 0L
                     val var44: java.lang.Long = this.revision(json, "PointRevision")
                     var point: Long = var44 ?: 0L
                     if (var23 != null
                        && (it < var23.getCatalogueRevision() || it == var23.getCatalogueRevision() && var27.getRevision() < var23.getSnapshot().getRevision())
                        )
                      {
                        return AircraftArmamentStateCache.ReceiveResult.Stale(
                           e,
                           "stale revision (catalogue $it < ${var23.getCatalogueRevision()} or rev ${var27.getRevision()} < ${var23.getSnapshot().getRevision()})"
                        )
                     }

                     val merged: JsonObject = json.deepCopy()
                     if (!merged.has("Epoch")) {
                        run label211@{
                           if (var23 != null) {
                              val var45: JsonObject = var23.getJson()
                              if (var45 != null) {
                                 var46 = var45.has("Epoch")
                                 return@label211
                              }
                           }

                           var46 = false
                        }

                        if (var46) {
                           merged.add("Epoch", var23.getJson().get("Epoch").deepCopy())
                        }
                     }

                     if (!merged.has("PodActive") && var23 != null && var27.getDefinition().getPod() != null) {
                        var27 = AircraftArmamentSnapshot.copy$default(
                           var27,
                           null,
                           0,
                           0L,
                           null,
                           null,
                           null,
                           null,
                           null,
                           var23.getSnapshot().getPodActive(),
                           null,
                           null,
                           null,
                           0,
                           null,
                           null,
                           null,
                           false,
                           false,
                           null,
                           null,
                           null,
                           2096895,
                           null
                        )
                        merged.addProperty("PodActive", var27.getPodActive())
                     }

                     if (var23 != null && point < var23.getPointRevision()) {
                        var27 = AircraftArmamentSnapshot.copy$default(
                           var27,
                           null,
                           0,
                           0L,
                           null,
                           null,
                           null,
                           null,
                           var23.getSnapshot().getPoint(),
                           false,
                           null,
                           null,
                           null,
                           0,
                           null,
                           null,
                           var23.getSnapshot().getMarks(),
                           false,
                           false,
                           null,
                           null,
                           null,
                           2064255,
                           null
                        )
                        point = var23.getPointRevision()
                        if (var23.getJson().has("Point")) {
                           merged.add("Point", var23.getJson().get("Point").deepCopy())
                        } else {
                           merged.remove("Point")
                        }

                        if (var23.getJson().has("Marks")) {
                           merged.add("Marks", var23.getJson().get("Marks").deepCopy())
                        } else {
                           merged.remove("Marks")
                        }

                        merged.addProperty("PointRevision", point)
                     }

                     run label201@{
                        if (var23 != null) {
                           val var47: AircraftArmamentSnapshot = var23.getSnapshot()
                           if (var47 != null) {
                              var48 = var47.getSeek()
                              return@label201
                           }
                        }

                        var48 = null
                     }

                     if (var48 != null) {
                        val var49: AircraftSeekView = var27.getSeek()
                        if ((if (var49 != null) var49.getRevision() else -1L) < var23.getSnapshot().getSeek().getRevision()) {
                           var27 = AircraftArmamentSnapshot.copy$default(
                              var27,
                              null,
                              0,
                              0L,
                              null,
                              null,
                              null,
                              null,
                              null,
                              false,
                              null,
                              null,
                              null,
                              0,
                              var23.getSnapshot().getSeek(),
                              null,
                              null,
                              false,
                              false,
                              null,
                              null,
                              null,
                              2088959,
                              null
                           )
                           merged.add("Seek", var23.getJson().get("Seek").deepCopy())
                        }
                     }

                     var50 = AircraftArmamentStateCache.Entry(var27, merged, var27.allStoreBones(), var27.visibleBones(), it, point)
                  } else {
                     if (var23 == null) {
                        return AircraftArmamentStateCache.ReceiveResult.Rejected(e, "thin update arrived before full snapshot")
                     }

                     var var25: java.lang.Long
                     run label233@{
                        var25 = this.revision(json, "EntityId")
                        val var28: Long = var23.getSnapshot().getEntityId()
                        if (var25 != null) {
                           if (var25 == var28) {
                              var51 = true
                              return@label233
                           }
                        }

                        var51 = false
                     }

                     if (!var51) {
                        throw IllegalArgumentException(("thin update EntityId $var25 does not match ${var23.getSnapshot().getEntityId()}").toString())
                     }

                     if (json.has("Seek")) {
                        val var56: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                        val var60: JsonObject = json.getAsJsonObject("Seek")
                        val var30: AircraftSeekView = var56.decodeSeek(var60)
                        val var57: AircraftSeekView = var23.getSnapshot().getSeek()
                        val var31: Long = if (var57 != null) var57.getRevision() else -1L
                        if (var30.getRevision() <= var31) {
                           return AircraftArmamentStateCache.ReceiveResult.Stale(e, "stale seek revision ${var30.getRevision()} <= $var31")
                        }

                        val var36: JsonObject = this.copyHeader(var23.getJson())
                        var36.add("Seek", json.get("Seek").deepCopy())
                        val var37: AircraftArmamentStateCache.Entry = AircraftArmamentStateCache.Entry.copy$default(
                           var23,
                           AircraftArmamentSnapshot.copy$default(
                              var23.getSnapshot(),
                              null,
                              0,
                              0L,
                              null,
                              null,
                              null,
                              null,
                              null,
                              false,
                              null,
                              null,
                              null,
                              0,
                              var30,
                              null,
                              null,
                              false,
                              false,
                              null,
                              null,
                              null,
                              2088959,
                              null
                           ),
                           var36,
                           null,
                           null,
                           0L,
                           0L,
                           60,
                           null
                        )
                        this.entries.put(e, var37)
                        return AircraftArmamentStateCache.ReceiveResult.Accepted(var37)
                     }

                     val var52: java.lang.Long = this.revision(json, "PointRevision")
                     if (var52 == null) {
                        return AircraftArmamentStateCache.ReceiveResult.Rejected(e, "thin point update missing PointRevision")
                     }

                     val pointRevisionx: Long = var52
                     if (pointRevisionx <= var23.getPointRevision()) {
                        return AircraftArmamentStateCache.ReceiveResult.Stale(e, "stale point revision $pointRevisionx <= ${var23.getPointRevision()}")
                     }

                     var40 = json.get("ClearPoint")
                     val var54: Boolean
                     if (var40 == null) {
                        var54 = false
                     } else {
                        if (!var40.isJsonPrimitive() || !var40.getAsJsonPrimitive().isBoolean()) {
                           throw IllegalArgumentException("ClearPoint must be boolean".toString())
                        }

                        var54 = var40.getAsBoolean()
                     }

                     if (!var54 && !json.has("Point")) {
                        return AircraftArmamentStateCache.ReceiveResult.Rejected(e, "thin point update missing Point")
                     }

                     val var35: Vec3 = if (var54) null else AircraftArmamentSnapshot.Companion.vector(json.get("Point"), 3.0E7)
                     val marks: java.util.List = if (var54) CollectionsKt.emptyList() else AircraftDesignationMark.Companion.decode(json)
                     val var38: JsonObject = this.copyHeader(var23.getJson())
                     if (var54) {
                        var38.remove("Point")
                     } else {
                        var38.add("Point", json.get("Point").deepCopy())
                     }

                     if (marks.isEmpty()) {
                        var38.remove("Marks")
                     } else {
                        var38.add("Marks", json.get("Marks").deepCopy())
                     }

                     var38.addProperty("PointRevision", pointRevisionx)
                     var50 = AircraftArmamentStateCache.Entry.copy$default(
                        var23,
                        AircraftArmamentSnapshot.copy$default(
                           var23.getSnapshot(),
                           null,
                           0,
                           0L,
                           null,
                           null,
                           null,
                           null,
                           var35,
                           false,
                           null,
                           null,
                           null,
                           0,
                           null,
                           null,
                           marks,
                           false,
                           false,
                           null,
                           null,
                           null,
                           2064255,
                           null
                        ),
                        var38,
                        null,
                        null,
                        0L,
                        pointRevisionx,
                        28,
                        null
                     )
                  }

                  this.entries.put(e, var50)

                  while (this.entries.size() > 512) {
                     val var55: LinkedHashMap = this.entries
                     val var59: java.util.Set = this.entries.keySet()
                     var55.remove(CollectionsKt.first(var59))
                  }

                  return AircraftArmamentStateCache.ReceiveResult.Accepted(var50)
               }
            }
         }

         return AircraftArmamentStateCache.ReceiveResult.Rejected(null, "missing Vehicle UUID")
      } catch (var21: RuntimeException) {
         var var58: java.lang.String
         var var10000: UUID
         run label173@{
            var10000 = vehicleId
            var58 = var21.getMessage()
            if (var58 != null) {
               val var18: Boolean = !StringsKt.isBlank(var58)
               var10000 = vehicleId
               var58 = if (var18) var58 else null
               if ((if (var18) var58 else null) != null) {
                  return@label173
               }
            }

            var58 = var21.getClass().getSimpleName()
         }

         return AircraftArmamentStateCache.ReceiveResult.Rejected(var10000, var58)
      }
   }

   private fun copyHeader(source: JsonObject): JsonObject {
      val var2: JsonObject = JsonObject()
      val copy: JsonObject = var2

      for (java.util.Map.Entry var6 : source.entrySet()) {
         copy.add(var6.getKey() as java.lang.String, var6.getValue() as JsonElement)
      }

      return var2
   }

   private fun revision(json: JsonObject, key: String): Long? {
      val var10000: JsonElement = json.get(key)
      val var14: java.lang.Long
      if (var10000 != null) {
         if (!var10000.isJsonPrimitive() || !var10000.getAsJsonPrimitive().isNumber()) {
            throw IllegalArgumentException(("$key must be an integer").toString())
         }

         val var6: Long = var10000.getAsBigDecimal().longValueExact()
         if (var6 < 0L) {
            throw IllegalArgumentException(("$key must be non-negative").toString())
         }

         var14 = var6
      } else {
         var14 = null
      }

      return var14
   }

   public companion object {
      public const val MAX_ENTRIES: Int
   }

   public data class Entry(snapshot: AircraftArmamentSnapshot,
      json: JsonObject,
      allBones: Set<String>,
      visibleBones: Set<String>,
      catalogueRevision: Long,
      pointRevision: Long
   ) {
      public final val snapshot: AircraftArmamentSnapshot
      public final val json: JsonObject
      public final val allBones: Set<String>
      public final val visibleBones: Set<String>
      public final val catalogueRevision: Long
      public final val pointRevision: Long

      init {
         this.snapshot = snapshot
         this.json = json
         this.allBones = allBones
         this.visibleBones = visibleBones
         this.catalogueRevision = catalogueRevision
         this.pointRevision = pointRevision
      }

      public operator fun component1(): AircraftArmamentSnapshot {
         return this.snapshot
      }

      public operator fun component2(): JsonObject {
         return this.json
      }

      public operator fun component3(): Set<String> {
         return this.allBones
      }

      public operator fun component4(): Set<String> {
         return this.visibleBones
      }

      public operator fun component5(): Long {
         return this.catalogueRevision
      }

      public operator fun component6(): Long {
         return this.pointRevision
      }

      public fun copy(
         snapshot: AircraftArmamentSnapshot = this.snapshot,
         json: JsonObject = this.json,
         allBones: Set<String> = this.allBones,
         visibleBones: Set<String> = this.visibleBones,
         catalogueRevision: Long = this.catalogueRevision,
         pointRevision: Long = this.pointRevision
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.Entry {
         return AircraftArmamentStateCache.Entry(snapshot, json, allBones, visibleBones, catalogueRevision, pointRevision)
      }

      public override fun toString(): String {
         return "Entry(snapshot=${this.snapshot}, json=${this.json}, allBones=${this.allBones}, visibleBones=${this.visibleBones}, catalogueRevision=${this.catalogueRevision}, pointRevision=${this.pointRevision})"
      }

      public override fun hashCode(): Int {
         return (
                  (((this.snapshot.hashCode() * 31 + this.json.hashCode()) * 31 + this.allBones.hashCode()) * 31 + this.visibleBones.hashCode()) * 31
                     + java.lang.Long.hashCode(this.catalogueRevision)
               )
               * 31
            + java.lang.Long.hashCode(this.pointRevision)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftArmamentStateCache.Entry) {
            return false
         } else {
            val var2: AircraftArmamentStateCache.Entry = other as AircraftArmamentStateCache.Entry
            if (!(this.snapshot == (other as AircraftArmamentStateCache.Entry).snapshot)) {
               return false
            } else if (!(this.json == var2.json)) {
               return false
            } else if (!(this.allBones == var2.allBones)) {
               return false
            } else if (!(this.visibleBones == var2.visibleBones)) {
               return false
            } else if (this.catalogueRevision != var2.catalogueRevision) {
               return false
            } else {
               return this.pointRevision == var2.pointRevision
            }
         }
      }
   }

   public sealed class ReceiveResult protected constructor() {
      public data class Accepted(entry: com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.Entry) : AircraftArmamentStateCache.ReceiveResult() {
         public final val entry: com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.Entry

         init {
            this.entry = entry
         }

         public operator fun component1(): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.Entry {
            return this.entry
         }

         public fun copy(entry: com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.Entry = this.entry): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.ReceiveResult.Accepted {
            return AircraftArmamentStateCache.ReceiveResult.Accepted(entry)
         }

         public override fun toString(): String {
            return "Accepted(entry=${this.entry})"
         }

         public override fun hashCode(): Int {
            return this.entry.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftArmamentStateCache.ReceiveResult.Accepted) {
               return false
            } else {
               return this.entry == (other as AircraftArmamentStateCache.ReceiveResult.Accepted).entry
            }
         }
      }

      public data class Rejected(vehicle: UUID?, reason: String) : AircraftArmamentStateCache.ReceiveResult() {
         public final val vehicle: UUID?
         public final val reason: String

         init {
            this.vehicle = vehicle
            this.reason = reason
         }

         public operator fun component1(): UUID? {
            return this.vehicle
         }

         public operator fun component2(): String {
            return this.reason
         }

         public fun copy(vehicle: UUID? = this.vehicle, reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.ReceiveResult.Rejected {
            return AircraftArmamentStateCache.ReceiveResult.Rejected(vehicle, reason)
         }

         public override fun toString(): String {
            return "Rejected(vehicle=${this.vehicle}, reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return (if (this.vehicle == null) 0 else this.vehicle.hashCode()) * 31 + this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftArmamentStateCache.ReceiveResult.Rejected) {
               return false
            } else {
               val var2: AircraftArmamentStateCache.ReceiveResult.Rejected = other as AircraftArmamentStateCache.ReceiveResult.Rejected
               if (!(this.vehicle == (other as AircraftArmamentStateCache.ReceiveResult.Rejected).vehicle)) {
                  return false
               } else {
                  return this.reason == var2.reason
               }
            }
         }
      }

      public data class Stale(vehicle: UUID?, reason: String) : AircraftArmamentStateCache.ReceiveResult() {
         public final val vehicle: UUID?
         public final val reason: String

         init {
            this.vehicle = vehicle
            this.reason = reason
         }

         public operator fun component1(): UUID? {
            return this.vehicle
         }

         public operator fun component2(): String {
            return this.reason
         }

         public fun copy(vehicle: UUID? = this.vehicle, reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentStateCache.ReceiveResult.Stale {
            return AircraftArmamentStateCache.ReceiveResult.Stale(vehicle, reason)
         }

         public override fun toString(): String {
            return "Stale(vehicle=${this.vehicle}, reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return (if (this.vehicle == null) 0 else this.vehicle.hashCode()) * 31 + this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftArmamentStateCache.ReceiveResult.Stale) {
               return false
            } else {
               val var2: AircraftArmamentStateCache.ReceiveResult.Stale = other as AircraftArmamentStateCache.ReceiveResult.Stale
               if (!(this.vehicle == (other as AircraftArmamentStateCache.ReceiveResult.Stale).vehicle)) {
                  return false
               } else {
                  return this.reason == var2.reason
               }
            }
         }
      }
   }
}
