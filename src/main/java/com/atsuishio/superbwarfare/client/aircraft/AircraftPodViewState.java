package com.atsuishio.superbwarfare.client.aircraft;

import org.jetbrains.annotations.Nullable;

public final class AircraftPodViewState {
   @Nullable
   private Object owner;
   private boolean requested;

   public final boolean getRequested() {
      return this.requested;
   }

   public final void sync(@Nullable Object current) {
      if (this.owner != current) {
         this.owner = current;
         this.requested = false;
      }
   }

   public final void enter() {
      this.requested = this.owner != null;
   }

   public final void exit() {
      this.requested = false;
   }
}
