package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaultLog;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerLimits;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView;
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotNoseView;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.common.collect.UnmodifiableIterator;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PilotNoseCamera {
   @NotNull
   public static final PilotNoseCamera INSTANCE = new PilotNoseCamera();

   private PilotNoseCamera() {
   }

   @JvmStatic
   public static final boolean inNoseView(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      return HelicopterWtCamera.pilotView(player, vehicle) == HelicopterWtPilotView.NOSE
         || FixedWingNoseCamera.pilotView(player, vehicle) == HelicopterWtPilotView.NOSE;
   }

   @JvmStatic
   public static final boolean hidesAirframe(@Nullable Entity entity) {
      return HelicopterWtCamera.hidesAirframe(entity) || FixedWingNoseCamera.hidesAirframe(entity);
   }

   @JvmStatic
   @NotNull
   public static final Vec2 limitLook(@NotNull VehicleEntity vehicle, float partialTicks, float yaw, float pitch) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      float bodyYaw = vehicle.getResolvedChassisYaw(partialTicks);
      float bodyPitch = vehicle.getPitch(partialTicks);
      float bodyRoll = vehicle.getRoll(partialTicks);
      String var10000 = HelicopterWtGunnerLimits.invalid(yaw, pitch, bodyYaw, bodyPitch, bodyRoll);
      if (var10000 != null) {
         String it = var10000;
         int $i$a$_let_PilotNoseCamera$limitLook$1 = 0;
         report(
            vehicle,
            "nose:look:" + it,
            "the nose view cannot be held inside its limits, " + it + " is not a number",
            "The view is not limited until the value is back"
         );
         return new Vec2(yaw, pitch);
      } else {
         HelicopterWtGunnerLimits.Look look = PilotNoseView.INSTANCE.clampLook(yaw, pitch, bodyYaw, bodyPitch, bodyRoll);
         return new Vec2(look.getYaw(), look.getPitch());
      }
   }

   @JvmStatic
   @NotNull
   public static final FixedWingPilotIntent boundAim(
      @Nullable Player player, @NotNull VehicleEntity vehicle, @NotNull FixedWingPilotIntent aim, float partialTicks
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(aim, "aim");
      if (!inNoseView(player, vehicle)) {
         return aim;
      } else {
         float bodyYaw = vehicle.getResolvedChassisYaw(partialTicks);
         float bodyPitch = vehicle.getPitch(partialTicks);
         float bodyRoll = vehicle.getRoll(partialTicks);
         Pair[] var8 = new Pair[]{
            TuplesKt.to("bodyYaw", (double)bodyYaw), TuplesKt.to("bodyPitch", (double)bodyPitch), TuplesKt.to("bodyRoll", (double)bodyRoll)
         };
         String held = HelicopterWtFaultLog.notNumber(var8);
         if (held != null) {
            int $i$a$_let_PilotNoseCamera$boundAim$1 = 0;
            report(
               vehicle,
               "nose:aim:" + held,
               "the aim cannot be held inside the nose view's limits, " + held + " is not a number",
               "The aim is not limited until the value is back"
            );
            return aim;
         } else {
            PilotNoseView.Direction var10000 = PilotNoseView.clampDirection(
               aim.getDirectionX(), aim.getDirectionY(), aim.getDirectionZ(), bodyYaw, bodyPitch, bodyRoll
            );
            if (var10000 == null) {
               return aim;
            } else {
               PilotNoseView.Direction heldx = var10000;
               return !heldx.getChanged()
                  ? aim
                  : (aim).copy(heldx.getX(), heldx.getY(), heldx.getZ(), aim.getManualMask(), aim.getScreenRollInput(), aim.getFirstPerson(), aim.getInversionRequested());
            }
         }
      }
   }

   @JvmStatic
   public static final void report(@NotNull Entity vehicle, @NotNull String key, @NotNull String what, @NotNull String consequence) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(key, "key");
      Intrinsics.checkNotNullParameter(what, "what");
      Intrinsics.checkNotNullParameter(consequence, "consequence");
      String id = vehicle.getType().getDescriptionId();
      Intrinsics.checkNotNull(id);
      if (HelicopterWtFaultLog.first(id, key)) {
         String text = "Nose camera fault on " + id + ": " + what + ". " + consequence + ".";
         Mod.LOGGER.error(text);
         MutableComponent line = Component.literal("[BVP] " + text).withStyle(ChatFormatting.RED);
         UnmodifiableIterator var10000 = vehicle.passengers.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         UnmodifiableIterator var7 = var10000;

         while (var7.hasNext()) {
            Entity passenger = (Entity)var7.next();
            Player var9 = passenger instanceof Player ? (Player)passenger : null;
            if ((passenger instanceof Player ? (Player)passenger : null) != null) {
               var9.displayClientMessage((Component)line, false);
            }
         }
      }
   }
}
