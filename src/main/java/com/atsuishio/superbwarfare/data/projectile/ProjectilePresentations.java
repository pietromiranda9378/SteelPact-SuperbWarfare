package com.atsuishio.superbwarfare.data.projectile;

import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectilePresentations {
   @NotNull
   public static final ProjectilePresentations INSTANCE = new ProjectilePresentations();
   @NotNull
   private static volatile Map<String, ? extends ResourceLocation> byShot = MapsKt.emptyMap();
   @NotNull
   private static volatile Map<ResourceLocation, ResolvedProjectileProfile> byId = MapsKt.emptyMap();

   private ProjectilePresentations() {
   }

   @JvmStatic
   @Nullable
   public static final ResourceLocation forShot(@Nullable String weapon, @Nullable String ammo) {
      if (weapon == null) {
         return null;
      } else {
         if (ammo != null) {
            int $i$a$_let_ProjectilePresentations$forShot$1 = 0;
            ResourceLocation var10000 = byShot.get(INSTANCE.key(weapon, ammo));
            if (var10000 != null) {
               return var10000;
            }
         }

         return byShot.get(INSTANCE.key(weapon, null));
      }
   }

   @JvmStatic
   @Nullable
   public static final ResolvedProjectileProfile profile(@Nullable ResourceLocation id) {
      ResolvedProjectileProfile var10000;
      if (id != null) {
         int $i$a$_let_ProjectilePresentations$profile$1 = 0;
         var10000 = byId.get(id);
      } else {
         var10000 = null;
      }

      return var10000;
   }

   @JvmStatic
   public static final void reload(@NotNull Map<String, ? extends Object> records) {
      Intrinsics.checkNotNullParameter(records, "records");
      LinkedHashMap shots = new LinkedHashMap();
      LinkedHashMap profiles = new LinkedHashMap();

      for (String key : CollectionsKt.sorted(records.keySet())) {
         Object var7 = records.get(key);
         ProjectilePresentation var10000 = var7 instanceof ProjectilePresentation ? (ProjectilePresentation)var7 : null;
         if ((var7 instanceof ProjectilePresentation ? (ProjectilePresentation)var7 : null) != null) {
            ProjectilePresentation record = var10000;
            ResourceLocation var8 = ResourceLocation.tryParse(key);
            if (var8 != null) {
               ResourceLocation id = var8;
               shots.putIfAbsent(INSTANCE.key(record.getWeapon(), record.getAmmo()), id);
               profiles.put(id, INSTANCE.profile$superbwarfare(id, record));
            }
         }
      }

      byShot = shots;
      byId = profiles;
   }

   private final String key(String weapon, String ammo) {
      return ammo == null ? weapon : weapon + "#" + ammo;
   }

   @NotNull
   public final ResolvedProjectileProfile profile$superbwarfare(@NotNull ResourceLocation id, @NotNull ProjectilePresentation record) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(record, "record");
      return new ResolvedProjectileProfile(
         id,
         null,
         new ResourceLocation(record.getVisualProfile()),
         null,
         MotionSyncPolicy.INHERIT,
         null,
         0,
         ProjectileTrailMode.DEFAULT,
         1.0F,
         record.getExtensions(),
         null,
         1024,
         null
      );
   }
}
