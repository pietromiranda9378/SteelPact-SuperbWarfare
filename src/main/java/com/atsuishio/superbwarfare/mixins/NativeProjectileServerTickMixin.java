package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.network.NativeProjectileConnection;
import com.atsuishio.superbwarfare.network.NativeProjectileTick;
import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class NativeProjectileServerTickMixin implements NativeProjectileTick {
   @Unique
   private final ArrayList<NativeProjectileConnection> sbw$projectileObservers = new ArrayList<>();
   @Unique
   private boolean sbw$inProjectileTick;
   @Unique
   private long sbw$projectileTickStartNanos;
   @Unique
   private double sbw$completedTickMillis = -1.0;

   @Override
   public boolean sbw$collectingProjectileEvents() {
      return this.sbw$inProjectileTick;
   }

   @Override
   public double sbw$averageProjectileServerTickMillis() {
      return Math.max(0.0, this.sbw$completedTickMillis);
   }

   @Override
   public void sbw$finishWith(NativeProjectileConnection connection) {
      this.sbw$projectileObservers.add(connection);
   }

   @Inject(method = "tickServer", at = @At("HEAD"))
   private void sbw$beginProjectileTick(BooleanSupplier hasTime, CallbackInfo ci) {
      this.sbw$projectileTickStartNanos = System.nanoTime();
      this.sbw$inProjectileTick = true;
   }

   @Inject(method = "tickServer", at = @At("RETURN"))
   private void sbw$finishProjectileTick(BooleanSupplier hasTime, CallbackInfo ci) {
      this.sbw$inProjectileTick = false;

      for (int i = 0; i < this.sbw$projectileObservers.size(); i++) {
         this.sbw$projectileObservers.get(i).sbw$finishProjectileTick();
      }

      this.sbw$projectileObservers.clear();
      double sampleMillis = (System.nanoTime() - this.sbw$projectileTickStartNanos) / 1000000.0;
      this.sbw$completedTickMillis = this.sbw$completedTickMillis < 0.0
         ? sampleMillis
         : this.sbw$completedTickMillis + 0.2 * (sampleMillis - this.sbw$completedTickMillis);
   }
}
