package com.atsuishio.superbwarfare.command;

import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = "superbwarfare")
public final class CommandRegister {
   @NotNull
   public static final CommandRegister INSTANCE = new CommandRegister();

   private CommandRegister() {
   }

   @SubscribeEvent
   public static void __sub_registerCommand_1(@NotNull RegisterCommandsEvent event) {
      INSTANCE.registerCommand(event);
   }

   public final void registerCommand(@NotNull RegisterCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      ArgumentBuilder command = CommandBuilderKt.buildCommand("sbw", CommandRegister::registerCommand$lambda$0);
      CommandDispatcher var10000 = event.getDispatcher();
      Intrinsics.checkNotNull(
         command, "null cannot be cast to non-null type com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack>"
      );
      LiteralCommandNode result = var10000.register((LiteralArgumentBuilder)command);
      event.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("superbwarfare").redirect((CommandNode)result));
   }

   private static final Unit registerCommand$lambda$0(SingleCommand $this$buildCommand) {
      Intrinsics.checkNotNullParameter($this$buildCommand, "$this$buildCommand");
      $this$buildCommand.add(AmmoCommandKt.getAMMO_COMMAND());
      $this$buildCommand.add(ConfigCommandKt.getCONFIG_COMMAND());
      $this$buildCommand.add(TDMCommandKt.getTDM_COMMAND());
      $this$buildCommand.add(RideCommandKt.getRIDE_COMMAND());
      $this$buildCommand.add(DismountCommandKt.getDISMOUNT_COMMAND());
      if (DebugFeaturePolicy.allowsDebugTools()) {
         LiteralArgumentBuilder var10001 = EliteDiagnosticsCommandKt.getELITE_DIAGNOSTICS_COMMAND();
         Intrinsics.checkNotNullExpressionValue(var10001, "<get-ELITE_DIAGNOSTICS_COMMAND>(...)");
         $this$buildCommand.add((ArgumentBuilder<CommandSourceStack, ?>)var10001);
      }

      if (DebugFeaturePolicy.allowsDebugTools()) {
         LiteralArgumentBuilder var1 = AamTestCommandKt.getAAM_TEST_COMMAND();
         Intrinsics.checkNotNullExpressionValue(var1, "<get-AAM_TEST_COMMAND>(...)");
         $this$buildCommand.add((ArgumentBuilder<CommandSourceStack, ?>)var1);
      }

      $this$buildCommand.add(TestAircraftCommandKt.getTEST_AIRCRAFT_COMMAND());
      $this$buildCommand.add(AdminCommandKt.getADMIN_COMMAND());
      LiteralArgumentBuilder var2 = ActiveProjectileReductionNotice.INSTANCE.getCommand();
      Intrinsics.checkNotNullExpressionValue(var2, "<get-command>(...)");
      $this$buildCommand.add((ArgumentBuilder<CommandSourceStack, ?>)var2);
      return Unit.INSTANCE;
   }
}
