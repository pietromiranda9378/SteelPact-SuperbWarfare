package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleScreenEffects;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;

public final class VehicleScreenFx {
   private VehicleScreenFx() {
   }

   public static boolean riding() {
      Minecraft mc = Minecraft.getInstance();
      return mc != null && VehicleScreenEffects.shields(mc.player);
   }

   public static boolean resetOnBoarding(boolean riding, boolean wasRiding, String owner, String method) {
      if (riding && !wasRiding) {
         try {
            Method reset = Class.forName(owner, false, VehicleScreenFx.class.getClassLoader()).getDeclaredMethod(method);
            reset.setAccessible(true);
            reset.invoke(null);
         } catch (Throwable var5) {
         }
      }

      return riding;
   }
}
