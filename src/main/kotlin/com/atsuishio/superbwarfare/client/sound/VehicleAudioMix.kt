package com.atsuishio.superbwarfare.client.sound

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.mixins.EntityBoundSoundInstanceAccessor
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentHashMap.KeySetView
import kotlin.enums.EnumEntries
import kotlin.jvm.functions.Function1
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity

public object VehicleAudioMix {
   public const val MAX_LEVEL: Float = 2.0F
   private final val levels: FloatArray
   private final val AIRCRAFT_EFFECT_IDS: Set<String>
   private final val reportedEngineIds: KeySetView<ResourceLocation, Boolean>

   @JvmStatic
   public fun level(category: com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category): Float {
      return levels[category.ordinal()]
   }

   @JvmStatic
   public fun applyLevels(values: FloatArray) {
      if (values.length != levels.length) {
         throw IllegalArgumentException(("Expected ${levels.length} vehicle sound levels, got ${values.length}").toString())
      } else {
         for (float value : values) {
            if (java.lang.Float.isInfinite(value) || java.lang.Float.isNaN(value) || !(0.0F <= value) || !(value <= 2.0F)) {
               throw IllegalArgumentException(("Vehicle sound level $value").toString())
            }
         }

         ArraysKt.copyInto$default(values, levels, 0, 0, 0, 14, null)
      }
   }

   @JvmStatic
   public fun gain(category: com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category): Float {
      return category.getTrim() * levels[category.ordinal()]
   }

   @JvmStatic
   public fun engine(category: VehicleSettingsCategory): com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category {
      var var10000: VehicleAudioMix.Category
      switch (VehicleAudioMix.WhenMappings.$EnumSwitchMapping$0[category.ordinal()]) {
         case 1:
            var10000 = VehicleAudioMix.Category.LAND_ENGINE
            break
         case 2:
            var10000 = VehicleAudioMix.Category.PLANE_ENGINE
            break
         case 3:
            var10000 = VehicleAudioMix.Category.HELICOPTER_ENGINE
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   @JvmStatic
   public fun firing(category: VehicleSettingsCategory): com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category {
      var var10000: VehicleAudioMix.Category
      switch (VehicleAudioMix.WhenMappings.$EnumSwitchMapping$0[category.ordinal()]) {
         case 1:
            var10000 = VehicleAudioMix.Category.LAND_FIRING
            break
         case 2:
            var10000 = VehicleAudioMix.Category.PLANE_FIRING
            break
         case 3:
            var10000 = VehicleAudioMix.Category.HELICOPTER_FIRING
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   @JvmStatic
   public fun engineOf(vehicle: VehicleEntity?): com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category? {
      if (vehicle != null) {
         val var10000: VehicleSettingsCategory = VehicleSettingsCategory.Companion.ofVehicle(vehicle)
         if (var10000 != null) {
            return ((
                  Function1<VehicleSettingsCategory, VehicleAudioMix.Category>(INSTANCE) {
                     {
                        super(
                           1,
                           receiver,
                           VehicleAudioMix::class.java,
                           "engine",
                           "engine(Lcom/atsuishio/superbwarfare/api/vehicle/VehicleSettingsCategory;)Lcom/atsuishio/superbwarfare/client/sound/VehicleAudioMix$Category;",
                           0
                        )
                     }

                     public final VehicleAudioMix.Category invoke(VehicleSettingsCategory p0) {
                        return VehicleAudioMix.engine(p0)
                     }
                  }
               ) as Function1)
               .invoke(var10000) as VehicleAudioMix.Category
         }
      }

      return null
   }

   @JvmStatic
   public fun weaponsOf(vehicle: VehicleEntity?): com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category? {
      if (vehicle != null) {
         val var10000: VehicleSettingsCategory = VehicleSettingsCategory.Companion.ofVehicle(vehicle)
         if (var10000 != null) {
            return ((
                  Function1<VehicleSettingsCategory, VehicleAudioMix.Category>(INSTANCE) {
                     {
                        super(
                           1,
                           receiver,
                           VehicleAudioMix::class.java,
                           "firing",
                           "firing(Lcom/atsuishio/superbwarfare/api/vehicle/VehicleSettingsCategory;)Lcom/atsuishio/superbwarfare/client/sound/VehicleAudioMix$Category;",
                           0
                        )
                     }

                     public final VehicleAudioMix.Category invoke(VehicleSettingsCategory p0) {
                        return VehicleAudioMix.firing(p0)
                     }
                  }
               ) as Function1)
               .invoke(var10000) as VehicleAudioMix.Category
         }
      }

      return null
   }

   @JvmStatic
   public fun factor(instance: SoundInstance?): Float {
      if (instance == null) {
         return 1.0F
      } else {
         var var2: VehicleAudioMix.Category
         run label23@{
            val var10000: VehicleAudioMix.Tagged = instance as? VehicleAudioMix.Tagged
            if ((instance as? VehicleAudioMix.Tagged) != null) {
               var2 = var10000.vehicleMixCategory()
               if (var2 != null) {
                  return@label23
               }
            }

            var2 = INSTANCE.entityBound(instance)
            if (var2 == null) {
               var2 = byId(instance.getLocation())
            }
         }

         if (var2 == null) {
            val var3: VehicleAudioMix = INSTANCE
            val var10001: ResourceLocation = instance.getLocation()
            var3.reportUnattributedEngine(var10001)
            return 1.0F
         } else {
            return gain(var2)
         }
      }
   }

   private fun entityBound(instance: SoundInstance): com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category? {
      if (instance !is EntityBoundSoundInstance) {
         return null
      } else {
         val var4: Entity = (instance as EntityBoundSoundInstanceAccessor).superbwarfare$entity()
         val var10000: VehicleEntity = var4 as? VehicleEntity
         if ((var4 as? VehicleEntity) == null) {
            return null
         } else {
            val var5: EngineInfo = var10000.getEngineInfo()
            val var6: EngineInfo.Helicopter = var5 as? EngineInfo.Helicopter
            if ((var5 as? EngineInfo.Helicopter) != null) {
               val var7: SoundEvent = var6.getEngineStartSound()
               if (var7 != null) {
                  return if (var7.getLocation() == (instance as AbstractTickableSoundInstance).getLocation()) engineOf(var10000) else null
               }
            }

            return null
         }
      }
   }

   @JvmStatic
   public fun byId(id: ResourceLocation?): com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category? {
      if (id == null) {
         return null
      } else {
         val var10000: VehicleAudioMix.Category
         if (AIRCRAFT_EFFECT_IDS.contains(id.toString())) {
            var10000 = VehicleAudioMix.Category.AIRCRAFT_EFFECTS
         } else {
            if (id.getNamespace() == "supersonic") {
               val var1: java.lang.String = id.getPath()
               if (StringsKt.startsWith$default(var1, "sonic_boom", false, 2, null)) {
                  return VehicleAudioMix.Category.AIRCRAFT_EFFECTS
               }
            }

            var10000 = null
         }

         return var10000
      }
   }

   @JvmStatic
   public fun isVehicleEngineId(id: ResourceLocation): Boolean {
      if (id.getNamespace() == "bvp_audio") {
         var var10000: java.lang.String = id.getPath()
         if (StringsKt.startsWith$default(var10000, "air/", false, 2, null)) {
            return true
         }

         var10000 = id.getPath()
         if (StringsKt.startsWith$default(var10000, "engine/", false, 2, null)) {
            return true
         }

         var10000 = id.getPath()
         if (StringsKt.startsWith$default(var10000, "tracks/", false, 2, null)) {
            return true
         }

         var10000 = id.getPath()
         if (StringsKt.startsWith$default(var10000, "turret/", false, 2, null)) {
            return true
         }
      }

      return id.getNamespace() == "superbwarfare" && id.getPath() == "distant_jet_engine"
   }

   private fun reportUnattributedEngine(id: ResourceLocation) {
      if (isVehicleEngineId(id) && reportedEngineIds.add(id)) {
         Mod.LOGGER.error("Vehicle engine sound {} played without its vehicle; the Engine Sound level is not applied to it (Vehicle Settings)", id)
      }
   }

   @JvmStatic
   internal fun resetForTest() {
      ArraysKt.fill$default(levels, 1.0F, 0, 0, 6, null)
   }

   @JvmStatic
   fun {
      var var0: Int = 0
      val var1: Int = VehicleAudioMix.Category.getEntries().size()

      val var2: FloatArray
      for (var2 = new float[var1]; var0 < var1; var0++) {
         var2[var0] = 1.0F
      }

      levels = var2
      AIRCRAFT_EFFECT_IDS = SetsKt.setOf(
         new java.lang.String[]{
            "superbwarfare:sonic_boom",
            "superbwarfare:aircraft_flare_release",
            "superbwarfare:aircraft_tire_touchdown",
            "superbwarfare:aam_lock",
            "superbwarfare:arm_lock",
            "superbwarfare:heli_crash"
         }
      )
      reportedEngineIds = ConcurrentHashMap.newKeySet()
   }

   public enum class Category(trim: Float) {
      LAND_ENGINE(0.42F),
      LAND_FIRING(1.0F),
      PLANE_ENGINE(0.7F),
      PLANE_FIRING(1.0F),
      HELICOPTER_ENGINE(0.7F),
      HELICOPTER_FIRING(1.0F),
      AIRCRAFT_EFFECTS(1.0F)
      public final val trim: Float

      init {
         this.trim = trim;
      }

      @JvmStatic
      fun getEntries(): EnumEntries<VehicleAudioMix.Category> {
         return $ENTRIES
      }
   }

   public interface Tagged {
      public abstract fun vehicleMixCategory(): com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category? {
      }
   }
}
