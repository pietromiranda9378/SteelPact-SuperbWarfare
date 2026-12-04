package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.diagnostics.DiagnosticHeldKeys;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class VehicleControlBindings {
   @NotNull
   public static final VehicleControlBindings INSTANCE = new VehicleControlBindings();
   @NotNull
   public static final String BVP_CATEGORY = "key.categories.berts_vehicle_pack";
   @NotNull
   public static final String LAND_CATEGORY = "key.categories.berts_vehicle_pack.land";
   @NotNull
   public static final String PLANE_CATEGORY = "key.categories.berts_vehicle_pack.plane";
   @NotNull
   public static final String HELICOPTER_CATEGORY = "key.categories.berts_vehicle_pack.helicopter";
   @NotNull
   public static final String DRONE_CATEGORY = "key.categories.berts_vehicle_pack.drone";
   @NotNull
   public static final String WATERCRAFT_CATEGORY = "key.categories.berts_vehicle_pack.watercraft";
   @NotNull
   public static final String TACZ_CATEGORY = "key.category.tacz";
   @NotNull
   public static final String LEGACY_SBW_CATEGORY = "key.categories.superbwarfare";
   @NotNull
   private static final List<VehicleKeyMapping> mappings = new ArrayList<>();
   @NotNull
   private static final Lazy land$delegate = LazyKt.lazy(VehicleControlBindings::land_delegate$lambda$0);
   @NotNull
   private static final Lazy plane$delegate = LazyKt.lazy(VehicleControlBindings::plane_delegate$lambda$1);
   @NotNull
   private static final Lazy helicopter$delegate = LazyKt.lazy(VehicleControlBindings::helicopter_delegate$lambda$2);
   @NotNull
   private static final Lazy fixedWing$delegate = LazyKt.lazy(VehicleControlBindings::fixedWing_delegate$lambda$3);
   @NotNull
   private static final Lazy drone$delegate = LazyKt.lazy(VehicleControlBindings::drone_delegate$lambda$4);

   private VehicleControlBindings() {
   }

   @JvmStatic
   @NotNull
   public static final VehicleKeyMapping register(@NotNull VehicleKeyMapping mapping) {
      Intrinsics.checkNotNullParameter(mapping, "mapping");
      mappings.add(mapping);
      return mapping;
   }

   @JvmStatic
   public static final boolean isActive() {
      return VehicleKeyConflictContext.INSTANCE.isActive();
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @JvmStatic
   public static final boolean isPhysicallyHeld(@NotNull VehicleKeyMapping mapping) {
      Intrinsics.checkNotNullParameter(mapping, "mapping");
      if (!mapping.isConflictContextAndModifierActive()) {
         return false;
      } else if (DiagnosticHeldKeys.isHeld(mapping)) {
         return true;
      } else {
         Key var10000 = mapping.getKey();
         Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
         Key key = var10000;
         if (Intrinsics.areEqual(key, InputConstants.UNKNOWN)) {
            return false;
         } else {
            long window = Minecraft.getInstance().getWindow().getWindow();
            Object var4;

            key.getType();
            return switch (var4 == null ? -1 : VehicleControlBindings.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)var4).ordinal()]) {
               case 1 -> InputConstants.isKeyDown(window, key.getValue());
               case 2 -> GLFW.glfwGetMouseButton(window, key.getValue()) == 1;
               default -> mapping.isDown();
            };
         }
      }
   }

   @JvmStatic
   public static final boolean isVehicleMapping(@NotNull KeyMapping mapping) {
      Intrinsics.checkNotNullParameter(mapping, "mapping");
      return mapping instanceof VehicleKeyMapping;
   }

   @JvmStatic
   public static final boolean isVisibleInControls(@NotNull KeyMapping mapping) {
      Intrinsics.checkNotNullParameter(mapping, "mapping");
      return !Intrinsics.areEqual(mapping.getCategory(), "key.categories.superbwarfare");
   }

   @JvmStatic
   public static final boolean isManagedVehicleCategory(@NotNull String category) {
      Intrinsics.checkNotNullParameter(category, "category");
      switch (category.hashCode()) {
         case -1525973408:
            if (category.equals("key.categories.berts_vehicle_pack")) {
               return true;
            }
            break;
         case -565176393:
            if (category.equals("key.categories.berts_vehicle_pack.watercraft")) {
               return true;
            }
            break;
         case -327101942:
            if (category.equals("key.categories.berts_vehicle_pack.drone")) {
               return true;
            }
            break;
         case -316211890:
            if (category.equals("key.categories.berts_vehicle_pack.plane")) {
               return true;
            }
            break;
         case 1521713189:
            if (category.equals("key.categories.berts_vehicle_pack.helicopter")) {
               return true;
            }
            break;
         case 1929332921:
            if (category.equals("key.categories.berts_vehicle_pack.land")) {
               return true;
            }
      }

      return false;
   }

   @JvmStatic
   public static final boolean isSameManagedCategory(@NotNull KeyMapping first, @NotNull KeyMapping second) {
      Intrinsics.checkNotNullParameter(first, "first");
      Intrinsics.checkNotNullParameter(second, "second");
      if (Intrinsics.areEqual(first.getCategory(), second.getCategory())) {
         String var10000 = first.getCategory();
         Intrinsics.checkNotNullExpressionValue(var10000, "getCategory(...)");
         if (isManagedVehicleCategory(var10000)) {
            return true;
         }
      }

      return false;
   }

   @JvmStatic
   public static final boolean hasSameGroupKeyConflict(@NotNull KeyMapping first, @NotNull KeyMapping second) {
      Intrinsics.checkNotNullParameter(first, "first");
      Intrinsics.checkNotNullParameter(second, "second");
      return isSameManagedCategory(first, second)
         && !Intrinsics.areEqual(first.getKey(), InputConstants.UNKNOWN)
         && Intrinsics.areEqual(first.getKey(), second.getKey())
         && first.getKeyModifier() == second.getKeyModifier();
   }

   @JvmStatic
   public static final boolean shouldSuppressConflict(@NotNull KeyMapping first, @NotNull KeyMapping second) {
      Intrinsics.checkNotNullParameter(first, "first");
      Intrinsics.checkNotNullParameter(second, "second");
      if (!Intrinsics.areEqual(first.getCategory(), "key.categories.superbwarfare")
         && !Intrinsics.areEqual(second.getCategory(), "key.categories.superbwarfare")) {
         String var10000 = first.getCategory();
         Intrinsics.checkNotNullExpressionValue(var10000, "getCategory(...)");
         if (!isManagedVehicleCategory(var10000)) {
            var10000 = second.getCategory();
            Intrinsics.checkNotNullExpressionValue(var10000, "getCategory(...)");
            if (!isManagedVehicleCategory(var10000)) {
               return false;
            }
         }

         return !Intrinsics.areEqual(first.getCategory(), second.getCategory());
      } else {
         return true;
      }
   }

   private final VehicleControlBindings.MovementMappings getLand() {
      Lazy var1 = land$delegate;
      return (VehicleControlBindings.MovementMappings)var1.getValue();
   }

   private final VehicleControlBindings.MovementMappings getPlane() {
      Lazy var1 = plane$delegate;
      return (VehicleControlBindings.MovementMappings)var1.getValue();
   }

   private final VehicleControlBindings.MovementMappings getHelicopter() {
      Lazy var1 = helicopter$delegate;
      return (VehicleControlBindings.MovementMappings)var1.getValue();
   }

   private final VehicleControlBindings.MovementMappings getFixedWing() {
      Lazy var1 = fixedWing$delegate;
      return (VehicleControlBindings.MovementMappings)var1.getValue();
   }

   private final VehicleControlBindings.MovementMappings getDrone() {
      Lazy var1 = drone$delegate;
      return (VehicleControlBindings.MovementMappings)var1.getValue();
   }

   @JvmStatic
   @NotNull
   public static final VehicleControlBindings.MovementMappings movementMappings(@NotNull VehicleControlProfile profile) {
      Intrinsics.checkNotNullParameter(profile, "profile");

      return switch (profile) {
         case LAND -> INSTANCE.getLand();
         case PLANE -> {
            LocalPlayer var2 = Minecraft.getInstance().player;
            Entity var1 = var2 != null ? var2.getVehicle() : null;
            yield (
                  (var1 instanceof VehicleEntity ? (VehicleEntity)var1 : null) != null
                     ? (var1 instanceof VehicleEntity ? (VehicleEntity)var1 : null).isFixedWingFlightVehicle()
                     : false
               )
               ? INSTANCE.getFixedWing()
               : INSTANCE.getPlane();
         }
         case HELICOPTER -> INSTANCE.getHelicopter();
         case DRONE -> INSTANCE.getDrone();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @JvmStatic
   public static final boolean shouldSuppress(@NotNull KeyMapping mapping) {
      Intrinsics.checkNotNullParameter(mapping, "mapping");
      if (!(mapping instanceof VehicleKeyMapping) && VehicleKeyConflictContext.INSTANCE.isActive()) {
         var $this$any$iv = mappings;
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            Iterator var3 = $this$any$iv.iterator();

            while (true) {
               if (!var3.hasNext()) {
                  var10000 = false;
                  break;
               }

               Object element$iv = var3.next();
               VehicleKeyMapping it = (VehicleKeyMapping)element$iv;
               int $i$a$_any_VehicleControlBindings$shouldSuppress$1 = 0;
               Key var10001 = mapping.getKey();
               Intrinsics.checkNotNullExpressionValue(var10001, "getKey(...)");
               if (it.claims(var10001)) {
                  var10000 = true;
                  break;
               }
            }
         }

         return var10000;
      } else {
         return false;
      }
   }

   private static final VehicleControlBindings.MovementMappings land_delegate$lambda$0() {
      return new VehicleControlBindings.MovementMappings(
         ModKeyMappings.MOVE_LEFT,
         ModKeyMappings.MOVE_RIGHT,
         ModKeyMappings.MOVE_FORWARD,
         ModKeyMappings.MOVE_BACKWARD,
         ModKeyMappings.MOVE_SHIFT,
         ModKeyMappings.MOVE_CTRL
      );
   }

   private static final VehicleControlBindings.MovementMappings plane_delegate$lambda$1() {
      return new VehicleControlBindings.MovementMappings(
         ModKeyMappings.FIXED_WING_ROLL_LEFT,
         ModKeyMappings.FIXED_WING_ROLL_RIGHT,
         ModKeyMappings.FLIGHT_THROTTLE_UP,
         ModKeyMappings.FLIGHT_THROTTLE_DOWN,
         ModKeyMappings.FLIGHT_THROTTLE_DOWN,
         null
      );
   }

   private static final VehicleControlBindings.MovementMappings helicopter_delegate$lambda$2() {
      return new VehicleControlBindings.MovementMappings(
         ModKeyMappings.HELICOPTER_ROLL_LEFT,
         ModKeyMappings.HELICOPTER_ROLL_RIGHT,
         ModKeyMappings.HELICOPTER_COLLECTIVE_UP,
         ModKeyMappings.HELICOPTER_COLLECTIVE_DOWN,
         ModKeyMappings.HELICOPTER_THRUST_UP,
         ModKeyMappings.HELICOPTER_THRUST_DOWN
      );
   }

   private static final VehicleControlBindings.MovementMappings fixedWing_delegate$lambda$3() {
      return new VehicleControlBindings.MovementMappings(
         ModKeyMappings.FIXED_WING_ROLL_LEFT,
         ModKeyMappings.FIXED_WING_ROLL_RIGHT,
         ModKeyMappings.FLIGHT_THROTTLE_UP,
         ModKeyMappings.FLIGHT_THROTTLE_DOWN,
         ModKeyMappings.FLIGHT_THROTTLE_DOWN,
         null
      );
   }

   private static final VehicleControlBindings.MovementMappings drone_delegate$lambda$4() {
      return new VehicleControlBindings.MovementMappings(
         ModKeyMappings.DRONE_LEFT, ModKeyMappings.DRONE_RIGHT, ModKeyMappings.DRONE_FORWARD, ModKeyMappings.DRONE_BACKWARD, ModKeyMappings.DRONE_DESCEND, null
      );
   }

      public static final class MovementMappings {
      @NotNull
      private final KeyMapping left;
      @NotNull
      private final KeyMapping right;
      @NotNull
      private final KeyMapping forward;
      @NotNull
      private final KeyMapping backward;
      @NotNull
      private final KeyMapping down;
      @Nullable
      private final KeyMapping auxiliary;

      public MovementMappings(
         @NotNull KeyMapping left,
         @NotNull KeyMapping right,
         @NotNull KeyMapping forward,
         @NotNull KeyMapping backward,
         @NotNull KeyMapping down,
         @Nullable KeyMapping auxiliary
      ) {
         super();
         Intrinsics.checkNotNullParameter(left, "left");
         Intrinsics.checkNotNullParameter(right, "right");
         Intrinsics.checkNotNullParameter(forward, "forward");
         Intrinsics.checkNotNullParameter(backward, "backward");
         Intrinsics.checkNotNullParameter(down, "down");
         this.left = left;
         this.right = right;
         this.forward = forward;
         this.backward = backward;
         this.down = down;
         this.auxiliary = auxiliary;
      }

      @NotNull
      public final KeyMapping getLeft() {
         return this.left;
      }

      @NotNull
      public final KeyMapping getRight() {
         return this.right;
      }

      @NotNull
      public final KeyMapping getForward() {
         return this.forward;
      }

      @NotNull
      public final KeyMapping getBackward() {
         return this.backward;
      }

      @NotNull
      public final KeyMapping getDown() {
         return this.down;
      }

      @Nullable
      public final KeyMapping getAuxiliary() {
         return this.auxiliary;
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[Type.values().length];

         try {
            var0[Type.KEYSYM.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[Type.MOUSE.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[VehicleControlProfile.values().length];

         try {
            var0[VehicleControlProfile.LAND.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleControlProfile.PLANE.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleControlProfile.HELICOPTER.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleControlProfile.DRONE.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
