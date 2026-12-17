package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
public final class VehicleTeamOverlay extends CommonOverlay {
   @NotNull
   public static final VehicleTeamOverlay INSTANCE = new VehicleTeamOverlay();
   @Nullable
   private static VehicleTargetSnapshot targetSnapshot;
   @NotNull
   private static final OrderedProviderRegistry<ResourceLocation, VehicleTargetRenderer> targetRenderers = new OrderedProviderRegistry<>();

   private VehicleTeamOverlay() {
      super("vehicle_team");
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && (Boolean)DisplayConfig.VEHICLE_INFO.get();
   }

   @JvmStatic
   @Nullable
   public static final VehicleTargetSnapshot getTargetSnapshot() {
      return targetSnapshot;
   }

   @JvmStatic
   public static final void registerTargetRenderer(@NotNull ResourceLocation id, @NotNull VehicleTargetRenderer renderer) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(renderer, "renderer");
      targetRenderers.register(id, renderer);
   }

   @JvmStatic
   public static final boolean unregisterTargetRenderer(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return targetRenderers.unregister(id);
   }

   @SubscribeEvent
   public static void __sub_onVehicleTeamOverlayClientTick_1(@NotNull ClientTickEvent event) {
      INSTANCE.onVehicleTeamOverlayClientTick(event);
   }

   public final void onVehicleTeamOverlayClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase != Phase.START) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 == null) {
            VehicleTeamOverlay $this$onVehicleTeamOverlayClientTick_u24lambda_u240 = this;
            int $i$a$_run_VehicleTeamOverlay$onVehicleTeamOverlayClientTick$player$1 = 0;
            $this$onVehicleTeamOverlayClientTick_u24lambda_u240.clearTarget();
         } else {
            LocalPlayer player = var10000;
            Camera camera = MinecraftUtil.getMc().gameRenderer.getMainCamera();
            Object viewPos = null;
            viewPos = camera.getPosition();
            Object viewVec = null;
            viewVec = new Vec3(camera.getLookVector());
            Object traceSource = null;
            traceSource = VehicleTargetTraceSource.CAMERA;

            double lookingEntity;
            try {
               lookingEntity = ((Number)VehicleConfig.VEHICLE_INFO_DISPLAY_DISTANCE.get()).intValue();
            } catch (Exception var14) {
               lookingEntity = 196.0;
            }

            Object lookingEntityx = null;
            Object var21 = TraceTool.camerafFindLookingEntity((Player)player, (Vec3)viewPos, (Vec3)viewVec, lookingEntity);
            Entity decoy = player.getVehicle();
            VehicleEntity var24 = decoy instanceof VehicleEntity ? (VehicleEntity)decoy : null;
            if ((decoy instanceof VehicleEntity ? (VehicleEntity)decoy : null) != null) {
               VehicleEntity vehicle = var24;
               int $i$a$_let_VehicleTeamOverlay$onVehicleTeamOverlayClientTick$1 = 0;
               if (vehicle.hasWeapon(vehicle.getSeatIndex((Entity)player))) {
                  viewVec = vehicle.getShootDirectionForHud((Entity)player, 1.0F);
                  viewPos = vehicle.getShootPosForHud((Entity)player, 1.0F);
                  traceSource = VehicleTargetTraceSource.VEHICLE_WEAPON;
                  var21 = TraceTool.camerafFindLookingEntity((Player)player, (Vec3)viewPos, (Vec3)viewVec, lookingEntity);
               }
            }

            VehicleEntity target = var21 instanceof VehicleEntity ? (VehicleEntity)var21 : null;
            if (target != null) {
               decoy = TraceTool.findLookDecoy((Player)player, (Vec3)viewPos, (Vec3)viewVec, lookingEntity);
               if (decoy == null) {
                  double entityRange = player.distanceTo(target);
                  Intrinsics.checkNotNullExpressionValue(viewPos, "element");
                  targetSnapshot = new VehicleTargetSnapshot(target, entityRange, (Vec3)viewPos, (Vec3)viewVec, (VehicleTargetTraceSource)traceSource);
               } else {
                  this.clearTarget();
               }
            } else {
               this.clearTarget();
            }
         }
      }
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      if (targetSnapshot != null) {
         VehicleTargetSnapshot snapshot = targetSnapshot;
         if (!this.renderTargetWithProvider($this$render, snapshot)) {
            VehicleEntity lookingEntity = snapshot.getTarget();
            double entityRange = snapshot.getRange();
            ItemStack stack = $this$render.getPlayer().getMainHandItem();
            boolean usingDrone = stack.is((Item)ModItems.MONITOR.get())
               && stack.getOrCreateTag().getBoolean("Using")
               && stack.getOrCreateTag().getBoolean("Linked");
            PoseStack poseStack = $this$render.getGuiGraphics().pose();
            if (!usingDrone) {
               Vec3 pos = VectorTool.lerpGetEntityBoundingBoxCenter(lookingEntity, $this$render.getPartialTick())
                  .add(new Vec3(0.0, lookingEntity.getBbHeight() / 2 + 0.5, 0.0));
               Vec3 centerPos = VectorTool.lerpGetEntityBoundingBoxCenter(lookingEntity, $this$render.getPartialTick());
               Intrinsics.checkNotNull(pos);
               if (VectorToolKt.canSee(pos)) {
                  Vec3 point = VectorToolKt.worldToScreen(pos);
                  float x = (float)point.x;
                  float y = (float)point.y;
                  poseStack.pushPose();
                  poseStack.translate(x, y - 12, 0.0F);
                  float size = (float)(50 / ClientEventHandler.fov * 0.9F * RangesKt.coerceIn(Math.max((512 - entityRange) / 512, 0.1), 0.4, 1.0));
                  poseStack.scale(size, size, size);
                  Font font = $this$render.getGui().getMinecraft().font;
                  int color = -1;
                  if (lookingEntity instanceof DroneEntity) {
                     Level var10000 = lookingEntity.level();
                     Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
                     Object var10001 = lookingEntity.getEntityData().get(DroneEntity.CONTROLLER);
                     Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                     Player controller = EntityFindUtil.findPlayer(var10000, (String)var10001);
                     if (controller != null) {
                        color = controller.getTeamColor();
                        Team team = controller.getTeam();
                        if (team instanceof PlayerTeam) {
                           String info = ((DroneEntity)lookingEntity).getDisplayName().getString()
                              + " "
                              + controller.getDisplayName().getString()
                              + (controller.getTeam() == null ? "" : " <" + ((PlayerTeam)team).getDisplayName().getString() + ">");
                           $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                        } else {
                           String info = ((DroneEntity)lookingEntity).getDisplayName().getString() + " " + controller.getDisplayName().getString();
                           $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                        }
                     } else {
                        String info = ((DroneEntity)lookingEntity).getDisplayName().getString();
                        $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                     }
                  } else if (lookingEntity instanceof OwnableEntity) {
                     LivingEntity player1 = ((OwnableEntity)lookingEntity).getOwner();
                     if (player1 instanceof Player) {
                        color = ((Player)player1).getTeamColor();
                        Team team = ((Player)player1).getTeam();
                        if (team instanceof PlayerTeam) {
                           String info = lookingEntity.getDisplayName().getString()
                              + " "
                              + ((Player)player1).getDisplayName().getString()
                              + (((Player)player1).getTeam() == null ? "" : " <" + ((PlayerTeam)team).getDisplayName().getString() + ">");
                           $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                        } else {
                           String info = lookingEntity.getDisplayName().getString() + " " + ((Player)player1).getDisplayName().getString();
                           $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                        }
                     } else {
                        String info = lookingEntity.getDisplayName().getString();
                        $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                     }
                  } else {
                     Entity player1 = lookingEntity.getFirstPassenger();
                     if (lookingEntity.getMaxPassengers() > 0 && player1 instanceof Player) {
                        color = ((Player)player1).getTeamColor();
                        Team team = ((Player)player1).getTeam();
                        if (team instanceof PlayerTeam) {
                           String info = lookingEntity.getDisplayName().getString()
                              + " "
                              + ((Player)player1).getDisplayName().getString()
                              + (((Player)player1).getTeam() == null ? "" : " <" + ((PlayerTeam)team).getDisplayName().getString() + ">");
                           $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                        } else {
                           String info = lookingEntity.getDisplayName().getString() + " " + ((Player)player1).getDisplayName().getString();
                           $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                        }
                     } else {
                        String info = lookingEntity.getDisplayName().getString();
                        $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(info), -font.width(info) / 2, -13, color, false);
                     }
                  }

                  String range = FormatTool.format1D(entityRange, "M");
                  if (color == -1 && com.atsuishio.superbwarfare.compat.SteelPactFactionBridge.areFriendly($this$render.getGui().getMinecraft().player, lookingEntity)) {
                     color = 0x55FF55;
                  }
                  int argb = 0xFF000000 | color;
                  $this$render.getGuiGraphics().drawString(font, (Component)Component.literal(range), -font.width(range) / 2, 7, color, false);
                  RenderHelper.fill($this$render.getGuiGraphics(), RenderType.guiOverlay(), -40.5F, -2.0F, 40.5F, 2.0F, 0.0F, Integer.MIN_VALUE);
                  RenderHelper.fill($this$render.getGuiGraphics(), RenderType.guiOverlay(), -41.5F, -3.0F, -40.5F, 3.0F, 0.0F, argb);
                  RenderHelper.fill($this$render.getGuiGraphics(), RenderType.guiOverlay(), -40.5F, -3.0F, 40.5F, -2.0F, 0.0F, argb);
                  RenderHelper.fill($this$render.getGuiGraphics(), RenderType.guiOverlay(), -40.5F, 2.0F, 40.5F, 3.0F, 0.0F, argb);
                  RenderHelper.fill($this$render.getGuiGraphics(), RenderType.guiOverlay(), 40.5F, -3.0F, 41.5F, 3.0F, 0.0F, argb);
                  float health = lookingEntity.getHealth();
                  float maxHealth = lookingEntity.getMaxHealth();
                  RenderHelper.fill(
                     $this$render.getGuiGraphics(),
                     RenderType.guiOverlay(),
                     -40.0F,
                     -1.5F,
                     -40 + 80 * ((lookingEntity.isWreck() ? health + maxHealth : health) / maxHealth),
                     1.5F,
                     0.0F,
                     argb
                  );
                  poseStack.popPose();
               }

               if (lookingEntity instanceof AutoAimableEntity && VectorToolKt.canSee(centerPos) && $this$render.getPlayer().distanceTo(lookingEntity) < 4.0F) {
                  Vec3 point = VectorToolKt.worldToScreen(centerPos);
                  float x = (float)point.x;
                  float y = (float)point.y;
                  poseStack.pushPose();
                  poseStack.translate(x, y - 12, 0.0F);
                  Font font = Minecraft.getInstance().font;
                  LivingEntity owner = ((AutoAimableEntity)lookingEntity).getOwner();
                  if (owner != null) {
                     int color = owner.getTeamColor();
                     boolean active = ((AutoAimableEntity)lookingEntity).getActive();
                     String info = active ? "tips.superbwarfare.auto_aimable_entity.active" : "tips.superbwarfare.auto_aimable_entity.inactive";
                     MutableComponent var46 = Component.translatable(info);
                     Intrinsics.checkNotNullExpressionValue(var46, "translatable(...)");
                     Component component = (Component)var46;
                     $this$render.getGuiGraphics().drawString(font, component, -font.width((FormattedText)component) / 2, -5, color, false);
                     var46 = Component.literal("[" + owner.getDisplayName().getString() + "]");
                     Intrinsics.checkNotNullExpressionValue(var46, "literal(...)");
                     Component ownerInfo = (Component)var46;
                     $this$render.getGuiGraphics().drawString(font, ownerInfo, -font.width((FormattedText)ownerInfo) / 2, 5, color, false);
                  }

                  poseStack.popPose();
               }
            }
         }
      }
   }

   private final void clearTarget() {
      targetSnapshot = null;
   }

   private final boolean renderTargetWithProvider(RenderContext $this$renderTargetWithProvider, VehicleTargetSnapshot snapshot) {
      for (VehicleTargetRenderer renderer : targetRenderers.snapshot().values()) {
         if (renderer.render(
            snapshot,
            $this$renderTargetWithProvider.getGuiGraphics(),
            $this$renderTargetWithProvider.getPartialTick(),
            $this$renderTargetWithProvider.getScreenWidth(),
            $this$renderTargetWithProvider.getScreenHeight()
         )) {
            return true;
         }
      }

      return false;
   }
}
