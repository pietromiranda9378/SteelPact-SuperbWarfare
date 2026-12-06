package com.atsuishio.superbwarfare.command;

import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutSnapshots;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class AdminCommandKt {
   @NotNull
   private static final ArgumentBuilder<CommandSourceStack, ?> ADMIN_COMMAND;

   @NotNull
   public static final ArgumentBuilder<CommandSourceStack, ?> getADMIN_COMMAND() {
      return ADMIN_COMMAND;
   }

   private static final boolean ADMIN_COMMAND$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final Component ADMIN_COMMAND$lambda$3$lambda$2(String $message) {
      Intrinsics.checkNotNullParameter($message, "$message");
      return (Component)Component.literal($message);
   }

   private static final int ADMIN_COMMAND$lambda$3(CommandContext context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();

      byte player;
      try {
         ServerPlayer playerx = source.getPlayerOrException();
         Entity message = playerx.getVehicle();
         VehicleEntity var10000 = message instanceof VehicleEntity ? (VehicleEntity)message : null;
         if ((message instanceof VehicleEntity ? (VehicleEntity)message : null) == null) {
            int $i$a$_requireNotNull_AdminCommandKt$ADMIN_COMMAND$2$vehicle$1 = 0;
            String var9 = "Sit in an aircraft first.";
            throw new IllegalArgumentException(var9.toString());
         }

         VehicleEntity vehicle = var10000;
         AircraftLoadoutSnapshots var10 = AircraftLoadoutSnapshots.INSTANCE;
         Intrinsics.checkNotNull(playerx);
         String messagex = var10.restore(playerx, vehicle);
         source.sendSuccess(() -> AdminCommandKt.ADMIN_COMMAND$lambda$3$lambda$2(messagex), true);
         player = 1;
      } catch (IllegalArgumentException var6) {
         String var10001 = var6.getMessage();
         if (var10001 == null) {
            var10001 = "Cannot reload this aircraft.";
         }

         source.sendFailure((Component)Component.literal(var10001));
         player = 0;
      }

      return player;
   }

   static {
      ArgumentBuilder var10000 = ((LiteralArgumentBuilder)Commands.literal("admin").requires(AdminCommandKt::ADMIN_COMMAND$lambda$0))
         .then(Commands.literal("reload").executes(AdminCommandKt::ADMIN_COMMAND$lambda$3));
      Intrinsics.checkNotNullExpressionValue(var10000, "then(...)");
      ADMIN_COMMAND = var10000;
   }
}
