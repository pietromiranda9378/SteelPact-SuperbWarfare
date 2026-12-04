package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.settings.IKeyConflictContext;
import org.jetbrains.annotations.NotNull;

public final class VehicleKeyConflictContext implements IKeyConflictContext {
   @NotNull
   public static final VehicleKeyConflictContext INSTANCE = new VehicleKeyConflictContext();

   private VehicleKeyConflictContext() {
   }

   public boolean isActive() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.screen != null || !minecraft.isWindowActive()) {
         return false;
      } else if (minecraft.player == null) {
         return false;
      } else {
         LocalPlayer player = minecraft.player;
         return player.isAlive() && !player.isSpectator() ? player.getVehicle() instanceof VehicleEntity || this.controlsLinkedMonitor((Player)player) : false;
      }
   }

   public boolean conflicts(@NotNull IKeyConflictContext other) {
      Intrinsics.checkNotNullParameter(other, "other");
      return other == this;
   }

   private final boolean controlsLinkedMonitor(Player player) {
      return VehicleControlProfile.Companion.controlsLinkedDrone(player);
   }
}
