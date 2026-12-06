package com.atsuishio.superbwarfare.event;

import com.atsuishio.superbwarfare.api.event.PreKillEvent;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleScreenEffects;
import com.atsuishio.superbwarfare.capability.ModCapabilities;
import com.atsuishio.superbwarfare.capability.player.PlayerVariable;
import com.atsuishio.superbwarfare.config.common.GameplayConfig;
import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SoundInfo;
import com.atsuishio.superbwarfare.data.gun.value.ReloadState;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.entity.mixin.ExplosionAccess;
import com.atsuishio.superbwarfare.entity.mixin.ICustomKnockback;
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModAttributes;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModPerks;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.ammo.AmmoBoxItemKt;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.network.message.receive.DrawClientMessage;
import com.atsuishio.superbwarfare.network.message.receive.LivingGunKillMessage;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.DamageTypeTool;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.GunsTool;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent.Applicable;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.level.ExplosionEvent.Detonate;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber
public final class LivingEventHandler {
   @NotNull
   public static final LivingEventHandler INSTANCE = new LivingEventHandler();

   private LivingEventHandler() {
   }

   @SubscribeEvent
   public static void __sub_onLivingChangeTargetEvent_1(@NotNull LivingChangeTargetEvent event) {
      INSTANCE.onLivingChangeTargetEvent(event);
   }

   public final void onLivingChangeTargetEvent(@NotNull LivingChangeTargetEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity entity = event.getEntity();
      Entity vehicle = entity.getVehicle();
      if (entity instanceof Mob && vehicle instanceof VehicleEntity) {
         if (Intrinsics.areEqual(entity, ((VehicleEntity)vehicle).getNthEntity(((VehicleEntity)vehicle).getTurretControllerIndex()))) {
            if (event.getNewTarget() != null) {
               ((VehicleEntity)vehicle).setAiTurretTargetUUID(event.getNewTarget().getStringUUID());
            } else {
               ((VehicleEntity)vehicle).setAiTurretTargetUUID("undefined");
            }
         }

         if (Intrinsics.areEqual(entity, ((VehicleEntity)vehicle).getNthEntity(((VehicleEntity)vehicle).getPassengerWeaponStationControllerIndex()))) {
            if (event.getNewTarget() != null) {
               ((VehicleEntity)vehicle).setAiPassengerWeaponTargetUUID(event.getNewTarget().getStringUUID());
            } else {
               ((VehicleEntity)vehicle).setAiPassengerWeaponTargetUUID("undefined");
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onEntityAttacked_2(@NotNull LivingAttackEvent event) {
      INSTANCE.onEntityAttacked(event);
   }

   public final void onEntityAttacked(@NotNull LivingAttackEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      DamageSource source = event.getSource();
      LivingEntity var10000 = event.getEntity();
      if (var10000 != null) {
         LivingEntity entity = var10000;
         Entity vehicle = entity.getVehicle();
         if (!source.is(ModDamageTypes.VEHICLE_EXPLOSION)
            && !source.is(ModDamageTypes.AIR_CRASH)
            && vehicle instanceof VehicleEntity
            && ((VehicleEntity)vehicle).isEnclosed((Entity)entity)) {
            if (!source.is(ModTags.DamageTypes.VEHICLE_NOT_ABSORB)) {
               VehicleEntity var5 = (VehicleEntity)vehicle;
               Intrinsics.checkNotNull(source);
               var5.hurt(source, event.getAmount());
            }

            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onEntityHurt_3(@NotNull LivingHurtEvent event) {
      INSTANCE.onEntityHurt(event);
   }

   public final void onEntityHurt(@NotNull LivingHurtEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getEntity() != null) {
         this.handleVehicleHurt(event);
         this.handleGunPerksWhenHurt(event);
         this.renderDamageIndicator(event);
         this.reduceDamage(event);
         this.giveExpToWeapon(event);
         this.handleGunLevels(event);
      }
   }

   @SubscribeEvent
   public static void __sub_onEntityDeath_4(@NotNull LivingDeathEvent event) {
      INSTANCE.onEntityDeath(event);
   }

   public final void onEntityDeath(@NotNull LivingDeathEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getEntity() != null) {
         this.killIndication(event);
         this.handleGunPerksWhenDeath(event);
         this.handlePlayerKillEntity(event);
         this.giveKillExpToWeapon(event);
      }
   }

   public final void handleVehicleHurt(@NotNull LivingHurtEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity entity = event.getEntity();
      Entity vehicle = entity.getVehicle();
      if (vehicle instanceof VehicleEntity) {
         DamageSource source = event.getSource();
         if (source.is(ModTags.DamageTypes.VEHICLE_IGNORE)) {
            return;
         }

         if (((VehicleEntity)vehicle).isEnclosed((Entity)entity)) {
            if (!source.is(ModDamageTypes.VEHICLE_EXPLOSION) && !source.is(ModDamageTypes.AIR_CRASH)) {
               event.setCanceled(true);
            }
         } else if (!((VehicleEntity)vehicle).exposesPassengerToFire((Entity)entity)) {
            if (!source.is(ModTags.DamageTypes.VEHICLE_NOT_ABSORB)) {
               VehicleEntity var10000 = (VehicleEntity)vehicle;
               Intrinsics.checkNotNull(source);
               var10000.hurt(source, 0.7F * event.getAmount());
            }

            event.setAmount(event.getAmount() * 0.3F);
         }
      }
   }

   private final void reduceDamage(LivingHurtEvent event) {
      DamageSource source = event.getSource();
      LivingEntity var10000 = event.getEntity();
      if (var10000 != null) {
         LivingEntity entity = var10000;
         Entity var15 = source.getEntity();
         if (var15 != null) {
            Entity sourceEntity = var15;
            if (!sourceEntity.level().isClientSide) {
               float amount = event.getAmount();
               float damage = amount;
               ItemStack stack = sourceEntity instanceof LivingEntity ? ((LivingEntity)sourceEntity).getMainHandItem() : ItemStack.EMPTY;
               Intrinsics.checkNotNull(source);
               if (DamageTypeTool.isGunDamage(source) && stack.getItem() instanceof GunItem) {
                  GunData.Companion var16 = GunData.Companion;
                  Intrinsics.checkNotNull(stack);
                  GunData data = GunData.Companion.from$default(var16, stack, null, 2, null);
                  double distance = entity.position().distanceTo(sourceEntity.position());
                  damage = (float)this.reduceDamageByDistance(amount, distance, data.getDamageReduceRate(), data.getDamageReduceMinDistance());
               }

               ItemStack armor = entity.getItemBySlot(EquipmentSlot.CHEST);
               CompoundTag tag = armor.getTag();
               if (!Intrinsics.areEqual(armor, ItemStack.EMPTY) && tag != null && tag.contains("ArmorPlate")) {
                  double armorValue = armor.getOrCreateTag().getDouble("ArmorPlate");
                  armor.getOrCreateTag().putDouble("ArmorPlate", RangesKt.coerceAtLeast(armorValue - damage, 0.0));
                  damage = (float)RangesKt.coerceAtLeast(damage - armorValue, 0.0);
               }

               if (source.is(ModTags.DamageTypes.PROJECTILE) || source.is(DamageTypes.MOB_PROJECTILE)) {
                  damage *= 1 - 0.8F * (float)RangesKt.coerceIn(entity.getAttributeValue((Attribute)ModAttributes.BULLET_RESISTANCE.get()), 0.0, 1.0);
               }

               if (source.is(ModTags.DamageTypes.PROJECTILE_ABSOLUTE)) {
                  damage *= 1 - 0.2F * (float)RangesKt.coerceIn(entity.getAttributeValue((Attribute)ModAttributes.BULLET_RESISTANCE.get()), 0.0, 1.0);
               }

               if (source.is(ModDamageTypes.PROJECTILE_EXPLOSION)
                  || source.is(ModDamageTypes.MINE)
                  || source.is(ModDamageTypes.PROJECTILE_HIT)
                  || source.is(ModDamageTypes.CUSTOM_EXPLOSION)
                  || source.is(DamageTypes.EXPLOSION)
                  || source.is(DamageTypes.PLAYER_EXPLOSION)) {
                  damage *= 1 - 0.3F * (float)RangesKt.coerceIn(entity.getAttributeValue((Attribute)ModAttributes.BULLET_RESISTANCE.get()), 0.0, 1.0);
               }

               event.setAmount(damage);
               if (entity instanceof TargetEntity && sourceEntity instanceof Player) {
                  if (source.is(ModDamageTypes.BEAST)) {
                     damage = Float.POSITIVE_INFINITY;
                  }

                  Player var17 = (Player)sourceEntity;
                  Object[] var14 = new Object[]{
                     FormatTool.format2D(damage, ""), FormatTool.format1D(entity.position().distanceTo(sourceEntity.position()), "m")
                  };
                  var17.displayClientMessage((Component)Component.translatable("tips.superbwarfare.target.damage", var14), false);
               }
            }
         }
      }
   }

   private final double reduceDamageByDistance(double amount, double distance, double rate, double minDistance) {
      return amount / (1 + rate * RangesKt.coerceAtLeast(0.0, distance - minDistance));
   }

   private final void giveExpToWeapon(LivingHurtEvent event) {
      DamageSource var10000 = event.getSource();
      if (var10000 != null) {
         DamageSource source = var10000;
         Entity entity = source.getEntity();
         LivingEntity var9 = entity instanceof LivingEntity ? (LivingEntity)entity : null;
         if ((entity instanceof LivingEntity ? (LivingEntity)entity : null) != null) {
            LivingEntity sourceEntity = var9;
            ItemStack stack = sourceEntity.getMainHandItem();
            if (stack.getItem() instanceof GunItem) {
               LivingEntity entityx = event.getEntity();
               if (!entityx.getType().is(ModTags.EntityTypes.NO_EXPERIENCE)) {
                  GunData.Companion var10 = GunData.Companion;
                  Intrinsics.checkNotNull(stack);
                  GunData data = GunData.Companion.from$default(var10, stack, null, 2, null);
                  float amount = RangesKt.coerceAtMost(0.5F * event.getAmount(), entityx.getMaxHealth());
                  if (source.is(ModDamageTypes.PROJECTILE_EXPLOSION)
                     && (
                        data.get(GunProp.EXPLOSION_DAMAGE).doubleValue() > 0.0
                           || GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).perk.getLevel(ModPerks.HE_BULLET) > 0
                     )) {
                     data.exp.set(data.exp.get() + amount);
                  }

                  if (DamageTypeTool.isGunDamage(source) || source.is(DamageTypes.PLAYER_ATTACK)) {
                     data.exp.set(data.exp.get() + amount);
                     data.save();
                  }
               }
            }
         }
      }
   }

   private final void giveKillExpToWeapon(LivingDeathEvent event) {
      DamageSource var10000 = event.getSource();
      if (var10000 != null) {
         DamageSource source = var10000;
         Entity entity = source.getEntity();
         LivingEntity var16 = entity instanceof LivingEntity ? (LivingEntity)entity : null;
         if ((entity instanceof LivingEntity ? (LivingEntity)entity : null) != null) {
            LivingEntity sourceEntity = var16;
            ItemStack stack = sourceEntity.getMainHandItem();
            if (stack.getItem() instanceof GunItem) {
               LivingEntity entityx = event.getEntity();
               if (!entityx.getType().is(ModTags.EntityTypes.NO_EXPERIENCE)) {
                  GunData.Companion var17 = GunData.Companion;
                  Intrinsics.checkNotNull(stack);
                  GunData data = GunData.Companion.from$default(var17, stack, null, 2, null);
                  double amount = 20 + (double)2 * entityx.getMaxHealth();
                  if (source.is(ModDamageTypes.PROJECTILE_EXPLOSION)
                     && (
                        data.get(GunProp.EXPLOSION_DAMAGE).doubleValue() > 0.0
                           || GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).perk.getLevel(ModPerks.HE_BULLET) > 0
                     )) {
                     data.exp.add(amount);
                  }

                  if (DamageTypeTool.isGunDamage(source) || source.is(DamageTypes.PLAYER_ATTACK)) {
                     data.exp.add(amount);
                  }

                  int level = data.level.get();
                  double exp = data.exp.get();
                  double upgradeExpNeeded = 20 * Math.pow(level, 2) + 160 * level + 20;

                  while (exp >= upgradeExpNeeded) {
                     exp -= upgradeExpNeeded;
                     level = data.level.get() + 1;
                     upgradeExpNeeded = 20 * Math.pow(level, 2) + 160 * level + 20;
                     data.exp.set(exp);
                     data.level.set(level);
                  }

                  data.save();
               }
            }
         }
      }
   }

   private final void handleGunLevels(LivingHurtEvent event) {
      DamageSource var10000 = event.getSource();
      if (var10000 != null) {
         DamageSource source = var10000;
         Entity entity = source.getEntity();
         LivingEntity var14 = entity instanceof LivingEntity ? (LivingEntity)entity : null;
         if ((entity instanceof LivingEntity ? (LivingEntity)entity : null) != null) {
            LivingEntity sourceEntity = var14;
            ItemStack stack = sourceEntity.getMainHandItem();
            if (stack.getItem() instanceof GunItem) {
               LivingEntity entityx = event.getEntity();
               if (!entityx.getType().is(ModTags.EntityTypes.NO_EXPERIENCE)) {
                  GunData.Companion var15 = GunData.Companion;
                  Intrinsics.checkNotNull(stack);
                  GunData data = GunData.Companion.from$default(var15, stack, null, 2, null);
                  int level = data.level.get();
                  double exp = data.exp.get();
                  double upgradeExpNeeded = 20 * Math.pow(level, 2) + 160 * level + 20;

                  while (exp >= upgradeExpNeeded) {
                     exp -= upgradeExpNeeded;
                     level = data.level.get() + 1;
                     upgradeExpNeeded = 20 * Math.pow(level, 2) + 160 * level + 20;
                     data.exp.set(exp);
                     data.level.set(level);
                  }

                  data.save();
               }
            }
         }
      }
   }

   private final void killIndication(LivingDeathEvent event) {
      if ((Boolean)MiscConfig.SEND_KILL_FEEDBACK.get()) {
         DamageSource source = event.getSource();
         Entity var10000 = source.getEntity();
         if (var10000 != null) {
            Entity sourceEntity = var10000;
            if (!(Boolean)GameplayConfig.GLOBAL_INDICATION.get()) {
               Intrinsics.checkNotNull(source);
               if (!DamageTypeTool.isModDamage(source)) {
                  return;
               }
            }

            if (!sourceEntity.level().isClientSide() && sourceEntity instanceof ServerPlayer) {
               LivingEntity var10002 = (LivingEntity)sourceEntity;
               Intrinsics.checkNotNull(source);
               LivingEntity var10004 = event.getEntity();
               Intrinsics.checkNotNullExpressionValue(var10004, "getEntity(...)");
               if (MinecraftUtil.postEvent(new PreKillEvent.Indicator(var10002, source, var10004))) {
                  return;
               }

               ServerPlayer var4 = (ServerPlayer)sourceEntity;
               Object var10001 = ModSounds.TARGET_DOWN.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               SoundTool.playLocalSound(var4, (SoundEvent)var10001, 3.0F, 1.0F);
               MinecraftUtil.sendPacketTo((Player)sourceEntity, new ClientIndicatorMessage(2, 8));
            }
         }
      }
   }

   private final void renderDamageIndicator(LivingHurtEvent event) {
      if (event.getEntity() != null) {
         DamageSource source = event.getSource();
         Entity var10000 = source.getEntity();
         if (var10000 != null) {
            Entity sourceEntity = var10000;
            if (sourceEntity instanceof ServerPlayer
               && (
                  source.is(DamageTypes.EXPLOSION)
                     || source.is(DamageTypes.PLAYER_EXPLOSION)
                     || source.is(ModDamageTypes.MINE)
                     || source.is(ModDamageTypes.PROJECTILE_EXPLOSION)
               )) {
               ServerPlayer var4 = (ServerPlayer)sourceEntity;
               Object var10001 = ModSounds.INDICATION.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               SoundTool.playLocalSound(var4, (SoundEvent)var10001, 1.0F, 1.0F);
               MinecraftUtil.sendPacketTo((Player)sourceEntity, new ClientIndicatorMessage(0, 5));
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_handleChangeSlot_5(@NotNull LivingEquipmentChangeEvent event) {
      INSTANCE.handleChangeSlot(event);
   }

   public final void handleChangeSlot(@NotNull LivingEquipmentChangeEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity entity = event.getEntity();
      EquipmentSlot slot = event.getSlot();
      if (entity instanceof Player && slot == EquipmentSlot.MAINHAND) {
         if (((Player)entity).level().isClientSide) {
            return;
         }

         ItemStack var10000 = event.getFrom();
         Intrinsics.checkNotNullExpressionValue(var10000, "getFrom(...)");
         ItemStack oldStack = var10000;
         var10000 = event.getTo();
         Intrinsics.checkNotNullExpressionValue(var10000, "getTo(...)");
         ItemStack newStack = var10000;
         if (entity instanceof ServerPlayer) {
            if (newStack.getItem() instanceof GunItem) {
               this.checkCopyGuns(newStack, (Player)entity);
            }

            if (!Intrinsics.areEqual(newStack.getItem(), oldStack.getItem())
               || newStack.getTag() == null
               || oldStack.getTag() == null
               || newStack.getItem() instanceof GunItem && !GunData.Companion.from$default(GunData.Companion, newStack, null, 2, null).initialized()
               || oldStack.getItem() instanceof GunItem && !GunData.Companion.from$default(GunData.Companion, oldStack, null, 2, null).initialized()
               || newStack.getItem() instanceof GunItem
                  && oldStack.getItem() instanceof GunItem
                  && !Objects.equals(GunsTool.INSTANCE.getGunUUID(newStack), GunsTool.INSTANCE.getGunUUID(oldStack))) {
               MinecraftUtil.sendPacketTo((Player)entity, DrawClientMessage.INSTANCE);
               Item oldGun = oldStack.getItem();
               if (oldGun instanceof GunItem) {
                  GunData oldData = GunData.Companion.from$default(GunData.Companion, oldStack, null, 2, null);
                  stopGunReloadSound((ServerPlayer)entity, oldData);
                  if (oldData.get(GunProp.BOLT_ACTION_TIME).intValue() > 0) {
                     oldData.bolt.actionTimer.reset();
                  }

                  oldData.reload.setTime(0);
                  oldData.reload.setState(ReloadState.NOT_RELOADING);
                  if (oldData.get(GunProp.ITERATIVE_TIME).intValue() != 0) {
                     oldData.stopped.set(false);
                     oldData.forceStop.set(false);
                     oldData.reload.setStage(0);
                     oldData.reload.prepareTimer.reset();
                     oldData.reload.prepareLoadTimer.reset();
                     oldData.reload.iterativeLoadTimer.reset();
                     oldData.reload.finishTimer.reset();
                  }

                  if (oldStack.is((Item)ModItems.SENTINEL.get())) {
                     oldData.charge.timer.reset();
                  }

                  ((GunItem)oldGun).onChangeSlot(oldData, (Entity)entity);
                  oldData.save();
               }

               Item newItem = newStack.getItem();
               if (newItem instanceof GunItem) {
                  GunData newData = GunData.Companion.from$default(GunData.Companion, newStack, null, 2, null);
                  if (newData.get(GunProp.BOLT_ACTION_TIME).intValue() > 0) {
                     newData.bolt.actionTimer.reset();
                  }

                  newData.reload.setState(ReloadState.NOT_RELOADING);
                  newData.reload.reloadTimer.reset();
                  if (newData.get(GunProp.ITERATIVE_TIME).intValue() != 0) {
                     newData.forceStop.set(false);
                     newData.stopped.set(false);
                     newData.reload.setStage(0);
                     newData.reload.prepareTimer.reset();
                     newData.reload.prepareLoadTimer.reset();
                     newData.reload.iterativeLoadTimer.reset();
                     newData.reload.finishTimer.reset();
                  }

                  if (newStack.is((Item)ModItems.SENTINEL.get())) {
                     newData.charge.timer.reset();
                  }

                  for (Perk.Type type : Perk.Type.getEntries()) {
                     List instance = newData.perk.getInstances(type);
                     Iterable $this$forEach$iv = instance;
                     int $i$f$forEach = 0;

                     for (Object element$iv : $this$forEach$iv) {
                        PerkInstance it = (PerkInstance)element$iv;
                        int $i$a$_forEach_LivingEventHandler$handleChangeSlot$1 = 0;
                        it.perk().onChangeSlot(newData, it, (Entity)entity);
                     }
                  }

                  newData.save();
               }
            }
         }
      }
   }

   private final void checkCopyGuns(ItemStack stack, Player player) {
      GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
      if (data.initialized()) {
         UUID uuid = data.gunDataTag.getUUID("UUID");
         Iterator var10000 = player.getInventory().items.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         Iterator var5 = var10000;

         while (var5.hasNext()) {
            ItemStack item = (ItemStack)var5.next();
            if (!item.equals(stack) && item.getItem() instanceof GunItem) {
               GunData.Companion var9 = GunData.Companion;
               Intrinsics.checkNotNull(item);
               GunData itemData = GunData.Companion.from$default(var9, item, null, 2, null);
               CompoundTag dataTag = itemData.gunDataTag;
               if (dataTag.hasUUID("UUID") && dataTag.getUUID("UUID").equals(uuid)) {
                  data.gunDataTag.putUUID("UUID", UUID.randomUUID());
                  return;
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void stopGunReloadSound(@NotNull ServerPlayer player, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(data, "data");
      SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
      Iterable $this$forEach$iv = soundInfo.getCancellableSounds().list;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         String it = (String)element$iv;
         int $i$a$_forEach_LivingEventHandler$stopGunReloadSound$1 = 0;
         ResourceLocation var10000 = ResourceLocation.tryParse(it);
         if (var10000 != null) {
            ResourceLocation location = var10000;
            MinecraftUtil.sendPacket((Player)player, new ClientboundStopSoundPacket(location, SoundSource.PLAYERS));
         }
      }
   }

   private final void handlePlayerKillEntity(LivingDeathEvent event) {
      LivingEntity entity = event.getEntity();
      DamageSource source = event.getSource();
      ResourceKey damageTypeResourceKey = source.typeHolder().unwrapKey().isPresent()
         ? (ResourceKey)source.typeHolder().unwrapKey().get()
         : DamageTypes.GENERIC;
      LivingEntity attacker = null;
      Entity sourceEntity = source.getEntity();
      Entity directEntity = source.getDirectEntity();
      if (sourceEntity instanceof LivingEntity) {
         attacker = (LivingEntity)sourceEntity;
      }

      if (directEntity instanceof Projectile && ((Projectile)directEntity).getOwner() instanceof LivingEntity) {
         Entity var10000 = ((Projectile)directEntity).getOwner();
         Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type net.minecraft.world.entity.LivingEntity");
         LivingEntity owner = (LivingEntity)var10000;
         if (owner instanceof ServerPlayer) {
            attacker = owner;
         } else if (owner instanceof OwnableEntity && ((OwnableEntity)owner).getOwner() instanceof ServerPlayer) {
            attacker = owner;
         }
      }

      if (attacker != null) {
         Intrinsics.checkNotNull(source);
         Intrinsics.checkNotNull(entity);
         if (!MinecraftUtil.postEvent(new PreKillEvent.SendKillMessage(attacker, source, entity))) {
            if ((Boolean)MiscConfig.SEND_KILL_FEEDBACK.get()) {
               int var10002 = attacker.getId();
               int var10003 = entity.getId();
               boolean var10004 = DamageTypeTool.isHeadshotDamage(source);
               Intrinsics.checkNotNull(damageTypeResourceKey);
               MinecraftUtil.sendPacketToAll(new LivingGunKillMessage(var10002, var10003, var10004, damageTypeResourceKey));
            }
         }
      }
   }

   private final void handleGunPerksWhenHurt(LivingHurtEvent event) {
      DamageSource source = event.getSource();
      Intrinsics.checkNotNull(source);
      if (DamageTypeTool.isGunDamage(source) || source.is(DamageTypes.PLAYER_ATTACK)) {
         LivingEntity attacker = null;
         Entity sourceEntity = source.getEntity();
         Entity directEntity = source.getDirectEntity();
         if (sourceEntity instanceof LivingEntity) {
            attacker = (LivingEntity)sourceEntity;
         }

         if (directEntity instanceof Projectile && ((Projectile)directEntity).getOwner() instanceof LivingEntity) {
            Entity var10000 = ((Projectile)directEntity).getOwner();
            Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type net.minecraft.world.entity.LivingEntity");
            LivingEntity owner = (LivingEntity)var10000;
            if (owner instanceof ServerPlayer) {
               attacker = owner;
            } else if (owner instanceof OwnableEntity && ((OwnableEntity)owner).getOwner() instanceof ServerPlayer) {
               attacker = owner;
            }
         }

         if (attacker != null) {
            ItemStack stack = attacker.getMainHandItem();
            if (stack.getItem() instanceof GunItem) {
               float damage = 0.0F;
               damage = event.getAmount();
               GunData.Companion var20 = GunData.Companion;
               Intrinsics.checkNotNull(stack);
               GunData data = GunData.Companion.from$default(var20, stack, null, 2, null);

               for (Perk.Type type : Perk.Type.getEntries()) {
                  List instance = data.perk.getInstances(type);
                  Iterable $this$forEach$iv = instance;
                  int $i$f$forEach = 0;

                  for (Object element$iv : $this$forEach$iv) {
                     PerkInstance it = (PerkInstance)element$iv;
                     int $i$a$_forEach_LivingEventHandler$handleGunPerksWhenHurt$1 = 0;
                     if (DamageTypeTool.isGunDamage(source)) {
                        Perk var21 = it.perk();
                        LivingEntity var10004 = event.getEntity();
                        Intrinsics.checkNotNullExpressionValue(var10004, "getEntity(...)");
                        damage = var21.getModifiedDamage(damage, data, it, (Entity)var10004, source);
                        Perk var22 = it.perk();
                        var10004 = event.getEntity();
                        Intrinsics.checkNotNullExpressionValue(var10004, "getEntity(...)");
                        var22.onHurtEntity(damage, data, it, (Entity)var10004, source);
                     } else if (source.is(DamageTypes.PLAYER_ATTACK)) {
                        Perk var23 = it.perk();
                        LivingEntity var10003 = event.getEntity();
                        Intrinsics.checkNotNullExpressionValue(var10003, "getEntity(...)");
                        var23.onMeleeAttack(data, it, (Entity)var10003, source);
                     }
                  }
               }

               event.setAmount(damage);
            }
         }
      }
   }

   private final void handleGunPerksWhenDeath(LivingDeathEvent event) {
      DamageSource source = event.getSource();
      Intrinsics.checkNotNull(source);
      if (DamageTypeTool.isGunDamage(source)) {
         LivingEntity attacker = null;
         Entity sourceEntity = source.getEntity();
         Entity directEntity = source.getDirectEntity();
         if (sourceEntity instanceof LivingEntity) {
            attacker = (LivingEntity)sourceEntity;
         }

         if (directEntity instanceof Projectile && ((Projectile)directEntity).getOwner() instanceof LivingEntity) {
            Entity var10000 = ((Projectile)directEntity).getOwner();
            Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type net.minecraft.world.entity.LivingEntity");
            LivingEntity owner = (LivingEntity)var10000;
            if (owner instanceof ServerPlayer) {
               attacker = owner;
            } else if (owner instanceof OwnableEntity && ((OwnableEntity)owner).getOwner() instanceof ServerPlayer) {
               attacker = owner;
            }
         }

         if (attacker != null) {
            ItemStack stack = attacker.getMainHandItem();
            if (stack.getItem() instanceof GunItem) {
               GunData.Companion var18 = GunData.Companion;
               Intrinsics.checkNotNull(stack);
               GunData data = GunData.Companion.from$default(var18, stack, null, 2, null);

               for (Perk.Type type : Perk.Type.getEntries()) {
                  List instance = data.perk.getInstances(type);
                  Iterable $this$forEach$iv = instance;
                  int $i$f$forEach = 0;

                  for (Object element$iv : $this$forEach$iv) {
                     PerkInstance it = (PerkInstance)element$iv;
                     int $i$a$_forEach_LivingEventHandler$handleGunPerksWhenDeath$1 = 0;
                     Perk var19 = it.perk();
                     LivingEntity var10003 = event.getEntity();
                     Intrinsics.checkNotNullExpressionValue(var10003, "getEntity(...)");
                     var19.onKill(data, it, (Entity)var10003, source);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onPickup_6(@NotNull EntityItemPickupEvent event) {
      INSTANCE.onPickup(event);
   }

   public final void onPickup(@NotNull EntityItemPickupEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if ((Boolean)VehicleConfig.VEHICLE_ITEM_PICKUP.get()) {
         Player entity = event.getEntity();
         Entity stack = entity.getVehicle();
         VehicleEntity var10000 = stack instanceof VehicleEntity ? (VehicleEntity)stack : null;
         if ((stack instanceof VehicleEntity ? (VehicleEntity)stack : null) != null) {
            VehicleEntity vehicle = var10000;
            ItemEntity pickUp = event.getItem();
            if (!vehicle.level().isClientSide) {
               ItemStack stackx = pickUp.getItem().copy();
               int oldCount = stackx.getCount();
               int count = InventoryTool.insertItem(vehicle.getInventory().getItems(), stackx);
               pickUp.discard();
               if (oldCount > count && entity != null) {
                  ItemStack item = new ItemStack((ItemLike)stackx.getItem(), oldCount - count);
                  if (!entity.addItem(item)) {
                     entity.drop(item, false);
                  }
               }
            }

            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onLivingDrops_7(@NotNull LivingDropsEvent event) {
      INSTANCE.onLivingDrops(event);
   }

   public final void onLivingDrops(@NotNull LivingDropsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      this.playerDropAmmoBox(event);
      this.vehicleCollectDrops(event);
   }

   private final void playerDropAmmoBox(LivingDropsEvent event) {
      LivingEntity drop = event.getEntity();
      Player var10000 = drop instanceof Player ? (Player)drop : null;
      if ((drop instanceof Player ? (Player)drop : null) != null) {
         Player player = var10000;
         if ((Boolean)MiscConfig.DROP_AMMO_BOX.get()) {
            PlayerVariable cap = (PlayerVariable)player.getCapability(ModCapabilities.PLAYER_VARIABLE).orElse(new PlayerVariable());
            cap.watch();
            Iterable stack = (Iterable)LivingEventHandler.EntriesMappings.entries$0;
            int var6 = 0;

            for (Object var8 : stack) {
               Ammo it = (Ammo)var8;
               int $i$a$_sumOfInt_LivingEventHandler$playerDropAmmoBox$drop$1 = 0;
               int var12 = it.get(cap);
               var6 += var12;
            }

            boolean dropx = var6 > 0;
            if (dropx) {
               ItemStack stackx = new ItemStack((ItemLike)ModItems.AMMO_BOX.get());

               for (Ammo type : LivingEventHandler.EntriesMappings.entries$0) {
                  type.set(stackx, type.get(cap));
                  type.set(cap, 0);
               }

               AmmoBoxItemKt.setAmmoBoxData(stackx, AmmoBoxItemKt.getAmmoBoxData(stackx).asDrop());
               cap.sync((Entity)player);
               Collection var18 = event.getDrops();
               Intrinsics.checkNotNullExpressionValue(var18, "getDrops(...)");
               Collection var16 = var18;
               var16.add(new ItemEntity(player.level(), player.getX(), player.getY() + 1, player.getZ(), stackx));
            }
         }
      }
   }

   private final void vehicleCollectDrops(LivingDropsEvent event) {
      if ((Boolean)VehicleConfig.COLLECT_DROPS_BY_CRASHING.get()) {
         DamageSource var10000 = event.getSource();
         if (var10000 != null) {
            DamageSource source = var10000;
            if (source.is(ModDamageTypes.VEHICLE_STRIKE)) {
               Entity drops = source.getEntity();
               Player var16 = drops instanceof Player ? (Player)drops : null;
               if ((drops instanceof Player ? (Player)drops : null) != null) {
                  Player player = var16;
                  Entity removed = player.getVehicle();
                  VehicleEntity var17 = removed instanceof VehicleEntity ? (VehicleEntity)removed : null;
                  if ((removed instanceof VehicleEntity ? (VehicleEntity)removed : null) != null) {
                     VehicleEntity vehicle = var17;
                     Collection dropsx = event.getDrops();
                     ArrayList removedx = new ArrayList();
                     Intrinsics.checkNotNull(dropsx);
                     Iterable $this$forEach$iv = dropsx;
                     int $i$f$forEach = 0;

                     for (Object element$iv : $this$forEach$iv) {
                        ItemEntity it = (ItemEntity)element$iv;
                        int $i$a$_forEach_LivingEventHandler$vehicleCollectDrops$1 = 0;
                        ItemStack stack = it.getItem();
                        InventoryTool.insertItem(vehicle.getInventory().getItems(), stack);
                        if (stack.getCount() <= 0) {
                           player.drop(stack, false);
                           removedx.add(it);
                        }
                     }

                     CollectionsKt.removeAll(dropsx, CollectionsKt.toSet(removedx));
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onLivingExperienceDrop_8(@NotNull LivingExperienceDropEvent event) {
      INSTANCE.onLivingExperienceDrop(event);
   }

   public final void onLivingExperienceDrop(@NotNull LivingExperienceDropEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player var10000 = event.getAttackingPlayer();
      if (var10000 != null) {
         Player player = var10000;
         if (player.getVehicle() instanceof VehicleEntity) {
            player.giveExperiencePoints(event.getDroppedExperience());
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onKnockback_9(@NotNull LivingKnockBackEvent event) {
      INSTANCE.onKnockback(event);
   }

   public final void onKnockback(@NotNull LivingKnockBackEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      ICustomKnockback.Companion var10000 = ICustomKnockback.Companion;
      LivingEntity var10001 = event.getEntity();
      Intrinsics.checkNotNullExpressionValue(var10001, "getEntity(...)");
      ICustomKnockback knockback = var10000.getInstance(var10001);
      if (knockback.superbWarfare$getKnockbackStrength() >= 0.0) {
         event.setStrength((float)knockback.superbWarfare$getKnockbackStrength());
      }
   }

   @SubscribeEvent
   public static void __sub_onEntityFall_10(@NotNull LivingFallEvent event) {
      INSTANCE.onEntityFall(event);
   }

   public final void onEntityFall(@NotNull LivingFallEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity living = event.getEntity();
      if (living.getVehicle() instanceof VehicleEntity) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void __sub_onPreSendKillMessage_11(@NotNull PreKillEvent.SendKillMessage event) {
      INSTANCE.onPreSendKillMessage(event);
   }

   public final void onPreSendKillMessage(@NotNull PreKillEvent.SendKillMessage event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getSource().getDirectEntity() instanceof AutoAimableEntity && !(event.getTarget() instanceof Player)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void __sub_onPreIndicator_12(@NotNull PreKillEvent.Indicator event) {
      INSTANCE.onPreIndicator(event);
   }

   public final void onPreIndicator(@NotNull PreKillEvent.Indicator event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getSource().getDirectEntity() instanceof AutoAimableEntity && !(event.getTarget() instanceof Player)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void __sub_onEffectApply_13(@NotNull Applicable event) {
      INSTANCE.onEffectApply(event);
   }

   public final void onEffectApply(@NotNull Applicable event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity entity = event.getEntity();
      Entity vehicle = entity.getVehicle();
      if (VehicleScreenEffects.shields((Entity)entity) && VehicleScreenEffects.isScreenEffect(event.getEffectInstance().getEffect())) {
         event.setResult(Result.DENY);
      } else {
         if (event.getEffectInstance().getEffect().getCategory() == MobEffectCategory.HARMFUL
            && vehicle instanceof VehicleEntity
            && ((VehicleEntity)vehicle).isEnclosed(((VehicleEntity)vehicle).getSeatIndex((Entity)entity))) {
            event.setResult(Result.DENY);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stripScreenEffectsInVehicle_14(@NotNull PlayerTickEvent event) {
      INSTANCE.stripScreenEffectsInVehicle(event);
   }

   public final void stripScreenEffectsInVehicle(@NotNull PlayerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player player = event.player;
      if (event.phase == Phase.END && !player.level().isClientSide && player.tickCount % 5 == 0 && VehicleScreenEffects.shields((Entity)player)) {
         Collection var10000 = player.getActiveEffects();
         Intrinsics.checkNotNullExpressionValue(var10000, "getActiveEffects(...)");
         Iterable $this$map$iv = var10000;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            MobEffectInstance p0 = (MobEffectInstance)item$iv$iv;
            int $i$a$_map_LivingEventHandler$stripScreenEffectsInVehicle$strip$1 = 0;
            destination$iv$iv.add(p0.getEffect());
         }

         $this$map$iv = (List)destination$iv$iv;
         $i$f$map = 0;
         destination$iv$iv = new ArrayList();
         $i$f$mapTo = 0;

         for (Object element$iv$iv : $this$map$iv) {
            MobEffect p0 = (MobEffect)element$iv$iv;
            int $i$a$_filter_LivingEventHandler$stripScreenEffectsInVehicle$strip$2 = 0;
            if (VehicleScreenEffects.isScreenEffect(p0)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         for (MobEffect effect : (List<MobEffect>)destination$iv$iv) {
            player.removeEffect(effect);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onExplosionDetonate_15(@NotNull Detonate event) {
      INSTANCE.onExplosionDetonate(event);
   }

   public final void onExplosionDetonate(@NotNull Detonate event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Explosion entity = event.getExplosion();
      CustomExplosion var10000 = entity instanceof CustomExplosion ? (CustomExplosion)entity : null;
      if ((entity instanceof CustomExplosion ? (CustomExplosion)entity : null) != null) {
         CustomExplosion explosion = var10000;
         if (!explosion.usesTntModel()) {
            Iterator iterator = event.getAffectedEntities().iterator();

            while (iterator.hasNext()) {
               Object explosionRadius = iterator.next();
               VehicleEntity var24 = explosionRadius instanceof VehicleEntity ? (VehicleEntity)explosionRadius : null;
               if ((explosionRadius instanceof VehicleEntity ? (VehicleEntity)explosionRadius : null) != null) {
                  label56: {
                     VehicleEntity entityx = var24;
                     Level var25 = event.getLevel();
                     Intrinsics.checkNotNullExpressionValue(var25, "getLevel(...)");
                     if (ProjectileCollisionQueries.inScope(var25)) {
                        if (entityx.level() != event.getLevel()) {
                           break label56;
                        }

                        Level var26 = event.getLevel();
                        Intrinsics.checkNotNullExpressionValue(var26, "getLevel(...)");
                        if (!ProjectileCollisionQueries.allowsInteraction(var26, entityx.getX(), entityx.getZ())) {
                           break label56;
                        }
                     }

                     if (!explosion.ownsGroundVehicleBlast(entityx)) {
                        iterator.remove();
                        if (explosion.hasLegacyVehicleBlastDamage()) {
                           Vec3 explosionPos = explosion.getPosition();
                           float explosionRadiusx = ((ExplosionAccess)explosion).superbwarfare$getRadius() * 2.0F;
                           if (!entityx.ignoreExplosion()) {
                              double distanceRatio = Math.sqrt(entityx.distanceToSqr(explosionPos)) / explosionRadiusx;
                              if (distanceRatio <= 1.0) {
                                 double dx = entityx.getX() - explosionPos.x;
                                 double dy = entityx.getEyeY() - explosionPos.y;
                                 double dz = entityx.getZ() - explosionPos.z;
                                 double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                                 if (distance != 0.0) {
                                    float visibilityFactor = Explosion.getSeenPercent(explosionPos, entityx);
                                    double impactStrength = (1.0 - distanceRatio) * visibilityFactor;
                                    double damage = (impactStrength * impactStrength + impactStrength) / 2.0 * 7.0 * explosionRadiusx + 1.0;
                                    DamageSource var10001 = explosion.getDamageSource();
                                    Intrinsics.checkNotNullExpressionValue(var10001, "getDamageSource(...)");
                                    entityx.hurt(var10001, (float)damage);
                                 }
                              }
                           }
                        }
                     }
                     continue;
                  }

                  iterator.remove();
               }
            }
         }
      }
   }

   // $VF: synthetic class
      public class EntriesMappings {
      // $VF: synthetic field
      public static final EnumEntries<Ammo> entries$0 = EnumEntriesKt.enumEntries(Ammo.values());
   }
}
