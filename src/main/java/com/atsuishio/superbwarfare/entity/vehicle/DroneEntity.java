package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.projectile.impact.DronePayloadImpacts;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.drone_attachment.DroneAttachmentData;
import com.atsuishio.superbwarfare.entity.projectile.C4Entity;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSerializers;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.misc.MonitorItem;
import com.atsuishio.superbwarfare.tools.CameraTool;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.TagDataParser;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector3f;
import org.joml.Vector4d;

public class DroneEntity extends GeoVehicleEntity {
   private boolean payloadImpactResolved;
   public static final EntityDataAccessor<Boolean> LINKED = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> CONTROLLER = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> IS_KAMIKAZE = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Float> DELTA_X_ROT = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<String> DISPLAY_ENTITY = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<CompoundTag> DISPLAY_ENTITY_TAG = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.COMPOUND_TAG);
   public static final EntityDataAccessor<List<Float>> DISPLAY_DATA = SynchedEntityData.defineId(
      DroneEntity.class, (EntityDataSerializer)ModSerializers.FLOAT_LIST_SERIALIZER.get()
   );
   public static final EntityDataAccessor<Integer> AMMO = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> MAX_AMMO = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.INT);
   public boolean fire;
   public int collisionCoolDown;
   public double lastTickSpeed;
   public double lastTickVerticalSpeed;
   public ItemStack currentItem = ItemStack.EMPTY;
   public float pitch;
   public float pitchO;
   public int holdTickX;
   public int holdTickY;
   public int holdTickZ;

   public DroneEntity(EntityType<DroneEntity> type, Level world) {
      super(type, world);
   }

   public float getBodyPitch() {
      return this.pitch;
   }

   public void setBodyXRot(float rot) {
      this.pitch = rot;
   }

   public float getBodyPitch(float tickDelta) {
      return Mth.lerp(0.6F * tickDelta, this.pitchO, this.getBodyPitch());
   }

   public DroneEntity(EntityType<? extends DroneEntity> type, Level world, float moveX, float moveY, float moveZ) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      DroneAttachmentData data = new DroneAttachmentData();
      this.entityData.define(DELTA_X_ROT, 0.0F);
      this.entityData.define(CONTROLLER, "undefined");
      this.entityData.define(LINKED, false);
      this.entityData.define(IS_KAMIKAZE, false);
      this.entityData.define(DISPLAY_ENTITY, "");
      this.entityData
         .define(
            DISPLAY_DATA,
            List.of(
               data.scale()[0],
               data.scale()[1],
               data.scale()[2],
               data.offset()[0],
               data.offset()[1],
               data.offset()[2],
               data.rotation()[0],
               data.rotation()[1],
               data.rotation()[2],
               data.xLength,
               data.zLength,
               (float)data.tickCount
            )
         );
      this.entityData.define(DISPLAY_ENTITY_TAG, new CompoundTag());
      this.entityData.define(AMMO, 0);
      this.entityData.define(MAX_AMMO, 1);
   }

   public boolean causeFallDamage(float l, float d, @NotNull DamageSource source) {
      return false;
   }

   @Override
   public boolean shouldSendHitSounds() {
      return false;
   }

   public void setAmmo(int count) {
      this.entityData.set(AMMO, count);
   }

   public int getAmmo() {
      return (Integer)this.entityData.get(AMMO);
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Linked", (Boolean)this.entityData.get(LINKED));
      compound.putString("Controller", (String)this.entityData.get(CONTROLLER));
      compound.putInt("Ammo", this.getAmmo());
      compound.putBoolean("KamikazeMode", (Boolean)this.entityData.get(IS_KAMIKAZE));
      compound.putInt("MaxAmmo", (Integer)this.entityData.get(MAX_AMMO));
      compound.putString("DisplayEntity", (String)this.entityData.get(DISPLAY_ENTITY));
      compound.putString("DisplayEntityTag", ((CompoundTag)this.entityData.get(DISPLAY_ENTITY_TAG)).toString());
      compound.putString("DisplayData", ((List<?>)this.entityData.get(DISPLAY_DATA)).stream().map(Object::toString).collect(Collectors.joining(",")));
      CompoundTag item = new CompoundTag();
      this.currentItem.save(item);
      compound.put("Item", item);
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Linked")) {
         this.entityData.set(LINKED, compound.getBoolean("Linked"));
      }

      if (compound.contains("Controller")) {
         this.entityData.set(CONTROLLER, compound.getString("Controller"));
      }

      if (compound.contains("Ammo")) {
         this.setAmmo(compound.getInt("Ammo"));
      }

      if (compound.contains("KamikazeMode")) {
         this.entityData.set(IS_KAMIKAZE, compound.getBoolean("KamikazeMode"));
      }

      if (compound.contains("Item")) {
         this.currentItem = ItemStack.of(compound.getCompound("Item"));
      }

      if (compound.contains("MaxAmmo")) {
         this.entityData.set(MAX_AMMO, compound.getInt("MaxAmmo"));
      }

      if (compound.contains("DisplayEntity")) {
         this.entityData.set(DISPLAY_ENTITY, compound.getString("DisplayEntity"));
      }

      if (compound.contains("DisplayEntityTag")) {
         this.entityData.set(DISPLAY_ENTITY_TAG, compound.getCompound("DisplayEntityTag"));
      }

      if (compound.contains("DisplayData")) {
         this.entityData.set(DISPLAY_DATA, Arrays.stream(compound.getString("DisplayData").split(",")).map(Float::valueOf).collect(Collectors.toList()));
      }
   }

   @Override
   public int maxRepairCoolDown() {
      return -1;
   }

   @Override
   protected void beforeVehicleTick() {
      this.pitchO = this.getBodyPitch();
      this.setBodyXRot(this.pitch * 0.9F);
      super.beforeVehicleTick();
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      this.setZRot(this.getRoll() * 0.9F);
      this.lastTickSpeed = this.getDeltaMovement().length();
      this.lastTickVerticalSpeed = this.getDeltaMovement().y;
      if (this.collisionCoolDown > 0) {
         this.collisionCoolDown--;
      }

      Player controller = EntityFindUtil.findPlayer(this.level(), (String)this.entityData.get(CONTROLLER));
      if (!this.onGround() && controller != null) {
         ItemStack stack = controller.getMainHandItem();
         if (!stack.is((Item)ModItems.MONITOR.get()) || !stack.getOrCreateTag().getBoolean("Using")) {
            this.setLeftInputDown(false);
            this.setRightInputDown(false);
            this.setForwardInputDown(false);
            this.setBackInputDown(false);
            this.setUpInputDown(false);
            this.setDownInputDown(false);
         }

         if (this.tickCount % 5 == 0) {
            controller.getInventory().items.stream().filter(pStack -> pStack.getItem() == ModItems.MONITOR.get()).forEach(pStack -> {
               if (pStack.getOrCreateTag().getString("LinkedDrone").equals(this.getStringUUID())) {
                  MonitorItem.getDronePos(pStack, this.position());
               }
            });
         }
      }

      if (this.isInWater()) {
         this.hurt(
            new DamageSource(this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION), controller),
            0.25F + (float)(2.0 * this.lastTickSpeed)
         );
      }

      if (this.fire && this.getAmmo() > 0) {
         if (!(Boolean)this.entityData.get(IS_KAMIKAZE)) {
            this.setAmmo(this.getAmmo() - 1);
            if (controller != null && this.level() instanceof ServerLevel) {
               this.droneDrop(controller);
            }
         } else if (controller != null) {
            if (controller.getMainHandItem().is((Item)ModItems.MONITOR.get())) {
               MonitorItem.disLink(controller.getMainHandItem(), controller);
            }

            this.hurt(
               new DamageSource(this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION), controller),
               10000.0F
            );
         }

         this.fire = false;
      }

      this.refreshDimensions();
   }

   private void droneDrop(@Nullable Player player) {
      DroneAttachmentData data = CustomData.DRONE_ATTACHMENT.get(getItemId(this.currentItem));
      if (data != null) {
         Entity dropEntity = EntityType.byString(data.dropEntity()).map(type -> type.create(this.level())).orElse(null);
         if (dropEntity != null) {
            if (player != null && dropEntity instanceof Projectile projectile) {
               projectile.setOwner(player);
            }

            CompoundTag tag = TagDataParser.parse(data.dropData(), name -> {
               if (player == null) {
                  return StringTag.valueOf(name);
               } else {
                  UUID uuid = player.getUUID();

                  return (Tag)(switch (name) {
                     case "@sbw:owner" -> NbtUtils.createUUID(uuid);
                     case "@sbw:owner_string_lower" -> StringTag.valueOf(uuid.toString().replace("-", "").toLowerCase(Locale.ROOT));
                     case "@sbw:owner_string_upper" -> StringTag.valueOf(uuid.toString().replace("-", "").toUpperCase(Locale.ROOT));
                     default -> StringTag.valueOf(name);
                  });
               }
            });
            dropEntity.load(tag);
            if (data.tntEquivalentKg > 0.0F) {
               TntEquivalents.set(dropEntity, data.tntEquivalentKg);
            }

            float[] dropPos = data.dropPosition();
            dropEntity.setPos(this.getX() + dropPos[0], this.getY() + dropPos[1], this.getZ() + dropPos[2]);
            Vec3 vec3 = new Vec3(0.2 * this.getDeltaMovement().x, 0.2 * this.getDeltaMovement().y, 0.2 * this.getDeltaMovement().z);
            dropEntity.setDeltaMovement(vec3);
            double d0 = vec3.horizontalDistance();
            dropEntity.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI));
            dropEntity.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI));
            dropEntity.yRotO = dropEntity.getYRot();
            dropEntity.xRotO = dropEntity.getXRot();
            this.level().addFreshEntity(dropEntity);
         }
      }
   }

   @NotNull
   @Override
   public InteractionResult interact(Player player, @NotNull InteractionHand hand) {
      ItemStack stack = player.getMainHandItem();
      if (stack.getItem() == ModItems.MONITOR.get()) {
         if (!player.isCrouching()) {
            if (!(Boolean)this.entityData.get(LINKED)) {
               if (stack.getOrCreateTag().getBoolean("Linked")) {
                  player.displayClientMessage(Component.translatable("tips.superbwarfare.monitor.already_linked").withStyle(ChatFormatting.RED), true);
                  return InteractionResult.sidedSuccess(this.level().isClientSide());
               }

               this.entityData.set(LINKED, true);
               this.entityData.set(CONTROLLER, player.getStringUUID());
               MonitorItem.link(stack, this.getStringUUID());
               player.displayClientMessage(Component.translatable("tips.superbwarfare.monitor.linked").withStyle(ChatFormatting.GREEN), true);
               if (player instanceof ServerPlayer serverPlayer) {
                  serverPlayer.level().playSound(null, serverPlayer.getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F);
               }
            } else {
               player.displayClientMessage(Component.translatable("tips.superbwarfare.drone.already_linked").withStyle(ChatFormatting.RED), true);
            }
         } else if ((Boolean)this.entityData.get(LINKED)) {
            if (!stack.getOrCreateTag().getBoolean("Linked")) {
               player.displayClientMessage(Component.translatable("tips.superbwarfare.drone.already_linked").withStyle(ChatFormatting.RED), true);
               return InteractionResult.sidedSuccess(this.level().isClientSide());
            }

            this.entityData.set(CONTROLLER, "none");
            this.entityData.set(LINKED, false);
            MonitorItem.disLink(stack, player);
            player.displayClientMessage(Component.translatable("tips.superbwarfare.monitor.unlinked").withStyle(ChatFormatting.RED), true);
            if (player instanceof ServerPlayer serverPlayer) {
               serverPlayer.level().playSound(null, serverPlayer.getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F);
            }
         }
      } else if (player.isCrouching()) {
         if (stack.isEmpty() || stack.is(ModTags.Items.TOOLS_CROWBAR)) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack((ItemLike)ModItems.DRONE.get()));

            for (int index0 = 0; index0 < this.getAmmo(); index0++) {
               ItemHandlerHelper.giveItemToPlayer(player, this.currentItem.copy());
            }

            player.getInventory().items.stream().filter(stack_ -> stack_.getItem() == ModItems.MONITOR.get()).forEach(itemStack -> {
               if (itemStack.getOrCreateTag().getString("LinkedDrone").equals(this.getStringUUID())) {
                  MonitorItem.disLink(itemStack, player);
               }
            });
            if (!this.level().isClientSide()) {
               this.discard();
            }
         }
      } else if (stack.isEmpty()) {
         int ammo = this.getAmmo();
         if (ammo > 0) {
            ItemHandlerHelper.giveItemToPlayer(player, this.currentItem.copy());
            this.setAmmo(ammo - 1);
            if (ammo == 1) {
               this.entityData.set(DISPLAY_ENTITY, "");
               this.entityData.set(MAX_AMMO, 1);
               this.entityData.set(IS_KAMIKAZE, false);
               this.currentItem = ItemStack.EMPTY;
            }
         }
      } else {
         String itemID = getItemId(stack);
         DroneAttachmentData attachmentData = CustomData.DRONE_ATTACHMENT.get(itemID);
         if (attachmentData != null && this.getAmmo() < attachmentData.count()) {
            if (((String)this.entityData.get(DISPLAY_ENTITY)).equals(attachmentData.displayEntity())
               && ItemStack.matches(this.currentItem, stack.copyWithCount(1))) {
               this.setAmmo(this.getAmmo() + 1);
               if (!player.isCreative()) {
                  stack.shrink(1);
               }

               if (player instanceof ServerPlayer serverPlayer) {
                  serverPlayer.level().playSound(null, serverPlayer.getOnPos(), (SoundEvent)ModSounds.BULLET_SUPPLY.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
               }
            } else if (this.getAmmo() == 0) {
               this.currentItem = stack.copyWithCount(1);
               this.entityData.set(DISPLAY_ENTITY, attachmentData.displayEntity());
               this.setAmmo(this.getAmmo() + 1);
               this.entityData.set(IS_KAMIKAZE, attachmentData.isKamikaze);
               this.entityData.set(MAX_AMMO, attachmentData.count());
               if (!player.isCreative()) {
                  stack.shrink(1);
               }

               if (player instanceof ServerPlayer serverPlayer) {
                  serverPlayer.level().playSound(null, serverPlayer.getOnPos(), (SoundEvent)ModSounds.BULLET_SUPPLY.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
               }

               float[] scale = attachmentData.scale();
               float[] offset = attachmentData.offset();
               float[] rotation = attachmentData.rotation();
               if (attachmentData.displayData() != null) {
                  this.entityData.set(DISPLAY_ENTITY_TAG, TagDataParser.parse(attachmentData.displayData(), name -> {
                     UUID uuid = player.getUUID();

                     return (Tag)(switch (name) {
                        case "@sbw:owner" -> NbtUtils.createUUID(uuid);
                        case "@sbw:owner_string_lower" -> StringTag.valueOf(uuid.toString().replace("-", "").toLowerCase(Locale.ROOT));
                        case "@sbw:owner_string_upper" -> StringTag.valueOf(uuid.toString().replace("-", "").toUpperCase(Locale.ROOT));
                        default -> StringTag.valueOf(name);
                     });
                  }));
               }

               this.entityData
                  .set(
                     DISPLAY_DATA,
                     List.of(
                        scale[0],
                        scale[1],
                        scale[2],
                        offset[0],
                        offset[1],
                        offset[2],
                        rotation[0],
                        rotation[1],
                        rotation[2],
                        attachmentData.xLength,
                        attachmentData.zLength,
                        (float)attachmentData.tickCount
                     )
                  );
            }
         }
      }

      return InteractionResult.sidedSuccess(this.level().isClientSide());
   }

   @Override
   public void travel() {
      if (!this.onGround()) {
         if (this.rightInputDown()) {
            this.holdTickX++;
            this.setDeltaRot(this.getDeltaRot() - 0.3F * org.joml.Math.min(this.holdTickX, 5));
         } else if (this.leftInputDown()) {
            this.holdTickX++;
            this.setDeltaRot(this.getDeltaRot() + 0.3F * org.joml.Math.min(this.holdTickX, 5));
         } else {
            this.holdTickX = 0;
         }

         if (this.forwardInputDown()) {
            this.holdTickZ++;
            this.entityData.set(DELTA_X_ROT, (Float)this.entityData.get(DELTA_X_ROT) - 0.3F * org.joml.Math.min(this.holdTickZ, 5));
         } else if (this.backInputDown()) {
            this.holdTickZ++;
            this.entityData.set(DELTA_X_ROT, (Float)this.entityData.get(DELTA_X_ROT) + 0.3F * org.joml.Math.min(this.holdTickZ, 5));
         } else {
            this.holdTickZ = 0;
         }

         this.setDeltaMovement(this.getDeltaMovement().multiply(0.965, 0.7, 0.965));
      } else {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 1.0, 0.8));
         this.setZRot(this.getRoll() * 0.7F);
         this.setXRot(this.getXRot() * 0.7F);
         this.setBodyXRot(this.getBodyPitch() * 0.7F);
      }

      if (this.isInWater() && this.tickCount % 4 == 0) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 0.6, 0.6));
         this.hurt(
            ModDamageTypes.causeVehicleStrikeDamage(
               this.level().registryAccess(), this, (Entity)(this.getFirstPassenger() == null ? this : this.getFirstPassenger())
            ),
            26.0F + (float)(60.0 * ((this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4)))
         );
      }

      boolean up = this.upInputDown();
      boolean down = this.downInputDown();
      if (up) {
         this.holdTickY++;
         this.setPower(org.joml.Math.min(this.getPower() + 0.01F * org.joml.Math.min(this.holdTickY, 5), 0.2F));
         this.setDeltaMovement(new Vec3(this.getDeltaMovement().x, 0.05 * this.holdTickY, this.getDeltaMovement().z));
      } else if (down) {
         this.holdTickY++;
         this.setPower(org.joml.Math.max(this.getPower() - 0.02F * org.joml.Math.min(this.holdTickY, 5), this.onGround() ? 0.0F : 0.06F));
         this.setDeltaMovement(new Vec3(this.getDeltaMovement().x, -0.05 * this.holdTickY, this.getDeltaMovement().z));
      } else {
         this.holdTickY = 0;
      }

      if (!up && !down) {
         if (this.getDeltaMovement().y() < 0.0) {
            this.setPower(org.joml.Math.min(this.getPower() + 0.005F, 0.2F));
         } else {
            this.setPower(org.joml.Math.max(this.getPower() - (this.onGround() ? 5.0E-4F : 0.005F), 0.02F));
         }
      }

      this.setDeltaRot(this.getDeltaRot() * 0.7F);
      this.entityData.set(DELTA_X_ROT, (Float)this.entityData.get(DELTA_X_ROT) * 0.7F);
      this.setZRot(Mth.clamp(this.getRoll() - this.getDeltaRot(), -30.0F, 30.0F));
      this.setBodyXRot(Mth.clamp(this.getBodyPitch() - (Float)this.entityData.get(DELTA_X_ROT), -30.0F, 30.0F));
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, this.getPower() * 0.6, 0.0));
      Vector3f direction = this.getRightDirection().mul(this.getDeltaRot());
      this.setDeltaMovement(this.getDeltaMovement().add(new Vec3(direction.x, direction.y, direction.z).scale(0.017)));
      Vector3f directionZ = this.getForwardDirection().mul(-(Float)this.entityData.get(DELTA_X_ROT));
      this.setDeltaMovement(this.getDeltaMovement().add(new Vec3(directionZ.x, directionZ.y, directionZ.z).scale(0.017)));
      Player controller = EntityFindUtil.findPlayer(this.level(), (String)this.entityData.get(CONTROLLER));
      if (controller != null) {
         ItemStack stack = controller.getMainHandItem();
         if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using")) {
            this.setYRot(this.getYRot() + 0.5F * this.getMouseMoveSpeedX());
            this.setXRot(Mth.clamp(this.getXRot() + 0.5F * this.getMouseMoveSpeedY(), -10.0F, 90.0F));
         }
      }

      float f = 0.7F;
      AABB aabb = AABB.ofSize(this.getEyePosition(), f, 0.3, f);
      Level level = this.level();

      for (Entity target : level.getEntitiesOfClass(Entity.class, aabb, e -> true)) {
         if (this != target
            && target != null
            && !(target instanceof ItemEntity)
            && !(target instanceof Projectile)
            && !(target instanceof ProjectileEntity)
            && !target.getType().is(ModTags.EntityTypes.DECOY)
            && !(target instanceof AreaEffectCloud)
            && !(target instanceof C4Entity)) {
            this.hitEntityCrash(controller, target);
         }
      }
   }

   public void hitEntityCrash(Player player, Entity target) {
      if (!this.payloadImpactResolved) {
         if (this.lastTickSpeed > 0.05) {
            String attachedEntity = (String)this.entityData.get(DISPLAY_ENTITY);
            if (!attachedEntity.isEmpty() && 50.0 * this.lastTickSpeed > this.getHealth()) {
               DroneAttachmentData data = CustomData.DRONE_ATTACHMENT.get(getItemId(this.currentItem));
               if (data != null) {
                  if (data.isKamikaze) {
                     Entity bomb = EntityType.byString(attachedEntity).map(entityType -> entityType.create(this.level())).orElse(null);
                     if (bomb != null) {
                        DronePayloadImpacts.Decision decision = DronePayloadImpacts.resolve(
                           this, bomb, player, target, this.getEyePosition(), this.getDeltaMovement()
                        );
                        if (decision == DronePayloadImpacts.Decision.MISS) {
                           return;
                        }

                        this.payloadImpactResolved = decision == DronePayloadImpacts.Decision.CONSUMED;
                        if (!this.payloadImpactResolved) {
                           DamageHandler.doDamage(
                              target, ModDamageTypes.causeCustomExplosionDamage(this.level().registryAccess(), bomb, player), data.hitDamage
                           );
                           target.invulnerableTime = 0;
                        }
                     }
                  } else {
                     DamageHandler.doDamage(
                        target, ModDamageTypes.causeDroneHitDamage(this.level().registryAccess(), this, player), (float)(5.0 * this.lastTickSpeed)
                     );
                  }
               }

               if (player != null && player.getMainHandItem().is((Item)ModItems.MONITOR.get())) {
                  MonitorItem.disLink(player.getMainHandItem(), player);
               }
            }

            this.hurt(
               new DamageSource(
                  this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION),
                  Objects.requireNonNullElse(player, this)
               ),
               (float)((!((String)this.entityData.get(DISPLAY_ENTITY)).isEmpty() ? 50 : 4) * this.lastTickSpeed)
            );
         }
      }
   }

   @Override
   public boolean engineRunning() {
      return org.joml.Math.abs(this.getPower()) > 0.05;
   }

   @Override
   public float getEngineSoundVolume() {
      if (org.joml.Math.abs(this.getPower()) <= 0.05) {
         return 0.0F;
      } else {
         Player player = EntityFindUtil.findPlayer(this.level(), (String)this.entityData.get(CONTROLLER));
         if (player == null) {
            return this.getPower();
         } else {
            ItemStack stack = player.getMainHandItem();
            return stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")
               ? this.getPower() * 0.5F
               : this.getPower() * 2.0F;
         }
      }
   }

   @Override
   public void move(@NotNull MoverType movementType, @NotNull Vec3 movement) {
      super.move(movementType, movement);
      Player controller = EntityFindUtil.findPlayer(this.level(), (String)this.entityData.get(CONTROLLER));
      if (!(this.lastTickSpeed < 0.2) && this.collisionCoolDown <= 0) {
         if (this.verticalCollision && Mth.abs((float)this.lastTickVerticalSpeed) > 1.0F) {
            this.hurt(
               ModDamageTypes.causeCustomExplosionDamage(this.level().registryAccess(), this, (Entity)(controller == null ? this : controller)),
               (float)(20.0 * ((Mth.abs((float)this.lastTickVerticalSpeed) - 1.0F) * (this.lastTickSpeed - 0.2) * (this.lastTickSpeed - 0.2)))
            );
            this.collisionCoolDown = 4;
         }

         if (this.horizontalCollision) {
            this.hurt(
               ModDamageTypes.causeCustomExplosionDamage(this.level().registryAccess(), this, (Entity)(controller == null ? this : controller)),
               (float)(10.0 * ((this.lastTickSpeed - 0.2) * (this.lastTickSpeed - 0.2)))
            );
            this.collisionCoolDown = 4;
         }
      }
   }

   static String getItemId(ItemStack stack) {
      ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
      return key == null ? "" : key.toString();
   }

   @Nullable
   @Override
   public ItemStack getPickResult() {
      return new ItemStack((ItemLike)ModItems.DRONE.get());
   }

   @Override
   public void destroy() {
      Player controller = EntityFindUtil.findPlayer(this.level(), (String)this.entityData.get(CONTROLLER));
      if (controller != null && controller.getMainHandItem().is((Item)ModItems.MONITOR.get())) {
         MonitorItem.disLink(controller.getMainHandItem(), controller);
      }

      if (this.level() instanceof ServerLevel) {
         ParticleTool.spawnMiniExplosionParticles(this.level(), this.position());
      }

      DroneAttachmentData data = CustomData.DRONE_ATTACHMENT.get(getItemId(this.currentItem));
      if (data != null) {
         if (data.isKamikaze) {
            this.kamikazeExplosion();
         } else if (this.level() instanceof ServerLevel) {
            int count = this.getAmmo();

            for (int i = 0; i < count; i++) {
               this.droneDrop(controller);
            }
         }
      }

      String id = (String)this.entityData.get(CONTROLLER);

      UUID uuid;
      try {
         uuid = UUID.fromString(id);
      } catch (IllegalArgumentException var6) {
         this.discard();
         return;
      }

      Player player = this.level().getPlayerByUUID(uuid);
      if (player != null) {
         player.getInventory().items.stream().filter(stack -> stack.getItem() == ModItems.MONITOR.get()).forEach(stack -> {
            if (stack.getOrCreateTag().getString("LinkedDrone").equals(this.getStringUUID())) {
               MonitorItem.disLink(stack, player);
            }
         });
      }

      super.destroy();
      this.discard();
   }

   private void kamikazeExplosion() {
      if (!this.payloadImpactResolved || this.payloadTntActive()) {
         Entity attacker = EntityFindUtil.findEntity(this.level(), this.getLastAttackerUUID());
         Player controller = EntityFindUtil.findPlayer(this.level(), (String)this.entityData.get(CONTROLLER));

         assert controller != null;

         String attachedEntity = (String)this.entityData.get(DISPLAY_ENTITY);
         if (!attachedEntity.isEmpty()) {
            DroneAttachmentData data = CustomData.DRONE_ATTACHMENT.get(getItemId(this.currentItem));
            if (data != null) {
               Entity bomb = EntityType.byString(attachedEntity).map(entityType -> entityType.create(this.level())).orElse(null);
               if (bomb != null) {
                  float radius = data.explosionRadius;
                  ParticleTool.ParticleType particleType;
                  if (radius < 4.0F) {
                     particleType = ParticleTool.ParticleType.SMALL;
                  } else if (radius >= 4.0F && radius < 10.0F) {
                     particleType = ParticleTool.ParticleType.MEDIUM;
                  } else if (radius >= 10.0F && radius < 20.0F) {
                     particleType = ParticleTool.ParticleType.HUGE;
                  } else {
                     particleType = ParticleTool.ParticleType.GIANT;
                  }

                  this.createCustomExplosion()
                     .source(bomb)
                     .attacker(attacker)
                     .damage(data.explosionDamage)
                     .radius(radius)
                     .withParticleType(particleType)
                     .tntEquivalent(data.tntEquivalentKg)
                     .emitFx(!this.payloadImpactResolved)
                     .explode();
               }
            }
         }
      }
   }

   private boolean payloadTntActive() {
      DroneAttachmentData data = CustomData.DRONE_ATTACHMENT.get(getItemId(this.currentItem));
      return data != null && TntBlast.active(data.tntEquivalentKg);
   }

   private void createAreaCloud(Potion potion, Level level, int duration, float radius) {
      if (potion != Potions.EMPTY) {
         AreaEffectCloud cloud = new AreaEffectCloud(
            level,
            this.getX() + 0.75 * this.getDeltaMovement().x,
            this.getY() + 0.5 * this.getBbHeight() + 0.75 * this.getDeltaMovement().y,
            this.getZ() + 0.75 * this.getDeltaMovement().z
         );
         cloud.setPotion(potion);
         cloud.setDuration(duration);
         cloud.setRadius(radius);
         Player controller = EntityFindUtil.findPlayer(this.level(), (String)this.entityData.get(CONTROLLER));
         if (controller != null) {
            cloud.setOwner(controller);
         }

         level.addFreshEntity(cloud);
      }
   }

   @Override
   public boolean canCrushEntities() {
      return false;
   }

   @OnlyIn(Dist.CLIENT)
   @Nullable
   @Override
   public Vec2 getCameraRotation(float partialTicks, @NotNull Player player, boolean zoom, boolean isFirstPerson) {
      return new Vec2(
         (float)(this.getYaw(partialTicks) - ClientMouseHandler.freeCameraYaw), (float)(this.getPitch(partialTicks) + ClientMouseHandler.freeCameraPitch)
      );
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public Vec3 getCameraPosition(float partialTicks, @NotNull Player player, boolean zoom, boolean isFirstPerson) {
      Matrix4d transform = this.getClientVehicleTransform(partialTicks);
      Vector4d maxCameraPosition = this.transformPosition(transform, 0.0, 0.75, -2.0 - 0.2 * ClientMouseHandler.custom3pDistanceLerp);
      return CameraTool.getMaxZoom(transform, maxCameraPosition);
   }

   public Entity getController() {
      return EntityFindUtil.findPlayer(this.level(), (String)this.entityData.get(CONTROLLER));
   }
}
