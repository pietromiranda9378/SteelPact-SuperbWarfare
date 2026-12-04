package com.atsuishio.superbwarfare.network;

import java.util.function.Supplier;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public abstract non-sealed class ServerPacketPayload extends PacketPayload {
   public ServerPacketPayload() {
      super(null);
   }

   @NotNull
   public final ServerPlayer sender(@NotNull Supplier<Context> $this$sender) {
      Intrinsics.checkNotNullParameter($this$sender, "this");
      ServerPlayer var10000 = ((Context)$this$sender.get()).getSender();
      Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type net.minecraft.server.level.ServerPlayer");
      return var10000;
   }

   @Override
   public void handleInternal(@NotNull PacketPayload message, @NotNull Supplier<Context> context) {
      Intrinsics.checkNotNullParameter(message, "message");
      Intrinsics.checkNotNullParameter(context, "context");
      Object var10000 = context.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      Context networkContext = (Context)var10000;
      RegisteredPacketSchema registered = NetworkPacketManifest.INSTANCE.schemaFor((Class<? extends PacketPayload>)message.getClass());
      if (registered.getSchema().getDirection() != PacketDirection.PLAY_TO_SERVER) {
         NetworkTelemetry.INSTANCE.recordReject(registered, PacketRejectReason.WRONG_DIRECTION);
         networkContext.setPacketHandled(true);
      } else {
         ServerPlayer player = networkContext.getSender();
         if (player == null) {
            NetworkTelemetry.INSTANCE.recordReject(registered, PacketRejectReason.MISSING_SENDER);
            networkContext.setPacketHandled(true);
         } else {
            switch (NetworkPacketGuard.check$default(NetworkPacketGuard.INSTANCE, player, registered, 0L, 4, null)) {
               case ADMIT:
                  if (!NetworkTelemetry.INSTANCE.tryEnqueue(registered)) {
                     player.connection.disconnect((Component)Component.literal("Superb Warfare network work queue is overloaded; reconnect after recovery."));
                     networkContext.setPacketHandled(true);
                     return;
                  }

                  long queuedAt = System.nanoTime();
                  networkContext.enqueueWork(() -> ServerPacketPayload.handleInternal$lambda$1(message, registered, queuedAt, context));
                  networkContext.setPacketHandled(true);
                  return;
               case DROP:
                  NetworkTelemetry.INSTANCE.recordReject(registered, PacketRejectReason.RATE_LIMIT);
                  networkContext.setPacketHandled(true);
                  return;
               case FLOOD:
                  NetworkTelemetry.INSTANCE.recordReject(registered, PacketRejectReason.RATE_LIMIT);
                  player.connection.disconnect((Component)Component.literal("Superb Warfare rejected an excessive packet rate."));
                  networkContext.setPacketHandled(true);
                  return;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private static final void handleInternal$lambda$1(PacketPayload $message, RegisteredPacketSchema $registered, long $queuedAt, Supplier $context) {
      Intrinsics.checkNotNullParameter($message, "$message");
      Intrinsics.checkNotNullParameter($registered, "$registered");
      Intrinsics.checkNotNullParameter($context, "$context");
      long startedAt = System.nanoTime();

      try {
         int $i$a$_with_ServerPacketPayload$handleInternal$1$1 = 0;
         $message.handler($context);
      } catch (Throwable var11) {
         PacketFailureLog.INSTANCE.report("server", $message, var11);
      } finally {
         NetworkTelemetry.INSTANCE.recordHandled($registered, $queuedAt, startedAt);
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[PacketAdmission.values().length];

         try {
            var0[PacketAdmission.ADMIT.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[PacketAdmission.DROP.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[PacketAdmission.FLOOD.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
