package com.atsuishio.superbwarfare.command;

import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public final class EliteDiagnosticsCommandKt {
   private static final LiteralArgumentBuilder<CommandSourceStack> ELITE_DIAGNOSTICS_COMMAND = (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)Commands.literal(
            "elite"
         )
         .requires(EliteDiagnosticsCommandKt::ELITE_DIAGNOSTICS_COMMAND$lambda$0))
      .then(
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("diagnostics")
                  .then(Commands.literal("on").executes(EliteDiagnosticsCommandKt::ELITE_DIAGNOSTICS_COMMAND$lambda$4)))
               .then(Commands.literal("off").executes(EliteDiagnosticsCommandKt::ELITE_DIAGNOSTICS_COMMAND$lambda$6)))
            .then(Commands.literal("status").executes(EliteDiagnosticsCommandKt::ELITE_DIAGNOSTICS_COMMAND$lambda$8))
      );

   public static final LiteralArgumentBuilder<CommandSourceStack> getELITE_DIAGNOSTICS_COMMAND() {
      return ELITE_DIAGNOSTICS_COMMAND;
   }

   private static final boolean ELITE_DIAGNOSTICS_COMMAND$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final Component ELITE_DIAGNOSTICS_COMMAND$lambda$4$lambda$3(String $message) {
      Intrinsics.checkNotNullParameter($message, "$message");
      return (Component)Component.literal($message);
   }

   private static final int ELITE_DIAGNOSTICS_COMMAND$lambda$4(CommandContext it) {
      Object var2;
      try {
         int $i$a$_runCatching_EliteDiagnosticsCommandKt$ELITE_DIAGNOSTICS_COMMAND$2$message$1 = 0;
         EliteDiagnostics var10000 = EliteDiagnostics.INSTANCE;
         MinecraftServer var10001 = ((CommandSourceStack)it.getSource()).getServer();
         Intrinsics.checkNotNullExpressionValue(var10001, "getServer(...)");
         var2 = ((Object)(var10000.start(var10001)));
      } catch (Throwable var5) {
         var2 = ((Object)(ResultKt.createFailure(var5)));
      }

      Throwable var7 = ((var2) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)(var2)).exception : null);
      if (var7 == null) {
         var7 = (Throwable)var2;
      } else {
         Throwable error = var7;
         int $i$a$_getOrElse_EliteDiagnosticsCommandKt$ELITE_DIAGNOSTICS_COMMAND$2$message$2 = 0;
         var7 = "Elite diagnostics could not start: " + error.getMessage();
      }

      String message = (String)var7;
      ((CommandSourceStack)it.getSource()).sendSuccess(() -> EliteDiagnosticsCommandKt.ELITE_DIAGNOSTICS_COMMAND$lambda$4$lambda$3(message), false);
      return 1;
   }

   private static final Component ELITE_DIAGNOSTICS_COMMAND$lambda$6$lambda$5(String $message) {
      Intrinsics.checkNotNullParameter($message, "$message");
      return (Component)Component.literal($message);
   }

   private static final int ELITE_DIAGNOSTICS_COMMAND$lambda$6(CommandContext it) {
      EliteDiagnostics var10000 = EliteDiagnostics.INSTANCE;
      MinecraftServer var10001 = ((CommandSourceStack)it.getSource()).getServer();
      Intrinsics.checkNotNullExpressionValue(var10001, "getServer(...)");
      String message = var10000.stop(var10001);
      ((CommandSourceStack)it.getSource()).sendSuccess(() -> EliteDiagnosticsCommandKt.ELITE_DIAGNOSTICS_COMMAND$lambda$6$lambda$5(message), false);
      return 1;
   }

   private static final Component ELITE_DIAGNOSTICS_COMMAND$lambda$8$lambda$7() {
      return (Component)Component.literal(EliteDiagnostics.INSTANCE.status());
   }

   private static final int ELITE_DIAGNOSTICS_COMMAND$lambda$8(CommandContext it) {
      ((CommandSourceStack)it.getSource()).sendSuccess(EliteDiagnosticsCommandKt::ELITE_DIAGNOSTICS_COMMAND$lambda$8$lambda$7, false);
      return 1;
   }
}
