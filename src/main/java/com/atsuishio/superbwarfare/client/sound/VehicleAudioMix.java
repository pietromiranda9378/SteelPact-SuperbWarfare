package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.mixins.EntityBoundSoundInstanceAccessor;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArraysKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleAudioMix {
   @NotNull
   public static final VehicleAudioMix INSTANCE = new VehicleAudioMix();
   public static final float MAX_LEVEL = 2.0F;
   @NotNull
   private static final float[] levels;
   @NotNull
   private static final Set<String> AIRCRAFT_EFFECT_IDS;
   private static final KeySetView<ResourceLocation, Boolean> reportedEngineIds;

   private VehicleAudioMix() {
   }

   @JvmStatic
   public static final float level(@NotNull VehicleAudioMix.Category category) {
      Intrinsics.checkNotNullParameter(category, "category");
      return levels[category.ordinal()];
   }

   @JvmStatic
   public static final void applyLevels(@NotNull float[] values) {
      Intrinsics.checkNotNullParameter(values, "values");
      if (values.length != levels.length) {
         int $i$a$_require_VehicleAudioMix$applyLevels$1 = 0;
         String var7 = "Expected " + levels.length + " vehicle sound levels, got " + values.length;
         throw new IllegalArgumentException(var7.toString());
      } else {
         int var1 = 0;

         for (int var2 = values.length; var1 < var2; var1++) {
            float value = values[var1];
            if (Float.isInfinite(value) || Float.isNaN(value) || (0.0F <= value ? !(value <= 2.0F) : true)) {
               int $i$a$_require_VehicleAudioMix$applyLevels$2 = 0;
               String var8 = "Vehicle sound level " + value;
               throw new IllegalArgumentException(var8.toString());
            }
         }

         ArraysKt.copyInto$default(values, levels, 0, 0, 0, 14, null);
      }
   }

   @JvmStatic
   public static final float gain(@NotNull VehicleAudioMix.Category category) {
      Intrinsics.checkNotNullParameter(category, "category");
      return category.getTrim() * levels[category.ordinal()];
   }

   @JvmStatic
   @NotNull
   public static final VehicleAudioMix.Category engine(@NotNull VehicleSettingsCategory category) {
      Intrinsics.checkNotNullParameter(category, "category");

      return switch (category) {
         case LAND -> VehicleAudioMix.Category.LAND_ENGINE;
         case PLANE -> VehicleAudioMix.Category.PLANE_ENGINE;
         case HELICOPTER -> VehicleAudioMix.Category.HELICOPTER_ENGINE;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @JvmStatic
   @NotNull
   public static final VehicleAudioMix.Category firing(@NotNull VehicleSettingsCategory category) {
      Intrinsics.checkNotNullParameter(category, "category");

      return switch (category) {
         case LAND -> VehicleAudioMix.Category.LAND_FIRING;
         case PLANE -> VehicleAudioMix.Category.PLANE_FIRING;
         case HELICOPTER -> VehicleAudioMix.Category.HELICOPTER_FIRING;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @JvmStatic
   @Nullable
   public static final VehicleAudioMix.Category engineOf(@Nullable VehicleEntity vehicle) {
      if (vehicle != null) {
         int $i$a$_let_VehicleAudioMix$engineOf$1 = 0;
         VehicleSettingsCategory var10000 = VehicleSettingsCategory.Companion.ofVehicle(vehicle);
         if (var10000 != null) {
            VehicleSettingsCategory var1 = var10000;
            return (VehicleAudioMix.Category)((Function1)(new Function1<VehicleSettingsCategory, VehicleAudioMix.Category>(INSTANCE) {
               public final VehicleAudioMix.Category invoke(VehicleSettingsCategory p0) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  return VehicleAudioMix.engine(p0);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1) {
                  return this.invoke((VehicleSettingsCategory)p1);
               }
            })).invoke(var1);
         }
      }

      return null;
   }

   @JvmStatic
   @Nullable
   public static final VehicleAudioMix.Category weaponsOf(@Nullable VehicleEntity vehicle) {
      if (vehicle != null) {
         int $i$a$_let_VehicleAudioMix$weaponsOf$1 = 0;
         VehicleSettingsCategory var10000 = VehicleSettingsCategory.Companion.ofVehicle(vehicle);
         if (var10000 != null) {
            VehicleSettingsCategory var1 = var10000;
            return (VehicleAudioMix.Category)((Function1)(new Function1<VehicleSettingsCategory, VehicleAudioMix.Category>(INSTANCE) {
               public final VehicleAudioMix.Category invoke(VehicleSettingsCategory p0) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  return VehicleAudioMix.firing(p0);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1) {
                  return this.invoke((VehicleSettingsCategory)p1);
               }
            })).invoke(var1);
         }
      }

      return null;
   }

   @JvmStatic
   public static final float factor(@Nullable SoundInstance instance) {
      if (instance == null) {
         return 1.0F;
      } else {
         VehicleAudioMix.Category var2;
         label23: {
            VehicleAudioMix.Tagged var10000 = instance instanceof VehicleAudioMix.Tagged ? (VehicleAudioMix.Tagged)instance : null;
            if ((instance instanceof VehicleAudioMix.Tagged ? (VehicleAudioMix.Tagged)instance : null) != null) {
               var2 = var10000.vehicleMixCategory();
               if (var2 != null) {
                  break label23;
               }
            }

            var2 = INSTANCE.entityBound(instance);
            if (var2 == null) {
               var2 = byId(instance.getLocation());
            }
         }

         VehicleAudioMix.Category category = var2;
         if (category == null) {
            VehicleAudioMix var3 = INSTANCE;
            ResourceLocation var10001 = instance.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
            var3.reportUnattributedEngine(var10001);
            return 1.0F;
         } else {
            return gain(category);
         }
      }
   }

   private final VehicleAudioMix.Category entityBound(SoundInstance instance) {
      if (!(instance instanceof EntityBoundSoundInstance)) {
         return null;
      } else {
         Entity var4 = ((EntityBoundSoundInstanceAccessor)instance).superbwarfare$entity();
         VehicleEntity var10000 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
         if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) == null) {
            return null;
         } else {
            VehicleEntity vehicle = var10000;
            EngineInfo var5 = vehicle.getEngineInfo();
            EngineInfo.Helicopter var6 = var5 instanceof EngineInfo.Helicopter ? (EngineInfo.Helicopter)var5 : null;
            if ((var5 instanceof EngineInfo.Helicopter ? (EngineInfo.Helicopter)var5 : null) != null) {
               SoundEvent var7 = var6.getEngineStartSound();
               if (var7 != null) {
                  SoundEvent start = var7;
                  return Intrinsics.areEqual(start.getLocation(), ((AbstractTickableSoundInstance)instance).getLocation()) ? engineOf(vehicle) : null;
               }
            }

            return null;
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleAudioMix.Category byId(@Nullable ResourceLocation id) {
      if (id == null) {
         return null;
      } else {
         VehicleAudioMix.Category var10000;
         if (AIRCRAFT_EFFECT_IDS.contains(id.toString())) {
            var10000 = VehicleAudioMix.Category.AIRCRAFT_EFFECTS;
         } else {
            if (Intrinsics.areEqual(id.getNamespace(), "supersonic")) {
               String var1 = id.getPath();
               Intrinsics.checkNotNullExpressionValue(var1, "getPath(...)");
               if (StringsKt.startsWith$default(var1, "sonic_boom", false, 2, null)) {
                  return VehicleAudioMix.Category.AIRCRAFT_EFFECTS;
               }
            }

            var10000 = null;
         }

         return var10000;
      }
   }

   @JvmStatic
   public static final boolean isVehicleEngineId(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      if (Intrinsics.areEqual(id.getNamespace(), "bvp_audio")) {
         String var10000 = id.getPath();
         Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
         if (StringsKt.startsWith$default(var10000, "air/", false, 2, null)) {
            return true;
         }

         var10000 = id.getPath();
         Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
         if (StringsKt.startsWith$default(var10000, "engine/", false, 2, null)) {
            return true;
         }

         var10000 = id.getPath();
         Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
         if (StringsKt.startsWith$default(var10000, "tracks/", false, 2, null)) {
            return true;
         }

         var10000 = id.getPath();
         Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
         if (StringsKt.startsWith$default(var10000, "turret/", false, 2, null)) {
            return true;
         }
      }

      return Intrinsics.areEqual(id.getNamespace(), "superbwarfare") && Intrinsics.areEqual(id.getPath(), "distant_jet_engine");
   }

   private final void reportUnattributedEngine(ResourceLocation id) {
      if (isVehicleEngineId(id) && reportedEngineIds.add(id)) {
         Mod.LOGGER.error("Vehicle engine sound {} played without its vehicle; the Engine Sound level is not applied to it (Vehicle Settings)", id);
      }
   }

   @JvmStatic
   public static final void resetForTest$superbwarfare() {
      ArraysKt.fill$default(levels, 1.0F, 0, 0, 6, null);
   }

   static {
      int var0 = 0;
      int var1 = VehicleAudioMix.Category.getEntries().size();

      float[] var2;
      for (var2 = new float[var1]; var0 < var1; var0++) {
         var2[var0] = 1.0F;
      }

      levels = var2;
      String[] var4 = new String[]{
         "superbwarfare:sonic_boom",
         "superbwarfare:aircraft_flare_release",
         "superbwarfare:aircraft_tire_touchdown",
         "superbwarfare:aam_lock",
         "superbwarfare:arm_lock",
         "superbwarfare:heli_crash"
      };
      AIRCRAFT_EFFECT_IDS = SetsKt.setOf(var4);
      reportedEngineIds = ConcurrentHashMap.newKeySet();
   }

      public static enum Category {
      LAND_ENGINE(0.42F),
      LAND_FIRING(1.0F),
      PLANE_ENGINE(0.7F),
      PLANE_FIRING(1.0F),
      HELICOPTER_ENGINE(0.7F),
      HELICOPTER_FIRING(1.0F),
      AIRCRAFT_EFFECTS(1.0F);

      private final float trim;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      private Category(float trim) {
         this.trim = trim;
      }

      public final float getTrim() {
         return this.trim;
      }

      @NotNull
      public static EnumEntries<VehicleAudioMix.Category> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleAudioMix.Category[] $values() {
         return new VehicleAudioMix.Category[]{LAND_ENGINE, LAND_FIRING, PLANE_ENGINE, PLANE_FIRING, HELICOPTER_ENGINE, HELICOPTER_FIRING, AIRCRAFT_EFFECTS};
      }
   }

      public interface Tagged {
      @Nullable
      VehicleAudioMix.Category vehicleMixCategory();
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleSettingsCategory.values().length];

         try {
            var0[VehicleSettingsCategory.LAND.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleSettingsCategory.PLANE.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleSettingsCategory.HELICOPTER.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
