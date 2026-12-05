package com.atsuishio.superbwarfare.network;

import java.lang.invoke.SerializedLambda;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public abstract non-sealed class ClientPacketPayload extends PacketPayload {
   public ClientPacketPayload() {
      super(null);
   }

   @Override
   public void handleInternal(@NotNull PacketPayload message, @NotNull Supplier<Context> context) {
      Intrinsics.checkNotNullParameter(message, "message");
      Intrinsics.checkNotNullParameter(context, "context");
      Object var10000 = context.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      Context networkContext = (Context)var10000;
      RegisteredPacketSchema registered = NetworkPacketManifest.INSTANCE.schemaFor((Class<? extends PacketPayload>)message.getClass());
      if (registered.getSchema().getDirection() != PacketDirection.PLAY_TO_CLIENT) {
         NetworkTelemetry.INSTANCE.recordReject(registered, PacketRejectReason.WRONG_DIRECTION);
         networkContext.setPacketHandled(true);
      } else if (!NetworkTelemetry.INSTANCE.tryEnqueue(registered)) {
         networkContext.getNetworkManager()
            .disconnect((Component)Component.literal("Superb Warfare client network work queue is overloaded; reconnect after recovery."));
         networkContext.setPacketHandled(true);
      } else {
         long queuedAt = System.nanoTime();
         networkContext.enqueueWork(() -> ClientPacketPayload.handleInternal$lambda$3(message, registered, queuedAt, context));
         networkContext.setPacketHandled(true);
      }
   }

   private static final void handleInternal$lambda$3$lambda$2$lambda$1(PacketPayload $message, Supplier $context) {
      Intrinsics.checkNotNullParameter($message, "$message");
      Intrinsics.checkNotNullParameter($context, "$context");
      int $i$a$_with_ClientPacketPayload$handleInternal$1$1$1$1 = 0;
      $message.handler($context);
   }

   private static final Runnable handleInternal$lambda$3$lambda$2(PacketPayload $message, Supplier $context) {
      Intrinsics.checkNotNullParameter($message, "$message");
      Intrinsics.checkNotNullParameter($context, "$context");
      return (Runnable)(() -> ClientPacketPayload.handleInternal$lambda$3$lambda$2$lambda$1($message, $context));
   }

   private static final void handleInternal$lambda$3(PacketPayload $message, RegisteredPacketSchema $registered, long $queuedAt, Supplier $context) {
      Intrinsics.checkNotNullParameter($message, "$message");
      Intrinsics.checkNotNullParameter($registered, "$registered");
      Intrinsics.checkNotNullParameter($context, "$context");
      long startedAt = System.nanoTime();

      try {
         DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientPacketPayload.handleInternal$lambda$3$lambda$2($message, $context));
      } catch (Throwable var10) {
         PacketFailureLog.INSTANCE.report("client", $message, var10);
      } finally {
         NetworkTelemetry.INSTANCE.recordHandled($registered, $queuedAt, startedAt);
      }
   }

   // $VF: synthetic method
   private static final Object $deserializeLambda$(SerializedLambda lambda) {
      if (Intrinsics.areEqual(lambda.getImplMethodName(), "handleInternal$lambda$3$lambda$2$lambda$1")
         && lambda.getImplMethodKind() == 6
         && lambda.getFunctionalInterfaceClass().equals("net/minecraftforge/fml/DistExecutor$SafeRunnable")
         && lambda.getFunctionalInterfaceMethodName().equals("run")
         && lambda.getFunctionalInterfaceMethodSignature().equals("()V")
         && lambda.getImplClass().equals("com/atsuishio/superbwarfare/network/ClientPacketPayload")
         && lambda.getImplMethodSignature().equals("(Lcom/atsuishio/superbwarfare/network/PacketPayload;Ljava/util/function/Supplier;)V")) {
         return (DistExecutor.SafeRunnable) () -> ClientPacketPayload.handleInternal$lambda$3$lambda$2$lambda$1((PacketPayload)lambda.getCapturedArg(0), (java.util.function.Supplier)lambda.getCapturedArg(1));
      } else {
         throw (Throwable)(new IllegalArgumentException("Invalid lambda deserialization"));
      }
   }
}
