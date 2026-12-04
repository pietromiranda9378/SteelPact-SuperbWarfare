package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.ArrayIteratorKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HudSeats {
   @NotNull
   public static final HudSeats INSTANCE = new HudSeats();

   private HudSeats() {
   }

   @JvmStatic
   @NotNull
   public static final List<DefaultVehicleResource.HeadUpDisplayResource> of(@NotNull DefaultVehicleResource resource) {
      Intrinsics.checkNotNullParameter(resource, "resource");
      return of(resource.getHeadUpDisplay(), resource.getHeadUpDisplays());
   }

   @JvmStatic
   @NotNull
   public static final List<DefaultVehicleResource.HeadUpDisplayResource> of(
      @Nullable DefaultVehicleResource.HeadUpDisplayResource one, @Nullable DefaultVehicleResource.HeadUpDisplayResource[] more
   ) {
      if (more != null) {
         ArrayList all = new ArrayList(more.length + 1);
         HashSet seenSeats = new HashSet();
         if (one != null && INSTANCE.usable(one) && seenSeats.add(one.seat)) {
            all.add(one);
         }

         Iterator var4 = ArrayIteratorKt.iterator(more);

         while (var4.hasNext()) {
            DefaultVehicleResource.HeadUpDisplayResource r = (DefaultVehicleResource.HeadUpDisplayResource)var4.next();
            if (r != null && INSTANCE.usable(r) && seenSeats.add(r.seat)) {
               all.add(r);
            }
         }

         return all;
      } else {
         return one != null && INSTANCE.usable(one) ? CollectionsKt.listOf(one) : CollectionsKt.emptyList();
      }
   }

   @JvmStatic
   @Nullable
   public static final DefaultVehicleResource.HeadUpDisplayResource liveFor(int seat, @NotNull List<DefaultVehicleResource.HeadUpDisplayResource> all) {
      Intrinsics.checkNotNullParameter(all, "all");
      DefaultVehicleResource.HeadUpDisplayResource var10000;
      if (seat < 0) {
         var10000 = null;
      } else {
         Object var8 = null;
         Iterable $this$firstOrNull$iv = all;
         int $i$f$firstOrNull = 0;

         label24: {
            for (Object element$iv : $this$firstOrNull$iv) {
               DefaultVehicleResource.HeadUpDisplayResource it = (DefaultVehicleResource.HeadUpDisplayResource)element$iv;
               int $i$a$_firstOrNull_HudSeats$liveFor$1 = 0;
               if (it.seat == seat) {
                  var8 = element$iv;
                  break label24;
               }
            }

            var8 = null;
         }

         var10000 = (DefaultVehicleResource.HeadUpDisplayResource)var8;
      }

      return var10000;
   }

   private final boolean usable(DefaultVehicleResource.HeadUpDisplayResource r) {
      return Intrinsics.areEqual(r.frame, "VEHICLE_LOCAL_BLOCKS");
   }
}
