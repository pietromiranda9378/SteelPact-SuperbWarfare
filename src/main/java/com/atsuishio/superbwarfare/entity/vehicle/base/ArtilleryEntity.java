package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.vehicle.Plz05Entity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSerializers;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.TrajectoryCalculator;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.joml.Vector3f;

public class ArtilleryEntity extends GeoVehicleEntity {
   @NotNull
   public static final ArtilleryEntity.Companion Companion = new ArtilleryEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   private float shootVecSavedYaw;
   private boolean shootVecInitialized;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<List<Integer>> BARREL_ANIM;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Vector3f> SHOOT_VEC;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> DEPRESSED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<BlockPos> TARGET_POS;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> RADIUS;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> LOCK_TURRET;

   public ArtilleryEntity(@NotNull EntityType<?> type, @NotNull Level world) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      super(type, world);
      int var3 = Math.max(4, this.getMaxBarrel());
      ArrayList var4 = new ArrayList(var3);

      for (int var5 = 0; var5 < var3; var5++) {
         int $i$a$-List-ArtilleryEntity$1 = 0;
         var4.add(0);
      }

      this.setBarrelAnim(var4);
      this.shootVecSavedYaw = Float.NaN;
   }

   @NotNull
   public List<Integer> getBarrelAnim() {
      return EntityUtilKt.getValue(BARREL_ANIM, this, $$delegatedProperties[0]);
   }

   public void setBarrelAnim(@NotNull List<Integer> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      EntityUtilKt.setValue(BARREL_ANIM, this, $$delegatedProperties[0], <set-?>);
   }

   private static Object getBarrelAnim$delegate(ArtilleryEntity var0) {
      return BARREL_ANIM;
   }

   @NotNull
   public Vector3f getShootVec() {
      return EntityUtilKt.getValue(SHOOT_VEC, this, $$delegatedProperties[1]);
   }

   public void setShootVec(@NotNull Vector3f var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      EntityUtilKt.setValue(SHOOT_VEC, this, $$delegatedProperties[1], <set-?>);
   }

   private static Object getShootVec$delegate(ArtilleryEntity var0) {
      return SHOOT_VEC;
   }

   public boolean getDepressed() {
      return EntityUtilKt.<Boolean>getValue(DEPRESSED, this, $$delegatedProperties[2]);
   }

   public void setDepressed(boolean var1) {
      EntityUtilKt.setValue(DEPRESSED, this, $$delegatedProperties[2], <set-?>);
   }

   private static Object getDepressed$delegate(ArtilleryEntity var0) {
      return DEPRESSED;
   }

   @NotNull
   public BlockPos getTargetPos() {
      return EntityUtilKt.getValue(TARGET_POS, this, $$delegatedProperties[3]);
   }

   public void setTargetPos(@NotNull BlockPos var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      EntityUtilKt.setValue(TARGET_POS, this, $$delegatedProperties[3], <set-?>);
   }

   private static Object getTargetPos$delegate(ArtilleryEntity var0) {
      return TARGET_POS;
   }

   public int getRadius() {
      return EntityUtilKt.<Number>getValue(RADIUS, this, $$delegatedProperties[4]).intValue();
   }

   public void setRadius(int var1) {
      EntityUtilKt.setValue(RADIUS, this, $$delegatedProperties[4], <set-?>);
   }

   private static Object getRadius$delegate(ArtilleryEntity var0) {
      return RADIUS;
   }

   public boolean getLockTurret() {
      return EntityUtilKt.<Boolean>getValue(LOCK_TURRET, this, $$delegatedProperties[5]);
   }

   public void setLockTurret(boolean var1) {
      EntityUtilKt.setValue(LOCK_TURRET, this, $$delegatedProperties[5], <set-?>);
   }

   private static Object getLockTurret$delegate(ArtilleryEntity var0) {
      return LOCK_TURRET;
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      GunData var10000 = this.getGunData("Main");
      if (var10000 == null) {
         return InteractionResult.SUCCESS;
      } else {
         GunData gunData = var10000;
         ItemStack stack = player.getMainHandItem();
         Item item = stack.getItem();
         if (this.canBind() && item instanceof ArtilleryIndicatorItem && !this.isWreck()) {
            if (player.getRootVehicle() == this) {
               return InteractionResult.FAIL;
            } else {
               ArtilleryIndicatorItem var6 = (ArtilleryIndicatorItem)item;
               Intrinsics.checkNotNull(stack);
               return var6.bind(stack, player, this);
            }
         } else if (stack.is(ModTags.Items.TOOLS_CROWBAR) && !player.isShiftKeyDown() && !this.isWreck()) {
            if (gunData.ammo.get() > 0 && player.level() instanceof ServerLevel) {
               this.vehicleShoot((LivingEntity)player, "Main");
            }

            return InteractionResult.SUCCESS;
         } else if (player.getMainHandItem().getItem() == ModItems.FIRING_PARAMETERS.get() && player.isShiftKeyDown()) {
            ItemStack var7 = player.getMainHandItem();
            Intrinsics.checkNotNullExpressionValue(var7, "getMainHandItem(...)");
            this.setTarget(var7, (Entity)player, "Main");
            return InteractionResult.SUCCESS;
         } else if (player.getOffhandItem().getItem() == ModItems.FIRING_PARAMETERS.get() && player.isShiftKeyDown()) {
            ItemStack var10001 = player.getOffhandItem();
            Intrinsics.checkNotNullExpressionValue(var10001, "getOffhandItem(...)");
            this.setTarget(var10001, (Entity)player, "Main");
            return InteractionResult.SUCCESS;
         } else {
            return super.interact(player, hand);
         }
      }
   }

   @Override
   public void onAddedToWorld() {
      super.onAddedToWorld();
      if (!this.shootVecInitialized) {
         if (Float.isNaN(this.shootVecSavedYaw) || java.lang.Math.abs(Mth.wrapDegrees(this.getYRot() - this.shootVecSavedYaw)) > 0.01F) {
            this.setShootVec(this.getForward().toVector3f());
         }

         this.shootVecInitialized = true;
      }
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      SynchedEntityData $this$defineSynchedData_u24lambda_u242 = super.entityData;
      int $i$a$-with-ArtilleryEntity$defineSynchedData$1 = 0;
      $this$defineSynchedData_u24lambda_u242.define(SHOOT_VEC, this.getForward().toVector3f());
      $this$defineSynchedData_u24lambda_u242.define(DEPRESSED, false);
      $this$defineSynchedData_u24lambda_u242.define(TARGET_POS, new BlockPos(0, 0, 0));
      $this$defineSynchedData_u24lambda_u242.define(RADIUS, 0);
      byte var3 = 4;
      EntityDataAccessor var4 = BARREL_ANIM;
      ArrayList var6 = new ArrayList(var3);

      for (int var7 = 0; var7 < var3; var7++) {
         int $i$a$-List-ArtilleryEntity$defineSynchedData$1$1 = 0;
         var6.add(0);
      }

      List var10 = var6;
      $this$defineSynchedData_u24lambda_u242.define(var4, var10);
      $this$defineSynchedData_u24lambda_u242.define(LOCK_TURRET, false);
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      compound.putFloat("ShootVecX", this.getShootVec().x);
      compound.putFloat("ShootVecY", this.getShootVec().y);
      compound.putFloat("ShootVecZ", this.getShootVec().z);
      compound.putBoolean("Depressed", this.getDepressed());
      compound.putInt("Radius", this.getRadius());
      compound.putInt("TargetX", this.getTargetPos().getX());
      compound.putInt("TargetY", this.getTargetPos().getY());
      compound.putInt("TargetZ", this.getTargetPos().getZ());
   }

   @Override
   protected void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      if (compound.contains("ShootVecX") && compound.contains("ShootVecY") && compound.contains("ShootVecZ")) {
         this.setShootVec(new Vector3f(compound.getFloat("ShootVecX"), compound.getFloat("ShootVecY"), compound.getFloat("ShootVecZ")));
         this.shootVecSavedYaw = this.getYRot();
      }

      if (compound.contains("Depressed")) {
         this.setDepressed(compound.getBoolean("Depressed"));
      }

      if (compound.contains("Radius")) {
         this.setRadius(compound.getInt("Radius"));
      }

      if (compound.contains("TargetX") && compound.contains("TargetY") && compound.contains("TargetZ")) {
         this.setTargetPos(new BlockPos(compound.getInt("TargetX"), compound.getInt("TargetY"), compound.getInt("TargetZ")));
      }
   }

   public void setTarget(@NotNull ItemStack stack, @Nullable Entity entity, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      if (!this.isWreck()) {
         FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(stack);
         boolean canAim = true;
         this.setTargetPos(parameters.pos());
         this.setDepressed(!parameters.isDepressed());
         this.setRadius(parameters.radius());
         double distance = this.getTargetPos().getCenter().distanceTo(this.getShootPos(weaponName, 1.0F));
         Vec3 var10000 = this.getTargetPos().getCenter();
         Intrinsics.checkNotNullExpressionValue(var10000, "getCenter(...)");
         Vec3 randomPos = VectorToolKt.randomPos(var10000, this.getRadius()).add(0.0, -1.0 - 0.0015 * distance, 0.0);
         var10000 = this.getShootPos(weaponName, 1.0F);
         Intrinsics.checkNotNull(randomPos);
         Vec3 launchVector = TrajectoryCalculator.calculateLaunchVector(
            var10000, randomPos, this.getProjectileVelocity(weaponName), this.getProjectileGravity(weaponName), this.getDepressed()
         );
         Vec3 launchVector2 = TrajectoryCalculator.calculateLaunchVector(
            this.getShootPos(weaponName, 1.0F), randomPos, this.getProjectileVelocity(weaponName), this.getProjectileGravity(weaponName), !this.getDepressed()
         );
         MutableComponent component = Component.literal("");
         Object[] angle = new Object[]{this.getDisplayName()};
         MutableComponent location = Component.translatable("tips.superbwarfare.mortar.position", angle)
            .append(
               (Component)Component.literal(
                  " X:"
                     + FormatTool.format0D$default(this.getX(), null, 2, null)
                     + " Y:"
                     + FormatTool.format0D$default(this.getY(), null, 2, null)
                     + " Z:"
                     + FormatTool.format0D$default(this.getZ(), null, 2, null)
                     + " "
               )
            );
         if (launchVector == null) {
            canAim = false;
            component = Component.translatable("tips.superbwarfare.mortar.out_of_range");
         } else {
            float anglex = -((float)VehicleVecUtils.getXRotFromVector(launchVector));
            Float var22;
            if (launchVector2 != null) {
               int $i$a$-let-ArtilleryEntity$setTarget$angle2$1 = 0;
               var22 = (float)VehicleVecUtils.getXRotFromVector(launchVector2);
            } else {
               var22 = null;
            }

            Intrinsics.checkNotNull(var22);
            float angle2 = -var22;
            if (anglex < -this.getTurretMaxPitch() || anglex > -this.getTurretMinPitch()) {
               if (!(angle2 > -this.getTurretMaxPitch()) || !(angle2 < -this.getTurretMinPitch())) {
                  Object[] it = new Object[]{this.getDisplayName()};
                  component = Component.translatable("tips.superbwarfare.mortar.warn", it);
                  if (entity instanceof Player) {
                     ((Player)entity).displayClientMessage((Component)location.copy().append((Component)component).withStyle(ChatFormatting.RED), false);
                  }

                  return;
               }

               component = Component.translatable("tips.superbwarfare.ballistics.warn2");
               canAim = false;
            }

            if (anglex < -this.getTurretMaxPitch()) {
               component = Component.translatable("tips.superbwarfare.ballistics.warn");
               canAim = false;
            }
         }

         if (canAim) {
            this.setLockTurret(false);
            if (launchVector != null) {
               Vector3f var23 = launchVector.toVector3f();
               if (var23 != null) {
                  Vector3f it = var23;
                  int $i$a$-let-ArtilleryEntity$setTarget$1 = 0;
                  this.setShootVec(it);
               }
            }
         } else if (entity instanceof Player) {
            ((Player)entity).displayClientMessage((Component)location.copy().append((Component)component).withStyle(ChatFormatting.RED), false);
         }
      }
   }

   public void resetTarget(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      if (!this.isWreck()) {
         double distance = this.getTargetPos().getCenter().distanceTo(this.getShootPos(weaponName, 1.0F));
         Vec3 var10000 = this.getTargetPos().getCenter();
         Intrinsics.checkNotNullExpressionValue(var10000, "getCenter(...)");
         Vec3 randomPos = VectorToolKt.randomPos(var10000, this.getRadius()).add(0.0, -1.0 - 0.0015 * distance, 0.0);
         var10000 = this.getShootPos(weaponName, 1.0F);
         Intrinsics.checkNotNull(randomPos);
         var10000 = TrajectoryCalculator.calculateLaunchVector(
            var10000, randomPos, this.getProjectileVelocity(weaponName), this.getProjectileGravity(weaponName), this.getDepressed()
         );
         if (var10000 != null) {
            Vec3 launchVector = var10000;
            float angle = -((float)VehicleVecUtils.getXRotFromVector(launchVector));
            if (angle > -this.getTurretMaxPitch() && angle < -this.getTurretMinPitch()) {
               this.setShootVec(launchVector.toVector3f());
            }
         }
      }
   }

   public int getMaxBarrel() {
      GunData var10000 = this.getGunData("Main");
      return var10000 != null ? var10000.get(GunProp.MAGAZINE).intValue() : 1;
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (!this.isWreck()) {
         int i = 0;

         for (int controller = this.getMaxBarrel(); i < controller; i++) {
            List animCounters = CollectionsKt.toMutableList(this.getBarrelAnim());
            if (i < animCounters.size() && ((Number)animCounters.get(i)).intValue() > 0) {
               animCounters.set(i, ((Number)animCounters.get(i)).intValue() - 1);
               this.setBarrelAnim(CollectionsKt.toList(animCounters));
            }
         }

         GunData gunData = this.getGunData("Main");
         Entity controllerx = this.getNthEntity(this.getTurretControllerIndex());
         if (gunData != null && this.level() instanceof ServerLevel && controllerx instanceof Player) {
            int ammoCount = InventoryTool.countItem(controllerx, GunData.selectedAmmoConsumer$default(gunData, null, 1, null).stack().getItem());
            if (ammoCount > 0) {
               ItemStack inStack = (ItemStack)CollectionsKt.first((List)this.getItems());
               int count = inStack.getCount();
               if (count < Math.min(this.getMaxStackSize(), inStack.getMaxStackSize())) {
                  ItemStack var10002 = GunData.selectedAmmoConsumer$default(gunData, null, 1, null).stack().copyWithCount(count + 1);
                  Intrinsics.checkNotNullExpressionValue(var10002, "copyWithCount(...)");
                  this.setItem(0, var10002);
                  InventoryTool.consumeItem((LivingEntity)controllerx, GunData.selectedAmmoConsumer$default(gunData, null, 1, null).stack().getItem(), 1);
               }
            }
         }

         if (this.getDeltaMovement().horizontalDistanceSqr() > 0.007 && !(this instanceof Plz05Entity)) {
            this.setLockTurret(true);
         }

         if (controllerx != null) {
            this.setShootVec(controllerx.getViewVector(1.0F).toVector3f());
         } else if (!this.getLockTurret()) {
            this.turretAutoAimFromVector(new Vec3(this.getShootVec()));
         }
      }
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      ArtilleryEntity.ArtilleryShotEffects effects = this.captureShotEffects(living);
      ShotResult result = super.vehicleShootResult(living, weaponName);
      if (result.isAccepted()) {
         this.emit(effects);
      }

      return result;
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      ArtilleryEntity.ArtilleryShotEffects effects = this.captureShotEffects(living);
      ShotResult result = super.vehicleShootResult(living, uuid, targetPos);
      if (result.isAccepted()) {
         this.emit(effects);
      }

      return result;
   }

   public void beforeShoot(@Nullable LivingEntity living) {
      this.emit(this.captureShotEffects(living));
   }

   private final ArtilleryEntity.ArtilleryShotEffects captureShotEffects(LivingEntity living) {
      GunData data = this.getGunData("Main");
      int barrelIndex = data != null && data.ammo.get() > 0 ? data.ammo.get() - 1 : -1;
      int animationTime = data != null ? data.get(GunProp.SHOOT_ANIMATION_TIME).intValue() : 0;
      Level direction = living != null ? living.level() : null;
      ServerLevel level = direction instanceof ServerLevel ? (ServerLevel)direction : null;
      Vec3 directionx = level != null ? this.getShootVec("Main", 1.0F) : null;
      Vec3 position = level != null ? this.getShootPos("Main", 1.0F) : null;
      return new ArtilleryEntity.ArtilleryShotEffects(barrelIndex, animationTime, level, directionx, position);
   }

   private final void emit(ArtilleryEntity.ArtilleryShotEffects $this$emit) {
      if ($this$emit.getBarrelIndex() >= 0 && $this$emit.getBarrelIndex() < this.getBarrelAnim().size()) {
         List animCounters = CollectionsKt.toMutableList(this.getBarrelAnim());
         animCounters.set($this$emit.getBarrelIndex(), $this$emit.getAnimationTime());
         this.setBarrelAnim(CollectionsKt.toList(animCounters));
      }

      if ($this$emit.getLevel() != null && $this$emit.getDirection() != null && $this$emit.getPosition() != null) {
         ParticleTool.spawnBigCannonMuzzleParticles($this$emit.getDirection(), $this$emit.getPosition(), $this$emit.getLevel(), this);
      }
   }

   public boolean canBind() {
      return false;
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(ArtilleryEntity.class, "barrelAnim", "getBarrelAnim()Ljava/util/List;", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(ArtilleryEntity.class, "shootVec", "getShootVec()Lorg/joml/Vector3f;", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(ArtilleryEntity.class, "depressed", "getDepressed()Z", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(ArtilleryEntity.class, "targetPos", "getTargetPos()Lnet/minecraft/core/BlockPos;", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(ArtilleryEntity.class, "radius", "getRadius()I", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(ArtilleryEntity.class, "lockTurret", "getLockTurret()Z", 0)))
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, (EntityDataSerializer)ModSerializers.INT_LIST_SERIALIZER.get());
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      BARREL_ANIM = var10000;
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.VECTOR3);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SHOOT_VEC = var10000;
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      DEPRESSED = var10000;
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BLOCK_POS);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TARGET_POS = var10000;
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      RADIUS = var10000;
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LOCK_TURRET = var10000;
   }

      private static final class ArtilleryShotEffects {
      private final int barrelIndex;
      private final int animationTime;
      @Nullable
      private final ServerLevel level;
      @Nullable
      private final Vec3 direction;
      @Nullable
      private final Vec3 position;

      public ArtilleryShotEffects(int barrelIndex, int animationTime, @Nullable ServerLevel level, @Nullable Vec3 direction, @Nullable Vec3 position) {
         this.barrelIndex = barrelIndex;
         this.animationTime = animationTime;
         this.level = level;
         this.direction = direction;
         this.position = position;
      }

      public final int getBarrelIndex() {
         return this.barrelIndex;
      }

      public final int getAnimationTime() {
         return this.animationTime;
      }

      @Nullable
      public final ServerLevel getLevel() {
         return this.level;
      }

      @Nullable
      public final Vec3 getDirection() {
         return this.direction;
      }

      @Nullable
      public final Vec3 getPosition() {
         return this.position;
      }

      public final int component1() {
         return this.barrelIndex;
      }

      public final int component2() {
         return this.animationTime;
      }

      @Nullable
      public final ServerLevel component3() {
         return this.level;
      }

      @Nullable
      public final Vec3 component4() {
         return this.direction;
      }

      @Nullable
      public final Vec3 component5() {
         return this.position;
      }

      @NotNull
      public final ArtilleryEntity.ArtilleryShotEffects copy(
         int barrelIndex, int animationTime, @Nullable ServerLevel level, @Nullable Vec3 direction, @Nullable Vec3 position
      ) {
         return new ArtilleryEntity.ArtilleryShotEffects(barrelIndex, animationTime, level, direction, position);
      }

      // $VF: synthetic method
      public static ArtilleryEntity.ArtilleryShotEffects copy$default(
         ArtilleryEntity.ArtilleryShotEffects var0, int var1, int var2, ServerLevel var3, Vec3 var4, Vec3 var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.barrelIndex;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.animationTime;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.level;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.direction;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.position;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "ArtilleryShotEffects(barrelIndex="
            + this.barrelIndex
            + ", animationTime="
            + this.animationTime
            + ", level="
            + this.level
            + ", direction="
            + this.direction
            + ", position="
            + this.position
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.barrelIndex);
         result = result * 31 + Integer.hashCode(this.animationTime);
         result = result * 31 + (this.level == null ? 0 : this.level.hashCode());
         result = result * 31 + (this.direction == null ? 0 : this.direction.hashCode());
         return result * 31 + (this.position == null ? 0 : this.position.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ArtilleryEntity.ArtilleryShotEffects var2)) {
            return false;
         } else if (this.barrelIndex != var2.barrelIndex) {
            return false;
         } else if (this.animationTime != var2.animationTime) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.direction, var2.direction) ? false : Intrinsics.areEqual(this.position, var2.position);
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
