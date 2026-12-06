package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.NotNull;

public final class AirlinerFailures {
   @NotNull
   public static final AirlinerFailures INSTANCE = new AirlinerFailures();
   private static final SoundEvent ALERT = SoundEvent.createVariableRangeEvent(Mod.Companion.loc("airliner_aural_alert"));
   private static final long SECOND = 1000000000L;
   private static final long HYD_DRAIN = 20000000000L;
   private static final long FUEL_DRAIN = 120000000000L;
   private static int vehicleId = -1;
   @NotNull
   private static AirlinerFailures.State state = new AirlinerFailures.State();

   private AirlinerFailures() {
   }

   @NotNull
   public final AirlinerFailures.State current() {
      return state;
   }

   public final void update(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (vehicle.getId() != vehicleId) {
         vehicleId = vehicle.getId();
         state = new AirlinerFailures.State();
      }

      AircraftDamageLayout var10000 = AircraftDamageSections.layout(vehicle);
      if (var10000 != null) {
         AircraftDamageLayout layout = var10000;
         long now = System.nanoTime();
         boolean anyBroken = false;

         for (AircraftDamageSurface surface : layout.getSurfaces()) {
            if (Intrinsics.areEqual(surface.getKind(), "WING")) {
               int side = Intrinsics.areEqual(surface.getId(), "wing_left") ? 0 : 1;
               int index = 0;

               for (int var10 = surface.getSections().size(); index < var10; index++) {
                  ResourceLocation id = AircraftDamageSections.moduleId(surface.getId(), index);
                  double fraction = AircraftDamageSections.fraction(vehicle, id);
                  boolean gone = AircraftDamageSections.gone(vehicle, id);
                  if (gone) {
                     anyBroken = true;
                  }

                  String key = surface.getId() + ":" + index;
                  if ((gone || fraction < 0.5) && state.getSeen().add(key)) {
                     this.start(side, index, gone, now, vehicle.getId());
                  } else if (gone && state.getSeen().add(key + ":gone")) {
                     this.controls(side, now, new Random(now));
                  }
               }
            }
         }

         int index = 0;

         for (int var18 = layout.getEngines().size(); index < var18; index++) {
            if (AircraftDamageSections.engineFraction(vehicle, index) <= 0.0 && state.getSeen().add("engine:" + index)) {
               String side = layout.getEngines().get(index).getExhaust().x >= 0.0 ? "L" : "R";
               this.post(side + " ENG SHUTDOWN", AirlinerFailures.Level.CAUTION, now);
            }
         }

         if (!anyBroken && !state.getMessages().isEmpty() && AircraftDamageSections.fuselageFraction(vehicle) >= 0.999) {
            state = new AirlinerFailures.State();
         }

         Iterator var21 = state.getMessages().iterator();
         Intrinsics.checkNotNullExpressionValue(var21, "iterator(...)");
         Iterator var17 = var21;

         while (var17.hasNext()) {
            AirlinerFailures.Message m = (AirlinerFailures.Message)var17.next();
            Intrinsics.checkNotNullExpressionValue(m, "next(...)");
            if (m.getLevel() == AirlinerFailures.Level.WARNING && now >= m.getAt() && state.getSounded().add(m.getText())) {
               Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI(ALERT, 1.0F, 0.9F));
            }
         }
      }
   }

   private final void start(int side, int index, boolean gone, long now, int seed) {
      Random rnd = new Random(now ^ (long)seed << 20 ^ index);
      List picks = new ArrayList();

      for (int k = 0; k < 4; k++) {
         if (rnd.nextDouble() < 0.55) {
            Integer var11 = k;
            picks.add(var11);
         }
      }

      if (picks.isEmpty()) {
         picks.add(rnd.nextInt(4));
      }

      if (gone && !picks.contains(2)) {
         picks.add(2);
      }

      Iterator var12 = picks.iterator();

      while (var12.hasNext()) {
         int kx = ((Number)var12.next()).intValue();
         switch (kx) {
            case 0:
               this.hydraulics(side, now);
               break;
            case 1:
               this.fuel(side, now);
               break;
            case 2:
               this.controls(side, now, rnd);
               break;
            case 3:
               this.bleed(side, now, rnd);
         }
      }
   }

   private final String s(int side) {
      return side == 0 ? "L" : "R";
   }

   private final void hydraulics(int side, long now) {
      if (state.getHydLeak()[side] == 0L) {
         state.getHydLeak()[side] = now;
         this.post(this.s(side) + " HYD SYS LEAK", AirlinerFailures.Level.CAUTION, now);
         this.post(this.s(side) + " HYD PRESS", AirlinerFailures.Level.CAUTION, now + 4000000000L);
      }
   }

   private final void fuel(int side, long now) {
      if (state.getFuelLeak()[side] == 0L) {
         state.getFuelLeak()[side] = now;
         this.post("FUEL UNBALANCE", AirlinerFailures.Level.CAUTION, now + 8000000000L);
         this.post(this.s(side) + " FUEL LOW PRESS", AirlinerFailures.Level.CAUTION, now + 25000000000L);
      }
   }

   private final void controls(int side, long now, Random rnd) {
      this.post("AUTOPILOT DISC", AirlinerFailures.Level.WARNING, now);
      String[] k = new String[]{"TRAILING EDGE FLAPS", "LEADING EDGE SLATS", "SPOILERS"};
      List surfaces = CollectionsKt.mutableListOf(k);
      Collections.shuffle(surfaces, rnd);
      int kx = 0;

      for (int var7 = 1 + rnd.nextInt(2); kx < var7; kx++) {
         this.post((String)surfaces.get(kx), AirlinerFailures.Level.CAUTION, now + (1 + kx) * 1000000000L);
      }
   }

   private final void bleed(int side, long now, Random rnd) {
      this.post(rnd.nextBoolean() ? this.s(side) + " BLEED LEAK" : "WING OVERHEAT", AirlinerFailures.Level.WARNING, now + 2000000000L);
   }

   private final void post(String text, AirlinerFailures.Level level, long at) {
      var $this$none$iv = state.getMessages();
      int $i$f$none = 0;
      boolean var10000;
      if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
         var10000 = true;
      } else {
         Iterator var7 = $this$none$iv.iterator();

         while (true) {
            if (!var7.hasNext()) {
               var10000 = true;
               break;
            }

            Object element$iv = var7.next();
            AirlinerFailures.Message it = (AirlinerFailures.Message)element$iv;
            int $i$a$_none_AirlinerFailures$post$1 = 0;
            if (Intrinsics.areEqual(it.getText(), text)) {
               var10000 = false;
               break;
            }
         }
      }

      if (var10000) {
         state.getMessages().add(new AirlinerFailures.Message(text, level, at));
      }
   }

   @NotNull
   public final List<AirlinerFailures.Message> shown(long now) {
      Iterable $this$filter$iv = state.getMessages();
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AirlinerFailures.Message it = (AirlinerFailures.Message)element$iv$iv;
         int $i$a$_filter_AirlinerFailures$shown$1 = 0;
         if (now >= it.getAt()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      java.util.List<AirlinerFailures.Message> _filtered = (java.util.List<AirlinerFailures.Message>)destination$iv$iv;
      java.util.Comparator<AirlinerFailures.Message> var12 = java.util.Comparator.<AirlinerFailures.Message>comparingInt(m -> m.getLevel().ordinal())
         .thenComparing(m -> m.getAt(), java.util.Comparator.reverseOrder());
      return CollectionsKt.sortedWith(_filtered, var12);
   }

   // $VF: synthetic method
   public static List shown$default(AirlinerFailures var0, long var1, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = System.nanoTime();
      }

      return var0.shown(var1);
   }

   public final double hydQuantity(int side, long now) {
      long t = state.getHydLeak()[side];
      return t == 0L ? 1.0 : RangesKt.coerceIn(1.0 - (double)(now - t) / 20000000000L, 0.0, 1.0);
   }

   // $VF: synthetic method
   public static double hydQuantity$default(AirlinerFailures var0, int var1, long var2, int var4, Object var5) {
      if ((var4 & 2) != 0) {
         var2 = System.nanoTime();
      }

      return var0.hydQuantity(var1, var2);
   }

   public final double fuelLeft(int side, long now) {
      long t = state.getFuelLeak()[side];
      return t == 0L ? 1.0 : RangesKt.coerceIn(1.0 - (double)(now - t) / 120000000000L, 0.0, 1.0);
   }

   // $VF: synthetic method
   public static double fuelLeft$default(AirlinerFailures var0, int var1, long var2, int var4, Object var5) {
      if ((var4 & 2) != 0) {
         var2 = System.nanoTime();
      }

      return var0.fuelLeft(var1, var2);
   }

   public final boolean masterWarning(long now) {
      var $this$any$iv = this.shown(now);
      int $i$f$any = 0;
      boolean var10000;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var10000 = false;
      } else {
         for (Object element$iv : $this$any$iv) {
            AirlinerFailures.Message it = (AirlinerFailures.Message)element$iv;
            int $i$a$_any_AirlinerFailures$masterWarning$1 = 0;
            if (it.getLevel() == AirlinerFailures.Level.WARNING) {
               return true;
            }
         }

         var10000 = false;
      }

      return var10000;
   }

   // $VF: synthetic method
   public static boolean masterWarning$default(AirlinerFailures var0, long var1, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = System.nanoTime();
      }

      return var0.masterWarning(var1);
   }

      public static enum Level {
      WARNING,
      CAUTION,
      ADVISORY;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<AirlinerFailures.Level> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AirlinerFailures.Level[] $values() {
         return new AirlinerFailures.Level[]{WARNING, CAUTION, ADVISORY};
      }
   }

      public static final class Message {
      @NotNull
      private final String text;
      @NotNull
      private final AirlinerFailures.Level level;
      private final long at;

      public Message(@NotNull String text, @NotNull AirlinerFailures.Level level, long at) {
         super();
         Intrinsics.checkNotNullParameter(text, "text");
         Intrinsics.checkNotNullParameter(level, "level");
         this.text = text;
         this.level = level;
         this.at = at;
      }

      @NotNull
      public final String getText() {
         return this.text;
      }

      @NotNull
      public final AirlinerFailures.Level getLevel() {
         return this.level;
      }

      public final long getAt() {
         return this.at;
      }
   }

      public static final class State {
      @NotNull
      private final ArrayList<AirlinerFailures.Message> messages = new ArrayList<>();
      @NotNull
      private final long[] hydLeak;
      @NotNull
      private final long[] fuelLeak;
      @NotNull
      private final HashSet<String> seen;
      @NotNull
      private final HashSet<String> sounded;

      public State() {
         long[] var1 = new long[]{0L, 0L};
         this.hydLeak = var1;
         var1 = new long[]{0L, 0L};
         this.fuelLeak = var1;
         this.seen = new HashSet<>();
         this.sounded = new HashSet<>();
      }

      @NotNull
      public final ArrayList<AirlinerFailures.Message> getMessages() {
         return this.messages;
      }

      @NotNull
      public final long[] getHydLeak() {
         return this.hydLeak;
      }

      @NotNull
      public final long[] getFuelLeak() {
         return this.fuelLeak;
      }

      @NotNull
      public final HashSet<String> getSeen() {
         return this.seen;
      }

      @NotNull
      public final HashSet<String> getSounded() {
         return this.sounded;
      }
   }
}
