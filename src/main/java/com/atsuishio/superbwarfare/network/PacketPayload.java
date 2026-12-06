package com.atsuishio.superbwarfare.network;

import java.util.function.Supplier;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public abstract sealed class PacketPayload permits ClientPacketPayload, ServerPacketPayload {
   private PacketPayload() {
   }

   public abstract void handleInternal(@NotNull PacketPayload var1, @NotNull Supplier<Context> var2);

   public abstract void handler(@NotNull Supplier<Context> var1);

   // $VF: synthetic method
   public PacketPayload(DefaultConstructorMarker $constructor_marker) {
      this();
   }
}
