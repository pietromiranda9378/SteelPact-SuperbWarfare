package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot;
import com.atsuishio.superbwarfare.client.VehicleWeaponSlotCycleClient;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class VehicleWeaponSelectionInput {
   @NotNull
   public static final VehicleWeaponSelectionInput INSTANCE = new VehicleWeaponSelectionInput();

   private VehicleWeaponSelectionInput() {
   }

   @JvmStatic
   public static final boolean eligible() {
      if (!MinecraftUtil.getNotInGame() && !MinecraftUtil.getMc().isPaused()) {
         LocalPlayer var10000 = MinecraftUtil.getMc().player;
         if (var10000 == null) {
            return false;
         } else {
            LocalPlayer player = var10000;
            Entity var3 = player.getVehicle();
            VehicleEntity var4 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
            if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) == null) {
               return false;
            } else {
               VehicleEntity vehicle = var4;
               int seat = vehicle.getSeatIndex((Entity)player);
               return player.isAlive()
                  && !player.isRemoved()
                  && !player.isSpectator()
                  && !player.hasEffect((MobEffect)ModMobEffects.SHOCK.get())
                  && !vehicle.isRemoved()
                  && !vehicle.isWreck()
                  && vehicle.level() == player.level()
                  && seat >= 0
                  && vehicle.getNthEntity(seat) == player
                  && vehicle.banHand((LivingEntity)player)
                  && vehicle.hasWeapon(seat);
            }
         }
      } else {
         return false;
      }
   }

   @JvmStatic
   public static final boolean handleInput(@NotNull Key input, int action) {
      Intrinsics.checkNotNullParameter(input, "input");
      if (action == 1 && eligible() && !seatModifierDown()) {
         boolean var9 = false;
         KeyMapping[] var10000 = MinecraftUtil.getMc().options.keyHotbarSlots;
         Intrinsics.checkNotNullExpressionValue(var10000, "keyHotbarSlots");
         Object[] $this$any$iv = var10000;
         int $i$f$any = 0;
         int var4 = 0;
         int var5 = $this$any$iv.length;

         while (true) {
            if (var4 >= var5) {
               var9 = false;
               break;
            }

            Object element$iv = $this$any$iv[var4];
            KeyMapping it = (KeyMapping)element$iv;
            int $i$a$_any_VehicleWeaponSelectionInput$handleInput$1 = 0;
            if (it.isActiveAndMatches(input)) {
               var9 = true;
               break;
            }

            var4++;
         }

         if (!var9 && ModKeyMappings.VEHICLE_SWITCH_SECONDARY.isActiveAndMatches(input)) {
            return VehicleWeaponSlotCycleClient.request$default(VehicleWeaponSlot.SECONDARY, 0, 2, null);
         }
      }

      return false;
   }

   @JvmStatic
   @Nullable
   public static final Float holdProgress(@NotNull VehicleEntity vehicle, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      return null;
   }

   @JvmStatic
   public static final boolean defersPrimary(@NotNull KeyMapping mapping) {
      Intrinsics.checkNotNullParameter(mapping, "mapping");
      return false;
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @JvmStatic
   public static final boolean seatModifierDown() {
      Object var10000;
      Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
      Key key = ((Key)var10000);

      MinecraftUtil.getMc().options.keyShift.getKey();
      key.getType();
      return switch (var10000 == null ? -1 : VehicleWeaponSelectionInput.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)var10000).ordinal()]) {
         case 1 -> !Intrinsics.areEqual(key, InputConstants.UNKNOWN) && InputConstants.isKeyDown(MinecraftUtil.getMc().getWindow().getWindow(), key.getValue());
         case 2 -> GLFW.glfwGetMouseButton(MinecraftUtil.getMc().getWindow().getWindow(), key.getValue()) == 1;
         default -> Screen.hasShiftDown();
      };
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Type.values().length];

         try {
            var0[Type.KEYSYM.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Type.MOUSE.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
