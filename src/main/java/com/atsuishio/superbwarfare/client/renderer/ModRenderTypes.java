package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.Mod;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderStateShard.TransparencyStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.resources.ResourceLocation;

public class ModRenderTypes extends RenderType {
   public static final Function<ResourceLocation, RenderType> LASER = Util.memoize(
      location -> {
         TextureStateShard shard = new TextureStateShard(location, false, false);
         CompositeState state = CompositeState.builder()
            .setTextureState(shard)
            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
            .setTransparencyState(ADDITIVE_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setOverlayState(OVERLAY)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false);
         return RenderType.create("laser", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 256, true, false, state);
      }
   );
   public static final Function<ResourceLocation, RenderType> TAP_FLARE = Util.memoize(
      location -> {
         TransparencyStateShard blend = new TransparencyStateShard("tap_flare", () -> {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
         }, () -> {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
         });
         return RenderType.create(
            "tap_flare",
            DefaultVertexFormat.NEW_ENTITY,
            Mode.QUADS,
            256,
            false,
            true,
            CompositeState.builder()
               .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
               .setTextureState(new TextureStateShard(location, false, false))
               .setTransparencyState(blend)
               .setCullState(NO_CULL)
               .setOverlayState(OVERLAY)
               .setWriteMaskState(COLOR_WRITE)
               .createCompositeState(false)
         );
      }
   );
   public static final Function<ResourceLocation, RenderType> ILLUMINATED = Util.memoize(
      location -> {
         TextureStateShard shard = new TextureStateShard(location, false, false);
         CompositeState state = CompositeState.builder()
            .setTextureState(shard)
            .setShaderState(RENDERTYPE_BEACON_BEAM_SHADER)
            .setTransparencyState(RenderStateShard.GLINT_TRANSPARENCY)
            .setLightmapState(RenderStateShard.NO_LIGHTMAP)
            .setCullState(NO_CULL)
            .setOverlayState(NO_OVERLAY)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false);
         return RenderType.create("illuminated", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 256, true, false, state);
      }
   );
   public static final TransparencyStateShard TEST_TRANSPARENCY = new TransparencyStateShard("test_transparency", () -> {
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ONE);
   }, () -> {
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
   });
   public static final Function<ResourceLocation, RenderType> MUZZLE_FLASH_TYPE = Util.memoize(
      location -> {
         TextureStateShard shard = new TextureStateShard(location, false, false);
         CompositeState state = CompositeState.builder()
            .setShaderState(RENDERTYPE_EYES_SHADER)
            .setTransparencyState(TEST_TRANSPARENCY)
            .setTextureState(shard)
            .setLightmapState(RenderStateShard.NO_LIGHTMAP)
            .setOverlayState(RenderStateShard.NO_OVERLAY)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .createCompositeState(false);
         return RenderType.create("muzzle_flash", DefaultVertexFormat.POSITION_COLOR_TEX, Mode.QUADS, 256, false, true, state);
      }
   );
   public static final RenderType BLOCK_OVERLAY = create(
      "block_overlay",
      DefaultVertexFormat.POSITION_COLOR,
      Mode.QUADS,
      256,
      false,
      false,
      CompositeState.builder()
         .setShaderState(ShaderStateShard.POSITION_COLOR_SHADER)
         .setLayeringState(NO_LAYERING)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setTextureState(NO_TEXTURE)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setLightmapState(NO_LIGHTMAP)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   public static final RenderType WHITE_SOLID = RenderType.create(
      "white_entity_solid",
      DefaultVertexFormat.NEW_ENTITY,
      Mode.QUADS,
      256,
      false,
      true,
      CompositeState.builder()
         .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
         .setTextureState(new TextureStateShard(createWhiteTextureLocation(), false, false))
         .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
         .setCullState(RenderStateShard.CULL)
         .setLightmapState(RenderStateShard.LIGHTMAP)
         .setOverlayState(RenderStateShard.OVERLAY)
         .createCompositeState(false)
   );

   public ModRenderTypes(
      String pName,
      VertexFormat pFormat,
      Mode pMode,
      int pBufferSize,
      boolean pAffectsCrumbling,
      boolean pSortOnUpload,
      Runnable pSetupState,
      Runnable pClearState
   ) {
      super(pName, pFormat, pMode, pBufferSize, pAffectsCrumbling, pSortOnUpload, pSetupState, pClearState);
   }

   private static ResourceLocation createWhiteTextureLocation() {
      return Mod.loc("textures/entity/white.png");
   }
}
