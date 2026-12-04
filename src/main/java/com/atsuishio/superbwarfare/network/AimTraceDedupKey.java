package com.atsuishio.superbwarfare.network;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class AimTraceDedupKey {
   private final int entityId;
   private final int channel;
   @NotNull
   private final String stage;
   private final int clientTick;

   public AimTraceDedupKey(int entityId, int channel, @NotNull String stage, int clientTick) {
      super();
      Intrinsics.checkNotNullParameter(stage, "stage");
      this.entityId = entityId;
      this.channel = channel;
      this.stage = stage;
      this.clientTick = clientTick;
   }

   public final int getEntityId() {
      return this.entityId;
   }

   public final int getChannel() {
      return this.channel;
   }

   @NotNull
   public final String getStage() {
      return this.stage;
   }

   public final int getClientTick() {
      return this.clientTick;
   }

   public final int component1() {
      return this.entityId;
   }

   public final int component2() {
      return this.channel;
   }

   @NotNull
   public final String component3() {
      return this.stage;
   }

   public final int component4() {
      return this.clientTick;
   }

   @NotNull
   public final AimTraceDedupKey copy(int entityId, int channel, @NotNull String stage, int clientTick) {
      Intrinsics.checkNotNullParameter(stage, "stage");
      return new AimTraceDedupKey(entityId, channel, stage, clientTick);
   }

   // $VF: synthetic method
   public static AimTraceDedupKey copy$default(AimTraceDedupKey var0, int var1, int var2, String var3, int var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.entityId;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.channel;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.stage;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.clientTick;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "AimTraceDedupKey(entityId=" + this.entityId + ", channel=" + this.channel + ", stage=" + this.stage + ", clientTick=" + this.clientTick + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.entityId);
      result = result * 31 + Integer.hashCode(this.channel);
      result = result * 31 + this.stage.hashCode();
      return result * 31 + Integer.hashCode(this.clientTick);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AimTraceDedupKey var2)) {
         return false;
      } else if (this.entityId != var2.entityId) {
         return false;
      } else if (this.channel != var2.channel) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.stage, var2.stage) ? false : this.clientTick == var2.clientTick;
      }
   }
}
