package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.ArrayList
import java.util.Collections
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

public data class AircraftDesignationMark(position: Vec3, entityId: Int? = null, offset: Vec3? = null) {
   public final val position: Vec3
   public final val entityId: Int?
   public final val offset: Vec3?

   init {
      this.position = position
      this.entityId = entityId
      this.offset = offset
   }

   public fun display(level: Level?, partial: Float): Vec3 {
      if (this.entityId == null) {
         return this.position
      } else {
         val id: Int = this.entityId
         if (this.offset == null) {
            return this.position
         } else {
            val local: Vec3 = this.offset
            val var7: Entity = if (level != null) level.getEntity(id) else null
            val var10000: VehicleEntity = var7 as? VehicleEntity
            if ((var7 as? VehicleEntity) == null) {
               return this.position
            } else if (!var10000.isRemoved() && var10000.isAlive() && !java.lang.Float.isInfinite(partial) && !java.lang.Float.isNaN(partial)) {
               var var8: Vec3
               run label72@{
                  val w: Vector3d = var10000.getVehicleTransform(partial).transformPosition(Vector3d(local.x, local.y, local.z))
                  var8 = Vec3(w.x, w.y, w.z)
                  var var11: Double = var8.x
                  if (!java.lang.Double.isInfinite(var8.x) && !java.lang.Double.isNaN(var11)) {
                     var11 = var8.y
                     if (!java.lang.Double.isInfinite(var8.y) && !java.lang.Double.isNaN(var11)) {
                        var11 = var8.z
                        if (!java.lang.Double.isInfinite(var8.z) && !java.lang.Double.isNaN(var11)) {
                           var15 = true
                           return@label72
                        }
                     }
                  }

                  var15 = false
               }

               var var16: Vec3 = if (var15) var8 else null
               if ((if (var15) var8 else null) == null) {
                  var16 = this.position
               }

               return var16
            } else {
               return this.position
            }
         }
      }
   }

   public operator fun component1(): Vec3 {
      return this.position
   }

   public operator fun component2(): Int? {
      return this.entityId
   }

   public operator fun component3(): Vec3? {
      return this.offset
   }

   public fun copy(position: Vec3 = this.position, entityId: Int? = this.entityId, offset: Vec3? = this.offset): AircraftDesignationMark {
      return AircraftDesignationMark(position, entityId, offset)
   }

   public override fun toString(): String {
      return "AircraftDesignationMark(position=${this.position}, entityId=${this.entityId}, offset=${this.offset})"
   }

   public override fun hashCode(): Int {
      return (this.position.hashCode() * 31 + (if (this.entityId == null) 0 else this.entityId.hashCode())) * 31
         + (if (this.offset == null) 0 else this.offset.hashCode())
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is AircraftDesignationMark) {
         return false
      } else {
         val var2: AircraftDesignationMark = other as AircraftDesignationMark
         if (!(this.position == (other as AircraftDesignationMark).position)) {
            return false
         } else if (!(this.entityId == var2.entityId)) {
            return false
         } else {
            return this.offset == var2.offset
         }
      }
   }

      public companion object {
      public const val MAX_MARKS: Int

      public fun designated(before: List<AircraftDesignationMark>, after: List<AircraftDesignationMark>): Int? {
         if (after.isEmpty()) {
            return null
         } else if (before.isEmpty()) {
            return 0
         } else if (after.size() > before.size()) {
            return after.size() - 1
         } else if (after.size() < before.size()) {
            return null
         } else {
            val var5: java.util.Iterator = (CollectionsKt.getIndices(after) as java.lang.Iterable).iterator()

            var var10000: Any
            while (true) {
               if (var5.hasNext()) {
                  val `element$iv`: Any = var5.next()
                  val it: Int = (`element$iv` as java.lang.Number).toInt()
                  if ((before.get(it) as AircraftDesignationMark).getPosition() == (after.get(it) as AircraftDesignationMark).getPosition()) {
                     continue
                  }

                  var10000 = `element$iv`
                  break
               }

               var10000 = null
               break
            }

            return var10000 as Int
         }
      }

      public fun decode(json: JsonObject): List<AircraftDesignationMark> {
         var var10000: JsonElement = json.get("Marks")
         if (var10000 != null) {
            var10000 = if (!var10000.isJsonNull()) var10000 else null
            if (var10000 != null) {
               if (!var10000.isJsonArray() || var10000.getAsJsonArray().size() > 16) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               val var32: JsonArray = var10000.getAsJsonArray()
               val `$this$map$iv`: java.lang.Iterable = var32 as java.lang.Iterable
               val var23: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var32 as java.lang.Iterable, 10))

               for (Object item$iv$iv : $this$map$iv) {
                  val element: JsonElement = `item$iv$iv` as JsonElement
                  if (!(`item$iv$iv` as JsonElement).isJsonObject()) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  }

                  var position: Vec3
                  var mark: JsonObject
                  run label87@{
                     mark = element.getAsJsonObject()
                     position = AircraftArmamentSnapshot.Companion.vector(mark.get("P"), 3.0E7)
                     var10000 = mark.get("E")
                     if (var10000 != null) {
                        var10000 = if (!var10000.isJsonNull()) var10000 else null
                        if (var10000 != null) {
                           if (!var10000.isJsonPrimitive() || !var10000.getAsJsonPrimitive().isNumber()) {
                              throw IllegalArgumentException("Failed requirement.".toString())
                           }

                           var35 = var10000.getAsInt()
                           return@label87
                        }
                     }

                     var35 = null
                  }

                  run label76@{
                     var10000 = mark.get("O")
                     if (var10000 != null) {
                        var10000 = if (!var10000.isJsonNull()) var10000 else null
                        if (var10000 != null) {
                           var38 = AircraftArmamentSnapshot.Companion.vector(var10000, 4096.0)
                           return@label76
                        }
                     }

                     var38 = null
                  }

                  if (var35 == null != (var38 == null)) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  }

                  var23.add(AircraftDesignationMark(position, var35, var38))
               }

               val var39: java.util.List = Collections.unmodifiableList(var23 as java.util.List)
               return var39
            }
         }

         return CollectionsKt.emptyList()
      }
   }
}
