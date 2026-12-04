package com.atsuishio.superbwarfare.data.projectile;

import com.atsuishio.superbwarfare.api.projectile.PresentedProjectile;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileModelScales {
   @NotNull
   public static final ProjectileModelScales INSTANCE = new ProjectileModelScales();
   @NotNull
   private static volatile Map<String, ProjectileModelScale> byType = MapsKt.emptyMap();
   @NotNull
   private static volatile Map<String, ResolvedProjectileProfile> standIns = MapsKt.emptyMap();

   private ProjectileModelScales() {
   }

   @JvmStatic
   @Nullable
   public static final ProjectileModelScale forType(@NotNull String typeId) {
      Intrinsics.checkNotNullParameter(typeId, "typeId");
      return byType.get(typeId);
   }

   @JvmStatic
   @Nullable
   public static final ResolvedProjectileProfile presentationProfile(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ResolvedProjectileProfile var10000 = ProjectileProfiles.resolve(entity);
      if (var10000 == null) {
         var10000 = ProjectilePresentations.profile(
            (entity instanceof PresentedProjectile ? (PresentedProjectile)entity : null) != null
               ? (entity instanceof PresentedProjectile ? (PresentedProjectile)entity : null).getPresentationId()
               : null
         );
         if (var10000 == null) {
            var10000 = standIns.get(EntityType.getKey(entity.getType()).toString());
         }
      }

      return var10000;
   }

   @JvmStatic
   public static final void reload(@NotNull Map<String, ? extends Object> records) {
      Intrinsics.checkNotNullParameter(records, "records");
      Map index = INSTANCE.index$superbwarfare(records);
      byType = index;
      Iterable $this$mapNotNull$iv = index.values();
      int $i$f$mapNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         int $i$a$-forEach-CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
         ProjectileModelScale record = (ProjectileModelScale)element$iv$iv$iv;
         int $i$a$-mapNotNull-ProjectileModelScales$reload$1 = 0;
         ResolvedProjectileProfile var10000 = INSTANCE.standIn$superbwarfare(record);
         Pair var19;
         if (var10000 != null) {
            ResolvedProjectileProfile it = var10000;
            int $i$a$-let-ProjectileModelScales$reload$1$1 = 0;
            var19 = TuplesKt.to(record.getType(), it);
         } else {
            var19 = null;
         }

         if (var19 != null) {
            Object it$iv$iv = var19;
            int $i$a$-let-CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      standIns = MapsKt.toMap((Iterable & List)destination$iv$iv);
   }

   @NotNull
   public final Map<String, ProjectileModelScale> index$superbwarfare(@NotNull Map<String, ? extends Object> records) {
      Intrinsics.checkNotNullParameter(records, "records");
      LinkedHashMap out = new LinkedHashMap();

      for (String key : CollectionsKt.sorted(records.keySet())) {
         Object var6 = records.get(key);
         ProjectileModelScale var10000 = var6 instanceof ProjectileModelScale ? (ProjectileModelScale)var6 : null;
         if ((var6 instanceof ProjectileModelScale ? (ProjectileModelScale)var6 : null) != null) {
            ProjectileModelScale record = var10000;
            out.putIfAbsent(record.getType(), record);
         }
      }

      return out;
   }

   @Nullable
   public final ResolvedProjectileProfile standIn$superbwarfare(@NotNull ProjectileModelScale record) {
      Intrinsics.checkNotNullParameter(record, "record");
      String var10000 = record.getVisualProfile();
      if (var10000 == null) {
         return null;
      } else {
         String visual = var10000;
         return new ResolvedProjectileProfile(
            new ResourceLocation(record.getType()),
            null,
            new ResourceLocation(visual),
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
}
