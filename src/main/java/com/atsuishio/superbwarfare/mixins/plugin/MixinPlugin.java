package com.atsuishio.superbwarfare.mixins.plugin;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class MixinPlugin implements IMixinConfigPlugin {
   private static final Logger LOGGER = LogUtils.getLogger();
   private boolean loggedRadiumCompat = false;

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (("com.atsuishio.superbwarfare.mixins.TrackingIndexChunkMapMixin".equals(mixinClassName)
            || "com.atsuishio.superbwarfare.mixins.TrackedEntitySeenByMixin".equals(mixinClassName))
         && this.isRadiumOrLithiumPresent()) {
         if (!this.loggedRadiumCompat) {
            this.loggedRadiumCompat = true;
            LOGGER.info("Detected Radium/Lithium; disabling SuperbWarfare tracking-index ChunkMap/TrackedEntity mixins for compatibility.");
         }
         return false;
      }
      if (mixinClassName.endsWith(".compat.ArchitecturyNetworkRegistryMixin")) {
         return this.getClass().getClassLoader().getResource(targetClassName.replace('.', '/') + ".class") != null;
      } else if (mixinClassName.contains(".compat.Presence")) {
         return this.getClass().getClassLoader().getResource(targetClassName.replace('.', '/') + ".class") != null;
      } else if (mixinClassName.contains(".compat.SoundBarrier")) {
         return this.getClass().getClassLoader().getResource(targetClassName.replace('.', '/') + ".class") != null;
      } else if (mixinClassName.contains(".compat.fx.")) {
         return this.getClass().getClassLoader().getResource(targetClassName.replace('.', '/') + ".class") != null;
      } else if (mixinClassName.contains("tacz")) {
         return this.getClass("com.tacz.guns.GunMod");
      } else {
         return mixinClassName.endsWith(".compat.CameraOverhaulCameraSystemMixin")
            ? this.getClass().getClassLoader().getResource("mirsario/cameraoverhaul/CameraSystem.class") != null
            : true;
      }
   }

   private boolean isRadiumOrLithiumPresent() {
      ClassLoader loader = this.getClass().getClassLoader();
      return loader.getResource("me/jellysquid/mods/lithium/common/LithiumMod.class") != null
         || loader.getResource("me/jellysquid/mods/lithium/common/config/RadiumConfig.class") != null;
   }

   private boolean getClass(String className) {
      try {
         Class.forName(className, false, this.getClass().getClassLoader());
         return true;
      } catch (Exception var3) {
         return false;
      }
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
