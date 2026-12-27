package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.network.ReceiveMessageClientBridge;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class ResetCameraTypeMessage extends ClientPacketPayload {
   @NotNull
   public static final ResetCameraTypeMessage INSTANCE = new ResetCameraTypeMessage();

   private ResetCameraTypeMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "this");
      if (FMLEnvironment.dist == Dist.CLIENT) {
         ReceiveMessageClientBridge.handleResetCameraType();
      }
   }
}
