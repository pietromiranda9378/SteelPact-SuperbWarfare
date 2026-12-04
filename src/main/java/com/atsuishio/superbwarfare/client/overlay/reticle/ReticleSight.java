package com.atsuishio.superbwarfare.client.overlay.reticle;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ReticleSight {
   @NotNull
   private final String family;
   @NotNull
   private final String sight;

   public ReticleSight(@NotNull String family, @NotNull String sight) {
      Intrinsics.checkNotNullParameter(family, "family");
      Intrinsics.checkNotNullParameter(sight, "sight");
      super();
      this.family = family;
      this.sight = sight;
   }

   @NotNull
   public final String getFamily() {
      return this.family;
   }

   @NotNull
   public final String getSight() {
      return this.sight;
   }

   @NotNull
   public final String component1() {
      return this.family;
   }

   @NotNull
   public final String component2() {
      return this.sight;
   }

   @NotNull
   public final ReticleSight copy(@NotNull String family, @NotNull String sight) {
      Intrinsics.checkNotNullParameter(family, "family");
      Intrinsics.checkNotNullParameter(sight, "sight");
      return new ReticleSight(family, sight);
   }

   // $VF: synthetic method
   public static ReticleSight copy$default(ReticleSight var0, String var1, String var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.family;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.sight;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ReticleSight(family=" + this.family + ", sight=" + this.sight + ")";
   }

   @Override
   public int hashCode() {
      int result = this.family.hashCode();
      return result * 31 + this.sight.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ReticleSight var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.family, var2.family) ? false : Intrinsics.areEqual(this.sight, var2.sight);
      }
   }
}
