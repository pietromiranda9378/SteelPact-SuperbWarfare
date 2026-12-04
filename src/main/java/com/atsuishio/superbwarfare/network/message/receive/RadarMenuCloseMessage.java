package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.screens.FuMO25ScreenHelper;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class RadarMenuCloseMessage extends ClientPacketPayload {
   @NotNull
   public static final RadarMenuCloseMessage INSTANCE = new RadarMenuCloseMessage();

   private RadarMenuCloseMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FuMO25ScreenHelper.resetEntities();
      FuMO25ScreenHelper.setPos(null);
   }
}
