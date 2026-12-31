package com.atsuishio.superbwarfare.item.gun;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.event.ShootEvent;
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation;
import com.atsuishio.superbwarfare.api.vehicle.weapon.GroundSamLauncher;
import com.atsuishio.superbwarfare.api.weapon.FiredVisualRecords;
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.api.weapon.ShotStatus;
import com.atsuishio.superbwarfare.capability.energy.ItemEnergyProvider;
import com.atsuishio.superbwarfare.capability.energy.ItemEnergyStorage;
import com.atsuishio.superbwarfare.client.particle.BulletDecalOption;
import com.atsuishio.superbwarfare.client.screens.WeaponEditScreen;
import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent;
import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.PropertyModifier;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.FireMode;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.data.gun.SeekType;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.data.gun.SoundInfo;
import com.atsuishio.superbwarfare.data.gun.subdata.Attachment;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.diagnostics.VehicleWeaponAudioDiagnostics;
import com.atsuishio.superbwarfare.entity.mixin.ICustomKnockback;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModPerks;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.ItemScreenProvider;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.resource.gun.GunResource;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.SoundToolKt;
import com.atsuishio.superbwarfare.world.phys.EntityResult;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.InlineMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import software.bernie.geckolib.animatable.GeoItem;

@EventBusSubscriber
public abstract class GunItem extends Item implements ItemScreenProvider, PropertyModifier<GunData, DefaultGunData> {
   @NotNull
   public static final GunItem.Companion Companion = new GunItem.Companion(null);
   @NotNull
   private final RandomSource random;
   @JvmField
   @NotNull
   public final Map<Integer, Consumer<GunData>> reloadTimeBehaviors;
   @JvmField
   @NotNull
   public final Map<Integer, Consumer<GunData>> boltTimeBehaviors;
   private boolean isDamageable;
   private final ThreadLocal<ArrayDeque<List<UUID>>> shotProjectileCollectors;
   @NotNull
   private static final String PROJECTILE_SHOT_SEQUENCES_TAG = "SBWProjectileShotSequences";

   public GunItem(@NotNull Properties properties) {
      super(properties.stacksTo(1));
      Intrinsics.checkNotNullParameter(properties, "properties");
      RandomSource var10001 = RandomSource.create();
      Intrinsics.checkNotNullExpressionValue(var10001, "create(...)");
      this.random = var10001;
      this.reloadTimeBehaviors = new LinkedHashMap<>();
      this.boltTimeBehaviors = new LinkedHashMap<>();
      this.shotProjectileCollectors = ThreadLocal.withInitial(GunItem::shotProjectileCollectors$lambda$0);
      this.addReloadTimeBehavior(this.reloadTimeBehaviors);
      this.addBoltTimeBehavior(this.boltTimeBehaviors);
   }

   @NotNull
   protected final RandomSource getRandom() {
      return this.random;
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      GunProp.Companion $this$modifyProperty_u24lambda_u241 = GunProp.Companion;
      int $i$a$_with_GunItem$modifyProperty$1 = 0;
      GunData data = (GunData)modifier.getData();

      modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() + this.getCustomDamage(data));

      modifier.set(GunProp.HEADSHOT, modifier.get(GunProp.HEADSHOT).doubleValue() + this.getCustomHeadshot(data));

      modifier.set(GunProp.BYPASSES_ARMOR, modifier.get(GunProp.BYPASSES_ARMOR).doubleValue() + this.getCustomBypassArmor(data));

      modifier.set(GunProp.MAGAZINE, modifier.get(GunProp.MAGAZINE).intValue() + this.getCustomMagazine(data));

      modifier.set(GunProp.DEFAULT_ZOOM, modifier.get(GunProp.DEFAULT_ZOOM).doubleValue() + this.getCustomZoom(data));

      modifier.set(GunProp.RPM, modifier.get(GunProp.RPM).intValue() + this.getCustomRPM(data));

      modifier.set(GunProp.WEIGHT, modifier.get(GunProp.WEIGHT).doubleValue() + this.getCustomWeight(data));

      modifier.set(GunProp.VELOCITY, modifier.get(GunProp.VELOCITY).doubleValue() + this.getCustomVelocity(data));

      modifier.set(GunProp.SOUND_RADIUS, modifier.get(GunProp.SOUND_RADIUS).doubleValue() + this.getCustomSoundRadius(data));

      modifier.set(GunProp.BOLT_ACTION_TIME, modifier.get(GunProp.BOLT_ACTION_TIME).intValue() + this.getCustomBoltActionTime(data));
   }

   @Nullable
   public ICapabilityProvider initCapabilities(@NotNull ItemStack stack, @Nullable CompoundTag nbt) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      ICapabilityProvider var10000;
      if (!(stack.getItem() instanceof GunItem)) {
         LazyOptional var10003 = LazyOptional.of(() -> GunItem.initCapabilities$lambda$5(stack));
         Intrinsics.checkNotNullExpressionValue(var10003, "of(...)");
         var10000 = new ItemEnergyProvider(stack, var10003);
      } else {
         LazyOptional var3 = LazyOptional.of(() -> GunItem.initCapabilities$lambda$9(stack));
         Intrinsics.checkNotNullExpressionValue(var3, "of(...)");
         var10000 = new ItemEnergyProvider(stack, var3);
      }

      return var10000;
   }

   public boolean isBarVisible(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
      if (data.get(GunProp.MAX_DURABILITY).intValue() > 0) {
         return super.isBarVisible(stack);
      } else {
         Object var3 = stack.getCapability(ForgeCapabilities.ENERGY).map(_a0 -> GunItem.isBarVisible$lambda$10((IEnergyStorage)_a0)).orElse(false);
         Intrinsics.checkNotNullExpressionValue(var3, "orElse(...)");
         return (Boolean)var3;
      }
   }

   public int getBarWidth(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
      if (data.get(GunProp.MAX_DURABILITY).intValue() > 0) {
         return super.getBarWidth(stack);
      } else if (data.get(GunProp.MAX_ENERGY).intValue() > 0) {
         Integer energy = stack.getCapability(ForgeCapabilities.ENERGY).map(_a0 -> GunItem.getBarWidth$lambda$12((IEnergyStorage)_a0)).orElse(0);
         return Math.round(
            energy.intValue() * 13.0F / ((Number)GunData.Companion.get$default(GunData.Companion, stack, GunProp.MAX_ENERGY, false, 4, null)).floatValue()
         );
      } else {
         return super.getBarWidth(stack);
      }
   }

   public int getBarColor(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
      if (data.get(GunProp.MAX_DURABILITY).intValue() > 0) {
         return super.getBarColor(stack);
      } else {
         GunResource resource = GunResource.from(stack);
         if (data.get(GunProp.MAX_ENERGY).intValue() > 0) {
            Intrinsics.checkNotNull(resource);
            return this.getEnergyBarColor(resource);
         } else {
            return super.getBarColor(stack);
         }
      }
   }

   public int getEnergyBarColor(@NotNull GunResource resource) {
      Intrinsics.checkNotNullParameter(resource, "resource");
      return resource.compute().energyBarColor.get();
   }

   public void init(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (!this.isInitialized(data)) {
         data.gunDataTag.putUUID("UUID", UUID.randomUUID());
      }
   }

   public boolean isInitialized(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.gunDataTag.hasUUID("UUID");
   }

   public boolean canAttackBlock(@NotNull BlockState pState, @NotNull Level pLevel, @NotNull BlockPos pPos, @NotNull Player pPlayer) {
      Intrinsics.checkNotNullParameter(pState, "pState");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pPlayer, "pPlayer");
      return false;
   }

   public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean selected) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (stack.getItem() instanceof GunItem && !level.isClientSide) {
         if (level instanceof ServerLevel) {
            GeoItem.getOrAssignId(stack, (ServerLevel)level);
         }

         GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
         boolean inMainHand = entity instanceof LivingEntity && Intrinsics.areEqual(((LivingEntity)entity).getMainHandItem(), stack);
         data.tick(entity, inMainHand);
      }
   }

   public boolean shouldCauseReequipAnimation(@NotNull ItemStack oldStack, @NotNull ItemStack newStack, boolean slotChanged) {
      Intrinsics.checkNotNullParameter(oldStack, "oldStack");
      Intrinsics.checkNotNullParameter(newStack, "newStack");
      return false;
   }

   @NotNull
   public Multimap<Attribute, AttributeModifier> getAttributeModifiers(@NotNull EquipmentSlot slot, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      Intrinsics.checkNotNullParameter(stack, "stack");
      Multimap map = super.getAttributeModifiers(slot, stack);
      UUID uuid = new UUID(slot.toString().hashCode(), 0L);
      if (slot != EquipmentSlot.MAINHAND) {
         Intrinsics.checkNotNull(map);
         return map;
      } else {
         GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
         map = (HashMultimap)HashMultimap.create(map);
         ((HashMultimap)map)
            .put(
               Attributes.MOVEMENT_SPEED,
               new AttributeModifier(
                  uuid, "superbwarfare_attribute_modifier", -0.01F - 0.005F * data.get(GunProp.WEIGHT).doubleValue(), Operation.MULTIPLY_BASE
               )
            );
         if (data.get(GunProp.MELEE_DAMAGE).doubleValue() > 0.0) {
            ((HashMultimap)map)
               .put(
                  Attributes.ATTACK_DAMAGE,
                  new AttributeModifier(
                     Item.BASE_ATTACK_DAMAGE_UUID, "superbwarfare_attribute_modifier", data.get(GunProp.MELEE_DAMAGE).doubleValue(), Operation.ADDITION
                  )
               );
         }

         return map;
      }
   }

   @NotNull
   public Optional<TooltipComponent> getTooltipImage(@NotNull ItemStack pStack) {
      Intrinsics.checkNotNullParameter(pStack, "pStack");
      Optional var10000 = Optional.of(new GunImageComponent(pStack));
      Intrinsics.checkNotNullExpressionValue(var10000, "of(...)");
      return var10000;
   }

   @NotNull
   public ResourceLocation getGunIcon(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      return this.getGunIcon(GunData.Companion.from$default(GunData.Companion, stack, null, 2, null));
   }

   @NotNull
   public ResourceLocation getGunIcon(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.get(GunProp.ICON);
   }

   public boolean isFoil(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      return false;
   }

   public boolean isEnchantable(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      return false;
   }

   public boolean canApplyAtEnchantingTable(@Nullable ItemStack stack, @Nullable Enchantment enchantment) {
      return false;
   }

   public int getMaxDamage(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      int maxDurability = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).get(GunProp.MAX_DURABILITY).intValue();
      this.isDamageable = maxDurability > 0;
      return maxDurability;
   }

   public boolean isDamageable(@Nullable ItemStack stack) {
      return this.isDamageable;
   }

   public boolean isOpenBolt(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   public boolean hasBulletInBarrel(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   public boolean hasCustomBarrel(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   @NotNull
   public int[] getValidBarrels() {
      return new int[]{0, 1, 2};
   }

   public boolean hasCustomGrip(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   @NotNull
   public int[] getValidGrips() {
      return new int[]{0, 1, 2, 3};
   }

   public boolean hasCustomMagazine(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   @NotNull
   public int[] getValidMagazines() {
      return new int[]{0, 1, 2};
   }

   public boolean hasCustomScope(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   @NotNull
   public int[] getValidScopes() {
      return new int[]{0, 1, 2, 3};
   }

   public boolean hasCustomStock(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   @NotNull
   public int[] getValidStocks() {
      return new int[]{0, 1, 2};
   }

   public boolean hasBipod(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   public boolean hasMeleeAttack(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.get(GunProp.MELEE_DAMAGE).doubleValue() > 0.0;
   }

   public double getCustomDamage(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return 0.0;
   }

   public double getCustomHeadshot(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return 0.0;
   }

   public double getCustomBypassArmor(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return 0.0;
   }

   public int getCustomMagazine(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return 0;
   }

   public int getCustomBoltActionTime(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return 0;
   }

   public double getCustomZoom(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return 0.0;
   }

   public int getCustomRPM(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return 0;
   }

   public double getCustomWeight(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      Attachment attachment = data.attachment;

      double scopeWeight = switch (attachment.get(AttachmentType.SCOPE)) {
         case 1 -> 0.5;
         case 2 -> 1.0;
         case 3 -> 1.5;
         default -> 0.0;
      };

      double barrelWeight = switch (attachment.get(AttachmentType.BARREL)) {
         case 1 -> 0.5;
         case 2 -> 1.0;
         default -> 0.0;
      };

      double magazineWeight = switch (attachment.get(AttachmentType.MAGAZINE)) {
         case 1 -> 1.0;
         case 2 -> 2.0;
         default -> 0.0;
      };

      double stockWeight = switch (attachment.get(AttachmentType.STOCK)) {
         case 1 -> -2.0;
         case 2 -> 1.5;
         default -> 0.0;
      };

      double gripWeight = switch (attachment.get(AttachmentType.GRIP)) {
         case 1, 2 -> 0.25;
         case 3 -> 1.0;
         default -> 0.0;
      };
      return scopeWeight + barrelWeight + magazineWeight + stockWeight + gripWeight;
   }

   public double getCustomVelocity(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return 0.0;
   }

   public double getCustomSoundRadius(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.attachment.get(AttachmentType.BARREL) == 2 ? 0.6 : 1.0;
   }

   public boolean canAdjustZoom(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   public boolean canSwitchScope(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   public void addReloadTimeBehavior(@Nullable Map<Integer, Consumer<GunData>> behaviors) {
   }

   public void addBoltTimeBehavior(@Nullable Map<Integer, Consumer<GunData>> behaviors) {
   }

   public boolean canShoot(@NotNull GunData data, @Nullable Entity shooter) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 0
         && (
            !data.get(GunProp.OVERHEAT_ENABLED)
               || !data.overHeat.get()
                  && data.get(GunProp.HEAT_PER_SHOOT).doubleValue() <= 100 + data.get(GunProp.HEAT_PER_SHOOT).doubleValue() - data.heat.get()
         )
         && !data.reloading()
         && !data.charging()
         && !data.bolt.needed.get()
         && data.hasEnoughAmmoToShoot(shooter);
   }

   public boolean useSpecialFireProcedure(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return false;
   }

   public int hideBulletChainBelowShots() {
      return -1;
   }

   public void whenNoAmmo(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
   }

   public void beforeShoot(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      GunData data = parameters.data;
      Entity ammoSupplier = parameters.ammoSupplier;
      MinecraftUtil.postEvent(new ShootEvent.Pre(parameters));
      if (data.get(GunProp.BOLT_ACTION_TIME).intValue() > 0 && data.hasEnoughAmmoToShoot(ammoSupplier)) {
         data.bolt.needed.set(true);
      }

      if (data.currentAvailableShots(ammoSupplier) <= this.hideBulletChainBelowShots()) {
         data.hideBulletChain.set(true);
      }
   }

   public void afterShoot(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      GunData data = parameters.data;
      Entity shooter = parameters.shooter;
      Entity ammoSupplier = parameters.ammoSupplier;
      MinecraftUtil.postEvent(new ShootEvent.Post(parameters));
      if (!data.useBackpackAmmo()) {
         int cost = data.get(GunProp.AMMO_COST_PER_SHOOT).intValue();
         if (!com.atsuishio.superbwarfare.data.gun.MixedBeltAmmoPool.consumeShot(data, data.lastResolvedBeltItemId, ammoSupplier, cost)) {
            data.ammo.set(data.ammo.get() - cost);
         }
      } else {
         data.consumeBackupAmmo(ammoSupplier, data.get(GunProp.AMMO_COST_PER_SHOOT).intValue());
      }

      if (!data.hasEnoughAmmoToShoot(ammoSupplier)) {
         data.burstAmount.reset();
      }

      ItemStack stack = data.stack();
      if (this.getMaxDamage(stack) > 0) {
         if (shooter instanceof LivingEntity) {
            stack.hurtAndBreak(data.get(GunProp.DURABILITY_PER_SHOOT).intValue(), (LivingEntity)shooter, _a0 -> GunItem.afterShoot$lambda$14(shooter, _a0));
         } else if (stack.hurt(data.get(GunProp.DURABILITY_PER_SHOOT).intValue(), RandomSource.create(), null)) {
            stack.shrink(1);
         }
      }

      data.closeStrike.set(true);
      if (shooter != null && data.get(GunProp.RECOIL).doubleValue() != 0.0) {
         shooter.setDeltaMovement(shooter.getDeltaMovement().add(shooter.getViewVector(1.0F).scale(-data.get(GunProp.RECOIL).doubleValue())));
      }

      int size = data.get(GunProp.SHOOT_POS).getPositions().size();
      if (size > 0 && !data.get(GunProp.SHOOT_POS).getBoundUpWithAmmoAmount()) {
         data.fireIndex.set((data.fireIndex.get() + 1) % size);
      } else {
         data.fireIndex.reset();
      }
   }

   public final void shoot(
      @NotNull ServerLevel level,
      @NotNull Vec3 shootPosition,
      @NotNull Vec3 shootDirection,
      @NotNull GunData data,
      double spread,
      boolean zoom,
      @Nullable UUID uuid
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(shootPosition, "shootPosition");
      Intrinsics.checkNotNullParameter(shootDirection, "shootDirection");
      Intrinsics.checkNotNullParameter(data, "data");
      this.shoot(
         new ShootParameters(null, null, level, shootPosition, shootDirection, data, spread, zoom, uuid, null, true, null, null, null, null, null, null)
      );
   }

   public final void shoot(@NotNull GunData data, @NotNull Entity shooter, double spread, boolean zoom, @Nullable UUID uuid) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(shooter, "shooter");
      this.shoot(data, shooter, spread, zoom, uuid, null);
   }

   public final void shoot(@NotNull GunData data, @NotNull Entity shooter, double spread, boolean zoom, @Nullable UUID uuid, @Nullable Vec3 pos) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(shooter, "shooter");
      Level var9 = shooter.level();
      ServerLevel var10000 = var9 instanceof ServerLevel ? (ServerLevel)var9 : null;
      if ((var9 instanceof ServerLevel ? (ServerLevel)var9 : null) != null) {
         ServerLevel server = var10000;
         Vec3 var10006 = new Vec3(shooter.getX(), shooter.getEyeY(), shooter.getZ());
         Vec3 var10007 = shooter.getLookAngle();
         Intrinsics.checkNotNullExpressionValue(var10007, "getLookAngle(...)");
         this.shoot(
            new ShootParameters(shooter, shooter, server, var10006, var10007, data, spread, zoom, uuid, pos, true, null, null, null, null, null, null)
         );
      }
   }

   public void shoot(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      this.shootWithResult(parameters);
   }

   @NotNull
   public ShotResult shootWithResult(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      GunData data = parameters.data;
      Entity shooter = parameters.shooter;
      Entity ammoSupplier = parameters.ammoSupplier;
      boolean zoom = parameters.zoom;
      if (!data.canShoot(ammoSupplier)) {
         return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT);
      } else {
         int requestedRoundWeight = AircraftRoundConsolidation.requestedWeight();
         int roundWeight = requestedRoundWeight <= 1
            ? 1
            : AircraftRoundConsolidation.affordableWeight(
               requestedRoundWeight, data.get(GunProp.AMMO_COST_PER_SHOOT).intValue(), data.currentAvailableAmmo(ammoSupplier)
            );
         boolean boltNeededBeforeShoot = data.bolt.needed.get();
         boolean hideBulletChainBeforeShoot = data.hideBulletChain.get();
         data.item.beforeShoot(parameters);
         int projectileAmount = data.get(GunProp.PROJECTILE_AMOUNT).intValue();
         GunData var10000 = parameters.projectileData();
         if (parameters.projectileData() == null) {
            var10000 = data;
         }

         GunData projectileData = var10000;
         ResourceLocation projectileProfileId = this.resolvedProjectileProfileId(projectileData.get(GunProp.PROJECTILE));
         List spawnedProjectiles = new ArrayList();
         int $i$f$withProjectileCollector = 0;
         ArrayDeque collectors$iv = this.shotProjectileCollectors.get();
         collectors$iv.addLast(spawnedProjectiles);

         int var31;
         try {
            int $i$a$_withProjectileCollector_GunItem$shootWithResult$successfulProjectiles$1 = 0;
            int count = 0;

            for (int index = 0; index < projectileAmount; index++) {
               GunItem.ShotSequenceReservation reservation = this.reserveProjectileShotSequence(parameters, projectileProfileId);
               long sequence$iv = reservation != null ? reservation.getNext() : 0L;
               int $i$f$withProjectileShotSequence = 0;
               boolean var44;
               if (sequence$iv <= 0L) {
                  int $i$a$_withProjectileShotSequence_GunItem$shootWithResult$successfulProjectiles$1$spawned$1 = 0;
                  var44 = AircraftRoundConsolidation.INSTANCE.<Boolean>withLaunchWeight(roundWeight, () -> GunItem.shootWithResult$lambda$17$lambda$16$lambda$15(this, parameters));
               } else {
                  Long previous$iv = (Long)GunItemKt.access$getActiveProjectileShotSequence$p().get();
                  GunItemKt.access$getActiveProjectileShotSequence$p().set(sequence$iv);

                  boolean var28;
                  try {
                     int $i$a$_withProjectileShotSequence_GunItem$shootWithResult$successfulProjectiles$1$spawned$1 = 0;
                     var28 = AircraftRoundConsolidation.INSTANCE.<Boolean>withLaunchWeight(roundWeight, () -> GunItem.shootWithResult$lambda$17$lambda$16$lambda$15(this, parameters));
                  } finally {
                     if (previous$iv == null) {
                        GunItemKt.access$getActiveProjectileShotSequence$p().remove();
                     } else {
                        GunItemKt.access$getActiveProjectileShotSequence$p().set(previous$iv);
                     }
                  }

                  var44 = var28;
               }

               boolean spawned = var44;
               if (!spawned) {
                  this.rollbackProjectileShotSequence(reservation);
                  break;
               }

               count++;
            }

            var31 = count;
         } finally {
            collectors$iv.removeLast();
            if (collectors$iv.isEmpty()) {
               this.shotProjectileCollectors.remove();
            }
         }

         if (var31 == 0) {
            data.bolt.needed.set(boltNeededBeforeShoot);
            data.hideBulletChain.set(hideBulletChainBeforeShoot);
            return shootWithResult$buildShotResult(
               projectileProfileId, parameters, spawnedProjectiles, ShotStatus.REJECTED, ShotRejectionReason.PROJECTILE_CREATION_FAILED
            );
         } else {
            if (GunData.selectedFireModeInfo$default(data, null, 1, null).mode == FireMode.BURST) {
               int amount = data.burstAmount.get();
               data.burstAmount.set(amount == 0 ? data.get(GunProp.BURST_AMOUNT).intValue() - 1 : Math.max(0, amount - 1));
            }

            boolean heatless = !data.get(GunProp.OVERHEAT_ENABLED)
               || (
                  (ammoSupplier instanceof VehicleEntity ? (VehicleEntity)ammoSupplier : null) != null
                     ? (ammoSupplier instanceof VehicleEntity ? (VehicleEntity)ammoSupplier : null).isTankMountedHeavyMachineGun(data)
                     : false
               );
            if (heatless) {
               data.heat.set(0.0);
               data.overHeat.set(false);
            } else {
               data.heat.set(Math.max(data.heat.get() + data.get(GunProp.HEAT_PER_SHOOT).doubleValue() * roundWeight, 0.0));
            }

            if (data.item.enableShootTimer()) {
               data.shootAnimationTimer.set(data.get(GunProp.SHOOT_ANIMATION_TIME).intValue());
               data.shootTimer.set(Math.min(data.shootTimer.get() + 3, 5));
            }

            if (!heatless && data.heat.get() >= 100.0 && !data.overHeat.get()) {
               data.overHeat.set(true);
               if (shooter instanceof ServerPlayer) {
                  Player var45 = (Player)shooter;
                  Object var10001 = ModSounds.OVERHEAT.get();
                  Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                  SoundToolKt.playLocalSound(var45, (SoundEvent)var10001, 2.0F, 1.0F);
               }
            }

            if (parameters.emitNativeSound()) {
               this.playFireSounds(data, shooter, zoom);
            }

            $i$f$withProjectileCollector = AircraftRoundConsolidation.extraAmmo(roundWeight, data.get(GunProp.AMMO_COST_PER_SHOOT).intValue());
            if ($i$f$withProjectileCollector > 0) {
               if (!data.useBackpackAmmo()) {
                  if (!com.atsuishio.superbwarfare.data.gun.MixedBeltAmmoPool.consumeShot(data, data.lastResolvedBeltItemId, ammoSupplier, $i$f$withProjectileCollector)) {
                     data.ammo.set(data.ammo.get() - $i$f$withProjectileCollector);
                  }
               } else {
                  data.consumeBackupAmmo(ammoSupplier, $i$f$withProjectileCollector);
               }
            }

            GunShotPairing.INSTANCE.accepted(parameters);
            data.item.afterShoot(parameters);
            data.save();
            boolean partial = var31 < projectileAmount;
            ShotResult result = shootWithResult$buildShotResult(
               projectileProfileId,
               parameters,
               spawnedProjectiles,
               partial ? ShotStatus.PARTIAL : ShotStatus.ACCEPTED,
               partial ? ShotRejectionReason.PROJECTILE_CREATION_FAILED : ShotRejectionReason.NONE
            );
            FiredVisualRecords.publish(parameters, result);
            return result;
         }
      }
   }

   public void playFireSounds(@NotNull GunData data, @Nullable Entity shooter, boolean zoom) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter != null) {
         float pitch = data.heat.get() <= 75.0 ? 1.0F : (float)(1 - 0.02 * Math.abs(75 - data.heat.get()));
         Perk perk = data.perk.get(Perk.Type.AMMO);
         if (perk == ModPerks.BEAST_BULLET.get()) {
            shooter.playSound((SoundEvent)ModSounds.HENG.get(), 4.0F, pitch);
         }

         float soundRadius = (float)data.get(GunProp.SOUND_RADIUS).doubleValue();
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         boolean isSilent = data.attachment.get(AttachmentType.BARREL) == 2;
         SoundEvent sound3p = isSilent ? soundInfo.getFire3PSilent() : soundInfo.fire3P;
         if (sound3p != null) {
            LivingEntity var10000 = shooter instanceof LivingEntity ? (LivingEntity)shooter : null;
            if ((shooter instanceof LivingEntity ? (LivingEntity)shooter : null) != null) {
               Entity var18 = var10000.getVehicle();
               if (var18 != null) {
                  Entity vehicle = var18;
                  int $i$a$_let_GunItem$playFireSounds$1 = 0;
                  if (vehicle instanceof VehicleEntity) {
                     VehicleWeaponAudioDiagnostics.recordServer(
                        (VehicleEntity)vehicle,
                        (LivingEntity)shooter,
                        data,
                        "NATIVE_FIRE_3P",
                        VehicleWeaponAudioDiagnostics.Disposition.PLAYED,
                        sound3p,
                        "radius=" + soundRadius * 0.4F + " pitch=" + pitch + " silent=" + isSilent
                     );
                  }
               }
            }

            shooter.playSound(sound3p, soundRadius * 0.4F, pitch);
         }

         SoundEvent soundFar = isSilent ? soundInfo.getFire3PFarSilent() : soundInfo.fire3PFar;
         if (soundFar != null) {
            LivingEntity var19 = shooter instanceof LivingEntity ? (LivingEntity)shooter : null;
            if ((shooter instanceof LivingEntity ? (LivingEntity)shooter : null) != null) {
               Entity var20 = var19.getVehicle();
               if (var20 != null) {
                  Entity vehicle = var20;
                  int $i$a$_let_GunItem$playFireSounds$2 = 0;
                  if (vehicle instanceof VehicleEntity) {
                     VehicleWeaponAudioDiagnostics.recordServer(
                        (VehicleEntity)vehicle,
                        (LivingEntity)shooter,
                        data,
                        "NATIVE_FIRE_FAR",
                        VehicleWeaponAudioDiagnostics.Disposition.PLAYED,
                        soundFar,
                        "radius=" + soundRadius * 0.7F + " pitch=" + pitch + " silent=" + isSilent
                     );
                  }
               }
            }

            shooter.playSound(soundFar, soundRadius * 0.7F, pitch);
         }

         SoundEvent soundVeryFar = isSilent ? soundInfo.getFire3PVeryFarSilent() : soundInfo.getFire3PVeryFar();
         if (soundVeryFar != null) {
            LivingEntity var21 = shooter instanceof LivingEntity ? (LivingEntity)shooter : null;
            if ((shooter instanceof LivingEntity ? (LivingEntity)shooter : null) != null) {
               Entity var22 = var21.getVehicle();
               if (var22 != null) {
                  Entity vehicle = var22;
                  int $i$a$_let_GunItem$playFireSounds$3 = 0;
                  if (vehicle instanceof VehicleEntity) {
                     VehicleWeaponAudioDiagnostics.recordServer(
                        (VehicleEntity)vehicle,
                        (LivingEntity)shooter,
                        data,
                        "NATIVE_FIRE_VERY_FAR",
                        VehicleWeaponAudioDiagnostics.Disposition.PLAYED,
                        soundVeryFar,
                        "radius=" + soundRadius + " pitch=" + pitch + " silent=" + isSilent
                     );
                  }
               }
            }

            shooter.playSound(soundVeryFar, soundRadius, pitch);
         }
      }
   }

   public boolean nativeFireSoundOwnsListener(@NotNull GunData data, @Nullable Entity shooter) {
      Intrinsics.checkNotNullParameter(data, "data");
      return true;
   }

   public final void onFireKeyPress(@NotNull GunData data, @NotNull Player player, boolean zoom) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(player, "player");
      if (data.reload.prepareTimer.get() == 0 && data.reloading() && data.hasEnoughAmmoToShoot((Entity)player)) {
         data.forceStop.set(true);
      }

      if (player instanceof ServerPlayer
         && data.stack.is((Item)ModItems.QL_1031.get())
         && Intrinsics.areEqual(GunData.selectedFireModeInfo$default(data, null, 1, null).name, "Hold")) {
         ((ServerPlayer)player).connection.send((Packet)(new ClientboundStopSoundPacket(Mod.Companion.loc("ql_1031_discharge"), SoundSource.PLAYERS)));
      }
   }

   public void onFireKeyRelease(@NotNull GunData data, @NotNull Player player, double power, boolean zoom) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(player, "player");
      if (player instanceof ServerPlayer && data.get(GunProp.SEEK_TYPE) == SeekType.HOLD_FIRE) {
         ItemStack stack = data.stack;
         String origin = stack.getItem().getDescriptionId();
         Intrinsics.checkNotNull(origin);
         String var10000 = origin.substring(StringsKt.lastIndexOf(origin, ".", StringsKt.getLastIndex(origin), false) + 1);
         Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
         String name = var10000;
         ((ServerPlayer)player).connection.send((Packet)(new ClientboundStopSoundPacket(Mod.Companion.loc(name + "_lock"), SoundSource.PLAYERS)));
      }

      if (player instanceof ServerPlayer
         && data.stack.is((Item)ModItems.QL_1031.get())
         && Intrinsics.areEqual(GunData.selectedFireModeInfo$default(data, null, 1, null).name, "Hold")) {
         ((ServerPlayer)player).connection.send((Packet)(new ClientboundStopSoundPacket(Mod.Companion.loc("ql_1031_charge"), SoundSource.PLAYERS)));
      }
   }

   public boolean shootBullet(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      GunData var10000 = parameters.projectileData();
      if (parameters.projectileData() == null) {
         var10000 = parameters.data;
      }

      GunData projectileData = var10000;
      String var8 = StringsKt.trim(projectileData.get(GunProp.PROJECTILE).getItemId()).toString().toLowerCase(Locale.ROOT);
      Intrinsics.checkNotNullExpressionValue(var8, "toLowerCase(...)");
      String projectileType = var8;
      if (Intrinsics.areEqual(projectileType, "empty")) {
         return true;
      } else if (Intrinsics.areEqual(projectileType, "ray")) {
         return this.shootRay(parameters);
      } else {
         Boolean prepared = GroundSamLauncher.tryLaunch(parameters);
         if (prepared != null) {
            boolean it = prepared;
            int $i$a$_let_GunItem$shootBullet$1 = 0;
            return it;
         } else {
            PreparedProjectile var9 = ProjectileFactory.INSTANCE.prepare$superbwarfare(parameters);
            if (var9 == null) {
               return false;
            } else {
               PreparedProjectile preparedx = var9;
               if (!ProjectileFactory.INSTANCE.spawn$superbwarfare(preparedx, parameters)) {
                  return false;
               } else {
                  if (!preparedx.getVisualOnly()) {
                     UUID var10001 = preparedx.getEntity().getUUID();
                     Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
                     this.recordSpawnedProjectile(var10001);
                  }

                  return true;
               }
            }
         }
      }
   }

   private final void recordSpawnedProjectile(UUID uuid) {
      ArrayDeque collectors = this.shotProjectileCollectors.get();
      List var10000 = (List)collectors.peekLast();
      if (var10000 != null) {
         var10000.add(uuid);
      }

      if (collectors.isEmpty()) {
         this.shotProjectileCollectors.remove();
      }
   }

   private final <T> T withProjectileCollector(List<UUID> projectiles, Function0<? extends T> action) {
      int $i$f$withProjectileCollector = 0;
      ArrayDeque collectors = this.shotProjectileCollectors.get();
      collectors.addLast(projectiles);

      Object var5;
      try {
         var5 = action.invoke();
      } finally {
         InlineMarker.finallyStart(1);
         collectors.removeLast();
         if (collectors.isEmpty()) {
            this.shotProjectileCollectors.remove();
         }

         InlineMarker.finallyEnd(1);
      }

      return (T)var5;
   }

   private final <T> T withProjectileShotSequence(long sequence, Function0<? extends T> action) {
      int $i$f$withProjectileShotSequence = 0;
      if (sequence <= 0L) {
         return (T)action.invoke();
      } else {
         Long previous = (Long)GunItemKt.access$getActiveProjectileShotSequence$p().get();
         GunItemKt.access$getActiveProjectileShotSequence$p().set(sequence);

         Object var6;
         try {
            var6 = action.invoke();
         } finally {
            InlineMarker.finallyStart(1);
            if (previous == null) {
               GunItemKt.access$getActiveProjectileShotSequence$p().remove();
            } else {
               GunItemKt.access$getActiveProjectileShotSequence$p().set(previous);
            }

            InlineMarker.finallyEnd(1);
         }

         return (T)var6;
      }
   }

   private final GunItem.ShotSequenceReservation reserveProjectileShotSequence(ShootParameters parameters, ResourceLocation profileId) {
      Entity var10000 = parameters.ammoSupplier;
      if (parameters.ammoSupplier == null) {
         var10000 = parameters.shooter;
         if (parameters.shooter == null) {
            return null;
         }
      }

      Entity source = var10000;
      if (profileId == null) {
         return null;
      } else {
         CompoundTag sequences = source.getPersistentData().getCompound("SBWProjectileShotSequences");
         String var11 = profileId.toString();
         Intrinsics.checkNotNullExpressionValue(var11, "toString(...)");
         String key = var11;
         long previous = RangesKt.coerceAtLeast(sequences.getLong(key), 0L);
         long next = previous == Long.MAX_VALUE ? 1L : previous + 1L;
         sequences.putLong(key, next);
         source.getPersistentData().put("SBWProjectileShotSequences", (Tag)sequences);
         return new GunItem.ShotSequenceReservation(source, key, previous, next);
      }
   }

   private final void rollbackProjectileShotSequence(GunItem.ShotSequenceReservation reservation) {
      if (reservation != null) {
         CompoundTag sequences = reservation.getSource().getPersistentData().getCompound("SBWProjectileShotSequences");
         if (sequences.getLong(reservation.getKey()) == reservation.getNext()) {
            if (reservation.getPrevious() > 0L) {
               sequences.putLong(reservation.getKey(), reservation.getPrevious());
            } else {
               sequences.remove(reservation.getKey());
            }

            reservation.getSource().getPersistentData().put("SBWProjectileShotSequences", (Tag)sequences);
         }
      }
   }

   private final ResourceLocation resolvedProjectileProfileId(ProjectileInfo projectileInfo) {
      return ProjectileFactoryKt.resolvedProfileId(projectileInfo);
   }

   public boolean shootRay(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      Entity shooter = parameters.shooter;
      ServerLevel level = parameters.level;
      GunData data = parameters.data;
      Vec3 shootPosition = parameters.shootPosition;
      Vec3 shootDirection = parameters.shootDirection;
      if (shooter == null) {
         return false;
      } else {
         int range = data.get(GunProp.RANGE).intValue();
         Entity target = null;
         double distance = range * range;
         BlockHitResult blockHitResult = shooter.level()
            .clip(new ClipContext(shootPosition, shootPosition.add(shootDirection.scale(range)), Block.VISUAL, Fluid.NONE, shooter));
         BlockPos blockPos = blockHitResult.getBlockPos();
         BlockState state = level.getBlockState(blockPos);
         Vec3 pos = null;
         if (state.canOcclude()) {
            pos = blockHitResult.getLocation();
         }

         Vec3 toVec = shootPosition.add(shootDirection.x * range, shootDirection.y * range, shootDirection.z * range);
         AABB aabb = shooter.getBoundingBox().expandTowards(shootDirection.scale(range)).inflate(1.0);
         EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(shooter, shootPosition, toVec, aabb, GunItem::shootRay$lambda$22, distance);
         Vec3 hitPos = null;
         if (entityHitResult != null) {
            hitPos = entityHitResult.getLocation();
            target = entityHitResult.getEntity();
         }

         if (pos != null && hitPos != null) {
            if (shootPosition.distanceToSqr(pos) < shootPosition.distanceToSqr(hitPos)) {
               Intrinsics.checkNotNull(blockHitResult);
               this.onRayHitBlock(shooter, level, target, data, shootDirection, blockHitResult, pos);
            } else {
               this.rayHitEntity(shooter, target, level, data, hitPos, shootPosition, shootDirection);
            }

            return true;
         } else {
            Entity var20 = shooter.getVehicle();
            VehicleEntity vehicle = var20 instanceof VehicleEntity ? (VehicleEntity)var20 : null;
            if (vehicle != null) {
               vehicle.setLaserLength(range);
               vehicle.setLaserScale(data.get(GunProp.SHOOT_ANIMATION_TIME).intValue());
            }

            if (hitPos != null) {
               this.rayHitEntity(shooter, target, level, data, hitPos, shootPosition, shootDirection);
               return true;
            } else if (pos != null) {
               Intrinsics.checkNotNull(blockHitResult);
               this.onRayHitBlock(shooter, level, target, data, shootDirection, blockHitResult, pos);
               return true;
            } else {
               return true;
            }
         }
      }
   }

   protected final void rayHitEntity(
      @Nullable Entity shooter,
      @Nullable Entity target,
      @NotNull ServerLevel level,
      @NotNull GunData data,
      @NotNull Vec3 hitPos,
      @Nullable Vec3 shootPosition,
      @Nullable Vec3 shootDirection
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(hitPos, "hitPos");
      if (target != null && target.isAlive()) {
         Vec3 hitBoxPos = hitPos.subtract(target.position());
         GunItem.Companion var10000 = Companion;
         Intrinsics.checkNotNull(hitBoxPos);
         EntityResult res = var10000.getEntityResult(target, hitBoxPos, hitPos);
         this.onRayHitEntity(shooter, level, data, res, shootPosition, shootDirection);
      }
   }

   public void onRayHitBlock(
      @Nullable Entity shooter,
      @NotNull ServerLevel level,
      @Nullable Entity target,
      @NotNull GunData data,
      @Nullable Vec3 shootDirection,
      @NotNull BlockHitResult result,
      @NotNull Vec3 pos
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(result, "result");
      Intrinsics.checkNotNullParameter(pos, "pos");
      BlockPos blockPos = result.getBlockPos();
      if (target == null) {
         Direction var10002 = result.getDirection();
         Intrinsics.checkNotNullExpressionValue(var10002, "getDirection(...)");
         Intrinsics.checkNotNull(blockPos);
         BulletDecalOption bulletDecalOption = new BulletDecalOption(var10002, blockPos, 0.9F, 0.0F, 0.0F);
         ParticleTool.sendParticle(level, bulletDecalOption, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0, true);
      }

      level.playSound(null, pos.x, pos.y, pos.z, this.getRayHitBlockSound(data), SoundSource.BLOCKS, 0.7F, (float)((2 * Math.random() - 1) * 0.05F + 1.0F));
   }

   @NotNull
   public SoundEvent getRayHitBlockSound(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      SoundEvent var10000 = SoundEvents.EMPTY;
      Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
      return var10000;
   }

   @NotNull
   public SoundEvent getRayHitEntitySound(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      SoundEvent var10000 = SoundEvents.EMPTY;
      Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
      return var10000;
   }

   public void onRayHitEntity(
      @Nullable Entity shooter,
      @NotNull ServerLevel level,
      @NotNull GunData data,
      @NotNull EntityResult result,
      @Nullable Vec3 shootPosition,
      @Nullable Vec3 shootDirection
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(result, "result");
      Entity target = result.getEntity();
      float damage = (float)data.get(GunProp.DAMAGE).doubleValue();
      float headshot = (float)data.get(GunProp.HEADSHOT).doubleValue();
      int type = 0;
      if (target instanceof LivingEntity) {
         ICustomKnockback iCustomKnockback = ICustomKnockback.Companion.getInstance((LivingEntity)target);
         iCustomKnockback.superbWarfare$setKnockbackStrength(0.0);
         if (result.isHeadshot()) {
            RegistryAccess var10001 = level.registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserHeadshotDamage(var10001, null, shooter), damage * headshot);
            type = 1;
         } else if (result.isLegShot()) {
            RegistryAccess var12 = level.registryAccess();
            Intrinsics.checkNotNullExpressionValue(var12, "registryAccess(...)");
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserDamage(var12, null, shooter), damage * 0.5F);
         } else {
            RegistryAccess var13 = level.registryAccess();
            Intrinsics.checkNotNullExpressionValue(var13, "registryAccess(...)");
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserDamage(var13, null, shooter), damage);
         }

         target.invulnerableTime = 0;
         iCustomKnockback.superbWarfare$resetKnockbackStrength();
      } else {
         if (result.isHeadshot()) {
            RegistryAccess var14 = level.registryAccess();
            Intrinsics.checkNotNullExpressionValue(var14, "registryAccess(...)");
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserHeadshotDamage(var14, null, shooter), damage * headshot);
            type = 1;
         } else if (result.isLegShot()) {
            RegistryAccess var15 = level.registryAccess();
            Intrinsics.checkNotNullExpressionValue(var15, "registryAccess(...)");
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserDamage(var15, null, shooter), damage * 0.5F);
         } else {
            RegistryAccess var16 = level.registryAccess();
            Intrinsics.checkNotNullExpressionValue(var16, "registryAccess(...)");
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserDamage(var16, null, shooter), damage);
         }

         if (target instanceof VehicleEntity) {
            type = 3;
         }
      }

      if (shooter instanceof ServerPlayer) {
         ((ServerPlayer)shooter)
            .level()
            .playSound(
               null,
               ((ServerPlayer)shooter).blockPosition(),
               result.isHeadshot() ? (SoundEvent)ModSounds.HEADSHOT.get() : (SoundEvent)ModSounds.INDICATION.get(),
               SoundSource.VOICE,
               0.1F,
               1.0F
            );
         MinecraftUtil.sendPacket((Player)shooter, new ClientIndicatorMessage(type, 5));
      }

      level.playSound(
         null,
         result.getHitPos().x,
         result.getHitPos().y,
         result.getHitPos().z,
         this.getRayHitEntitySound(data),
         SoundSource.PLAYERS,
         0.7F,
         (float)((2 * Math.random() - 1) * 0.05F + 1.0F)
      );
   }

   @NotNull
   protected final Vec3 randomVec(@NotNull Vec3 vec3, double spread) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      Vec3 var10000 = vec3.normalize()
         .add(this.random.triangle(0.0, 0.0172275 * spread), this.random.triangle(0.0, 0.0172275 * spread), this.random.triangle(0.0, 0.0172275 * spread));
      Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      return var10000;
   }

   public boolean canEditAttachments(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.get(GunProp.AMMO_CONSUMER).size() > 1;
   }

   public boolean enableShootTimer() {
      return false;
   }

   public void onChangeSlot(@NotNull GunData data, @NotNull Entity ammoSupplier) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(ammoSupplier, "ammoSupplier");
      if (ammoSupplier instanceof ServerPlayer) {
         GunShotPairing.INSTANCE.release((ServerPlayer)ammoSupplier);
      }

      if (data.get(GunProp.WITHDRAW_AMMO_WHEN_CHANGE_SLOT)) {
         data.withdrawAmmo(ammoSupplier);
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Nullable
   @Override
   public Screen getItemScreen(@NotNull ItemStack stack, @NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      return ClientEventHandler.canOpenEditScreen(stack, hand)
            && stack.getItem() instanceof GunItem
            && this.canEditAttachments(GunData.Companion.from$default(GunData.Companion, stack, null, 2, null))
         ? new WeaponEditScreen(stack)
         : null;
   }

   public void tick(@Nullable Entity shooter, @NotNull GunData data, boolean inMainHand) {
      Intrinsics.checkNotNullParameter(data, "data");
   }

   @NotNull
   public DefaultGunData getDefaultData(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return GunData.Companion.getDefault(data.id);
   }

   @NotNull
   public LazyOptional<IEnergyStorage> getEnergyProvider(@NotNull GunData data, @Nullable Entity ammoSupplier) {
      Intrinsics.checkNotNullParameter(data, "data");
      LazyOptional var10000 = data.stack.getCapability(ForgeCapabilities.ENERGY);
      Intrinsics.checkNotNullExpressionValue(var10000, "getCapability(...)");
      return var10000;
   }

   private static final ArrayDeque shotProjectileCollectors$lambda$0() {
      return new ArrayDeque<>();
   }

   private static final int initCapabilities$lambda$5$lambda$2(ItemStack var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      return 0;
   }

   private static final int initCapabilities$lambda$5$lambda$3(ItemStack var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      return -1;
   }

   private static final int initCapabilities$lambda$5$lambda$4(ItemStack var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      return -1;
   }

   private static final IEnergyStorage initCapabilities$lambda$5(ItemStack $stack) {
      Intrinsics.checkNotNullParameter($stack, "$stack");
      return (IEnergyStorage)(
         new ItemEnergyStorage(
            $stack, s -> GunItem.initCapabilities$lambda$5$lambda$2(s), s -> GunItem.initCapabilities$lambda$5$lambda$3(s), s -> GunItem.initCapabilities$lambda$5$lambda$4(s)
         )
      );
   }

   private static final int initCapabilities$lambda$9$lambda$6(ItemStack $stack, ItemStack var1) {
      Intrinsics.checkNotNullParameter($stack, "$stack");
      Intrinsics.checkNotNullParameter(var1, "<unused var>");
      return ((Number)GunData.Companion.get$default(GunData.Companion, $stack, GunProp.MAX_ENERGY, false, 4, null)).intValue();
   }

   private static final int initCapabilities$lambda$9$lambda$7(ItemStack $stack, ItemStack var1) {
      Intrinsics.checkNotNullParameter($stack, "$stack");
      Intrinsics.checkNotNullParameter(var1, "<unused var>");
      return ((Number)GunData.Companion.get$default(GunData.Companion, $stack, GunProp.MAX_RECEIVE_ENERGY, false, 4, null)).intValue();
   }

   private static final int initCapabilities$lambda$9$lambda$8(ItemStack $stack, ItemStack var1) {
      Intrinsics.checkNotNullParameter($stack, "$stack");
      Intrinsics.checkNotNullParameter(var1, "<unused var>");
      return ((Number)GunData.Companion.get$default(GunData.Companion, $stack, GunProp.MAX_EXTRACT_ENERGY, false, 4, null)).intValue();
   }

   private static final IEnergyStorage initCapabilities$lambda$9(ItemStack $stack) {
      Intrinsics.checkNotNullParameter($stack, "$stack");
      return (IEnergyStorage)(
         new ItemEnergyStorage(
            $stack, _a0 -> GunItem.initCapabilities$lambda$9$lambda$6($stack, _a0), _a0 -> GunItem.initCapabilities$lambda$9$lambda$7($stack, _a0), _a0 -> GunItem.initCapabilities$lambda$9$lambda$8($stack, _a0)
         )
      );
   }

   private static final Boolean isBarVisible$lambda$10(IEnergyStorage cap) {
      Intrinsics.checkNotNullParameter(cap, "cap");
      return cap.getEnergyStored() > 0 && cap.getMaxEnergyStored() > 0;
   }

   private static final Boolean isBarVisible$lambda$11(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final Integer getBarWidth$lambda$12(IEnergyStorage obj) {
      Intrinsics.checkNotNullParameter(obj, "obj");
      return obj.getEnergyStored();
   }

   private static final Integer getBarWidth$lambda$13(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Integer)$tmp0.invoke(p0);
   }

   private static final void afterShoot$lambda$14(Entity $shooter, LivingEntity p) {
      Intrinsics.checkNotNull(p);
      p.broadcastBreakEvent(((LivingEntity)$shooter).getUsedItemHand());
   }

   private static final ShotResult shootWithResult$buildShotResult(
      ResourceLocation projectileProfileId, ShootParameters $parameters, List<UUID> spawnedProjectiles, ShotStatus status, ShotRejectionReason reason
   ) {
      return new ShotResult(
         status, reason, null, projectileProfileId, $parameters.shootPosition, $parameters.shootDirection, CollectionsKt.toList(spawnedProjectiles)
      );
   }

   private static final boolean shootWithResult$lambda$17$lambda$16$lambda$15(GunItem this$0, ShootParameters $parameters) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($parameters, "$parameters");
      return this$0.shootBullet($parameters);
   }

   private static final boolean shootRay$lambda$22(Entity p) {
      return !p.isSpectator() && p.isAlive();
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      protected final EntityResult getEntityResult(@NotNull Entity target, @NotNull Vec3 hitBoxPos, @NotNull Vec3 hitPos) {
         Intrinsics.checkNotNullParameter(target, "target");
         Intrinsics.checkNotNullParameter(hitBoxPos, "hitBoxPos");
         Intrinsics.checkNotNullParameter(hitPos, "hitPos");
         boolean headshot = false;
         boolean legShot = false;
         float eyeHeight = target.getEyeHeight();
         float bodyHeight = target.getBbHeight();
         if (target instanceof LivingEntity) {
            if (eyeHeight - 0.25 < hitBoxPos.y && hitBoxPos.y < eyeHeight + 0.3) {
               headshot = true;
            }

            if (hitBoxPos.y < 0.33 * bodyHeight) {
               legShot = true;
            }
         }

         return new EntityResult(target, hitPos, headshot, legShot, null);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class ShotSequenceReservation {
      @NotNull
      private final Entity source;
      @NotNull
      private final String key;
      private final long previous;
      private final long next;

      public ShotSequenceReservation(@NotNull Entity source, @NotNull String key, long previous, long next) {
         super();
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(key, "key");
         this.source = source;
         this.key = key;
         this.previous = previous;
         this.next = next;
      }

      @NotNull
      public final Entity getSource() {
         return this.source;
      }

      @NotNull
      public final String getKey() {
         return this.key;
      }

      public final long getPrevious() {
         return this.previous;
      }

      public final long getNext() {
         return this.next;
      }

      @NotNull
      public final Entity component1() {
         return this.source;
      }

      @NotNull
      public final String component2() {
         return this.key;
      }

      public final long component3() {
         return this.previous;
      }

      public final long component4() {
         return this.next;
      }

      @NotNull
      public final GunItem.ShotSequenceReservation copy(@NotNull Entity source, @NotNull String key, long previous, long next) {
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(key, "key");
         return new GunItem.ShotSequenceReservation(source, key, previous, next);
      }

      // $VF: synthetic method
      public static GunItem.ShotSequenceReservation copy$default(
         GunItem.ShotSequenceReservation var0, Entity var1, String var2, long var3, long var5, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.source;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.key;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.previous;
         }

         if ((var7 & 8) != 0) {
            var5 = var0.next;
         }

         return var0.copy(var1, var2, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "ShotSequenceReservation(source=" + this.source + ", key=" + this.key + ", previous=" + this.previous + ", next=" + this.next + ")";
      }

      @Override
      public int hashCode() {
         int result = this.source.hashCode();
         result = result * 31 + this.key.hashCode();
         result = result * 31 + Long.hashCode(this.previous);
         return result * 31 + Long.hashCode(this.next);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GunItem.ShotSequenceReservation var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.source, var2.source)) {
            return false;
         } else if (!Intrinsics.areEqual(this.key, var2.key)) {
            return false;
         } else {
            return this.previous != var2.previous ? false : this.next == var2.next;
         }
      }
   }
}
