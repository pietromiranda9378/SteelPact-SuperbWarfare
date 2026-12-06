package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.input.VehicleControlBindings;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.platform.InputConstants.Key;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.settings.IKeyConflictContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public class KeymappingMixin {
   @Shadow
   private Key key;
   @Shadow
   private int clickCount;

   @Inject(method = "isDown()Z", at = @At("HEAD"), cancellable = true)
   private void superbwarfare$suppressOrdinaryVehicleOverlap(CallbackInfoReturnable<Boolean> cir) {
      if (VehicleControlBindings.shouldSuppress((KeyMapping)(Object)this)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "consumeClick()Z", at = @At("HEAD"), cancellable = true)
   public void consumeClick(CallbackInfoReturnable<Boolean> cir) {
      if (VehicleControlBindings.shouldSuppress((KeyMapping)(Object)this)) {
         this.clickCount = 0;
         cir.setReturnValue(false);
      } else {
         Player player = Minecraft.getInstance().player;
         if (player != null && player.getVehicle() instanceof VehicleEntity vehicle) {
            for (int var5 = 0; var5 < 9; var5++) {
               if (Minecraft.getInstance().options.keyHotbarSlots[var5].getKey() == this.key) {
                  if (vehicle.getMaxPassengers() > 1 && Screen.hasShiftDown() && var5 < vehicle.getMaxPassengers() && vehicle.getNthEntity(var5) == null) {
                     if (this.clickCount > 0) {
                        this.clickCount--;
                     }

                     cir.setReturnValue(false);
                  }

                  if (vehicle.banHand(player)) {
                     if (this.clickCount > 0) {
                        this.clickCount--;
                     }

                     cir.setReturnValue(false);
                  }
               }
            }
         }
      }
   }

   @Inject(method = "same(Lnet/minecraft/client/KeyMapping;)Z", at = @At("HEAD"), cancellable = true)
   private void superbwarfare$hideManagedControlConflict(KeyMapping other, CallbackInfoReturnable<Boolean> cir) {
      KeyMapping self = (KeyMapping)(Object)this;
      if (VehicleControlBindings.shouldSuppressConflict(self, other)) {
         cir.setReturnValue(false);
      } else if (VehicleControlBindings.hasSameGroupKeyConflict(self, other)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "compareTo(Lnet/minecraft/client/KeyMapping;)I", at = @At("HEAD"), cancellable = true)
   private void superbwarfare$orderManagedControlCategories(KeyMapping other, CallbackInfoReturnable<Integer> cir) {
      KeyMapping self = (KeyMapping)(Object)this;
      String selfCategory = self.getCategory();
      String otherCategory = other.getCategory();
      if (!selfCategory.equals(otherCategory)) {
         boolean selfManaged = isManagedCategory(selfCategory);
         boolean otherManaged = isManagedCategory(otherCategory);
         if (selfManaged || otherManaged) {
            cir.setReturnValue(Integer.compare(categoryRank(selfCategory), categoryRank(otherCategory)));
         }
      }
   }

   public boolean hasKeyModifierConflict(KeyMapping other) {
      KeyMapping self = (KeyMapping)(Object)this;
      if (VehicleControlBindings.shouldSuppressConflict(self, other)) {
         return false;
      } else {
         IKeyConflictContext selfContext = self.getKeyConflictContext();
         IKeyConflictContext otherContext = other.getKeyConflictContext();
         return !VehicleControlBindings.isSameManagedCategory(self, other) && !selfContext.conflicts(otherContext) && !otherContext.conflicts(selfContext)
            ? false
            : self.getKeyModifier().matches(other.getKey()) || other.getKeyModifier().matches(self.getKey());
      }
   }

   private static boolean isManagedCategory(String category) {
      return "key.categories.berts_vehicle_pack".equals(category)
         || "key.categories.berts_vehicle_pack.land".equals(category)
         || "key.categories.berts_vehicle_pack.plane".equals(category)
         || "key.categories.berts_vehicle_pack.helicopter".equals(category)
         || "key.categories.berts_vehicle_pack.drone".equals(category)
         || "key.categories.berts_vehicle_pack.watercraft".equals(category)
         || "key.category.tacz".equals(category);
   }

   private static int categoryRank(String category) {
      return switch (category) {
         case "key.categories.movement" -> 1;
         case "key.categories.gameplay" -> 2;
         case "key.categories.inventory" -> 3;
         case "key.categories.berts_vehicle_pack" -> 4;
         case "key.categories.berts_vehicle_pack.land" -> 5;
         case "key.categories.berts_vehicle_pack.plane" -> 6;
         case "key.categories.berts_vehicle_pack.helicopter" -> 7;
         case "key.categories.berts_vehicle_pack.drone" -> 8;
         case "key.categories.berts_vehicle_pack.watercraft" -> 9;
         case "key.category.tacz" -> 10;
         case "key.categories.creative" -> 11;
         case "key.categories.multiplayer" -> 12;
         case "key.categories.ui" -> 13;
         case "key.categories.misc" -> 14;
         default -> 15;
      };
   }
}
