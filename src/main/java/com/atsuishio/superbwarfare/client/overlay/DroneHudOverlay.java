package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class DroneHudOverlay extends CommonOverlay {
   @NotNull
   public static final DroneHudOverlay INSTANCE = new DroneHudOverlay();
   @NotNull
   private static final ResourceLocation FRAME = Mod.Companion.loc("textures/overlay/frame/frame.png");
   @NotNull
   private static final ResourceLocation CROSSHAIR = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera.png");
   @NotNull
   private static final ResourceLocation DRONE_FOV = Mod.Companion.loc("textures/overlay/drone/drone_fov.png");
   @NotNull
   private static final ResourceLocation DRONE_FOV_MOVE = Mod.Companion.loc("textures/overlay/drone/drone_fov_move.png");
   @NotNull
   private static final ResourceLocation INDICATOR = Mod.Companion.loc("textures/overlay/spyglass/indicator.png");

   private DroneHudOverlay() {
      super("drone_hud");
   }

   public final int getMaxDistance() {
      ClientPacketListener var10000 = MinecraftUtil.getMc().getConnection();
      return (var10000 != null ? var10000.serverSimulationDistance : 16) * 16;
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      PoseStack poseStack = $this$render.getGuiGraphics().pose();
      ItemStack stack = $this$render.getPlayer().getMainHandItem();
      poseStack.pushPose();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.setShader(DroneHudOverlay::render$lambda$0);
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      boolean firstPerson = Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
         || Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK;
      if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
         if (firstPerson) {
            $this$render.getGuiGraphics()
               .blit(CROSSHAIR, $this$render.getScreenWidth() / 2 - 16, $this$render.getScreenHeight() / 2 - 16, 0.0F, 0.0F, 32, 32, 32, 32);
            $this$render.getGuiGraphics()
               .blit(DRONE_FOV, $this$render.getScreenWidth() / 2 + 100, $this$render.getScreenHeight() / 2 - 64, 0.0F, 0.0F, 64, 129, 64, 129);
            RenderHelper.preciseBlit(
               $this$render.getGuiGraphics(),
               DRONE_FOV_MOVE,
               (float)$this$render.getScreenWidth() / 2 + 100,
               (float)($this$render.getScreenHeight() / 2.0F - 64 - (ClientEventHandler.droneFovLerp - 1) * 23.8),
               0.0F,
               0.0F,
               64.0F,
               129.0F,
               64.0F,
               129.0F
            );
            $this$render.getGuiGraphics()
               .drawString(
                  $this$render.getMc().font,
                  (Component)Component.literal(FormatTool.format1D(ClientEventHandler.droneFovLerp, "x")),
                  $this$render.getScreenWidth() / 2 + 144,
                  $this$render.getScreenHeight() / 2 + 56 - (int)((ClientEventHandler.droneFovLerp - 1) * 23.8),
                  -1,
                  false
               );
            Level var10000 = $this$render.getPlayer().level();
            Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
            String var10001 = stack.getOrCreateTag().getString("LinkedDrone");
            Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
            DroneEntity entity = EntityFindUtil.findDrone(var10000, var10001);
            if (entity != null) {
               boolean lookAtEntity = false;
               double distance = $this$render.getPlayer().position().subtract(entity.position()).horizontalDistance();
               BlockHitResult result = entity.level()
                  .clip(
                     new ClipContext(
                        $this$render.getCameraPos(),
                        $this$render.getCameraPos().add(entity.getViewVector(1.0F).scale(512.0)),
                        Block.OUTLINE,
                        Fluid.NONE,
                        entity
                     )
                  );
               Vec3 hitPos = result.getLocation();
               double blockRange = $this$render.getCameraPos().distanceTo(hitPos);
               double entityRange = 0.0;
               Entity lookingEntity = TraceTool.droneFindLookingEntity(entity, $this$render.getCameraPos(), 512.0, $this$render.getPartialTick());
               if (lookingEntity != null) {
                  lookAtEntity = true;
                  entityRange = entity.distanceTo(lookingEntity);
               }

               int color = -1;
               if (distance > this.getMaxDistance() - 48) {
                  $this$render.getGuiGraphics()
                     .drawString(
                        $this$render.getMc().font,
                        (Component)Component.translatable("tips.superbwarfare.drone.warning"),
                        $this$render.getScreenWidth() / 2 - 18,
                        $this$render.getScreenHeight() / 2 - 47,
                        -65536,
                        false
                     );
                  color = -65536;
               }

               GuiGraphics var48 = $this$render.getGuiGraphics();
               Font var55 = $this$render.getMc().font;
               MutableComponent var10002 = Component.translatable("tips.superbwarfare.drone.distance");
               Intrinsics.checkNotNullExpressionValue(var10002, "translatable(...)");
               MutableComponent var10003 = Component.literal(FormatTool.format1D(distance, "m"));
               Intrinsics.checkNotNullExpressionValue(var10003, "literal(...)");
               var48.drawString(
                  var55,
                  (Component)MinecraftUtil.plus(var10002, (Component)var10003),
                  $this$render.getScreenWidth() / 2 + 10,
                  $this$render.getScreenHeight() / 2 + 33,
                  color,
                  false
               );
               GuiGraphics var49 = $this$render.getGuiGraphics();
               Font var56 = $this$render.getMc().font;
               var10002 = Component.translatable("tips.superbwarfare.drone.health");
               Intrinsics.checkNotNullExpressionValue(var10002, "translatable(...)");
               var10003 = Component.literal(
                  FormatTool.format1D$default(entity.getHealth(), null, 2, null) + " / " + FormatTool.format1D$default(entity.getMaxHealth(), null, 2, null)
               );
               Intrinsics.checkNotNullExpressionValue(var10003, "literal(...)");
               var49.drawString(
                  var56,
                  (Component)MinecraftUtil.plus(var10002, (Component)var10003),
                  $this$render.getScreenWidth() / 2 - 77,
                  $this$render.getScreenHeight() / 2 + 33,
                  -1,
                  false
               );
               if (!(Boolean)entity.getEntityData().get(DroneEntity.IS_KAMIKAZE)) {
                  GuiGraphics var50 = $this$render.getGuiGraphics();
                  Font var57 = $this$render.getMc().font;
                  var10002 = Component.translatable("tips.superbwarfare.drone.ammo");
                  Intrinsics.checkNotNullExpressionValue(var10002, "translatable(...)");
                  var10003 = Component.literal(entity.getAmmo() + " / " + entity.getEntityData().get(DroneEntity.MAX_AMMO));
                  Intrinsics.checkNotNullExpressionValue(var10003, "literal(...)");
                  var50.drawString(
                     var57,
                     (Component)MinecraftUtil.plus(var10002, (Component)var10003),
                     $this$render.getScreenWidth() / 2 + 12,
                     $this$render.getScreenHeight() / 2 - 37,
                     -1,
                     false
                  );
               } else {
                  $this$render.getGuiGraphics()
                     .drawString(
                        $this$render.getMc().font,
                        (Component)Component.translatable("tips.superbwarfare.drone.kamikaze"),
                        $this$render.getScreenWidth() / 2 + 12,
                        $this$render.getScreenHeight() / 2 - 37,
                        -65536,
                        false
                     );
               }

               if (lookAtEntity) {
                  GuiGraphics var51 = $this$render.getGuiGraphics();
                  Font var58 = $this$render.getMc().font;
                  var10002 = Component.translatable("tips.superbwarfare.drone.range");
                  String var64 = FormatTool.format1D(entityRange, "m ");
                  Intrinsics.checkNotNull(lookingEntity);
                  var51.drawString(
                     var58,
                     (Component)var10002.append((Component)Component.literal(var64 + lookingEntity.getDisplayName().getString())),
                     $this$render.getScreenWidth() / 2 + 12,
                     $this$render.getScreenHeight() / 2 - 28,
                     color,
                     false
                  );
               } else if (blockRange > 500.0) {
                  $this$render.getGuiGraphics()
                     .drawString(
                        $this$render.getMc().font,
                        (Component)Component.translatable("tips.superbwarfare.drone.range").append((Component)Component.literal("---m")),
                        $this$render.getScreenWidth() / 2 + 12,
                        $this$render.getScreenHeight() / 2 - 28,
                        color,
                        false
                     );
               } else {
                  $this$render.getGuiGraphics()
                     .drawString(
                        $this$render.getMc().font,
                        (Component)Component.translatable("tips.superbwarfare.drone.range")
                           .append((Component)Component.literal(FormatTool.format1D(blockRange, "m"))),
                        $this$render.getScreenWidth() / 2 + 12,
                        $this$render.getScreenHeight() / 2 - 28,
                        color,
                        false
                     );
               }

               for (Entity e : SeekTool.seekLivingEntities(entity, 256.0, 30.0)) {
                  Vec3 pos = new Vec3(
                     Mth.lerp($this$render.getPartialTick(), e.xo, e.getX()),
                     Mth.lerp($this$render.getPartialTick(), e.yo + e.getEyeHeight(), e.getEyeY()),
                     Mth.lerp($this$render.getPartialTick(), e.zo, e.getZ())
                  );
                  Vec3 point = VectorToolKt.worldToScreen(pos);
                  poseStack.pushPose();
                  float x = (float)point.x;
                  float y = (float)point.y;
                  RenderHelper.blit(poseStack, FRAME, x - 12, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                  poseStack.popPose();
               }
            }

            ItemStack offStack = $this$render.getPlayer().getOffhandItem();
            Intrinsics.checkNotNull(offStack);
            RegistryObject[] var28 = new RegistryObject[]{ModItems.FIRING_PARAMETERS, ModItems.ARTILLERY_INDICATOR};
            if (MinecraftUtil.is(offStack, var28)) {
               FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(offStack);
               BlockPos blockPos = parameters.pos();
               double targetX = blockPos.getX();
               double targetY = blockPos.getY();
               double targetZ = blockPos.getZ();
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.setShader(DroneHudOverlay::render$lambda$1);
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               Vec3 pos = new Vec3(targetX, targetY, targetZ);
               if (VectorToolKt.canSee(pos)) {
                  Vec3 point = VectorToolKt.worldToScreen(pos);
                  float x = (float)point.x;
                  float y = (float)point.y;
                  RenderHelper.preciseBlit(
                     $this$render.getGuiGraphics(),
                     INDICATOR,
                     Mth.clamp(x - 6, 0.0F, $this$render.getScreenWidth() - 12),
                     Mth.clamp(y - 6, 0.0F, $this$render.getScreenHeight() - 12),
                     0.0F,
                     0.0F,
                     12.0F,
                     12.0F,
                     12.0F,
                     12.0F
                  );
               }

               if (offStack.is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                  ListTag tags = offStack.getOrCreateTag().getList("Cannons", 10);
                  int m = 0;

                  for (int var42 = ((Collection)tags).size(); m < var42; m++) {
                     CompoundTag tag = tags.getCompound(m);
                     var10000 = $this$render.getPlayer().level();
                     Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
                     Entity e = EntityFindUtil.findEntity(var10000, tag.getString("UUID"));
                     if (e != null) {
                        Vec3 var53 = e.position();
                        Intrinsics.checkNotNullExpressionValue(var53, "position(...)");
                        if (VectorToolKt.canSee(var53)) {
                           Vec3 posF = VectorTool.lerpGetEntityBoundingBoxCenter(e, $this$render.getPartialTick());
                           Vec3 pointF = VectorToolKt.worldToScreen(posF);
                           float xf = (float)pointF.x;
                           float yf = (float)pointF.y;
                           RenderHelper.preciseBlit(
                              $this$render.getGuiGraphics(),
                              IFFOverlay.INSTANCE.getFRIENDLY_ARTILLERY(),
                              Mth.clamp(xf - 6, 0.0F, $this$render.getScreenWidth() - 12),
                              Mth.clamp(yf - 6, 0.0F, $this$render.getScreenHeight() - 12),
                              0.0F,
                              0.0F,
                              12.0F,
                              12.0F,
                              12.0F,
                              12.0F
                           );
                        }
                     }
                  }
               }
            }
         } else {
            Vec3 var54 = $this$render.getPlayer().position();
            Intrinsics.checkNotNullExpressionValue(var54, "position(...)");
            if (VectorToolKt.canSee(var54)) {
               Entity team = (Entity)$this$render.getPlayer();
               if ($this$render.getPlayer().getVehicle() != null) {
                  team = $this$render.getPlayer().getVehicle();
               }

               Intrinsics.checkNotNull(team);
               Vec3 posx = VectorTool.lerpGetEntityBoundingBoxCenter(team, $this$render.getPartialTick());
               Vec3 point = VectorToolKt.worldToScreen(posx);
               float xf = (float)point.x;
               float yf = (float)point.y;
               RenderHelper.preciseBlit(
                  $this$render.getGuiGraphics(),
                  IFFOverlay.INSTANCE.getFRIENDLY_INDICATOR(),
                  Mth.clamp(xf - 6, 0.0F, $this$render.getScreenWidth() - 12),
                  Mth.clamp(yf - 6, 0.0F, $this$render.getScreenHeight() - 12),
                  0.0F,
                  0.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  12.0F
               );
            }
         }
      }

      RenderSystem.depthMask(true);
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      poseStack.popPose();
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

   private static final ShaderInstance render$lambda$1() {
      return GameRenderer.getPositionTexShader();
   }
}
