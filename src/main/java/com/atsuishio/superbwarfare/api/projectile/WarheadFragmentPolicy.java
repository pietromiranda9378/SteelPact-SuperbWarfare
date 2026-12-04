package com.atsuishio.superbwarfare.api.projectile;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class WarheadFragmentPolicy {
   @NotNull
   public static final WarheadFragmentPolicy.Companion Companion = new WarheadFragmentPolicy.Companion(null);
   private final int count;
   private final double range;
   private final float damage;
   private final int maxHits;
   @NotNull
   private final WarheadFragmentPolicy.Pattern pattern;
   @NotNull
   private static final ResourceLocation ID = new ResourceLocation("superbwarfare", "warhead_fragments_v1");

   @JvmOverloads
   public WarheadFragmentPolicy(int count, double range, float damage, int maxHits, @NotNull WarheadFragmentPolicy.Pattern pattern) {
      boolean var10000;
      label82: {
         Intrinsics.checkNotNullParameter(pattern, "pattern");
         super();
         this.count = count;
         this.range = range;
         this.damage = damage;
         this.maxHits = maxHits;
         this.pattern = pattern;
         int var7 = this.count;
         if (1 <= var7 ? var7 < 257 : false) {
            double var9 = this.range;
            if (!Double.isInfinite(var9) && !Double.isNaN(var9)) {
               double var10 = this.range;
               if (1.0 <= var10 ? var10 <= 32.0 : false) {
                  var10000 = true;
                  break label82;
               }
            }
         }

         var10000 = false;
      }

      if (!var10000) {
         String var14 = "Failed requirement.";
         throw new IllegalArgumentException(var14.toString());
      } else {
         label64: {
            float var11 = this.damage;
            if (!Float.isInfinite(var11) && !Float.isNaN(var11)) {
               var11 = this.damage;
               if (0.1F <= var11 ? var11 <= 1000.0F : false) {
                  int var13 = this.maxHits;
                  if (1 <= var13 ? var13 < 17 : false) {
                     var10000 = true;
                     break label64;
                  }
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            String var8 = "Failed requirement.";
            throw new IllegalArgumentException(var8.toString());
         }
      }
   }

   // $VF: synthetic method
   public WarheadFragmentPolicy(int var1, double var2, float var4, int var5, WarheadFragmentPolicy.Pattern var6, int var7, DefaultConstructorMarker var8) {
      this(var1, var2, var4, var5, ((var7 & 16) != 0 ? (WarheadFragmentPolicy.Pattern.ISOTROPIC) : var6));
   }

   public final int getCount() {
      return this.count;
   }

   public final double getRange() {
      return this.range;
   }

   public final float getDamage() {
      return this.damage;
   }

   public final int getMaxHits() {
      return this.maxHits;
   }

   @NotNull
   public final WarheadFragmentPolicy.Pattern getPattern() {
      return this.pattern;
   }

   @NotNull
   public final Vec3 direction(int index, double phase) {
      return this.direction(index, phase, this.pattern, null);
   }

   @NotNull
   public final Vec3 direction(int index, double phase, @NotNull WarheadFragmentPolicy.Pattern effectivePattern, @Nullable Vec3 axis) {
      Intrinsics.checkNotNullParameter(effectivePattern, "effectivePattern");
      if ((0 <= index ? index >= this.count : true) || Double.isInfinite(phase) || Double.isNaN(phase)) {
         String var23 = "Failed requirement.";
         throw new IllegalArgumentException(var23.toString());
      } else {
         Vec3 var34;
         if (axis != null) {
            boolean var10000 = false;
            label80: {
               int $i$a$_takeIf_WarheadFragmentPolicy$direction$validAxis$1 = 0;
               double v = axis.x;
               if (!Double.isInfinite(v) && !Double.isNaN(v)) {
                  v = axis.y;
                  if (!Double.isInfinite(v) && !Double.isNaN(v)) {
                     v = axis.z;
                     if (!Double.isInfinite(v) && !Double.isNaN(v) && axis.lengthSqr() > 1.0E-12) {
                        var10000 = true;
                        break label80;
                     }
                  }
               }

               var10000 = false;
            }

            var34 = var10000 ? axis : null;
         } else {
            var34 = null;
         }

         Vec3 validAxis = var34;
         if (effectivePattern != WarheadFragmentPolicy.Pattern.ISOTROPIC && validAxis != null) {
            Vec3 fwd = validAxis.normalize();
            Vec3 ref = Math.abs(fwd.y) < 0.9 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
            Vec3 u = fwd.cross(ref).normalize();
            Vec3 v = fwd.cross(u).normalize();

            return switch (effectivePattern) {
               case ANNULAR_ROD -> {
                  double theta = (Math.PI * 2) * (index + 0.5) / this.count + phase;
                  double frac = index * 0.6180339887498949 % 1.0 * 2.0 - 1.0;
                  double sinPhi = Math.sin(Math.toRadians(12.0)) * frac;
                  double cosPhi = Math.sqrt(Math.max(0.0, 1.0 - sinPhi * sinPhi));
                  Vec3 var29 = u.scale(Math.cos(theta) * cosPhi).add(v.scale(Math.sin(theta) * cosPhi)).add(fwd.scale(sinPhi)).normalize();
                  Intrinsics.checkNotNull(var29);
                  yield var29;
               }
               case FORWARD_CONE -> {
                  double cosMin = Math.cos(Math.toRadians(45.0));
                  double z = 1.0 - (1.0 - cosMin) * (index + 0.5) / this.count;
                  double r = Math.sqrt(Math.max(0.0, 1.0 - z * z));
                  double theta = index * Math.PI * (3.0 - Math.sqrt(5.0)) + phase;
                  Vec3 var13 = u.scale(Math.cos(theta) * r).add(v.scale(Math.sin(theta) * r)).add(fwd.scale(z)).normalize();
                  Intrinsics.checkNotNull(var13);
                  yield var13;
               }
               case ISOTROPIC -> {
                  Intrinsics.checkNotNull(fwd);
                  yield fwd;
               }
               default -> throw new NoWhenBranchMatchedException();
            };
         } else {
            double y = 1.0 - 2.0 * (index + 0.5) / this.count;
            double r = Math.sqrt(Math.max(0.0, 1.0 - y * y));
            double angle = index * Math.PI * (3.0 - Math.sqrt(5.0)) + phase;
            return new Vec3(Math.cos(angle) * r, y, Math.sin(angle) * r);
         }
      }
   }

   public final float damageFor(int hits) {
      return this.damage * RangesKt.coerceIn(hits, 0, this.maxHits);
   }

   public final int component1() {
      return this.count;
   }

   public final double component2() {
      return this.range;
   }

   public final float component3() {
      return this.damage;
   }

   public final int component4() {
      return this.maxHits;
   }

   @NotNull
   public final WarheadFragmentPolicy.Pattern component5() {
      return this.pattern;
   }

   @NotNull
   public final WarheadFragmentPolicy copy(int count, double range, float damage, int maxHits, @NotNull WarheadFragmentPolicy.Pattern pattern) {
      Intrinsics.checkNotNullParameter(pattern, "pattern");
      return new WarheadFragmentPolicy(count, range, damage, maxHits, pattern);
   }

   // $VF: synthetic method
   public static WarheadFragmentPolicy copy$default(
      WarheadFragmentPolicy var0, int var1, double var2, float var4, int var5, WarheadFragmentPolicy.Pattern var6, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.count;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.range;
      }

      if ((var7 & 4) != 0) {
         var4 = var0.damage;
      }

      if ((var7 & 8) != 0) {
         var5 = var0.maxHits;
      }

      if ((var7 & 16) != 0) {
         var6 = var0.pattern;
      }

      return var0.copy(var1, var2, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "WarheadFragmentPolicy(count="
         + this.count
         + ", range="
         + this.range
         + ", damage="
         + this.damage
         + ", maxHits="
         + this.maxHits
         + ", pattern="
         + this.pattern
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.count);
      result = result * 31 + Double.hashCode(this.range);
      result = result * 31 + Float.hashCode(this.damage);
      result = result * 31 + Integer.hashCode(this.maxHits);
      return result * 31 + this.pattern.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WarheadFragmentPolicy var2)) {
         return false;
      } else if (this.count != var2.count) {
         return false;
      } else if (Double.compare(this.range, var2.range) != 0) {
         return false;
      } else if (Float.compare(this.damage, var2.damage) != 0) {
         return false;
      } else {
         return this.maxHits != var2.maxHits ? false : this.pattern == var2.pattern;
      }
   }

   @JvmOverloads
   public WarheadFragmentPolicy(int count, double range, float damage, int maxHits) {
      this(count, range, damage, maxHits, null, 16, null);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getID() {
         return WarheadFragmentPolicy.ID;
      }

      @Nullable
      public final WarheadFragmentPolicy from(@Nullable ResolvedProjectileProfile profile) {
         WarheadFragmentPolicy.Companion var2 = this;

         try {
            WarheadFragmentPolicy.Companion $this$from_u24lambda_u240 = var2;
            int $i$a$_runCatching_WarheadFragmentPolicy$Companion$from$1 = 0;
            if (profile != null) {
               JsonElement var10000 = profile.extension($this$from_u24lambda_u240.getID());
               if (var10000 != null) {
                  JsonObject var17 = var10000.getAsJsonObject();
                  if (var17 != null) {
                     String var20 = null;
                     JsonObject j = var17;
                     double count = j.get("Count").getAsDouble();
                     double hits = j.get("MaxHitsPerTarget").getAsDouble();
                     if (count != Math.floor(count) || hits != Math.floor(hits)) {
                        String var16 = "Failed requirement.";
                        throw new IllegalArgumentException(var16.toString());
                     }

                     label56: {
                        var10000 = j.get("Pattern");
                        if (var10000 != null) {
                           String var19 = var10000.getAsString();
                           if (var19 != null) {
                              String var11 = var19;
                              Locale var21 = Locale.ROOT;
                              Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
                              var20 = var11.toUpperCase(var21);
                              Intrinsics.checkNotNullExpressionValue(var20, "toUpperCase(...)");
                              break label56;
                           }
                        }

                        var20 = null;
                     }

                     String patternName = var20;
                     CharSequence var13 = patternName;
                     WarheadFragmentPolicy.Pattern pattern = var13 == null || StringsKt.isBlank(var13)
                        ? WarheadFragmentPolicy.Pattern.ISOTROPIC
                        : WarheadFragmentPolicy.Pattern.valueOf(patternName);
                     $this$from_u24lambda_u240 = (WarheadFragmentPolicy.Companion)((Object)(new WarheadFragmentPolicy((int)count, j.get("Range").getAsDouble(), j.get("Damage").getAsFloat(), (int)hits, pattern)));
                     return (WarheadFragmentPolicy)((($this$from_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$from_u24lambda_u240);
                  }
               }
            }

            return null;
         } catch (Throwable var14) {
            Object $this$from_u24lambda_u240 = ((Object)(ResultKt.createFailure(var14)));
            return (WarheadFragmentPolicy)((($this$from_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$from_u24lambda_u240);
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum Pattern {
      ISOTROPIC,
      ANNULAR_ROD,
      FORWARD_CONE;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<WarheadFragmentPolicy.Pattern> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final WarheadFragmentPolicy.Pattern[] $values() {
         return new WarheadFragmentPolicy.Pattern[]{ISOTROPIC, ANNULAR_ROD, FORWARD_CONE};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[WarheadFragmentPolicy.Pattern.values().length];

         try {
            var0[WarheadFragmentPolicy.Pattern.ANNULAR_ROD.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[WarheadFragmentPolicy.Pattern.FORWARD_CONE.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[WarheadFragmentPolicy.Pattern.ISOTROPIC.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
