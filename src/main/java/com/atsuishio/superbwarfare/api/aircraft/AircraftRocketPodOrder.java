package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftRocketPodOrder {
   @NotNull
   public static final AircraftRocketPodOrder INSTANCE = new AircraftRocketPodOrder();
   @NotNull
   private static final String LAST_SIDE = "BvpRocketLastSide";
   @NotNull
   private static final String NEXT_CHANNEL = "BvpRocketNextChannel";
   @NotNull
   private static final String GROUP_ORDER = "BvpRocketGroupOrder";

   private AircraftRocketPodOrder() {
   }

   @NotNull
   public final List<AircraftRocketPodOrder.Candidate> ordered$superbwarfare(
      @NotNull List<AircraftRocketPodOrder.Candidate> candidates, @Nullable AircraftRocketPodOrder.Side last, int cursor
   ) {
      Intrinsics.checkNotNullParameter(candidates, "candidates");
      if (candidates.isEmpty()) {
         return CollectionsKt.emptyList();
      } else {
         AircraftRocketPodOrder.Side preferred = last == AircraftRocketPodOrder.Side.LEFT
            ? AircraftRocketPodOrder.Side.RIGHT
            : AircraftRocketPodOrder.Side.LEFT;
         int start = Math.floorMod(cursor, candidates.size());
         Iterable $this$map$iv = (Iterable)CollectionsKt.getIndices(candidates);
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;
         Iterator var12 = $this$map$iv.iterator();

         while (var12.hasNext()) {
            int item$iv$iv = ((IntIterator)var12).nextInt();
            int $i$a$_map_AircraftRocketPodOrder$ordered$rotated$1 = 0;
            destination$iv$iv.add((AircraftRocketPodOrder.Candidate)candidates.get((start + item$iv$iv) % candidates.size()));
         }

         List rotated = (List)destination$iv$iv;
         $this$map$iv = rotated;
         $i$f$map = 0;
         destination$iv$iv = new ArrayList();
         $i$f$mapTo = 0;

         for (Object element$iv$iv : $this$map$iv) {
            AircraftRocketPodOrder.Candidate it = (AircraftRocketPodOrder.Candidate)element$iv$iv;
            int $i$a$_filter_AircraftRocketPodOrder$ordered$1 = 0;
            if (it.getSide() == preferred) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         var var10000 = (Collection & List)destination$iv$iv;
         $this$map$iv = rotated;
         Collection var16 = var10000;
         $i$f$map = 0;
         destination$iv$iv = new ArrayList();
         $i$f$mapTo = 0;

         for (Object element$iv$ivx : $this$map$iv) {
            AircraftRocketPodOrder.Candidate it = (AircraftRocketPodOrder.Candidate)element$iv$ivx;
            int $i$a$_filter_AircraftRocketPodOrder$ordered$2 = 0;
            if (it.getSide() != preferred) {
               destination$iv$iv.add(element$iv$ivx);
            }
         }

         return CollectionsKt.plus(var16, (Iterable & List)destination$iv$iv);
      }
   }

   @NotNull
   public final AircraftRocketPodOrder.Side side$superbwarfare(@Nullable String attachment, double lateral) {
      if (attachment != null) {
         String var10000 = attachment.toLowerCase(Locale.ROOT);
         Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
         CharSequence var6 = var10000;
         char[] var5 = new char[]{'_', '-', ' ', '.', ':', '/'};
         List words = StringsKt.split$default(var6, var5, false, 0, 6, null);
         if (words.contains("left")) {
            return AircraftRocketPodOrder.Side.LEFT;
         }

         if (words.contains("right")) {
            return AircraftRocketPodOrder.Side.RIGHT;
         }
      }

      return lateral < -1.0E-6 ? AircraftRocketPodOrder.Side.RIGHT : AircraftRocketPodOrder.Side.LEFT;
   }

   @Nullable
   public final List<AircraftRocketPodOrder.Candidate> candidates$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String trigger) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(trigger, "trigger");
      AircraftWeaponGroups.Group channels = AircraftArmamentManager.INSTANCE.groupFor$superbwarfare(vehicle, trigger);
      if (channels != null) {
         int $i$a$_takeIf_AircraftRocketPodOrder$candidates$group$1 = 0;
         AircraftWeaponGroups.Group ready = Intrinsics.areEqual(channels.getCategory(), "ROCKET_POD") ? channels : null;
         if (ready != null) {
            List channelsx = ready.getMembers();
            Iterable tag = channelsx;
            boolean last = false;
            var destination$iv$iv = new ArrayList();
            boolean $i$f$mapNotNullTo = false;
            boolean $i$f$forEach = false;

            for (Object element$iv$iv$iv : tag) {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               String name = (String)element$iv$iv$iv;
               int $i$a$_mapNotNull_AircraftRocketPodOrder$candidates$ready$1 = 0;
               GunData var10000 = vehicle.getGunData(name);
               AircraftRocketPodOrder.Candidate var27;
               if (var10000 == null) {
                  var27 = null;
               } else {
                  GunData data = var10000;
                  var27 = data.ammo.get() <= 0
                     ? null
                     : new AircraftRocketPodOrder.Candidate(name, INSTANCE.side$superbwarfare(data.firePositionAttachment(), data.firePosition().x));
               }

               if (var27 != null) {
                  Object it$iv$iv = var27;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            List readyx = destination$iv$iv;
            CompoundTag tagx = vehicle.getPersistentData().getCompound("BvpRocketGroupOrder").getCompound(ready.getRepresentative());
            String var26 = tagx.getString("BvpRocketLastSide");
            AircraftRocketPodOrder.Side lastx = Intrinsics.areEqual(var26, "left")
               ? AircraftRocketPodOrder.Side.LEFT
               : (Intrinsics.areEqual(var26, "right") ? AircraftRocketPodOrder.Side.RIGHT : null);
            return this.ordered$superbwarfare(readyx, lastx, tagx.getInt("BvpRocketNextChannel"));
         }
      }

      return null;
   }

   public final void accepted$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String channel, @NotNull AircraftRocketPodOrder.Side side) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(side, "side");
      AircraftWeaponGroups.Group channels = AircraftArmamentManager.INSTANCE.groupFor$superbwarfare(vehicle, channel);
      if (channels != null) {
         int $i$a$_takeIf_AircraftRocketPodOrder$accepted$group$1 = 0;
         AircraftWeaponGroups.Group index = Intrinsics.areEqual(channels.getCategory(), "ROCKET_POD") ? channels : null;
         if (index != null) {
            List channelsx = index.getMembers();
            int indexx = channelsx.indexOf(channel);
            if (indexx < 0) {
               return;
            }

            CompoundTag order = vehicle.getPersistentData().getCompound("BvpRocketGroupOrder");
            CompoundTag tag = order.getCompound(index.getRepresentative());
            tag.putString("BvpRocketLastSide", side == AircraftRocketPodOrder.Side.LEFT ? "left" : "right");
            tag.putInt("BvpRocketNextChannel", (indexx + 1) % channelsx.size());
            order.put(index.getRepresentative(), (Tag)tag);
            vehicle.getPersistentData().put("BvpRocketGroupOrder", (Tag)order);
            return;
         }
      }
   }

   public final void clear(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      vehicle.getPersistentData().remove("BvpRocketLastSide");
      vehicle.getPersistentData().remove("BvpRocketNextChannel");
      vehicle.getPersistentData().remove("BvpRocketGroupOrder");
   }

      public static final class Candidate {
      @NotNull
      private final String name;
      @NotNull
      private final AircraftRocketPodOrder.Side side;

      public Candidate(@NotNull String name, @NotNull AircraftRocketPodOrder.Side side) {
         super();
         Intrinsics.checkNotNullParameter(name, "name");
         Intrinsics.checkNotNullParameter(side, "side");
         this.name = name;
         this.side = side;
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      @NotNull
      public final AircraftRocketPodOrder.Side getSide() {
         return this.side;
      }

      @NotNull
      public final String component1() {
         return this.name;
      }

      @NotNull
      public final AircraftRocketPodOrder.Side component2() {
         return this.side;
      }

      @NotNull
      public final AircraftRocketPodOrder.Candidate copy(@NotNull String name, @NotNull AircraftRocketPodOrder.Side side) {
         Intrinsics.checkNotNullParameter(name, "name");
         Intrinsics.checkNotNullParameter(side, "side");
         return new AircraftRocketPodOrder.Candidate(name, side);
      }

      // $VF: synthetic method
      public static AircraftRocketPodOrder.Candidate copy$default(
         AircraftRocketPodOrder.Candidate var0, String var1, AircraftRocketPodOrder.Side var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.name;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.side;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Candidate(name=" + this.name + ", side=" + this.side + ")";
      }

      @Override
      public int hashCode() {
         int result = this.name.hashCode();
         return result * 31 + this.side.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftRocketPodOrder.Candidate var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.name, var2.name) ? false : this.side == var2.side;
         }
      }
   }

      public static enum Side {
      LEFT,
      RIGHT;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<AircraftRocketPodOrder.Side> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AircraftRocketPodOrder.Side[] $values() {
         return new AircraftRocketPodOrder.Side[]{LEFT, RIGHT};
      }
   }
}
