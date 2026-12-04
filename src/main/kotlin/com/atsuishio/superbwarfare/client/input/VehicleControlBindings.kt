package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.diagnostics.DiagnosticHeldKeys
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Key
import com.mojang.blaze3d.platform.InputConstants.Type
import java.util.ArrayList
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import org.lwjgl.glfw.GLFW

public object VehicleControlBindings {
   public const val BVP_CATEGORY: String = "key.categories.berts_vehicle_pack"
   public const val LAND_CATEGORY: String = "key.categories.berts_vehicle_pack.land"
   public const val PLANE_CATEGORY: String = "key.categories.berts_vehicle_pack.plane"
   public const val HELICOPTER_CATEGORY: String = "key.categories.berts_vehicle_pack.helicopter"
   public const val DRONE_CATEGORY: String = "key.categories.berts_vehicle_pack.drone"
   public const val WATERCRAFT_CATEGORY: String = "key.categories.berts_vehicle_pack.watercraft"
   public const val TACZ_CATEGORY: String = "key.category.tacz"
   public const val LEGACY_SBW_CATEGORY: String = "key.categories.superbwarfare"
   private final val mappings: MutableList<VehicleKeyMapping> = (ArrayList()) as java.util.List

   private final val land: com.atsuishio.superbwarfare.client.input.VehicleControlBindings.MovementMappings by LazyKt.lazy(
      VehicleControlBindings::land_delegate$lambda$0
   )
      private final get() {
         return land$delegate.getValue() as VehicleControlBindings.MovementMappings
      }


   private final val plane: com.atsuishio.superbwarfare.client.input.VehicleControlBindings.MovementMappings by LazyKt.lazy(
      VehicleControlBindings::plane_delegate$lambda$1
   )
      private final get() {
         return plane$delegate.getValue() as VehicleControlBindings.MovementMappings
      }


   private final val helicopter: com.atsuishio.superbwarfare.client.input.VehicleControlBindings.MovementMappings by LazyKt.lazy(
      VehicleControlBindings::helicopter_delegate$lambda$2
   )
      private final get() {
         return helicopter$delegate.getValue() as VehicleControlBindings.MovementMappings
      }


   private final val fixedWing: com.atsuishio.superbwarfare.client.input.VehicleControlBindings.MovementMappings by LazyKt.lazy(
      VehicleControlBindings::fixedWing_delegate$lambda$3
   )
      private final get() {
         return fixedWing$delegate.getValue() as VehicleControlBindings.MovementMappings
      }


   private final val drone: com.atsuishio.superbwarfare.client.input.VehicleControlBindings.MovementMappings by LazyKt.lazy(
      VehicleControlBindings::drone_delegate$lambda$4
   )
      private final get() {
         return drone$delegate.getValue() as VehicleControlBindings.MovementMappings
      }


   @JvmStatic
   public fun register(mapping: VehicleKeyMapping): VehicleKeyMapping {
      mappings.add(mapping)
      return mapping
   }

   @JvmStatic
   public fun isActive(): Boolean {
      return VehicleKeyConflictContext.INSTANCE.isActive()
   }

   @JvmStatic
   public fun isPhysicallyHeld(mapping: VehicleKeyMapping): Boolean {
      if (!mapping.isConflictContextAndModifierActive()) {
         return false
      } else if (DiagnosticHeldKeys.isHeld(mapping)) {
         return true
      } else {
         val var10000: Key = mapping.getKey()
         if (var10000 == InputConstants.UNKNOWN) {
            return false
         } else {
            val window: Long = Minecraft.getInstance().getWindow().getWindow()
            val var4: Type = var10000.getType()
            var var5: Boolean
            switch (var4 == null ? -1 : VehicleControlBindings.WhenMappings.$EnumSwitchMapping$0[var4.ordinal()]) {
               case 1:
                  var5 = InputConstants.isKeyDown(window, var10000.getValue())
                  break
               case 2:
                  var5 = GLFW.glfwGetMouseButton(window, var10000.getValue()) == 1
                  break
               default:
                  var5 = mapping.isDown()
            }

            return var5
         }
      }
   }

   @JvmStatic
   public fun isVehicleMapping(mapping: KeyMapping): Boolean {
      return mapping is VehicleKeyMapping
   }

   @JvmStatic
   public fun isVisibleInControls(mapping: KeyMapping): Boolean {
      return !(mapping.getCategory() == "key.categories.superbwarfare")
   }

   @JvmStatic
   public fun isManagedVehicleCategory(category: String): Boolean {
      switch (category.hashCode()) {
         case -1525973408:
            if (category.equals("key.categories.berts_vehicle_pack")) {
               return true
            }
            break
         case -565176393:
            if (category.equals("key.categories.berts_vehicle_pack.watercraft")) {
               return true
            }
            break
         case -327101942:
            if (category.equals("key.categories.berts_vehicle_pack.drone")) {
               return true
            }
            break
         case -316211890:
            if (category.equals("key.categories.berts_vehicle_pack.plane")) {
               return true
            }
            break
         case 1521713189:
            if (category.equals("key.categories.berts_vehicle_pack.helicopter")) {
               return true
            }
            break
         case 1929332921:
            if (category.equals("key.categories.berts_vehicle_pack.land")) {
               return true
            }
         default:
      }

      return false
   }

   @JvmStatic
   public fun isSameManagedCategory(first: KeyMapping, second: KeyMapping): Boolean {
      if (first.getCategory() == second.getCategory()) {
         val var10000: java.lang.String = first.getCategory()
         if (isManagedVehicleCategory(var10000)) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   public fun hasSameGroupKeyConflict(first: KeyMapping, second: KeyMapping): Boolean {
      return isSameManagedCategory(first, second)
         && !(first.getKey() == InputConstants.UNKNOWN)
         && first.getKey() == second.getKey()
         && first.getKeyModifier() === second.getKeyModifier()
   }

   @JvmStatic
   public fun shouldSuppressConflict(first: KeyMapping, second: KeyMapping): Boolean {
      if (!(first.getCategory() == "key.categories.superbwarfare") && !(second.getCategory() == "key.categories.superbwarfare")) {
         var var10000: java.lang.String = first.getCategory()
         if (!isManagedVehicleCategory(var10000)) {
            var10000 = second.getCategory()
            if (!isManagedVehicleCategory(var10000)) {
               return false
            }
         }

         return !(first.getCategory() == second.getCategory())
      } else {
         return true
      }
   }

   @JvmStatic
   public fun movementMappings(profile: VehicleControlProfile): com.atsuishio.superbwarfare.client.input.VehicleControlBindings.MovementMappings {
      var var10000: VehicleControlBindings.MovementMappings
      switch (VehicleControlBindings.WhenMappings.$EnumSwitchMapping$1[profile.ordinal()]) {
         case 1:
            var10000 = INSTANCE.getLand()
            break
         case 2:
            val var2: LocalPlayer = Minecraft.getInstance().player
            val var1: Entity = if (var2 != null) var2.getVehicle() else null
            var10000 = if ((var1 as? VehicleEntity) != null && (var1 as? VehicleEntity).isFixedWingFlightVehicle())
               INSTANCE.getFixedWing()
               else
               INSTANCE.getPlane()
            break
         case 3:
            var10000 = INSTANCE.getHelicopter()
            break
         case 4:
            var10000 = INSTANCE.getDrone()
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   @JvmStatic
   public fun shouldSuppress(mapping: KeyMapping): Boolean {
      if (mapping !is VehicleKeyMapping && VehicleKeyConflictContext.INSTANCE.isActive()) {
         val `$this$any$iv`: java.lang.Iterable = mappings
         var var10000: Boolean
         if (mappings is java.util.Collection && mappings.isEmpty()) {
            var10000 = false
         } else {
            val var3: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var3.hasNext()) {
                  var10000 = false
                  break
               }

               val it: VehicleKeyMapping = var3.next() as VehicleKeyMapping
               val var10001: Key = mapping.getKey()
               if (it.claims(var10001)) {
                  var10000 = true
                  break
               }
            }
         }

         return var10000
      } else {
         return false
      }
   }

   @JvmStatic
   fun `land_delegate$lambda$0`(): VehicleControlBindings.MovementMappings {
      return VehicleControlBindings.MovementMappings(
         ModKeyMappings.MOVE_LEFT,
         ModKeyMappings.MOVE_RIGHT,
         ModKeyMappings.MOVE_FORWARD,
         ModKeyMappings.MOVE_BACKWARD,
         ModKeyMappings.MOVE_SHIFT,
         ModKeyMappings.MOVE_CTRL
      )
   }

   @JvmStatic
   fun `plane_delegate$lambda$1`(): VehicleControlBindings.MovementMappings {
      return VehicleControlBindings.MovementMappings(
         ModKeyMappings.FIXED_WING_ROLL_LEFT,
         ModKeyMappings.FIXED_WING_ROLL_RIGHT,
         ModKeyMappings.FLIGHT_THROTTLE_UP,
         ModKeyMappings.FLIGHT_THROTTLE_DOWN,
         ModKeyMappings.FLIGHT_THROTTLE_DOWN,
         null
      )
   }

   @JvmStatic
   fun `helicopter_delegate$lambda$2`(): VehicleControlBindings.MovementMappings {
      return VehicleControlBindings.MovementMappings(
         ModKeyMappings.HELICOPTER_ROLL_LEFT,
         ModKeyMappings.HELICOPTER_ROLL_RIGHT,
         ModKeyMappings.HELICOPTER_COLLECTIVE_UP,
         ModKeyMappings.HELICOPTER_COLLECTIVE_DOWN,
         ModKeyMappings.HELICOPTER_THRUST_UP,
         ModKeyMappings.HELICOPTER_THRUST_DOWN
      )
   }

   @JvmStatic
   fun `fixedWing_delegate$lambda$3`(): VehicleControlBindings.MovementMappings {
      return VehicleControlBindings.MovementMappings(
         ModKeyMappings.FIXED_WING_ROLL_LEFT,
         ModKeyMappings.FIXED_WING_ROLL_RIGHT,
         ModKeyMappings.FLIGHT_THROTTLE_UP,
         ModKeyMappings.FLIGHT_THROTTLE_DOWN,
         ModKeyMappings.FLIGHT_THROTTLE_DOWN,
         null
      )
   }

   @JvmStatic
   fun `drone_delegate$lambda$4`(): VehicleControlBindings.MovementMappings {
      return VehicleControlBindings.MovementMappings(
         ModKeyMappings.DRONE_LEFT, ModKeyMappings.DRONE_RIGHT, ModKeyMappings.DRONE_FORWARD, ModKeyMappings.DRONE_BACKWARD, ModKeyMappings.DRONE_DESCEND, null
      )
   }

   public class MovementMappings(left: KeyMapping, right: KeyMapping, forward: KeyMapping, backward: KeyMapping, down: KeyMapping, auxiliary: KeyMapping?) {
      public final val left: KeyMapping
      public final val right: KeyMapping
      public final val forward: KeyMapping
      public final val backward: KeyMapping
      public final val down: KeyMapping
      public final val auxiliary: KeyMapping?

      init {
         this.left = left
         this.right = right
         this.forward = forward
         this.backward = backward
         this.down = down
         this.auxiliary = auxiliary
      }
   }
}
