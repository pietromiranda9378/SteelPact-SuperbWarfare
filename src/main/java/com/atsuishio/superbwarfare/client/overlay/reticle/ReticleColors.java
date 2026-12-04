package com.atsuishio.superbwarfare.client.overlay.reticle;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ReticleColors {
   private final int ink;
   private final int halo;

   public ReticleColors(int ink, int halo) {
      this.ink = ink;
      this.halo = halo;
   }

   public final int getInk() {
      return this.ink;
   }

   public final int getHalo() {
      return this.halo;
   }

   public final int component1() {
      return this.ink;
   }

   public final int component2() {
      return this.halo;
   }

   @NotNull
   public final ReticleColors copy(int ink, int halo) {
      return new ReticleColors(ink, halo);
   }

   // $VF: synthetic method
   public static ReticleColors copy$default(ReticleColors var0, int var1, int var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.ink;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.halo;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ReticleColors(ink=" + this.ink + ", halo=" + this.halo + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.ink);
      return result * 31 + Integer.hashCode(this.halo);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ReticleColors var2)) {
         return false;
      } else {
         return this.ink != var2.ink ? false : this.halo == var2.halo;
      }
   }
}
