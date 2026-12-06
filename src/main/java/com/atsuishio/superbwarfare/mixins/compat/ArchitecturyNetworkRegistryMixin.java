package com.atsuishio.superbwarfare.mixins.compat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.architectury.networking.forge.NetworkManagerImpl", remap = false)
public abstract class ArchitecturyNetworkRegistryMixin {
   @Shadow
   @Final
   @Mutable
   private static Map<?, ?> C2S;
   @Shadow
   @Final
   @Mutable
   private static Map<?, ?> S2C;
   @Shadow
   @Final
   @Mutable
   private static Map<?, ?> C2S_TRANSFORMERS;
   @Shadow
   @Final
   @Mutable
   private static Map<?, ?> S2C_TRANSFORMERS;

   @Redirect(
      method = "<clinit>",
      at = @At(value = "FIELD", opcode = 179, target = "Ldev/architectury/networking/forge/NetworkManagerImpl;C2S:Ljava/util/Map;"),
      require = 1
   )
   private static void sbw$initializeC2S(Map<?, ?> initial) {
      C2S = new ConcurrentHashMap<>(initial);
   }

   @Redirect(
      method = "<clinit>",
      at = @At(value = "FIELD", opcode = 179, target = "Ldev/architectury/networking/forge/NetworkManagerImpl;S2C:Ljava/util/Map;"),
      require = 1
   )
   private static void sbw$initializeS2C(Map<?, ?> initial) {
      S2C = new ConcurrentHashMap<>(initial);
   }

   @Redirect(
      method = "<clinit>",
      at = @At(value = "FIELD", opcode = 179, target = "Ldev/architectury/networking/forge/NetworkManagerImpl;C2S_TRANSFORMERS:Ljava/util/Map;"),
      require = 1
   )
   private static void sbw$initializeC2STransformers(Map<?, ?> initial) {
      C2S_TRANSFORMERS = new ConcurrentHashMap<>(initial);
   }

   @Redirect(
      method = "<clinit>",
      at = @At(value = "FIELD", opcode = 179, target = "Ldev/architectury/networking/forge/NetworkManagerImpl;S2C_TRANSFORMERS:Ljava/util/Map;"),
      require = 1
   )
   private static void sbw$initializeS2CTransformers(Map<?, ?> initial) {
      S2C_TRANSFORMERS = new ConcurrentHashMap<>(initial);
   }
}
