package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.projectile.ContactEase;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class DrawTracker {
   @NotNull
   public static final DrawTracker.Companion Companion = new DrawTracker.Companion(null);
   private final int maxTracked;
   @NotNull
   private final LinkedHashMap<UUID, DrawTracker.Drawn> lastDrawn;
   @NotNull
   private final LinkedHashMap<UUID, DrawTracker.Expected> expected;
   @NotNull
   private final DrawTracker.Counts back;
   @NotNull
   private final DrawTracker.Counts stallOvershoot;
   @NotNull
   private final Map<ContactEase.Kind, DrawTracker.Counts> eased;
   public static final double BACK_TOLERANCE = 0.05;
   public static final long EXPECT_WINDOW_NS = 1000000000L;

   public DrawTracker(int maxTracked) {
      this.maxTracked = maxTracked;
      this.lastDrawn = new LinkedHashMap<UUID, DrawTracker.Drawn>() {
         @Override
         protected boolean removeEldestEntry(Entry<UUID, DrawTracker.Drawn> eldest) {
            return this.size() > DrawTracker.this.maxTracked;
         }

         // $VF: bridge method
         public boolean containsValue(DrawTracker.Drawn p0) {
            return super.containsValue(p0);
         }

         // $VF: bridge method
         @Override
         public final boolean containsValue(Object value) {
            return !(value instanceof DrawTracker.Drawn) ? false : this.containsValue((DrawTracker.Drawn)value);
         }

         // $VF: bridge method
         public DrawTracker.Drawn get(UUID p0) {
            return (DrawTracker.Drawn)super.get(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object get(Object key) {
            return !(key instanceof UUID) ? null : this.get((UUID)key);
         }

         // $VF: bridge method
         public final DrawTracker.Drawn get(Object key) {
            return !(key instanceof UUID) ? null : this.get((UUID)key);
         }

         // $VF: bridge method
         public DrawTracker.Drawn getOrDefault(UUID p0, DrawTracker.Drawn p1) {
            return super.getOrDefault(p0, p1);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object getOrDefault(Object key, Object defaultValue) {
            return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, (DrawTracker.Drawn)defaultValue);
         }

         // $VF: bridge method
         public final DrawTracker.Drawn getOrDefault(Object key, DrawTracker.Drawn defaultValue) {
            return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, defaultValue);
         }

         // $VF: bridge method
         public Collection<DrawTracker.Drawn> getValues() {
            return super.values();
         }

         // $VF: bridge method
         @Override
         public final Collection<DrawTracker.Drawn> values() {
            return this.getValues();
         }

         // $VF: bridge method
         public int getSize() {
            return super.size();
         }

         // $VF: bridge method
         @Override
         public final int size() {
            return this.getSize();
         }

         // $VF: bridge method
         public boolean containsKey(UUID p0) {
            return super.containsKey(p0);
         }

         // $VF: bridge method
         @Override
         public final boolean containsKey(Object key) {
            return !(key instanceof UUID) ? false : this.containsKey((UUID)key);
         }

         // $VF: bridge method
         public DrawTracker.Drawn remove(UUID p0) {
            return (DrawTracker.Drawn)super.remove(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object remove(Object key) {
            return !(key instanceof UUID) ? null : this.remove((UUID)key);
         }

         // $VF: bridge method
         public final DrawTracker.Drawn remove(Object key) {
            return !(key instanceof UUID) ? null : this.remove((UUID)key);
         }

         // $VF: bridge method
         public boolean remove(UUID p0, DrawTracker.Drawn p1) {
            return super.remove(p0, p1);
         }

         // $VF: bridge method
         @Override
         public final boolean remove(Object key, Object value) {
            if (!(key instanceof UUID)) {
               return false;
            } else {
               return !(value instanceof DrawTracker.Drawn) ? false : this.remove((UUID)key, (DrawTracker.Drawn)value);
            }
         }

         // $VF: bridge method
         public Set<Entry<UUID, DrawTracker.Drawn>> getEntries() {
            return super.entrySet();
         }

         // $VF: bridge method
         @Override
         public final Set<Entry<UUID, DrawTracker.Drawn>> entrySet() {
            return this.getEntries();
         }

         // $VF: bridge method
         public Set<UUID> getKeys() {
            return super.keySet();
         }

         // $VF: bridge method
         @Override
         public final Set<UUID> keySet() {
            return this.getKeys();
         }
      };
      this.expected = new LinkedHashMap<UUID, DrawTracker.Expected>() {
         @Override
         protected boolean removeEldestEntry(Entry<UUID, DrawTracker.Expected> eldest) {
            return this.size() > DrawTracker.this.maxTracked;
         }

         // $VF: bridge method
         public boolean containsValue(DrawTracker.Expected p0) {
            return super.containsValue(p0);
         }

         // $VF: bridge method
         @Override
         public final boolean containsValue(Object value) {
            return !(value instanceof DrawTracker.Expected) ? false : this.containsValue((DrawTracker.Expected)value);
         }

         // $VF: bridge method
         public DrawTracker.Expected get(UUID p0) {
            return (DrawTracker.Expected)super.get(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object get(Object key) {
            return !(key instanceof UUID) ? null : this.get((UUID)key);
         }

         // $VF: bridge method
         public final DrawTracker.Expected get(Object key) {
            return !(key instanceof UUID) ? null : this.get((UUID)key);
         }

         // $VF: bridge method
         public DrawTracker.Expected getOrDefault(UUID p0, DrawTracker.Expected p1) {
            return super.getOrDefault(p0, p1);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object getOrDefault(Object key, Object defaultValue) {
            return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, (DrawTracker.Expected)defaultValue);
         }

         // $VF: bridge method
         public final DrawTracker.Expected getOrDefault(Object key, DrawTracker.Expected defaultValue) {
            return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, defaultValue);
         }

         // $VF: bridge method
         public Collection<DrawTracker.Expected> getValues() {
            return super.values();
         }

         // $VF: bridge method
         @Override
         public final Collection<DrawTracker.Expected> values() {
            return this.getValues();
         }

         // $VF: bridge method
         public int getSize() {
            return super.size();
         }

         // $VF: bridge method
         @Override
         public final int size() {
            return this.getSize();
         }

         // $VF: bridge method
         public boolean containsKey(UUID p0) {
            return super.containsKey(p0);
         }

         // $VF: bridge method
         @Override
         public final boolean containsKey(Object key) {
            return !(key instanceof UUID) ? false : this.containsKey((UUID)key);
         }

         // $VF: bridge method
         public DrawTracker.Expected remove(UUID p0) {
            return (DrawTracker.Expected)super.remove(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object remove(Object key) {
            return !(key instanceof UUID) ? null : this.remove((UUID)key);
         }

         // $VF: bridge method
         public final DrawTracker.Expected remove(Object key) {
            return !(key instanceof UUID) ? null : this.remove((UUID)key);
         }

         // $VF: bridge method
         public boolean remove(UUID p0, DrawTracker.Expected p1) {
            return super.remove(p0, p1);
         }

         // $VF: bridge method
         @Override
         public final boolean remove(Object key, Object value) {
            if (!(key instanceof UUID)) {
               return false;
            } else {
               return !(value instanceof DrawTracker.Expected) ? false : this.remove((UUID)key, (DrawTracker.Expected)value);
            }
         }

         // $VF: bridge method
         public Set<Entry<UUID, DrawTracker.Expected>> getEntries() {
            return super.entrySet();
         }

         // $VF: bridge method
         @Override
         public final Set<Entry<UUID, DrawTracker.Expected>> entrySet() {
            return this.getEntries();
         }

         // $VF: bridge method
         public Set<UUID> getKeys() {
            return super.keySet();
         }

         // $VF: bridge method
         @Override
         public final Set<UUID> keySet() {
            return this.getKeys();
         }
      };
      this.back = new DrawTracker.Counts();
      this.stallOvershoot = new DrawTracker.Counts();
      EnumMap var2 = new EnumMap<>(ContactEase.Kind.class);
      EnumMap map = var2;
      int $i$a$_also_DrawTracker$eased$1 = 0;
      ContactEase.Kind[] var5 = ContactEase.Kind.values();
      int var6 = 0;

      for (int var7 = var5.length; var6 < var7; var6++) {
         ContactEase.Kind kind = var5[var6];
         map.put(kind, new DrawTracker.Counts());
      }

      this.eased = var2;
   }

   // $VF: synthetic method
   public DrawTracker(int var1, int var2, DefaultConstructorMarker var3) {
      this(((var2 & 1) != 0 ? (4096) : var1));
   }

   @NotNull
   public final DrawTracker.Counts getBack() {
      return this.back;
   }

   @NotNull
   public final DrawTracker.Counts getStallOvershoot() {
      return this.stallOvershoot;
   }

   @NotNull
   public final Map<ContactEase.Kind, DrawTracker.Counts> getEased() {
      return this.eased;
   }

   public final void expect(@NotNull UUID id, @NotNull ContactEase.Allowance allowance, long nowNs) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(allowance, "allowance");
      this.expected.put(id, new DrawTracker.Expected(allowance, nowNs + 1000000000L));
   }

   public final int getBackFrames() {
      return this.back.getFrames();
   }

   public final int getBackFramesReplay() {
      return this.back.getFramesReplay();
   }

   public final int getBackRounds() {
      return this.back.getRounds();
   }

   public final double getWorstBack() {
      return this.back.getWorst();
   }

   public final double note(
      @NotNull UUID id,
      @NotNull Vec3 drawn,
      @NotNull Vec3 motion,
      boolean replay,
      long nowNs,
      long stallEndNs,
      boolean clockStale,
      @NotNull Function0<String> label
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(drawn, "drawn");
      Intrinsics.checkNotNullParameter(motion, "motion");
      Intrinsics.checkNotNullParameter(label, "label");
      DrawTracker.Drawn previous = (DrawTracker.Drawn)this.lastDrawn.get((Object)id);
      if (previous == null) {
         this.lastDrawn.put(id, new DrawTracker.Drawn(drawn, nowNs));
         return 0.0;
      } else {
         double back = Companion.backAlong(previous.getPoint(), drawn, motion);
         previous.setPoint(drawn);
         if (back <= 0.05) {
            return back;
         } else {
            boolean var10000;
            label56: {
               label42:
               if (!clockStale) {
                  if (stallEndNs != Long.MIN_VALUE && previous.getFirstNs() < stallEndNs) {
                     long allowed = nowNs - stallEndNs;
                     if (0L <= allowed ? allowed < 1000000001L : false) {
                        break label42;
                     }
                  }

                  var10000 = false;
                  break label56;
               }

               var10000 = true;
            }

            boolean afterStall = var10000;
            if (afterStall) {
               this.stallOvershoot.add$superbwarfare(id, back, replay, label);
               return back;
            } else {
               DrawTracker.Expected allowed = (DrawTracker.Expected)this.expected.remove((Object)id);
               if (allowed != null && nowNs <= allowed.getUntilNs() && back <= allowed.getAllowance().bound) {
                  ContactEase.Allowance a = allowed.getAllowance();
                  ((DrawTracker.Counts)MapsKt.getValue(this.eased, a.kind)).add$superbwarfare(id, back, replay, () -> DrawTracker.note$lambda$1(label, a));
                  return back;
               } else {
                  this.back.add$superbwarfare(id, back, replay, () -> DrawTracker.note$lambda$2(label, allowed, nowNs));
                  return back;
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static double note$default(
      DrawTracker var0, UUID var1, Vec3 var2, Vec3 var3, boolean var4, long var5, long var7, boolean var9, Function0 var10, int var11, Object var12
   ) {
      if ((var11 & 64) != 0) {
         var9 = false;
      }

      return var0.note(var1, var2, var3, var4, var5, var7, var9, var10);
   }

   public final double note(@NotNull UUID id, @NotNull Vec3 drawn, @NotNull Vec3 motion, boolean replay, @NotNull Function0<String> label) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(drawn, "drawn");
      Intrinsics.checkNotNullParameter(motion, "motion");
      Intrinsics.checkNotNullParameter(label, "label");
      return this.note(id, drawn, motion, replay, 0L, Long.MIN_VALUE, false, label);
   }

   public final void resetCounts() {
      this.back.reset();
      this.stallOvershoot.reset();
      Iterable $this$forEach$iv = this.eased.values();
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         DrawTracker.Counts it = (DrawTracker.Counts)element$iv;
         int $i$a$_forEach_DrawTracker$resetCounts$1 = 0;
         it.reset();
      }
   }

   public final void clear() {
      this.resetCounts();
      this.lastDrawn.clear();
      this.expected.clear();
   }

   private static final String note$lambda$1(Function0 $label, ContactEase.Allowance $a) {
      Intrinsics.checkNotNullParameter($label, "$label");
      Intrinsics.checkNotNullParameter($a, "$a");
      Object var10000 = $label.invoke();
      String var10001 = $a.detail;
      String var2 = "%.3f";
      Object[] var3 = new Object[]{$a.bound};
      String var10002 = String.format(var2, Arrays.copyOf(var3, var3.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      return var10000 + " (" + var10001 + "; allowance " + var10002 + " blocks)";
   }

   private static final String note$lambda$2(Function0 $label, DrawTracker.Expected $allowed, long $nowNs) {
      Intrinsics.checkNotNullParameter($label, "$label");
      Object var10000 = $label.invoke();
      Object var10001;
      if ($allowed == null) {
         var10001 = "";
      } else if ($nowNs > $allowed.getUntilNs()) {
         var10001 = " (its " + $allowed.getAllowance().kind + " allowance had expired)";
      } else {
         var10001 = $allowed.getAllowance().kind;
         String var4 = "%.3f";
         Object[] var5 = new Object[]{$allowed.getAllowance().bound};
         String var10002 = String.format(var4, Arrays.copyOf(var5, var5.length));
         Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
         var10001 = " (beyond its " + var10001 + " allowance of " + var10002 + " blocks: " + $allowed.getAllowance().detail + ")";
      }

      return var10000 + var10001;
   }

   public DrawTracker() {
      this(0, 1, null);
   }

      public static final class Companion {
      private Companion() {
      }

      public final double backAlong(@NotNull Vec3 previous, @NotNull Vec3 current, @NotNull Vec3 motion) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Intrinsics.checkNotNullParameter(motion, "motion");
         double length = motion.length();
         if (!(length > 1.0E-6)) {
            return 0.0;
         } else {
            double along = current.subtract(previous).dot(motion) / length;
            return along < 0.0 ? -along : 0.0;
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Counts {
      private int frames;
      private int framesReplay;
      @NotNull
      private final HashSet<UUID> roundIds = new HashSet<>();
      private double worst;
      @NotNull
      private String worstLabel = "";

      public final int getFrames() {
         return this.frames;
      }

      public final int getFramesReplay() {
         return this.framesReplay;
      }

      public final int getRounds() {
         return this.roundIds.size();
      }

      public final double getWorst() {
         return this.worst;
      }

      @NotNull
      public final String getWorstLabel() {
         return this.worstLabel;
      }

      public final void add$superbwarfare(@NotNull UUID id, double back, boolean replay, @NotNull Function0<String> label) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(label, "label");
         int var6 = this.frames++;
         if (replay) {
            var6 = this.framesReplay++;
         }

         this.roundIds.add(id);
         if (back > this.worst) {
            this.worst = back;
            this.worstLabel = label.invoke() + (replay ? " via replay sample" : " via entity");
         }
      }

      public final void reset() {
         this.frames = 0;
         this.framesReplay = 0;
         this.roundIds.clear();
         this.worst = 0.0;
         this.worstLabel = "";
      }
   }

      private static final class Drawn {
      @NotNull
      private Vec3 point;
      private final long firstNs;

      public Drawn(@NotNull Vec3 point, long firstNs) {
         super();
         Intrinsics.checkNotNullParameter(point, "point");
         this.point = point;
         this.firstNs = firstNs;
      }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      public final void setPoint(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.point = var1;
      }

      public final long getFirstNs() {
         return this.firstNs;
      }
   }

      private static final class Expected {
      @NotNull
      private final ContactEase.Allowance allowance;
      private final long untilNs;

      public Expected(@NotNull ContactEase.Allowance allowance, long untilNs) {
         super();
         Intrinsics.checkNotNullParameter(allowance, "allowance");
         this.allowance = allowance;
         this.untilNs = untilNs;
      }

      @NotNull
      public final ContactEase.Allowance getAllowance() {
         return this.allowance;
      }

      public final long getUntilNs() {
         return this.untilNs;
      }
   }
}
