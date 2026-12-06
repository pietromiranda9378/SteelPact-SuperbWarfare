package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.entity.vehicle.Type63Entity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.TrajectoryCalculator;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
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
public final class Type63InfoOverlay extends CommonOverlay {
   @NotNull
   public static final Type63InfoOverlay INSTANCE = new Type63InfoOverlay();
   @NotNull
   private static final Lazy AP$delegate = LazyKt.lazy(Type63InfoOverlay::AP_delegate$lambda$0);
   @NotNull
   private static final Lazy HE$delegate = LazyKt.lazy(Type63InfoOverlay::HE_delegate$lambda$1);
   @NotNull
   private static final Lazy CM$delegate = LazyKt.lazy(Type63InfoOverlay::CM_delegate$lambda$2);
   @Nullable
   private static Type63Entity lookingEntity;

   private Type63InfoOverlay() {
      super("type_63_info");
   }

   private final ItemStack getAP() {
      Lazy var1 = AP$delegate;
      return (ItemStack)var1.getValue();
   }

   private final ItemStack getHE() {
      Lazy var1 = HE$delegate;
      return (ItemStack)var1.getValue();
   }

   private final ItemStack getCM() {
      Lazy var1 = CM$delegate;
      return (ItemStack)var1.getValue();
   }

   @SubscribeEvent
   public static void __sub_tracingEntity_1(@NotNull ClientTickEvent event) {
      INSTANCE.tracingEntity(event);
   }

   public final void tracingEntity(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase != Phase.START) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            Entity entity = TraceTool.findLookingEntity((Entity)player, player.getEntityReach());
            lookingEntity = entity instanceof Type63Entity ? (Type63Entity)entity : null;
         }
      }
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      if (Type63InfoOverlay.lookingEntity != null) {
         Type63Entity lookingEntity = Type63InfoOverlay.lookingEntity;
         PoseStack poseStack = $this$render.getGuiGraphics().pose();
         $this$render.getGuiGraphics()
            .drawString(
               Minecraft.getInstance().font,
               (Component)Component.translatable("tips.superbwarfare.mortar.pitch")
                  .append(
                     (Component)Component.literal(FormatTool.format2D(((Number)lookingEntity.getEntityData().get(Type63Entity.SHOOT_PITCH)).floatValue(), "°"))
                  ),
               $this$render.getScreenWidth() / 2 - 130,
               $this$render.getScreenHeight() / 2 - 26,
               -1,
               false
            );
         $this$render.getGuiGraphics()
            .drawString(
               Minecraft.getInstance().font,
               (Component)Component.translatable("tips.superbwarfare.mortar.yaw")
                  .append(
                     (Component)Component.literal(FormatTool.format2D(((Number)lookingEntity.getEntityData().get(Type63Entity.SHOOT_YAW)).floatValue(), "°"))
                  ),
               $this$render.getScreenWidth() / 2 - 130,
               $this$render.getScreenHeight() / 2 - 16,
               -1,
               false
            );
         $this$render.getGuiGraphics()
            .drawString(
               Minecraft.getInstance().font,
               (Component)Component.translatable("tips.superbwarfare.mortar.range")
                  .append(
                     (Component)Component.literal(
                        FormatTool.format1D(
                           Math.max(
                              (int)RangeTool.getRange(
                                 ((Number)lookingEntity.getEntityData().get(Type63Entity.SHOOT_PITCH)).floatValue(),
                                 lookingEntity.getProjectileVelocity("Main"),
                                 lookingEntity.getProjectileGravity("Main")
                              ),
                              0
                           ),
                           "m"
                        )
                     )
                  ),
               $this$render.getScreenWidth() / 2 - 130,
               $this$render.getScreenHeight() / 2 - 6,
               -1,
               false
            );
         List items = (List)lookingEntity.getEntityData().get(Type63Entity.LOADED_AMMO);
         int i = 0;

         for (int parameters = lookingEntity.barrel.length; i < parameters; i++) {
            if (OBB.Companion.getLookingObb((Player)$this$render.getPlayer(), $this$render.getPlayer().getEntityReach()) == lookingEntity.barrel[i]) {
               Object var10000 = items.get(i);
               Intrinsics.checkNotNull(var10000);
               int type = ((Number)var10000).intValue();
               ItemStack stack = switch (type) {
                  case 0 -> this.getAP();
                  case 1 -> this.getHE();
                  case 2 -> this.getCM();
                  default -> ItemStack.EMPTY;
               };
               Vec3 pos = OBB.Companion.vector3dToVec3(lookingEntity.barrel[i].center);
               Vec3 point = VectorToolKt.worldToScreen(pos);
               poseStack.pushPose();
               float x = (float)point.x;
               float y = (float)point.y;
               Component component = stack.getHoverName();
               if (stack.isEmpty()) {
                  component = (Component)Component.translatable("tips.superbwarfare.barrel_empty");
                  int width = Minecraft.getInstance().font.width((FormattedText)component);
                  poseStack.translate(x - width / 2.0F, y, 0.0F);
                  $this$render.getGuiGraphics().drawString(Minecraft.getInstance().font, component, 0, 0, -1, false);
               } else {
                  int width = Minecraft.getInstance().font.width((FormattedText)component) + 20;
                  poseStack.pushPose();
                  poseStack.translate(x - width / 2.0F, y, 0.0F);
                  $this$render.getGuiGraphics().renderFakeItem(stack, 0, 0);
                  poseStack.translate(20.0F, 4.0F, 0.0F);
                  $this$render.getGuiGraphics().drawString(Minecraft.getInstance().font, component, 0, 0, -1, false);
               }

               poseStack.popPose();
            }
         }

         ItemStack stack = $this$render.getPlayer().getOffhandItem();
         if ($this$render.getPlayer().getMainHandItem().getItem() instanceof FiringParametersItem) {
            stack = $this$render.getPlayer().getMainHandItem();
         }

         if (stack.getItem() instanceof FiringParametersItem) {
            Intrinsics.checkNotNull(stack);
            FiringParametersItem.Parameters parametersx = FiringParametersItemKt.getFiringParameters(stack);
            double targetX = parametersx.pos().getX();
            double targetY = parametersx.pos().getY() - 1;
            double targetZ = parametersx.pos().getZ();
            boolean isDepressed = parametersx.isDepressed();
            Vec3 targetPos = new Vec3(targetX, targetY, targetZ);
            Vec3 var36 = lookingEntity.getShootPos($this$render.getPartialTick());
            Intrinsics.checkNotNullExpressionValue(var36, "getShootPos(...)");
            Vec3 launchVector = TrajectoryCalculator.calculateLaunchVector(
               var36, targetPos, lookingEntity.getProjectileVelocity("Main"), lookingEntity.getProjectileGravity("Main"), isDepressed
            );
            Vec3 vec3 = Anchor.EYES.apply(lookingEntity);
            double d0 = (targetPos.x - vec3.x) * 0.2;
            double d2 = (targetPos.z - vec3.z) * 0.2;
            double targetYaw = Mth.wrapDegrees((float)(Mth.atan2(d2, d0) * 180.0F / (float)Math.PI) - 90.0F);
            float angle = 0.0F;
            if (launchVector == null) {
               $this$render.getGuiGraphics()
                  .drawString(
                     Minecraft.getInstance().font,
                     (Component)Component.translatable("tips.superbwarfare.mortar.out_of_range").withStyle(ChatFormatting.RED),
                     $this$render.getScreenWidth() / 2 + 90,
                     $this$render.getScreenHeight() / 2 - 26,
                     -1,
                     false
                  );
               return;
            }

            angle = (float)VehicleVecUtils.getXRotFromVector(launchVector);
            $this$render.getGuiGraphics()
               .drawString(
                  Minecraft.getInstance().font,
                  (Component)Component.translatable("tips.superbwarfare.target.pitch").append((Component)Component.literal(FormatTool.format2D(angle, "°"))),
                  $this$render.getScreenWidth() / 2 + 90,
                  $this$render.getScreenHeight() / 2 - 26,
                  -1,
                  false
               );
            $this$render.getGuiGraphics()
               .drawString(
                  Minecraft.getInstance().font,
                  (Component)Component.translatable("tips.superbwarfare.target.yaw").append((Component)Component.literal(FormatTool.format2D(targetYaw, "°"))),
                  $this$render.getScreenWidth() / 2 + 90,
                  $this$render.getScreenHeight() / 2 - 16,
                  -1,
                  false
               );
            $this$render.getGuiGraphics()
               .drawString(
                  Minecraft.getInstance().font,
                  (Component)Component.translatable("tips.superbwarfare.mortar.target_pos")
                     .append(
                        (Component)Component.literal(
                           FormatTool.format0D(targetX)
                              + " "
                              + FormatTool.format0D(targetY)
                              + " "
                              + FormatTool.format0D(targetZ)
                        )
                     ),
                  $this$render.getScreenWidth() / 2 + 90,
                  $this$render.getScreenHeight() / 2 - 6,
                  -1,
                  false
               );
            if (angle < -5.0F || angle > 60.0F) {
               GuiGraphics var37 = $this$render.getGuiGraphics();
               Font var10001 = Minecraft.getInstance().font;
               Object[] var24 = new Object[]{lookingEntity.getDisplayName()};
               var37.drawString(
                  var10001,
                  (Component)Component.translatable("tips.superbwarfare.mortar.warn", var24).withStyle(ChatFormatting.RED),
                  $this$render.getScreenWidth() / 2 + 90,
                  $this$render.getScreenHeight() / 2 + 4,
                  -1,
                  false
               );
               if (angle > 60.0F && !isDepressed) {
                  $this$render.getGuiGraphics()
                     .drawString(
                        Minecraft.getInstance().font,
                        (Component)Component.translatable("tips.superbwarfare.ballistics.warn").withStyle(ChatFormatting.RED),
                        $this$render.getScreenWidth() / 2 + 90,
                        $this$render.getScreenHeight() / 2 + 14,
                        -1,
                        false
                     );
               }
            }
         }
      }
   }

   private static final ItemStack AP_delegate$lambda$0() {
      return new ItemStack((ItemLike)ModItems.MEDIUM_ROCKET_AP.get());
   }

   private static final ItemStack HE_delegate$lambda$1() {
      return new ItemStack((ItemLike)ModItems.MEDIUM_ROCKET_HE.get());
   }

   private static final ItemStack CM_delegate$lambda$2() {
      return new ItemStack((ItemLike)ModItems.MEDIUM_ROCKET_CM.get());
   }
}
