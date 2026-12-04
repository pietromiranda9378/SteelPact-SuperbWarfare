package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.EnumMap

public class VehicleSettingsStore private constructor(engine: EnumMap<VehicleSettingsCategory, Float>,
   firing: EnumMap<VehicleSettingsCategory, Float>,
   effects: Float
) {
   private final val engine: EnumMap<VehicleSettingsCategory, Float>
   private final val firing: EnumMap<VehicleSettingsCategory, Float>
   private final var effects: Float

   public final val aircraftEffectsVolume: Float
      public final get() {
         return this.effects
      }


   init {
      this.engine = engine
      this.firing = firing
      this.effects = effects
   }

   public fun engineVolume(category: VehicleSettingsCategory): Float {
      val var10000: Any = MapsKt.getValue(this.engine, category)
      return (var10000 as java.lang.Number).toFloat()
   }

   public fun firingVolume(category: VehicleSettingsCategory): Float {
      val var10000: Any = MapsKt.getValue(this.firing, category)
      return (var10000 as java.lang.Number).toFloat()
   }

   public fun setEngineVolume(category: VehicleSettingsCategory, value: Float) {
      this.engine.put(category, VehicleSettingsStore.Companion.access$level(Companion, value))
   }

   public fun setFiringVolume(category: VehicleSettingsCategory, value: Float) {
      this.firing.put(category, VehicleSettingsStore.Companion.access$level(Companion, value))
   }

   public fun setAircraftEffectsVolume(value: Float) {
      this.effects = VehicleSettingsStore.Companion.access$level(Companion, value)
   }

   public fun save(path: Path) {
      val root: JsonObject = JsonObject()
      root.addProperty("format", "bvp-vehicle-settings")
      root.addProperty("version", 2)
      root.addProperty("aircraftEffectsVolume", this.effects)
      val categories: JsonObject = JsonObject()

      for (VehicleSettingsCategory category : VehicleSettingsCategory.getEntries()) {
         val page: JsonObject = JsonObject()
         page.addProperty("engineVolume", MapsKt.getValue(this.engine, category) as java.lang.Number)
         page.addProperty("firingVolume", MapsKt.getValue(this.firing, category) as java.lang.Number)
         categories.add(category.name(), page as JsonElement)
      }

      root.add("categories", categories as JsonElement)
      Files.createDirectories(path.toAbsolutePath().getParent())
      val var7: Path = path.resolveSibling("${path.getFileName()}.tmp")
      Files.writeString(var7, GsonBuilder().setPrettyPrinting().create().toJson(root as JsonElement))
      Files.move(var7, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
   }

      public companion object {
      public const val FORMAT: String
      public const val VERSION: Int
      public const val CONTROLS_VERSION: Int
      public const val MAX_LEVEL: Float

      private fun level(value: Float): Float {
         if (java.lang.Float.isInfinite(value) || java.lang.Float.isNaN(value) || !(0.0F <= value) || !(value <= 2.0F)) {
            throw IllegalArgumentException(("Sound level $value is outside 0..2.0").toString())
         } else {
            return value
         }
      }

      public fun create(): VehicleSettingsStore {
         val engine: EnumMap = new EnumMap<>(VehicleSettingsCategory::class.java)
         val firing: EnumMap = new EnumMap<>(VehicleSettingsCategory::class.java)

         for (VehicleSettingsCategory category : VehicleSettingsCategory.getEntries()) {
            engine.put(category, 1.0F)
            firing.put(category, 1.0F)
         }

         return VehicleSettingsStore(engine, firing, 1.0F, null)
      }

      public fun formatVersion(path: Path): Int? {
         if (Files.size(path) > 1048576L) {
            throw IllegalArgumentException(("${path.getFileName()} is larger than 1 MiB").toString())
         } else {
            val root: JsonElement = JsonParser.parseString(Files.readString(path))
            if (!root.isJsonObject()) {
               return null
            } else {
               var var13: java.lang.String
               run label52@{
                  val var10000: JsonElement = root.getAsJsonObject().get("format")
                  if (var10000 != null) {
                     val var12: JsonElement = if (var10000.isJsonPrimitive()) var10000 else null
                     if (var12 != null) {
                        var13 = var12.getAsString()
                        return@label52
                     }
                  }

                  var13 = null
               }

               val var14: JsonElement = root.getAsJsonObject().get("version")
               val var15: JsonElement = if (var14 != null) (if (var14.isJsonPrimitive() && var14.getAsJsonPrimitive().isNumber()) var14 else null) else null
               return if (var13 == "bvp-vehicle-settings" && var15 != null) var15.getAsInt() else null
            }
         }
      }

      public fun load(path: Path): VehicleSettingsStore {
         if (Files.size(path) > 1048576L) {
            throw IllegalArgumentException(("${path.getFileName()} is larger than 1 MiB").toString())
         } else {
            var root: JsonObject
            var var26: java.lang.String
            run label92@{
               root = JsonParser.parseString(Files.readString(path)).getAsJsonObject()
               val var10000: JsonElement = root.get("format")
               if (var10000 != null) {
                  val var25: JsonElement = if (var10000.isJsonPrimitive()) var10000 else null
                  if (var25 != null) {
                     var26 = var25.getAsString()
                     return@label92
                  }
               }

               var26 = null
            }

            run label86@{
               val var27: JsonElement = root.get("version")
               if (var27 != null) {
                  val var28: JsonElement = if (var27.isJsonPrimitive()) var27 else null
                  if (var28 != null) {
                     var29 = var28.getAsInt()
                     return@label86
                  }
               }

               var29 = null
            }

            run label80@{
               if (var26 == "bvp-vehicle-settings") {
                  if (var29 != null) {
                     if (var29 == 2) {
                        var30 = true
                        return@label80
                     }
                  }
               }

               var30 = false
            }

            if (!var30) {
               throw IllegalArgumentException(
                  ("${path.getFileName()} has format '$var26' version $var29; this build reads only 'bvp-vehicle-settings' version 2").toString()
               )
            } else {
               val var17: VehicleSettingsStore = this.create()
               VehicleSettingsStore.access$setEffects$p(var17, this.level(this.number(root, "aircraftEffectsVolume")))
               val var31: JsonElement = root.get("categories")
               if (var31 != null) {
                  val var32: JsonElement = if (var31.isJsonObject()) var31 else null
                  if (var32 != null) {
                     val var33: JsonObject = var32.getAsJsonObject()
                     if (var33 != null) {
                        val var18: JsonObject = var33
                        val var21: java.util.Iterator = VehicleSettingsCategory.getEntries().iterator()

                        val var22: VehicleSettingsCategory
                        while (true) {
                           if (!var21.hasNext()) {
                              return var17
                           }

                           var22 = var21.next() as VehicleSettingsCategory
                           val var34: JsonElement = var18.get(var22.name())
                           if (var34 == null) {
                              break
                           }

                           val var35: JsonElement = if (var34.isJsonObject()) var34 else null
                           if (var35 == null) {
                              break
                           }

                           val var36: JsonObject = var35.getAsJsonObject()
                           if (var36 == null) {
                              break
                           }

                           VehicleSettingsStore.access$getEngine$p(var17).put(var22, this.level(this.number(var36, "engineVolume")))
                           VehicleSettingsStore.access$getFiring$p(var17).put(var22, this.level(this.number(var36, "firingVolume")))
                        }

                        throw IllegalArgumentException("${path.getFileName()} has no '${var22.name()}' entry")
                     }
                  }
               }

               throw IllegalArgumentException("${path.getFileName()} has no 'categories' object")
            }
         }
      }

      private fun number(owner: JsonObject, name: String): Float {
         val value: JsonElement = owner.get(name)
         if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw IllegalArgumentException(("'$name' is not a number").toString())
         } else {
            return value.getAsFloat()
         }
      }
   }
}
