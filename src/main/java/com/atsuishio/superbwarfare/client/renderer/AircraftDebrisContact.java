package com.atsuishio.superbwarfare.client.renderer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class AircraftDebrisContact {
   @NotNull
   public static final AircraftDebrisContact INSTANCE = new AircraftDebrisContact();

   private AircraftDebrisContact() {
   }

   @Nullable
   public final AircraftDebrisMotion.Contact relaxedSweep(
      @NotNull Vec3 from, @NotNull Vec3 to, double probe, @NotNull Function2<? super Vec3, ? super Vec3, ? extends BlockHitResult> clip
   ) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Intrinsics.checkNotNullParameter(clip, "clip");
      Vec3 lift = new Vec3(0.0, 0.185, 0.0);
      Vec3 var10001 = from.add(lift);
      Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
      Vec3 var10002 = to.add(lift);
      Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
      AircraftDebrisMotion.Contact var10000 = this.sweep(var10001, var10002, probe, clip);
      if (var10000 == null) {
         return null;
      } else {
         AircraftDebrisMotion.Contact hit = var10000;
         if (hit.getNormal().y > 0.5) {
            var10000 = hit;
         } else {
            var10001 = hit.getPosition().subtract(lift);
            Intrinsics.checkNotNullExpressionValue(var10001, "subtract(...)");
            var10000 = AircraftDebrisMotion.Contact.copy$default(hit, var10001, null, null, null, 14, null);
         }

         return var10000;
      }
   }

   // $VF: synthetic method
   public static AircraftDebrisMotion.Contact relaxedSweep$default(
      AircraftDebrisContact var0, Vec3 var1, Vec3 var2, double var3, Function2 var5, int var6, Object var7
   ) {
      if ((var6 & 4) != 0) {
         var3 = 1.0;
      }

      return var0.relaxedSweep(var1, var2, var3, var5);
   }

   @Nullable
   public final AircraftDebrisMotion.Contact sweep(
      @NotNull Vec3 from, @NotNull Vec3 to, double probe, @NotNull Function2<? super Vec3, ? super Vec3, ? extends BlockHitResult> clip
   ) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Intrinsics.checkNotNullParameter(clip, "clip");
      BlockHitResult var10000 = (BlockHitResult)clip.invoke(from, to);
      if (var10000 == null) {
         return null;
      } else {
         BlockHitResult hit = var10000;
         if (hit.isInside()) {
            Vec3 var10001 = from.add(0.0, RangesKt.coerceAtLeast(probe, 0.5), 0.0);
            Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
            Vec3 var11 = from.add(0.0, -0.003, 0.0);
            Intrinsics.checkNotNullExpressionValue(var11, "add(...)");
            BlockHitResult support = (BlockHitResult)clip.invoke(var10001, var11);
            if (support != null && !support.isInside() && support.getDirection() == Direction.UP) {
               var11 = support.getLocation();
               Intrinsics.checkNotNullExpressionValue(var11, "getLocation(...)");
               return new AircraftDebrisMotion.Contact(var11, new Vec3(0.0, 1.0, 0.0), support.getLocation(), 0.0);
            } else {
               return null;
            }
         } else {
            Vec3 delta = to.subtract(from);
            double fraction = delta.lengthSqr() > 1.0E-18 ? RangesKt.coerceIn(hit.getLocation().subtract(from).dot(delta) / delta.lengthSqr(), 0.0, 1.0) : 0.0;
            Vec3 var10002 = hit.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10002, "getLocation(...)");
            Vec3 var10003 = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
            Intrinsics.checkNotNullExpressionValue(var10003, "atLowerCornerOf(...)");
            return new AircraftDebrisMotion.Contact(var10002, var10003, hit.getLocation(), fraction);
         }
      }
   }

   // $VF: synthetic method
   public static AircraftDebrisMotion.Contact sweep$default(
      AircraftDebrisContact var0, Vec3 var1, Vec3 var2, double var3, Function2 var5, int var6, Object var7
   ) {
      if ((var6 & 4) != 0) {
         var3 = 1.0;
      }

      return var0.sweep(var1, var2, var3, var5);
   }

   @Nullable
   public final Double surface(@NotNull Vec3 from, double depth, @NotNull Function2<? super Vec3, ? super Vec3, ? extends BlockHitResult> clip) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(clip, "clip");
      Vec3 var10002 = from.add(0.0, -depth, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
      BlockHitResult var10000 = (BlockHitResult)clip.invoke(from, var10002);
      if (var10000 == null) {
         return null;
      } else {
         BlockHitResult hit = var10000;
         if (hit.isInside()) {
            return Double.NEGATIVE_INFINITY;
         } else {
            return hit.getDirection() == Direction.UP ? hit.getLocation().y : null;
         }
      }
   }

   @Nullable
   public final Vec3 separation(
      @NotNull Vec3 a, @NotNull Quaternionf aq, @NotNull Vec3 ah, @NotNull Vec3 b, @NotNull Quaternionf bq, @NotNull Vec3 bh, double tolerance
   ) {
      Intrinsics.checkNotNullParameter(a, "a");
      Intrinsics.checkNotNullParameter(aq, "aq");
      Intrinsics.checkNotNullParameter(ah, "ah");
      Intrinsics.checkNotNullParameter(b, "b");
      Intrinsics.checkNotNullParameter(bq, "bq");
      Intrinsics.checkNotNullParameter(bh, "bh");
      double var10000 = a.distanceToSqr(b);
      double ba = ah.length() + bh.length();
      double var35 = var10000;
      int $i$a$_let_AircraftDebrisContact$separation$1 = 0;
      double var37 = ba * ba;
      if (var35 > var37) {
         return null;
      } else {
         List aa = separation$axes(aq);
         List bax = separation$axes(bq);
         Vec3 delta = a.subtract(b);
         double depth = Double.POSITIVE_INFINITY;
         Vec3 normal = Vec3.ZERO;
         Collection var46 = CollectionsKt.plus(aa, bax);
         Iterable candidate = aa;
         Collection var45 = var46;
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$iv : candidate) {
            Vec3 x = (Vec3)element$iv$iv;
            int $i$a$_flatMap_AircraftDebrisContact$separation$2 = 0;
            Iterable $this$map$iv = bax;
            int $i$f$map = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               Vec3 it = (Vec3)item$iv$iv;
               int $i$a$_map_AircraftDebrisContact$separation$2$1 = 0;
               destination$iv$ivx.add(x.cross(it));
            }

            var list$iv$iv = (List)destination$iv$ivx;
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         Collection var47 = CollectionsKt.plus(var45, (List)destination$iv$iv);
         Vec3[] var41 = new Vec3[]{new Vec3(1.0, 0.0, 0.0), new Vec3(0.0, 0.0, 1.0)};

         for (Vec3 candidatex : CollectionsKt.<Vec3>plus((Collection<Vec3>)var47, CollectionsKt.listOf(var41))) {
            if (!(candidatex.lengthSqr() < 1.0E-10)) {
               Vec3 axis = candidatex.normalize();
               double overlap = separation$extent(axis, aa, ah) + separation$extent(axis, bax, bh) - Math.abs(delta.dot(axis));
               if (overlap <= 1.0E-6) {
                  return null;
               }

               if (Math.abs(axis.y) < 1.0E-6 && overlap < depth) {
                  depth = overlap;
                  normal = axis.scale(delta.dot(axis) < 0.0 ? -1.0 : 1.0);
               }
            }
         }

         return !(depth <= tolerance) && !Intrinsics.areEqual(normal, Vec3.ZERO) ? normal.scale(depth - tolerance + 0.002) : null;
      }
   }

   // $VF: synthetic method
   public static Vec3 separation$default(
      AircraftDebrisContact var0, Vec3 var1, Quaternionf var2, Vec3 var3, Vec3 var4, Quaternionf var5, Vec3 var6, double var7, int var9, Object var10
   ) {
      if ((var9 & 64) != 0) {
         var7 = 0.0;
      }

      return var0.separation(var1, var2, var3, var4, var5, var6, var7);
   }

   private static final List<Vec3> separation$axes(Quaternionf q) {
      Vector3f[] $this$map$iv = new Vector3f[]{new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(0.0F, 0.0F, 1.0F)};
      Iterable var11 = CollectionsKt.listOf($this$map$iv);
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var11, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : var11) {
         Vector3f it = (Vector3f)item$iv$iv;
         int $i$a$_map_AircraftDebrisContact$separation$axes$1 = 0;
         q.transform(it);
         destination$iv$iv.add(new Vec3(it.x, it.y, it.z));
      }

      return (List<Vec3>)destination$iv$iv;
   }

   private static final double separation$extent(Vec3 axis, List<? extends Vec3> basis, Vec3 half) {
      return Math.abs(axis.dot((Vec3)basis.get(0))) * half.x
         + Math.abs(axis.dot((Vec3)basis.get(1))) * half.y
         + Math.abs(axis.dot((Vec3)basis.get(2))) * half.z;
   }
}
