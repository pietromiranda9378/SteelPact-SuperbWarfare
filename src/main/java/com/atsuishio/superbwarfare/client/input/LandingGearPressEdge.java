package com.atsuishio.superbwarfare.client.input;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.Nullable;

public final class LandingGearPressEdge<K> {
   @Nullable
   private K pressed;

   public final boolean press(K key) {
      if (this.pressed != null) {
         return false;
      } else {
         this.pressed = (K)key;
         return true;
      }
   }

   public final void release(K key) {
      if (Intrinsics.areEqual(this.pressed, key)) {
         this.pressed = null;
      }
   }

   public final void clear() {
      this.pressed = null;
   }
}
