package com.atsuishio.superbwarfare.command;

import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.diagnostics.TestAircraftManager;
import com.atsuishio.superbwarfare.diagnostics.TestAircraftRoster;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;

public final class TestAircraftCommandKt {
   @NotNull
   private static final ArgumentBuilder<CommandSourceStack, ?> TEST_AIRCRAFT_COMMAND;

   private static final int testAircraftCommand(CommandSourceStack source, Function0<String> action) {
      byte message;
      try {
         String messagex = (String)action.invoke();
         source.sendSuccess(() -> TestAircraftCommandKt.testAircraftCommand$lambda$0(messagex), false);
         message = 1;
      } catch (IllegalArgumentException var4) {
         String var10001 = var4.getMessage();
         if (var10001 == null) {
            var10001 = "Cannot spawn test aircraft here.";
         }

         source.sendFailure((Component)Component.literal(var10001));
         message = 0;
      }

      return message;
   }

   private static final String usage() {
      return "/sbw test <old|coldwar|modern> <fighter|attacker|bomber> <distance 0-1000> [amount 1-5]; /sbw test terminate"
         + (DebugFeaturePolicy.allowsDebugTools() ? "; /sbw test aircraft|status|clear (AAM target)" : "");
   }

   private static final int spawn(CommandContext<CommandSourceStack> context, TestAircraftRoster.Era era, TestAircraftRoster.Role role, int amount) {
      Object var10000 = context.getSource();
      Intrinsics.checkNotNullExpressionValue(var10000, "getSource(...)");
      return testAircraftCommand((CommandSourceStack)var10000, () -> TestAircraftCommandKt.spawn$lambda$1(context, era, role, amount));
   }

   private static final ArgumentBuilder<CommandSourceStack, ?> roleBranch(TestAircraftRoster.Era era, TestAircraftRoster.Role role) {
      ArgumentBuilder var10000 = Commands.literal(role.getId())
         .then(
            ((RequiredArgumentBuilder)Commands.argument("distance", (ArgumentType)IntegerArgumentType.integer(0, 1000))
                  .executes(_a0 -> TestAircraftCommandKt.roleBranch$lambda$2(era, role, _a0)))
               .then(Commands.argument("amount", (ArgumentType)IntegerArgumentType.integer(1, 5)).executes(_a0 -> TestAircraftCommandKt.roleBranch$lambda$3(era, role, _a0)))
         );
      Intrinsics.checkNotNullExpressionValue(var10000, "then(...)");
      return var10000;
   }

   @NotNull
   public static final ArgumentBuilder<CommandSourceStack, ?> getTEST_AIRCRAFT_COMMAND() {
      return TEST_AIRCRAFT_COMMAND;
   }

   private static final Component testAircraftCommand$lambda$0(String $message) {
      Intrinsics.checkNotNullParameter($message, "$message");
      return (Component)Component.literal($message);
   }

   private static final String spawn$lambda$1(CommandContext $context, TestAircraftRoster.Era $era, TestAircraftRoster.Role $role, int $amount) {
      Intrinsics.checkNotNullParameter($context, "$context");
      Intrinsics.checkNotNullParameter($era, "$era");
      Intrinsics.checkNotNullParameter($role, "$role");
      TestAircraftManager var10000 = TestAircraftManager.INSTANCE;
      Object var10001 = $context.getSource();
      Intrinsics.checkNotNullExpressionValue(var10001, "getSource(...)");
      return var10000.spawn((CommandSourceStack)var10001, $era, $role, IntegerArgumentType.getInteger($context, "distance"), $amount);
   }

   private static final int roleBranch$lambda$2(TestAircraftRoster.Era $era, TestAircraftRoster.Role $role, CommandContext it) {
      Intrinsics.checkNotNullParameter($era, "$era");
      Intrinsics.checkNotNullParameter($role, "$role");
      Intrinsics.checkNotNull(it);
      return spawn(it, $era, $role, 1);
   }

   private static final int roleBranch$lambda$3(TestAircraftRoster.Era $era, TestAircraftRoster.Role $role, CommandContext it) {
      Intrinsics.checkNotNullParameter($era, "$era");
      Intrinsics.checkNotNullParameter($role, "$role");
      Intrinsics.checkNotNull(it);
      return spawn(it, $era, $role, IntegerArgumentType.getInteger(it, "amount"));
   }

   private static final boolean TEST_AIRCRAFT_COMMAND$lambda$4(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final String TEST_AIRCRAFT_COMMAND$lambda$6$lambda$5() {
      return usage();
   }

   private static final int TEST_AIRCRAFT_COMMAND$lambda$6(CommandContext it) {
      Object var10000 = it.getSource();
      Intrinsics.checkNotNullExpressionValue(var10000, "getSource(...)");
      return testAircraftCommand((CommandSourceStack)var10000, TestAircraftCommandKt::TEST_AIRCRAFT_COMMAND$lambda$6$lambda$5);
   }

   private static final String TEST_AIRCRAFT_COMMAND$lambda$8$lambda$7(CommandContext $it) {
      TestAircraftManager var10000 = TestAircraftManager.INSTANCE;
      MinecraftServer var10001 = ((CommandSourceStack)$it.getSource()).getServer();
      Intrinsics.checkNotNullExpressionValue(var10001, "getServer(...)");
      return var10000.terminate(var10001);
   }

   private static final int TEST_AIRCRAFT_COMMAND$lambda$8(CommandContext it) {
      Object var10000 = it.getSource();
      Intrinsics.checkNotNullExpressionValue(var10000, "getSource(...)");
      return testAircraftCommand((CommandSourceStack)var10000, () -> TestAircraftCommandKt.TEST_AIRCRAFT_COMMAND$lambda$8$lambda$7(it));
   }

   static {
      ArgumentBuilder var0 = ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("test")
               .requires(TestAircraftCommandKt::TEST_AIRCRAFT_COMMAND$lambda$4))
            .executes(TestAircraftCommandKt::TEST_AIRCRAFT_COMMAND$lambda$6))
         .then(Commands.literal("terminate").executes(TestAircraftCommandKt::TEST_AIRCRAFT_COMMAND$lambda$8));
      LiteralArgumentBuilder test = (LiteralArgumentBuilder)var0;
      int $i$a$_also_TestAircraftCommandKt$TEST_AIRCRAFT_COMMAND$4 = 0;

      for (TestAircraftRoster.Era era : TestAircraftRoster.Era.getEntries()) {
         LiteralArgumentBuilder node = Commands.literal(era.getId());

         for (TestAircraftRoster.Role role : TestAircraftRoster.Role.getEntries()) {
            node.then(roleBranch(era, role));
         }

         test.then((ArgumentBuilder)node);
      }

      Intrinsics.checkNotNullExpressionValue(var0, "also(...)");
      TEST_AIRCRAFT_COMMAND = var0;
   }
}
