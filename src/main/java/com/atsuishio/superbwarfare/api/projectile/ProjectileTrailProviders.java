package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.data.projectile.ProjectileTrailMode;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import java.util.Collection;
import java.util.Iterator;
import java.util.concurrent.ConcurrentSkipListMap;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class ProjectileTrailProviders {
   @NotNull
   public static final ProjectileTrailProviders INSTANCE = new ProjectileTrailProviders();
   @NotNull
   private static final ConcurrentSkipListMap<String, ProjectileTrailProvider> fallbackProviders = new ConcurrentSkipListMap<>();

   private ProjectileTrailProviders() {
   }

   @JvmStatic
   public static final void registerFallback(@NotNull ResourceLocation id, @NotNull ProjectileTrailProvider provider) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(provider, "provider");
      fallbackProviders.put(id.toString(), provider);
   }

   @JvmStatic
   public static final void unregisterFallback(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      fallbackProviders.remove(id.toString());
   }

   @JvmStatic
   public static final boolean emit(@NotNull FastThrowableProjectile projectile, @NotNull ProjectileTrailKind kind) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(kind, "kind");
      ProjectileTrailProviders var10000 = INSTANCE;
      boolean var10001 = projectile.level().isClientSide && ClientProjectileTerrainImpacts.hidden((Entity)projectile)
         || projectile instanceof WireGuideMissileEntity && ((WireGuideMissileEntity)projectile).suppressesGuidedPropulsionTrail();
      ResolvedProjectileProfile var10002 = ProjectileProfiles.resolve((Entity)projectile);
      if (var10002 != null) {
         ProjectileTrailMode var2 = var10002.getTrailMode();
         if (var2 != null) {
            return var10000.emitDecision$superbwarfare(var10001, var2, () -> ProjectileTrailProviders.emit$lambda$1(projectile, kind));
         }
      }

      return var10000.emitDecision$superbwarfare(var10001, ProjectileTrailMode.DEFAULT, () -> ProjectileTrailProviders.emit$lambda$1(projectile, kind));
   }

   public final boolean emitDecision$superbwarfare(
      boolean suppressGuidedTrail, @NotNull ProjectileTrailMode trailMode, @NotNull Function0<Boolean> invokeProviders
   ) {
      Intrinsics.checkNotNullParameter(trailMode, "trailMode");
      Intrinsics.checkNotNullParameter(invokeProviders, "invokeProviders");
      if (suppressGuidedTrail) {
         return true;
      } else {
         return trailMode == ProjectileTrailMode.SUPPRESS ? true : (Boolean)invokeProviders.invoke();
      }
   }

   @JvmStatic
   public static final boolean suppressesNativeLaunchFx(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity instanceof WireGuideMissileEntity && ((WireGuideMissileEntity)entity).suppressesGuidedPropulsionTrail()) {
         return true;
      } else {
         ProjectileTrailMode var1;
         label22: {
            ResolvedProjectileProfile var10000 = ProjectileProfiles.resolve(entity);
            if (var10000 != null) {
               var1 = var10000.getTrailMode();
               if (var1 != null) {
                  break label22;
               }
            }

            var1 = ProjectileTrailMode.DEFAULT;
         }
         return switch (var1) {
            case DEFAULT -> false;
            case REPLACE, SUPPRESS -> true;
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   private static final boolean emit$lambda$1(FastThrowableProjectile $projectile, ProjectileTrailKind $kind) {
      Intrinsics.checkNotNullParameter($projectile, "$projectile");
      Intrinsics.checkNotNullParameter($kind, "$kind");
      Collection var10000 = fallbackProviders.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      var $this$any$iv = var10000;
      int $i$f$any = 0;
      boolean var8;
      if (((Collection)$this$any$iv).isEmpty()) {
         var8 = false;
      } else {
         Iterator var4 = $this$any$iv.iterator();

         while (true) {
            if (!var4.hasNext()) {
               var8 = false;
               break;
            }

            Object element$iv = var4.next();
            ProjectileTrailProvider it = (ProjectileTrailProvider)element$iv;
            int $i$a$_any_ProjectileTrailProviders$emit$1$1 = 0;
            if (it.emit($projectile, $kind)) {
               var8 = true;
               break;
            }
         }
      }

      return var8;
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ProjectileTrailMode.values().length];

         try {
            var0[ProjectileTrailMode.DEFAULT.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[ProjectileTrailMode.REPLACE.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ProjectileTrailMode.SUPPRESS.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
