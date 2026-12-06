package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
public final class IFFOverlay extends CommonOverlay {
   @NotNull
   public static final IFFOverlay INSTANCE = new IFFOverlay();
   @NotNull
   private static final ResourceLocation FRIENDLY_INDICATOR = Mod.Companion.loc("textures/overlay/teammate/friendly_indicator.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_AIRCRAFT = Mod.Companion.loc("textures/overlay/teammate/friendly_aircraft.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_TANK = Mod.Companion.loc("textures/overlay/teammate/friendly_tank.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_APC = Mod.Companion.loc("textures/overlay/teammate/friendly_apc.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_AA = Mod.Companion.loc("textures/overlay/teammate/friendly_aa.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_CAR = Mod.Companion.loc("textures/overlay/teammate/friendly_car.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_ARTILLERY = Mod.Companion.loc("textures/overlay/teammate/friendly_artillery.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_BOAT = Mod.Companion.loc("textures/overlay/teammate/friendly_boat.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_DEFENSE = Mod.Companion.loc("textures/overlay/teammate/friendly_defense.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_DRONE = Mod.Companion.loc("textures/overlay/teammate/friendly_drone.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_HELICOPTER = Mod.Companion.loc("textures/overlay/teammate/friendly_helicopter.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_MINE = Mod.Companion.loc("textures/overlay/teammate/friendly_mine.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_MISSILE = Mod.Companion.loc("textures/overlay/teammate/friendly_missile.png");
   @NotNull
   private static final ResourceLocation FRIENDLY_MAID = Mod.Companion.loc("textures/overlay/teammate/friendly_maid.png");

   private IFFOverlay() {
      super("iff");
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_INDICATOR() {
      return FRIENDLY_INDICATOR;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_AIRCRAFT() {
      return FRIENDLY_AIRCRAFT;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_TANK() {
      return FRIENDLY_TANK;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_APC() {
      return FRIENDLY_APC;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_AA() {
      return FRIENDLY_AA;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_CAR() {
      return FRIENDLY_CAR;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_ARTILLERY() {
      return FRIENDLY_ARTILLERY;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_BOAT() {
      return FRIENDLY_BOAT;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_DEFENSE() {
      return FRIENDLY_DEFENSE;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_DRONE() {
      return FRIENDLY_DRONE;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_HELICOPTER() {
      return FRIENDLY_HELICOPTER;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_MINE() {
      return FRIENDLY_MINE;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_MISSILE() {
      return FRIENDLY_MISSILE;
   }

   @NotNull
   public final ResourceLocation getFRIENDLY_MAID() {
      return FRIENDLY_MAID;
   }

   @SubscribeEvent
   public static void __sub_onIFFClientTick_1(@NotNull ClientTickEvent event) {
      INSTANCE.onIFFClientTick(event);
   }

   public final void onIFFClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase != Phase.START) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            ClientLevel var4 = MinecraftUtil.getClientLevel();
            if (var4 != null) {
               ClientLevel level = var4;
               CuriosApi.getCuriosInventory((LivingEntity)player).ifPresent(_a0 -> IFFOverlay.onIFFClientTick$lambda$3(player, level, (ICuriosItemHandler)_a0));
            }
         }
      }
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && (Boolean)DisplayConfig.IFF_HUD.get();
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      Level level = $this$render.getPlayer().level();
      PoseStack poseStack = $this$render.getGuiGraphics().pose();
      poseStack.pushPose();
      CuriosApi.getCuriosInventory((LivingEntity)$this$render.getPlayer()).ifPresent(_a0 -> IFFOverlay.render$lambda$10(level, $this$render, poseStack, (ICuriosItemHandler)_a0));
      poseStack.popPose();
   }

   private final ResourceLocation getResourceLocation(Entity entity) {
      ResourceLocation var10000;
      if (entity instanceof Boat) {
         var10000 = FRIENDLY_BOAT;
      } else if (entity instanceof VehicleEntity) {
         VehicleType var2 = ((VehicleEntity)entity).getVehicleType();
         switch (var2 == null ? -1 : IFFOverlay.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)var2).ordinal()]) {
            case 1:
               var10000 = FRIENDLY_AIRCRAFT;
               break;
            case 2:
               var10000 = FRIENDLY_HELICOPTER;
               break;
            case 3:
               var10000 = FRIENDLY_APC;
               break;
            case 4:
               var10000 = FRIENDLY_CAR;
               break;
            case 5:
               var10000 = FRIENDLY_AA;
               break;
            case 6:
               var10000 = FRIENDLY_TANK;
               break;
            case 7:
               var10000 = FRIENDLY_ARTILLERY;
               break;
            case 8:
               var10000 = FRIENDLY_DRONE;
               break;
            case 9:
               var10000 = FRIENDLY_BOAT;
               break;
            case 10:
               var10000 = FRIENDLY_DEFENSE;
               break;
            default:
               var10000 = FRIENDLY_INDICATOR;
         }
      } else {
         var10000 = entity.getType().is(ModTags.EntityTypes.MINE)
            ? FRIENDLY_MINE
            : (
               entity instanceof MissileProjectile
                  ? FRIENDLY_MISSILE
                  : (Intrinsics.areEqual(entity.getType().getDescriptionId(), "entity.touhou_little_maid.maid") ? FRIENDLY_MAID : FRIENDLY_INDICATOR)
            );
      }

      return var10000;
   }

   public final boolean checkNoClip(@NotNull Player player, @NotNull Entity teammate, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(teammate, "teammate");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Vec3 vec = pos.vectorTo(teammate.position());
      Vec3 toPos = vec.lengthSqr() > 262144.0 ? pos.add(pos.vectorTo(teammate.position()).normalize().scale(512.0)) : teammate.position();
      return player.level().clip(new ClipContext(pos, toPos, Block.VISUAL, Fluid.ANY, null)).getType() != Type.BLOCK;
   }

   public final boolean checkNoClip(@NotNull Player player, @NotNull Vec3 targetPos, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(targetPos, "targetPos");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Vec3 vec = pos.vectorTo(targetPos);
      Vec3 toPos = vec.lengthSqr() > 262144.0 ? pos.add(pos.vectorTo(targetPos).normalize().scale(512.0)) : targetPos;
      return player.level().clip(new ClipContext(pos, toPos, Block.VISUAL, Fluid.ANY, null)).getType() != Type.BLOCK;
   }

   public final double calculateAngle(@NotNull Entity entityA, @NotNull Camera camera) {
      Intrinsics.checkNotNullParameter(entityA, "entityA");
      Intrinsics.checkNotNullParameter(camera, "camera");
      Vec3 v1 = camera.getPosition().vectorTo(entityA.position());
      Vec3 v2 = new Vec3(camera.getLookVector());
      Intrinsics.checkNotNull(v1);
      return VectorToolKt.angleTo(v1, v2);
   }

   private static final EntitySyncMessage.SyncedEntity onIFFClientTick$lambda$3$lambda$1$lambda$0(Entity it) {
      int var10002 = it.getId();
      ResourceLocation var10003 = ForgeRegistries.ENTITY_TYPES.getKey(it.getType());
      Intrinsics.checkNotNull(var10003);
      Vec3 var10004 = it.position();
      Intrinsics.checkNotNullExpressionValue(var10004, "position(...)");
      Vec3 var10005 = it.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10005, "getDeltaMovement(...)");
      CompoundTag var10006 = it.serializeNBT();
      Intrinsics.checkNotNullExpressionValue(var10006, "serializeNBT(...)");
      return new EntitySyncMessage.SyncedEntity(var10002, var10003, var10004, var10005, (Tag)var10006);
   }

   private static final Unit onIFFClientTick$lambda$3$lambda$1(LocalPlayer $player, ClientLevel $level, SlotResult var2) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      List var10000 = new SeekTool.Builder((Entity)$player).friendly().notPlayer().build();
      Intrinsics.checkNotNullExpressionValue(var10000, "build(...)");
      List clientEntities = SequencesKt.toList(SequencesKt.map(CollectionsKt.asSequence(var10000), IFFOverlay::onIFFClientTick$lambda$3$lambda$1$lambda$0));
      ClientSyncedEntityHandler var4 = ClientSyncedEntityHandler.INSTANCE;
      ResourceLocation var10001 = $level.dimension().location();
      Intrinsics.checkNotNullExpressionValue(var10001, "location(...)");
      var4.sync(var10001, clientEntities, true);
      return Unit.INSTANCE;
   }

   private static final void onIFFClientTick$lambda$3$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit onIFFClientTick$lambda$3(LocalPlayer $player, ClientLevel $level, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.IFF.get()).ifPresent(_a0 -> IFFOverlay.onIFFClientTick$lambda$3$lambda$1($player, $level, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void onIFFClientTick$lambda$4(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final ShaderInstance render$lambda$10$lambda$8$lambda$5() {
      return GameRenderer.getPositionTexShader();
   }

   private static final ShaderInstance render$lambda$10$lambda$8$lambda$6() {
      return GameRenderer.getPositionTexShader();
   }

   private static final ShaderInstance render$lambda$10$lambda$8$lambda$7() {
      return GameRenderer.getPositionTexShader();
   }

   private static final Unit render$lambda$10$lambda$8(Level $level, RenderContext $this_render, PoseStack $poseStack, SlotResult var3) {
      Intrinsics.checkNotNullParameter($this_render, "$this_render");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      Intrinsics.checkNotNull($level);

      for (Entity entity : ClientSyncedEntityHandler.getSyncedEntities($level)) {
         Entity var10000 = $level.getEntity(entity.getId());
         if (var10000 == null) {
            var10000 = entity;
         }

         Entity e = var10000;
         if (e != $this_render.getPlayer()) {
            Vec3 var37 = e.position();
            Intrinsics.checkNotNullExpressionValue(var37, "position(...)");
            if (VectorToolKt.canSee(var37) && e != $this_render.getPlayer().getVehicle()) {
               var10000 = e.getVehicle();
               if (var10000 == null) {
                  var10000 = e;
               }

               Entity teammate = var10000;
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.setShader(IFFOverlay::render$lambda$10$lambda$8$lambda$5);
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               if (INSTANCE.checkNoClip((Player)$this_render.getPlayer(), teammate, $this_render.getCameraPos())) {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               } else {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.4F);
               }

               Vec3 pos = VectorTool.lerpGetEntityBoundingBoxCenter(teammate, $this_render.getPartialTick());
               Vec3 point = VectorToolKt.worldToScreen(pos);
               float xf = (float)point.x;
               float yf = (float)point.y;
               ResourceLocation icon = INSTANCE.getResourceLocation(teammate);
               RenderHelper.blit(
                  $this_render.getGuiGraphics().pose(),
                  icon,
                  RangesKt.coerceIn(xf - 6, 0.0F, $this_render.getScreenWidth() - 12),
                  RangesKt.coerceIn(yf - 6, 0.0F, $this_render.getScreenHeight() - 12),
                  0.0F,
                  0.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  8388525
               );
               if (new Vec2(xf, yf).distanceToSqr(new Vec2($this_render.getScreenWidth() / 2.0F, $this_render.getScreenHeight() / 2.0F)) < 12.0F) {
                  $poseStack.pushPose();
                  $poseStack.translate(xf, yf, 0.0F);
                  $poseStack.scale(0.75F, 0.75F, 1.0F);
                  String str = e.getDisplayName().getString()
                     + " ["
                     + FormatTool.format1D(pos.distanceTo($this_render.getCameraPos()))
                     + "m]";
                  $this_render.getGuiGraphics().drawString($this_render.getMc().font, str, -$this_render.getMc().font.width(str) / 2, 10, 8388525, false);
                  $poseStack.popPose();
               }

               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }

      for (ClientSyncedEntityHandler.ClientSyncedPlayer otherPlayers : ClientSyncedEntityHandler.getSyncedPlayerInfo($level)) {
         if (!Intrinsics.areEqual(otherPlayers.getUuid(), $this_render.getPlayer().getUUID())) {
            String var10001 = otherPlayers.getUuid().toString();
            Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
            Player localPlayer = EntityFindUtil.findPlayer($level, var10001);
            Vec3 pos = otherPlayers.getPos();
            if (localPlayer != null) {
               pos = VectorTool.lerpGetEntityBoundingBoxCenter((Entity)localPlayer, $this_render.getPartialTick());
            }

            if (VectorToolKt.canSee(pos)) {
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.setShader(IFFOverlay::render$lambda$10$lambda$8$lambda$6);
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               if (INSTANCE.checkNoClip((Player)$this_render.getPlayer(), pos, $this_render.getCameraPos())) {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               } else {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.4F);
               }

               if (localPlayer != null && localPlayer.getVehicle() != null) {
                  Entity var39 = localPlayer.getVehicle();
                  Intrinsics.checkNotNull(var39);
                  pos = VectorTool.lerpGetEntityBoundingBoxCenter(var39, $this_render.getPartialTick());
               }

               Vec3 point = VectorToolKt.worldToScreen(pos);
               float xf = (float)point.x;
               float yf = (float)point.y;
               int height = 10;
               if (!otherPlayers.getOnVehicle()) {
                  RenderHelper.blit(
                     $this_render.getGuiGraphics().pose(),
                     FRIENDLY_INDICATOR,
                     RangesKt.coerceIn(xf - 6, 0.0F, $this_render.getScreenWidth() - 12),
                     RangesKt.coerceIn(yf - 6, 0.0F, $this_render.getScreenHeight() - 12),
                     0.0F,
                     0.0F,
                     12.0F,
                     12.0F,
                     12.0F,
                     12.0F,
                     8388525
                  );
               } else {
                  height = 20;
               }

               if (new Vec2(xf, yf).distanceToSqr(new Vec2($this_render.getScreenWidth() / 2.0F, $this_render.getScreenHeight() / 2.0F)) < 12.0F) {
                  $poseStack.pushPose();
                  $poseStack.translate(xf, yf, 0.0F);
                  $poseStack.scale(0.75F, 0.75F, 1.0F);
                  String str = otherPlayers.isDriver()
                     ? otherPlayers.getName()
                     : (
                        otherPlayers.getOnVehicle()
                           ? ""
                           : otherPlayers.getName() + " [" + FormatTool.format1D(pos.distanceTo($this_render.getCameraPos())) + "m]"
                     );
                  $this_render.getGuiGraphics().drawString($this_render.getMc().font, str, -$this_render.getMc().font.width(str) / 2, height, 8388525, false);
                  $poseStack.popPose();
               }

               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }

      Level var40 = $this_render.getPlayer().level();
      Intrinsics.checkNotNullExpressionValue(var40, "level(...)");

      for (Entity entity : ClientSyncedEntityHandler.getSyncedHostileEntities(var40)) {
         Entity var41 = $level.getEntity(entity.getId());
         if (var41 == null) {
            var41 = entity;
         }

         Entity e = var41;
         if (e != $this_render.getPlayer()) {
            Vec3 var42 = e.position();
            Intrinsics.checkNotNullExpressionValue(var42, "position(...)");
            if (VectorToolKt.canSee(var42) && e != $this_render.getPlayer().getVehicle()) {
               Entity var43 = e.getVehicle();
               if (var43 == null) {
                  var43 = e;
               }

               Entity enemy = var43;
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.setShader(IFFOverlay::render$lambda$10$lambda$8$lambda$7);
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               if (INSTANCE.checkNoClip((Player)$this_render.getPlayer(), enemy, $this_render.getCameraPos())) {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               } else {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.4F);
               }

               Vec3 posx = VectorTool.lerpGetEntityBoundingBoxCenter(enemy, $this_render.getPartialTick());
               Vec3 pointx = VectorToolKt.worldToScreen(posx);
               float xfx = (float)pointx.x;
               float yfx = (float)pointx.y;
               ResourceLocation icon = INSTANCE.getResourceLocation(enemy);
               int color = 16760191;
               if (e instanceof VehicleEntity
                  && (
                     ((VehicleEntity)e).getFirstPassenger() == null && ((VehicleEntity)e).getTeam() == null
                        || e instanceof OwnableEntity && ((OwnableEntity)e).getOwner() == null
                  )) {
                  color = -1;
               }

               RenderHelper.blit(
                  $this_render.getGuiGraphics().pose(),
                  icon,
                  RangesKt.coerceIn(xfx - 6, 0.0F, $this_render.getScreenWidth() - 12),
                  RangesKt.coerceIn(yfx - 6, 0.0F, $this_render.getScreenHeight() - 12),
                  0.0F,
                  0.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  color
               );
               if (new Vec2(xfx, yfx).distanceToSqr(new Vec2($this_render.getScreenWidth() / 2.0F, $this_render.getScreenHeight() / 2.0F)) < 12.0F) {
                  $poseStack.pushPose();
                  $poseStack.translate(xfx, yfx, 0.0F);
                  $poseStack.scale(0.75F, 0.75F, 1.0F);
                  String str = e.getDisplayName().getString()
                     + " ["
                     + FormatTool.format1D(posx.distanceTo($this_render.getCameraPos()))
                     + "m]";
                  $this_render.getGuiGraphics().drawString($this_render.getMc().font, str, -$this_render.getMc().font.width(str) / 2, 10, color, false);
                  $poseStack.popPose();
               }

               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }

      return Unit.INSTANCE;
   }

   private static final void render$lambda$10$lambda$9(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit render$lambda$10(Level $level, RenderContext $this_render, PoseStack $poseStack, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($this_render, "$this_render");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.IFF.get()).ifPresent(_a0 -> IFFOverlay.render$lambda$10$lambda$8($level, $this_render, $poseStack, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void render$lambda$11(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleType.values().length];

         try {
            var0[VehicleType.AIRPLANE.ordinal()] = 1;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[VehicleType.HELICOPTER.ordinal()] = 2;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[VehicleType.APC.ordinal()] = 3;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[VehicleType.CAR.ordinal()] = 4;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[VehicleType.AA.ordinal()] = 5;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[VehicleType.TANK.ordinal()] = 6;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleType.ARTILLERY.ordinal()] = 7;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleType.DRONE.ordinal()] = 8;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleType.BOAT.ordinal()] = 9;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleType.DEFENSE.ordinal()] = 10;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
