package com.atsuishio.superbwarfare.client.input;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.settings.IKeyConflictContext;
import org.jetbrains.annotations.NotNull;

public abstract class VehicleProfileKeyConflictContext implements IKeyConflictContext {
   @NotNull
   private final VehicleControlProfile profile;

   public VehicleProfileKeyConflictContext(@NotNull VehicleControlProfile profile) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      super();
      this.profile = profile;
   }

   public boolean isActive() {
      if (!VehicleKeyConflictContext.INSTANCE.isActive()) {
         return false;
      } else {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         if (var10000 == null) {
            return false;
         } else {
            LocalPlayer player = var10000;
            return VehicleControlProfile.Companion.resolve((Player)player) == this.profile;
         }
      }
   }

   public boolean conflicts(@NotNull IKeyConflictContext other) {
      Intrinsics.checkNotNullParameter(other, "other");
      return other instanceof VehicleProfileKeyConflictContext && this.profile == ((VehicleProfileKeyConflictContext)other).profile;
   }
}
