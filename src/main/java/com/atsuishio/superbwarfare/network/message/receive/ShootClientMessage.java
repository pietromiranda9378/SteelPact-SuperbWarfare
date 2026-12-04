package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class ShootClientMessage extends ClientPacketPayload {
   @NotNull
   public static final ShootClientMessage INSTANCE = new ShootClientMessage();

   private ShootClientMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientEventHandler.INSTANCE.handleClientShoot();
   }
}
