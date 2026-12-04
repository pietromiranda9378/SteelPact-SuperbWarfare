package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public final class MouseMovementHandler {
   @NotNull
   public static final MouseMovementHandler INSTANCE = new MouseMovementHandler();
   public static Vec2 delta;
   public static Vec2 lastPos;
   public static Vec2 vel;
   private static MouseHandler mouseHandler;
   private static boolean mouseLockActive;
   @NotNull
   private static Vector3f savedRot = new Vector3f();

   private MouseMovementHandler() {
   }

   @NotNull
   public final Vec2 getDelta() {
      if (delta != null) {
         return delta;
      } else {
         Intrinsics.throwUninitializedPropertyAccessException("delta");
         return null;
      }
   }

   public final void setDelta(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      delta = <set-?>;
   }

   @NotNull
   public final Vec2 getLastPos() {
      if (lastPos != null) {
         return lastPos;
      } else {
         Intrinsics.throwUninitializedPropertyAccessException("lastPos");
         return null;
      }
   }

   public final void setLastPos(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      lastPos = <set-?>;
   }

   @NotNull
   public final Vec2 getVel() {
      if (vel != null) {
         return vel;
      } else {
         Intrinsics.throwUninitializedPropertyAccessException("vel");
         return null;
      }
   }

   public final void setVel(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      vel = <set-?>;
   }

   @NotNull
   public final Vec2 getMousePos() {
      MouseHandler var10000 = mouseHandler;
      if (mouseHandler == null) {
         Intrinsics.throwUninitializedPropertyAccessException("mouseHandler");
         var10000 = null;
      }

      if (var10000.isMouseGrabbed()) {
         Vec2 var4 = new Vec2;
         MouseHandler var10002 = mouseHandler;
         if (mouseHandler == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mouseHandler");
            var10002 = null;
         }

         float var5 = (float)var10002.xpos();
         MouseHandler var10003 = mouseHandler;
         if (mouseHandler == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mouseHandler");
            var10003 = null;
         }

         var4./* $VF: Unable to resugar constructor */<init>(var5, (float)var10003.ypos());
         return var4;
      } else {
         double[] y = new double[]{0.0};
         double[] var3 = new double[]{0.0};
         GLFW.glfwGetCursorPos(MinecraftUtil.getMc().getWindow().getWindow(), y, var3);
         return new Vec2((float)y[0], (float)var3[0]);
      }
   }

   public final void resetCenter() {
      this.setDelta(new Vec2(0.0F, 0.0F));
      this.setVel(new Vec2(0.0F, 0.0F));
      this.setLastPos(this.getMousePos());
   }

   public final void init() {
      this.setDelta(new Vec2(0.0F, 0.0F));
      this.setVel(new Vec2(0.0F, 0.0F));
      mouseHandler = MinecraftUtil.getMc().mouseHandler;
      this.setLastPos(this.getMousePos());
   }

   public final float getX(boolean useVelocity) {
      return useVelocity ? this.getVel().x : this.getDelta().x;
   }

   public final float getY(boolean useVelocity) {
      return useVelocity ? this.getVel().y : this.getDelta().y;
   }

   public final void activateMouseLock() {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         savedRot.x = player.getXRot();
         savedRot.y = player.getYRot();
         savedRot.z = 0.0F;
         mouseLockActive = true;
         this.setLastPos(this.getMousePos());
      }
   }

   public final void deactivateMouseLock() {
      mouseLockActive = false;
   }

   public final void cancelPlayerTurn() {
      if (mouseLockActive) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            player.turn((savedRot.y - player.getYRot()) / 0.15, (savedRot.x - player.getXRot()) / 0.15);
            player.xBob = savedRot.x;
            player.yBob = savedRot.y;
            player.xBobO = savedRot.x;
            player.yBobO = savedRot.y;
         }
      }
   }
}
