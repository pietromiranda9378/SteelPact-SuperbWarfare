package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.screens.DogTagEditorScreen;
import com.atsuishio.superbwarfare.client.tooltip.ClientDogTagImageTooltip;
import com.atsuishio.superbwarfare.compat.tacz.TACZGunEventHandler;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.config.client.KillMessageConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.KillMessageHandler;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.curio.DogTagItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.DamageTypeTool;
import com.atsuishio.superbwarfare.tools.LivingKillRecord;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collection;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

@OnlyIn(Dist.CLIENT)
public final class KillMessageOverlay extends CommonOverlay {
   @NotNull
   public static final KillMessageOverlay INSTANCE = new KillMessageOverlay();
   @NotNull
   private static final ResourceLocation HEADSHOT = Mod.Companion.loc("textures/overlay/damage_types/headshot.png");
   @NotNull
   private static final ResourceLocation KNIFE = Mod.Companion.loc("textures/overlay/damage_types/knife.png");
   @NotNull
   private static final ResourceLocation EXPLOSION = Mod.Companion.loc("textures/overlay/damage_types/explosion.png");
   @NotNull
   private static final ResourceLocation CLAYMORE = Mod.Companion.loc("textures/overlay/damage_types/claymore.png");
   @NotNull
   private static final ResourceLocation GENERIC = Mod.Companion.loc("textures/overlay/damage_types/generic.png");
   @NotNull
   private static final ResourceLocation BEAST = Mod.Companion.loc("textures/overlay/damage_types/beast.png");
   @NotNull
   private static final ResourceLocation SHOCK = Mod.Companion.loc("textures/overlay/damage_types/shock.png");
   @NotNull
   private static final ResourceLocation BURN = Mod.Companion.loc("textures/overlay/damage_types/burn.png");
   @NotNull
   private static final ResourceLocation DRONE = Mod.Companion.loc("textures/overlay/damage_types/drone.png");
   @NotNull
   private static final ResourceLocation LASER = Mod.Companion.loc("textures/overlay/damage_types/laser.png");
   @NotNull
   private static final ResourceLocation VEHICLE = Mod.Companion.loc("textures/overlay/damage_types/vehicle_strike.png");

   private KillMessageOverlay() {
      super("kill_message");
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && (Boolean)KillMessageConfig.SHOW_KILL_MESSAGE.get() && !KillMessageHandler.INSTANCE.getQUEUE().isEmpty();
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      KillMessageConfig.KillMessagePosition pos = (KillMessageConfig.KillMessagePosition)KillMessageConfig.KILL_MESSAGE_POSITION.get();
      int posX = 0;
      float posY = 0.0F;
      boolean left = false;
      boolean bottom = false;
      switch (pos == null ? -1 : KillMessageOverlay.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)pos).ordinal()]) {
         case 1:
            posX = ((Number)KillMessageConfig.KILL_MESSAGE_MARGIN_X.get()).intValue();
            posY = ((Number)KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get()).intValue();
            left = true;
            break;
         case 2:
            int var22 = $this$render.getScreenWidth();
            Object var29 = KillMessageConfig.KILL_MESSAGE_MARGIN_X.get();
            Intrinsics.checkNotNullExpressionValue(var29, "get(...)");
            posX = var22 - ((Number)var29).intValue();
            posY = ((Number)KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get()).intValue();
            break;
         case 3:
            posX = ((Number)KillMessageConfig.KILL_MESSAGE_MARGIN_X.get()).intValue();
            int var21 = $this$render.getScreenHeight();
            Object var28 = KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get();
            Intrinsics.checkNotNullExpressionValue(var28, "get(...)");
            posY = var21 - ((Number)var28).intValue() - 10;
            left = true;
            bottom = true;
            break;
         case 4:
            int var10000 = $this$render.getScreenWidth();
            Object var10001 = KillMessageConfig.KILL_MESSAGE_MARGIN_X.get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            posX = var10000 - ((Number)var10001).intValue();
            var10000 = $this$render.getScreenHeight();
            var10001 = KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            posY = var10000 - ((Number)var10001).intValue() - 10;
            bottom = true;
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      Collection $this$toTypedArray$iv = KillMessageHandler.INSTANCE.getQUEUE();
      int $i$f$toTypedArray = 0;
      LivingKillRecord[] arr = ((java.util.Collection<LivingKillRecord>)$this$toTypedArray$iv).toArray(new LivingKillRecord[0]);
      LivingKillRecord var23 = arr[0];
      Intrinsics.checkNotNull(arr[0]);
      LivingKillRecord record = var23;
      if (record.getFreeze()) {
         $i$f$toTypedArray = 0;

         for (int r = arr.length; $i$f$toTypedArray < r; $i$f$toTypedArray++) {
            LivingKillRecord playerKillRecord = arr[$i$f$toTypedArray];
            Intrinsics.checkNotNull(playerKillRecord);
            playerKillRecord.setFreeze(false);
         }
      }

      if (record.getTick() >= 80 && arr.length > 1) {
         int var24 = record.getTick();
         LivingKillRecord var30 = arr[1];
         Intrinsics.checkNotNull(arr[1]);
         if (var24 - var30.getTick() < (record.getFastRemove() ? 2 : 20)) {
            var23 = arr[1];
            Intrinsics.checkNotNull(arr[1]);
            var23.setFastRemove(true);
            record.setFastRemove(true);
            $i$f$toTypedArray = 1;

            for (int var18 = arr.length; $i$f$toTypedArray < var18; $i$f$toTypedArray++) {
               var23 = arr[$i$f$toTypedArray];
               Intrinsics.checkNotNull(arr[$i$f$toTypedArray]);
               var23.setFreeze(true);
            }
         }
      }

      for (LivingKillRecord r : KillMessageHandler.INSTANCE.getQUEUE()) {
         Intrinsics.checkNotNull(r);
         posY = this.renderKillMessages(r, $this$render.getGuiGraphics(), $this$render.getPartialTick(), posX, posY, left, bottom);
      }
   }

   private final float renderKillMessages(
      LivingKillRecord record, GuiGraphics guiGraphics, float partialTick, int width, float baseTop, boolean left, boolean bottom
   ) {
      Font font = Minecraft.getInstance().font;
      Entity target = record.getTarget();
      String targetName = this.getTargetName(target);
      int targetNameWidth = font.width(targetName);
      guiGraphics.pose().pushPose();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE, SourceFactor.ONE, DestFactor.ONE);
      if (record.getTick() < 3) {
         guiGraphics.pose().translate((3 - record.getTick() - partialTick) * 33 * (left ? -1 : 1), 0.0F, 0.0F);
      }

      float baseTopx;
      if (record.getTick() >= 80) {
         int animationTickCount = record.getFastRemove() ? 2 : 20;
         float rate = (float)Math.pow((record.getTick() + partialTick - 80) / animationTickCount, 5.0);
         guiGraphics.pose().translate(rate * 100 * (left ? -1 : 1), 0.0F, 0.0F);
         guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1 - rate);
         baseTopx = baseTop + 10 * (1 - rate) * (bottom ? -1 : 1);
      } else {
         baseTopx = baseTop + 10 * (bottom ? -1 : 1);
      }

      if (!left) {
         float currentPosX = width - targetNameWidth - 10.0F;
         guiGraphics.drawString(Minecraft.getInstance().font, targetName, currentPosX, baseTop, target.getTeamColor(), false);
         if (target instanceof LivingEntity && this.shouldRenderDogTagIcon((LivingEntity)target)) {
            currentPosX -= 14.0F;
            this.renderDogTagIcon(guiGraphics, (LivingEntity)target, currentPosX, baseTop - 0.5F);
         }

         ResourceLocation damageTypeIcon = this.getDamageTypeIcon(record);
         if (damageTypeIcon != null) {
            currentPosX -= 18.0F;
            RenderHelper.preciseBlit(guiGraphics, damageTypeIcon, currentPosX, baseTop - 2, 0.0F, 0.0F, 12.0F, 12.0F, 12.0F, 12.0F);
         }

         ResourceLocation currentWeaponIcon = this.getWeaponIcon(record);
         if (currentWeaponIcon != null) {
            currentPosX -= 36.0F;
            RenderHelper.preciseBlit(guiGraphics, currentWeaponIcon, currentPosX, baseTop, 0.0F, 0.0F, 32.0F, 8.0F, -32.0F, 8.0F);
         }

         String attackerName = this.getEntityName((Entity)record.getAttacker());
         currentPosX -= font.width(attackerName) + 6;
         guiGraphics.drawString(Minecraft.getInstance().font, attackerName, currentPosX, baseTop, record.getAttacker().getTeamColor(), false);
         if (this.shouldRenderDogTagIcon(record.getAttacker())) {
            currentPosX -= 14.0F;
            this.renderDogTagIcon(guiGraphics, record.getAttacker(), currentPosX, baseTop - 0.5F);
         }
      } else {
         float currentPosXx = width + 10.0F;
         if (this.shouldRenderDogTagIcon(record.getAttacker())) {
            this.renderDogTagIcon(guiGraphics, record.getAttacker(), currentPosXx, baseTop - 0.5F);
            currentPosXx += 14.0F;
         }

         String attackerName = this.getEntityName((Entity)record.getAttacker());
         guiGraphics.drawString(Minecraft.getInstance().font, attackerName, currentPosXx, baseTop, record.getAttacker().getTeamColor(), false);
         currentPosXx += font.width(attackerName) + 6;
         ResourceLocation currentWeaponIconx = this.getWeaponIcon(record);
         if (currentWeaponIconx != null) {
            RenderHelper.preciseBlit(guiGraphics, currentWeaponIconx, currentPosXx, baseTop, 0.0F, 0.0F, 32.0F, 8.0F, -32.0F, 8.0F);
            currentPosXx += 36.0F;
         }

         ResourceLocation damageTypeIconx = this.getDamageTypeIcon(record);
         if (damageTypeIconx != null) {
            RenderHelper.preciseBlit(guiGraphics, damageTypeIconx, currentPosXx, baseTop - 2, 0.0F, 0.0F, 12.0F, 12.0F, 12.0F, 12.0F);
            currentPosXx += 18.0F;
         }

         if (target instanceof LivingEntity && this.shouldRenderDogTagIcon((LivingEntity)target)) {
            this.renderDogTagIcon(guiGraphics, (LivingEntity)target, currentPosXx, baseTop - 0.5F);
            currentPosXx += 14.0F;
         }

         guiGraphics.drawString(Minecraft.getInstance().font, targetName, currentPosXx, baseTop, target.getTeamColor(), false);
      }

      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      guiGraphics.pose().popPose();
      return baseTopx;
   }

   private final ResourceLocation getDamageTypeIcon(LivingKillRecord record) {
      ResourceLocation icon = null;
      if (record.getHeadshot()) {
         icon = HEADSHOT;
      } else {
         ItemStack item = record.getAttacker().getMainHandItem();
         ResourceKey var10000 = record.getDamageType();
         RegistryAccess var10001 = record.getTarget().level().registryAccess();
         Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
         if (!DamageTypeTool.isCompatGunDamage(var10000, var10001)
            || !(item.getItem() instanceof GunItem) && !Intrinsics.areEqual(item.getDescriptionId(), "tacz:modern_kinetic_gun")) {
            if (record.getDamageType() == DamageTypes.EXPLOSION
               || record.getDamageType() == DamageTypes.PLAYER_EXPLOSION
               || record.getDamageType() == ModDamageTypes.PROJECTILE_EXPLOSION
               || record.getDamageType() == DamageTypes.FIREWORKS
               || record.getDamageType() == ModDamageTypes.CUSTOM_EXPLOSION) {
               icon = EXPLOSION;
            } else if (record.getDamageType() == DamageTypes.PLAYER_ATTACK) {
               icon = KNIFE;
            } else if (record.getDamageType() == ModDamageTypes.BEAST) {
               icon = BEAST;
            } else if (record.getDamageType() == ModDamageTypes.MINE) {
               icon = CLAYMORE;
            } else if (record.getDamageType() == ModDamageTypes.SHOCK) {
               icon = SHOCK;
            } else if (record.getDamageType() == ModDamageTypes.BURN
               || record.getDamageType() == DamageTypes.IN_FIRE
               || record.getDamageType() == DamageTypes.ON_FIRE
               || record.getDamageType() == DamageTypes.LAVA) {
               icon = BURN;
            } else if (record.getDamageType() == ModDamageTypes.DRONE_HIT) {
               icon = DRONE;
            } else if (record.getDamageType() == ModDamageTypes.LASER_STATIC) {
               icon = LASER;
            } else if (record.getDamageType() == ModDamageTypes.VEHICLE_STRIKE) {
               icon = VEHICLE;
            } else {
               icon = GENERIC;
            }
         } else {
            icon = null;
            if (record.getDamageType() == ModDamageTypes.PROJECTILE_HIT) {
               icon = GENERIC;
            } else if (record.getDamageType() == ModDamageTypes.LASER || record.getDamageType() == ModDamageTypes.LASER_HEADSHOT) {
               icon = LASER;
            }

            if (TACZGunEventHandler.INSTANCE.hasMod() && !TACZGunEventHandler.INSTANCE.compatCondition()) {
               icon = GENERIC;
            }
         }
      }

      return icon;
   }

   @NotNull
   public final String getEntityName(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      String entityName = entity.getDisplayName().getString();
      ObjectRef name = new ObjectRef();
      Intrinsics.checkNotNull(entityName);
      name.element = entityName;
      if (entity instanceof LivingEntity && entity instanceof OwnableEntity) {
         LivingEntity owner = ((OwnableEntity)entity).getOwner();
         if (owner instanceof Player) {
            if ((Boolean)DisplayConfig.DOG_TAG_NAME_VISIBLE.get()) {
               name.element = ((Player)owner).getDisplayName().getString() + " + " + entityName;
               CuriosApi.getCuriosInventory(owner).ifPresent(_a0 -> KillMessageOverlay.getEntityName$lambda$2(name, entityName, (ICuriosItemHandler)_a0));
            } else {
               name.element = ((Player)owner).getDisplayName().getString() + " + " + entityName;
            }
         }
      } else if (entity instanceof Player) {
         if (!(Boolean)DisplayConfig.DOG_TAG_NAME_VISIBLE.get()) {
            return (String)name.element;
         }

         CuriosApi.getCuriosInventory((LivingEntity)entity).ifPresent(_a0 -> KillMessageOverlay.getEntityName$lambda$6(name, (ICuriosItemHandler)_a0));
      }

      return (String)name.element;
   }

   @NotNull
   public final String getTargetName(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      String entityName = entity.getDisplayName().getString();
      ObjectRef name = new ObjectRef();
      Intrinsics.checkNotNull(entityName);
      name.element = entityName;
      if (entity instanceof Player) {
         if (!(Boolean)DisplayConfig.DOG_TAG_NAME_VISIBLE.get()) {
            return (String)name.element;
         }

         CuriosApi.getCuriosInventory((LivingEntity)entity).ifPresent(_a0 -> KillMessageOverlay.getTargetName$lambda$10(name, (ICuriosItemHandler)_a0));
      }

      return (String)name.element;
   }

   @Nullable
   public final ResourceLocation getWeaponIcon(@NotNull LivingKillRecord record) {
      Intrinsics.checkNotNullParameter(record, "record");
      LivingEntity attacker = record.getAttacker();
      Entity vehicleEntity = attacker.getVehicle();
      Item item = record.getStack().getItem();
      if (vehicleEntity instanceof VehicleEntity) {
         if (((VehicleEntity)vehicleEntity).banHand(attacker) || record.getDamageType() == ModDamageTypes.VEHICLE_STRIKE) {
            return ((VehicleEntity)vehicleEntity).getVehicleIcon();
         }

         if (item instanceof GunItem) {
            return ((GunItem)item).getGunIcon(record.getStack());
         }

         if (TACZGunEventHandler.INSTANCE.compatCondition()) {
            return TACZGunEventHandler.INSTANCE.getTaczCompatIcon(record.getStack());
         }
      } else {
         if (item instanceof GunItem) {
            return ((GunItem)item).getGunIcon(record.getStack());
         }

         if (TACZGunEventHandler.INSTANCE.compatCondition()) {
            return TACZGunEventHandler.INSTANCE.getTaczCompatIcon(record.getStack());
         }
      }

      return null;
   }

   public final boolean shouldRenderDogTagIcon(@Nullable LivingEntity living) {
      boolean[] flag = new boolean[]{false};
      CuriosApi.getCuriosInventory(living).ifPresent(_a0 -> KillMessageOverlay.shouldRenderDogTagIcon$lambda$14(flag, (ICuriosItemHandler)_a0));
      return flag[0] && (Boolean)DisplayConfig.DOG_TAG_ICON_VISIBLE.get();
   }

   public final void renderDogTagIcon(@NotNull GuiGraphics guiGraphics, @Nullable LivingEntity living, float x, float y) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      CuriosApi.getCuriosInventory(living).ifPresent(_a0 -> KillMessageOverlay.renderDogTagIcon$lambda$18(guiGraphics, x, y, (ICuriosItemHandler)_a0));
   }

   private static final Unit getEntityName$lambda$2$lambda$0(ObjectRef $name, String $entityName, SlotResult s) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(s, "s");
      if (s.stack().hasCustomHoverName()) {
         $name.element = s.stack().getHoverName().getString() + " + " + $entityName;
      }

      return Unit.INSTANCE;
   }

   private static final void getEntityName$lambda$2$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit getEntityName$lambda$2(ObjectRef $name, String $entityName, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.DOG_TAG.get()).ifPresent(_a0 -> KillMessageOverlay.getEntityName$lambda$2$lambda$0($name, $entityName, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void getEntityName$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final Unit getEntityName$lambda$6$lambda$4(ObjectRef $name, SlotResult s) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(s, "s");
      if (s.stack().hasCustomHoverName()) {
         $name.element = s.stack().getHoverName().getString();
      }

      return Unit.INSTANCE;
   }

   private static final void getEntityName$lambda$6$lambda$5(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit getEntityName$lambda$6(ObjectRef $name, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.DOG_TAG.get()).ifPresent(_a0 -> KillMessageOverlay.getEntityName$lambda$6$lambda$4($name, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void getEntityName$lambda$7(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final Unit getTargetName$lambda$10$lambda$8(ObjectRef $name, SlotResult s) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(s, "s");
      if (s.stack().hasCustomHoverName()) {
         $name.element = s.stack().getHoverName().getString();
      }

      return Unit.INSTANCE;
   }

   private static final void getTargetName$lambda$10$lambda$9(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit getTargetName$lambda$10(ObjectRef $name, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.DOG_TAG.get()).ifPresent(_a0 -> KillMessageOverlay.getTargetName$lambda$10$lambda$8($name, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void getTargetName$lambda$11(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final Unit shouldRenderDogTagIcon$lambda$14$lambda$12(boolean[] $flag, SlotResult s) {
      Intrinsics.checkNotNullParameter($flag, "$flag");
      Intrinsics.checkNotNullParameter(s, "s");
      ItemStack stack = s.stack();
      ClientDogTagImageTooltip.Companion var10000 = ClientDogTagImageTooltip.Companion;
      Intrinsics.checkNotNull(stack);
      if (var10000.shouldRenderIcon(stack)) {
         $flag[0] = true;
      }

      return Unit.INSTANCE;
   }

   private static final void shouldRenderDogTagIcon$lambda$14$lambda$13(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit shouldRenderDogTagIcon$lambda$14(boolean[] $flag, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($flag, "$flag");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.DOG_TAG.get()).ifPresent(_a0 -> KillMessageOverlay.shouldRenderDogTagIcon$lambda$14$lambda$12($flag, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void shouldRenderDogTagIcon$lambda$15(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final Unit renderDogTagIcon$lambda$18$lambda$16(GuiGraphics $guiGraphics, float $x, float $y, SlotResult s) {
      Intrinsics.checkNotNullParameter($guiGraphics, "$guiGraphics");
      Intrinsics.checkNotNullParameter(s, "s");
      ItemStack stack = s.stack();
      DogTagItem.Companion var10000 = DogTagItem.Companion;
      Intrinsics.checkNotNull(stack);
      short[][] icon = var10000.getColors(stack);
      $guiGraphics.pose().pushPose();

      for (int i = 0; i < 16; i++) {
         for (int j = 0; j < 16; j++) {
            if (icon[i][j] != -1) {
               RenderHelper.fill(
                  $guiGraphics,
                  RenderType.gui(),
                  $x + i * 0.6F,
                  $y + j * 0.6F,
                  $x + (i + 1) * 0.6F,
                  $y + (j + 1) * 0.6F,
                  0.0F,
                  DogTagEditorScreen.Companion.getColorByNum(icon[i][j])
               );
            }
         }
      }

      $guiGraphics.pose().popPose();
      return Unit.INSTANCE;
   }

   private static final void renderDogTagIcon$lambda$18$lambda$17(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit renderDogTagIcon$lambda$18(GuiGraphics $guiGraphics, float $x, float $y, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($guiGraphics, "$guiGraphics");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.DOG_TAG.get()).ifPresent(_a0 -> KillMessageOverlay.renderDogTagIcon$lambda$18$lambda$16($guiGraphics, $x, $y, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void renderDogTagIcon$lambda$19(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[KillMessageConfig.KillMessagePosition.values().length];

         try {
            var0[KillMessageConfig.KillMessagePosition.LEFT_TOP.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[KillMessageConfig.KillMessagePosition.RIGHT_TOP.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[KillMessageConfig.KillMessagePosition.LEFT_BOTTOM.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[KillMessageConfig.KillMessagePosition.RIGHT_BOTTOM.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
