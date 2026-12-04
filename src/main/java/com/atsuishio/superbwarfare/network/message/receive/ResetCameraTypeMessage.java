package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class ResetCameraTypeMessage extends ClientPacketPayload {
   @NotNull
   public static final ResetCameraTypeMessage INSTANCE = new ResetCameraTypeMessage();

   private ResetCameraTypeMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      Options var10000 = MinecraftUtil.getOptions();
      CameraType var10001 = ClientEventHandler.lastCameraType;
      if (ClientEventHandler.lastCameraType == null) {
         var10001 = CameraType.FIRST_PERSON;
      }

      var10000.setCameraType(var10001);
   }
}
