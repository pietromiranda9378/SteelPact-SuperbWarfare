package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftSurfaceProjectileIndex;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent.Unload;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

@EventBusSubscriber(modid = "superbwarfare")
public final class ProjectileObbTargets {
   @NotNull
   public static final ProjectileObbTargets INSTANCE = new ProjectileObbTargets();
   @NotNull
   private static final ConcurrentHashMap<Level, ProjectileObbTargets.State> levels = new ConcurrentHashMap<>();
   @NotNull
   private static final ClassValue<Boolean> publishesAuthoredBoxes = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> type) {
         Intrinsics.checkNotNullParameter(type, "type");
         try {
            return VehicleEntity.class.isAssignableFrom(type)
               && Intrinsics.areEqual(type.getMethod("getOBBs").getDeclaringClass(), VehicleEntity.class)
               && Intrinsics.areEqual(type.getMethod("updateOBB").getDeclaringClass(), VehicleEntity.class);
         } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
         }
      }

   };

   private ProjectileObbTargets() {
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   @NotNull
   public static final ProjectileObbTargets.Target[] candidates(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      ProjectileObbTargets.State var10000 = levels.get(level);
      if (var10000 == null) {
         return new ProjectileObbTargets.Target[0];
      } else {
         ProjectileObbTargets.State state = var10000;
         synchronized (state) {
            int $i$a$_synchronized_ProjectileObbTargets$candidates$1 = 0;
            Set var8 = state.getSpatial().getOrder$superbwarfare().keySet();
            Intrinsics.checkNotNullExpressionValue(var8, "<get-keys>(...)");
            Collection $this$toTypedArray$iv = var8;
            int $i$f$toTypedArray = 0;
            return ((java.util.Collection<ProjectileObbTargets.Target>)$this$toTypedArray$iv).toArray(new ProjectileObbTargets.Target[0]);
         }
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   @NotNull
   public static final List<ProjectileObbTargets.Target> candidates(@NotNull Level level, @NotNull AABB bounds) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      ProjectileObbTargets.State var10000 = levels.get(level);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         ProjectileObbTargets.State state = var10000;
         synchronized (state) {
            int $i$a$_synchronized_ProjectileObbTargets$candidates$2 = 0;
            return state.getSpatial().query(bounds, _a0 -> ProjectileObbTargets.candidates$lambda$2$lambda$1(bounds, _a0));
         }
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final boolean mayHaveProjectileCandidates(@NotNull Level level, @NotNull AABB bounds) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      if (!AircraftSurfaceProjectileIndex.query(level, bounds).isEmpty()) {
         return true;
      } else {
         ProjectileObbTargets.State var10000 = levels.get(level);
         if (var10000 == null) {
            return false;
         } else {
            ProjectileObbTargets.State state = var10000;
            synchronized (state) {
               int $i$a$_synchronized_ProjectileObbTargets$mayHaveProjectileCandidates$1 = 0;
               return state.getSpatial().mayHave(bounds, _a0 -> ProjectileObbTargets.mayHaveProjectileCandidates$lambda$4$lambda$3(bounds, _a0));
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_joined_1(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.joined(event);
   }

   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (!event.isCanceled()) {
         Level var10000 = event.getLevel();
         Intrinsics.checkNotNullExpressionValue(var10000, "getLevel(...)");
         Entity var10001 = event.getEntity();
         Intrinsics.checkNotNullExpressionValue(var10001, "getEntity(...)");
         tracked(var10000, var10001);
      }
   }

   @JvmStatic
   public static final void tracked(@NotNull Level level, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity instanceof OBBEntity) {
         Object var10000 = levels.computeIfAbsent(level, _a0 -> ProjectileObbTargets.tracked$lambda$5((Level)_a0));
         Intrinsics.checkNotNullExpressionValue(var10000, "computeIfAbsent(...)");
         ProjectileObbTargets.State state = (ProjectileObbTargets.State)var10000;
         synchronized (state) {
            int $i$a$_synchronized_ProjectileObbTargets$tracked$1 = 0;
            if (!state.getOwners().containsKey(entity)) {
               ProjectileObbTargets.Target target = new ProjectileObbTargets.Target(entity);
               state.getOwners().put(entity, target);
               state.getSpatial().add(target);
               if (entity instanceof VehicleEntity && publishesAuthoredBoxes.get(entity.getClass())) {
                  INSTANCE.publish(state, target, ((VehicleEntity)entity).getObb());
               }

               Unit var8 = Unit.INSTANCE;
               return;
            }
         }
      }
   }

   public final void updated(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      ProjectileObbTargets.State var10000 = levels.get(vehicle.level());
      if (var10000 != null) {
         ProjectileObbTargets.State state = var10000;
         if (publishesAuthoredBoxes.get(vehicle.getClass())) {
            synchronized (state) {
               int $i$a$_synchronized_ProjectileObbTargets$updated$1 = 0;
               ProjectileObbTargets.Target var9 = state.getOwners().get(vehicle);
               if (var9 != null) {
                  ProjectileObbTargets.Target target = var9;
                  INSTANCE.publish(state, target, vehicle.getObb());
                  Unit var8 = Unit.INSTANCE;
                  return;
               }
            }
         }
      }
   }

   private final void publish(ProjectileObbTargets.State state, ProjectileObbTargets.Target target, List<OBBInfo> boxes) {
      int $i$f$boundsOf$superbwarfare = 0;
      AABB var10000;
      if (boxes.isEmpty()) {
         var10000 = null;
      } else {
         double x0$iv = Double.POSITIVE_INFINITY;
         double y0$iv = x0$iv;
         double z0$iv = x0$iv;
         double x1$iv = Double.NEGATIVE_INFINITY;
         double y1$iv = x1$iv;
         double z1$iv = x1$iv;

         for (Object source$iv : boxes) {
            OBBInfo it = (OBBInfo)source$iv;
            int $i$a$_boundsOf$superbwarfare_ProjectileObbTargets$publish$bounds$1 = 0;
            OBB box$iv = it.getOBB();
            double r$iv = box$iv.extents().length();
            Vector3d p$iv = box$iv.center;
            x0$iv = Math.min(x0$iv, p$iv.x - r$iv);
            y0$iv = Math.min(y0$iv, p$iv.y - r$iv);
            z0$iv = Math.min(z0$iv, p$iv.z - r$iv);
            x1$iv = Math.max(x1$iv, p$iv.x + r$iv);
            y1$iv = Math.max(y1$iv, p$iv.y + r$iv);
            z1$iv = Math.max(z1$iv, p$iv.z + r$iv);
         }

         var10000 = !Double.isInfinite(x0$iv)
               && !Double.isNaN(x0$iv)
               && !Double.isInfinite(y0$iv)
               && !Double.isNaN(y0$iv)
               && !Double.isInfinite(z0$iv)
               && !Double.isNaN(z0$iv)
               && !Double.isInfinite(x1$iv)
               && !Double.isNaN(x1$iv)
               && !Double.isInfinite(y1$iv)
               && !Double.isNaN(y1$iv)
               && !Double.isInfinite(z1$iv)
               && !Double.isNaN(z1$iv)
            ? new AABB(Math.nextDown(x0$iv), Math.nextDown(y0$iv), Math.nextDown(z0$iv), Math.nextUp(x1$iv), Math.nextUp(y1$iv), Math.nextUp(z1$iv))
            : null;
      }

      AABB bounds = var10000;
      if (!boxes.isEmpty() && bounds == null) {
         state.getSpatial().invalidate(target);
         target.setPublished$superbwarfare(false);
      } else if (!target.getPublished$superbwarfare() || !Intrinsics.areEqual(target.getBounds$superbwarfare(), bounds)) {
         state.getSpatial().publish(target, bounds);
         target.setBounds$superbwarfare(bounds);
         target.setPublished$superbwarfare(true);
      }
   }

   @SubscribeEvent
   public static void __sub_left_2(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.left(event);
   }

   public final void left(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      ProjectileObbTargets.State var10000 = levels.get(event.getLevel());
      if (var10000 != null) {
         ProjectileObbTargets.State state = var10000;
         synchronized (state) {
            int $i$a$_synchronized_ProjectileObbTargets$left$1 = 0;
            ProjectileObbTargets.Target var9 = state.getOwners().remove(event.getEntity());
            if (var9 != null) {
               ProjectileObbTargets.Target target = var9;
               state.getSpatial().remove(target);
               Unit var8 = Unit.INSTANCE;
               return;
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_unloaded_3(@NotNull Unload event) {
      INSTANCE.unloaded(event);
   }

   public final void unloaded(@NotNull Unload event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LevelAccessor var3 = event.getLevel();
      Level var10000 = var3 instanceof Level ? (Level)var3 : null;
      if ((var3 instanceof Level ? (Level)var3 : null) != null) {
         Level level = var10000;
         levels.remove(level);
      }
   }

   @Nullable
   public final <T> AABB boundsOf$superbwarfare(@NotNull List<? extends T> boxes, @NotNull Function1<? super T, OBB> obbOf) {
      Intrinsics.checkNotNullParameter(boxes, "boxes");
      Intrinsics.checkNotNullParameter(obbOf, "obbOf");
      int $i$f$boundsOf$superbwarfare = 0;
      if (boxes.isEmpty()) {
         return null;
      } else {
         double x0 = Double.POSITIVE_INFINITY;
         double y0 = x0;
         double z0 = x0;
         double x1 = Double.NEGATIVE_INFINITY;
         double y1 = x1;
         double z1 = x1;

         for (Object source : boxes) {
            OBB box = (OBB)((kotlin.jvm.functions.Function1)obbOf).invoke(source);
            double r = box.extents().length();
            Vector3d p = box.center;
            x0 = Math.min(x0, p.x - r);
            y0 = Math.min(y0, p.y - r);
            z0 = Math.min(z0, p.z - r);
            x1 = Math.max(x1, p.x + r);
            y1 = Math.max(y1, p.y + r);
            z1 = Math.max(z1, p.z + r);
         }

         return !Double.isInfinite(x0)
               && !Double.isNaN(x0)
               && !Double.isInfinite(y0)
               && !Double.isNaN(y0)
               && !Double.isInfinite(z0)
               && !Double.isNaN(z0)
               && !Double.isInfinite(x1)
               && !Double.isNaN(x1)
               && !Double.isInfinite(y1)
               && !Double.isNaN(y1)
               && !Double.isInfinite(z1)
               && !Double.isNaN(z1)
            ? new AABB(Math.nextDown(x0), Math.nextDown(y0), Math.nextDown(z0), Math.nextUp(x1), Math.nextUp(y1), Math.nextUp(z1))
            : null;
      }
   }

   public final boolean sphereIntersects$superbwarfare(@NotNull AABB bounds, double x, double y, double z, double radius) {
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      double dx = Math.max(Math.max(bounds.minX - x, x - bounds.maxX), 0.0);
      double dy = Math.max(Math.max(bounds.minY - y, y - bounds.maxY), 0.0);
      double dz = Math.max(Math.max(bounds.minZ - z, z - bounds.maxZ), 0.0);
      return dx * dx + dy * dy + dz * dz <= radius * radius;
   }

   private static final boolean candidates$lambda$2$lambda$1(AABB $bounds, ProjectileObbTargets.Target it) {
      Intrinsics.checkNotNullParameter($bounds, "$bounds");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.mayOverlap($bounds);
   }

   private static final boolean mayHaveProjectileCandidates$lambda$4$lambda$3(AABB $bounds, ProjectileObbTargets.Target it) {
      Intrinsics.checkNotNullParameter($bounds, "$bounds");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.mayOverlap($bounds);
   }

   private static final ProjectileObbTargets.State tracked$lambda$5(Level it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new ProjectileObbTargets.State();
   }

   private static final ProjectileObbTargets.State tracked$lambda$6(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (ProjectileObbTargets.State)$tmp0.invoke(p0);
   }

      private static final class State {
      @NotNull
      private final IdentityHashMap<Entity, ProjectileObbTargets.Target> owners = new IdentityHashMap<>();
      @NotNull
      private final ProjectileTargetIndex<ProjectileObbTargets.Target> spatial = new ProjectileTargetIndex<>();

      public State() {
      }

      @NotNull
      public final IdentityHashMap<Entity, ProjectileObbTargets.Target> getOwners() {
         return this.owners;
      }

      @NotNull
      public final ProjectileTargetIndex<ProjectileObbTargets.Target> getSpatial() {
         return this.spatial;
      }
   }

         public static final class Target {
      @NotNull
      private final Entity entity;
      @Nullable
      private AABB bounds;
      private boolean published;

      public Target(@NotNull Entity entity) {
         super();
         Intrinsics.checkNotNullParameter(entity, "entity");
         this.entity = entity;
      }

      @NotNull
      public final Entity getEntity() {
         return this.entity;
      }

      @Nullable
      public final AABB getBounds$superbwarfare() {
         return this.bounds;
      }

      public final void setBounds$superbwarfare(@Nullable AABB var1) {
         this.bounds = var1;
      }

      public final boolean getPublished$superbwarfare() {
         return this.published;
      }

      public final void setPublished$superbwarfare(boolean var1) {
         this.published = var1;
      }

      public final boolean mayOverlap(@NotNull AABB bounds) {
         Intrinsics.checkNotNullParameter(bounds, "bounds");
         Entity var10000 = this.entity;
         Intrinsics.checkNotNull(this.entity, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.OBBEntity");
         var $this$any$iv = ((OBBEntity)var10000).getOBBs();
         int $i$f$any = 0;
         boolean var8;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var8 = false;
         } else {
            Iterator var4 = $this$any$iv.iterator();

            while (true) {
               if (!var4.hasNext()) {
                  var8 = false;
                  break;
               }

               Object element$iv = var4.next();
               OBB it = (OBB)element$iv;
               int $i$a$_any_ProjectileObbTargets$Target$mayOverlap$1 = 0;
               if (this.overlaps(it, bounds)) {
                  var8 = true;
                  break;
               }
            }
         }

         return var8;
      }

      public final boolean collides(@NotNull AABB bounds) {
         Intrinsics.checkNotNullParameter(bounds, "bounds");
         Entity var10000 = this.entity;
         Intrinsics.checkNotNull(this.entity, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.OBBEntity");
         var $this$any$iv = ((OBBEntity)var10000).getOBBs();
         int $i$f$any = 0;
         boolean var8;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var8 = false;
         } else {
            Iterator var4 = $this$any$iv.iterator();

            while (true) {
               if (!var4.hasNext()) {
                  var8 = false;
                  break;
               }

               Object element$iv = var4.next();
               OBB it = (OBB)element$iv;
               int $i$a$_any_ProjectileObbTargets$Target$collides$1 = 0;
               if (this.overlaps(it, bounds) && OBB.Companion.isColliding(it, bounds)) {
                  var8 = true;
                  break;
               }
            }
         }

         return var8;
      }

      private final boolean overlaps(OBB obb, AABB bounds) {
         Vector3d p = obb.center;
         return ProjectileObbTargets.INSTANCE.sphereIntersects$superbwarfare(bounds, p.x, p.y, p.z, obb.extents().length());
      }
   }
}
