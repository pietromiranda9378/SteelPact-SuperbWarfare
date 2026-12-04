package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.Plz05Entity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSerializers
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.TrajectoryCalculator
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.ArrayList
import java.util.UUID
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Math
import org.joml.Vector3f

public open class ArtilleryEntity(type: EntityType<*>, world: Level) : GeoVehicleEntity(type, world) {
   public open var barrelAnim: List<Int>
      public open get() {
         return EntityUtilKt.getValue(BARREL_ANIM, this, $$delegatedProperties[0])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(BARREL_ANIM, this, $$delegatedProperties[0], var1)
      }


   public open var shootVec: Vector3f
      public open get() {
         return EntityUtilKt.getValue(SHOOT_VEC, this, $$delegatedProperties[1])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SHOOT_VEC, this, $$delegatedProperties[1], var1)
      }


   public open var depressed: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(DEPRESSED, this, $$delegatedProperties[2])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DEPRESSED, this, $$delegatedProperties[2], var1)
      }


   public open var targetPos: BlockPos
      public open get() {
         return EntityUtilKt.getValue(TARGET_POS, this, $$delegatedProperties[3])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TARGET_POS, this, $$delegatedProperties[3], var1)
      }


   public open var radius: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(RADIUS, this, $$delegatedProperties[4]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(RADIUS, this, $$delegatedProperties[4], var1)
      }


   public open var lockTurret: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(LOCK_TURRET, this, $$delegatedProperties[5])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LOCK_TURRET, this, $$delegatedProperties[5], var1)
      }


   private final var shootVecSavedYaw: Float
   private final var shootVecInitialized: Boolean

   public open val maxBarrel: Int
      public open get() {
         val var10000: GunData = this.getGunData("Main")
         return if (var10000 != null) var10000.get(GunProp.MAGAZINE).intValue() else 1
      }


   init {
      val var3: Int = Math.max(4, this.getMaxBarrel())
      val var4: ArrayList = ArrayList(var3)

      for (int var5 = 0; var5 < var3; var5++) {
         var4.add(0)
      }

      this.setBarrelAnim(var4)
      this.shootVecSavedYaw = java.lang.Float.NaN
   }

   @JvmStatic
   fun `getBarrelAnim$delegate`(var0: ArtilleryEntity): Any {
      return BARREL_ANIM
   }

   @JvmStatic
   fun `getShootVec$delegate`(var0: ArtilleryEntity): Any {
      return SHOOT_VEC
   }

   @JvmStatic
   fun `getDepressed$delegate`(var0: ArtilleryEntity): Any {
      return DEPRESSED
   }

   @JvmStatic
   fun `getTargetPos$delegate`(var0: ArtilleryEntity): Any {
      return TARGET_POS
   }

   @JvmStatic
   fun `getRadius$delegate`(var0: ArtilleryEntity): Any {
      return RADIUS
   }

   @JvmStatic
   fun `getLockTurret$delegate`(var0: ArtilleryEntity): Any {
      return LOCK_TURRET
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val var10000: GunData = this.getGunData("Main")
      if (var10000 == null) {
         return InteractionResult.SUCCESS
      } else {
         val stack: ItemStack = player.getMainHandItem()
         val item: Item = stack.getItem()
         if (this.canBind() && item is ArtilleryIndicatorItem && !this.isWreck()) {
            if (player.getRootVehicle() === this) {
               return InteractionResult.FAIL
            } else {
               val var6: ArtilleryIndicatorItem = item as ArtilleryIndicatorItem
               return var6.bind(stack, player, this)
            }
         } else if (stack.is(ModTags.Items.TOOLS_CROWBAR) && !player.isShiftKeyDown() && !this.isWreck()) {
            if (var10000.ammo.get() > 0 && player.level() is ServerLevel) {
               this.vehicleShoot(player as LivingEntity, "Main")
            }

            return InteractionResult.SUCCESS
         } else if (player.getMainHandItem().getItem() === ModItems.FIRING_PARAMETERS.get() && player.isShiftKeyDown()) {
            val var7: ItemStack = player.getMainHandItem()
            this.setTarget(var7, player as Entity, "Main")
            return InteractionResult.SUCCESS
         } else if (player.getOffhandItem().getItem() === ModItems.FIRING_PARAMETERS.get() && player.isShiftKeyDown()) {
            val var10001: ItemStack = player.getOffhandItem()
            this.setTarget(var10001, player as Entity, "Main")
            return InteractionResult.SUCCESS
         } else {
            return super.interact(player, hand)
         }
      }
   }

   public override fun onAddedToWorld() {
      super.onAddedToWorld()
      if (!this.shootVecInitialized) {
         if (java.lang.Float.isNaN(this.shootVecSavedYaw) || java.lang.Math.abs(Mth.wrapDegrees(this.getYRot() - this.shootVecSavedYaw)) > 0.01F) {
            this.setShootVec(this.getForward().toVector3f())
         }

         this.shootVecInitialized = true
      }
   }

   protected override fun defineSynchedData() {
      super.defineSynchedData()
      val `$this$defineSynchedData_u24lambda_u242`: SynchedEntityData = this.entityData
      this.entityData.define(SHOOT_VEC, this.getForward().toVector3f())
      `$this$defineSynchedData_u24lambda_u242`.define(DEPRESSED, false)
      `$this$defineSynchedData_u24lambda_u242`.define(TARGET_POS, BlockPos(0, 0, 0))
      `$this$defineSynchedData_u24lambda_u242`.define(RADIUS, 0)
      val var3: Byte = 4
      val var4: EntityDataAccessor = BARREL_ANIM
      val var6: ArrayList = ArrayList(4)

      for (int var7 = 0; var7 < var3; var7++) {
         var6.add(0)
      }

      `$this$defineSynchedData_u24lambda_u242`.define(var4, var6)
      `$this$defineSynchedData_u24lambda_u242`.define(LOCK_TURRET, false)
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putFloat("ShootVecX", this.getShootVec().x)
      compound.putFloat("ShootVecY", this.getShootVec().y)
      compound.putFloat("ShootVecZ", this.getShootVec().z)
      compound.putBoolean("Depressed", this.getDepressed())
      compound.putInt("Radius", this.getRadius())
      compound.putInt("TargetX", this.getTargetPos().getX())
      compound.putInt("TargetY", this.getTargetPos().getY())
      compound.putInt("TargetZ", this.getTargetPos().getZ())
   }

   protected override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("ShootVecX") && compound.contains("ShootVecY") && compound.contains("ShootVecZ")) {
         this.setShootVec(Vector3f(compound.getFloat("ShootVecX"), compound.getFloat("ShootVecY"), compound.getFloat("ShootVecZ")))
         this.shootVecSavedYaw = this.getYRot()
      }

      if (compound.contains("Depressed")) {
         this.setDepressed(compound.getBoolean("Depressed"))
      }

      if (compound.contains("Radius")) {
         this.setRadius(compound.getInt("Radius"))
      }

      if (compound.contains("TargetX") && compound.contains("TargetY") && compound.contains("TargetZ")) {
         this.setTargetPos(BlockPos(compound.getInt("TargetX"), compound.getInt("TargetY"), compound.getInt("TargetZ")))
      }
   }

   public open fun setTarget(stack: ItemStack, entity: Entity?, weaponName: String) {
      if (!this.isWreck()) {
         val parameters: FiringParametersItem.Parameters = FiringParametersItemKt.getFiringParameters(stack)
         var canAim: Boolean = true
         this.setTargetPos(parameters.pos())
         this.setDepressed(!parameters.isDepressed())
         this.setRadius(parameters.radius())
         val distance: Double = this.getTargetPos().getCenter().distanceTo(this.getShootPos(weaponName, 1.0F))
         var var10000: Vec3 = this.getTargetPos().getCenter()
         val randomPos: Vec3 = VectorToolKt.randomPos(var10000, this.getRadius()).add(0.0, -1.0 - 0.0015 * distance, 0.0)
         var10000 = this.getShootPos(weaponName, 1.0F)
         val launchVector: Vec3 = TrajectoryCalculator.calculateLaunchVector(
            var10000, randomPos, this.getProjectileVelocity(weaponName).toDouble(), this.getProjectileGravity(weaponName).toDouble(), this.getDepressed()
         )
         val launchVector2: Vec3 = TrajectoryCalculator.calculateLaunchVector(
            this.getShootPos(weaponName, 1.0F),
            randomPos,
            this.getProjectileVelocity(weaponName).toDouble(),
            this.getProjectileGravity(weaponName).toDouble(),
            !this.getDepressed()
         )
         var component: MutableComponent = Component.literal("")
         val location: MutableComponent = Component.translatable("tips.superbwarfare.mortar.position", new Object[]{this.getDisplayName()})
            .append(
               Component.literal(
                  " X:${FormatTool.format0D$default(this.getX(), null, 2, null)} Y:${FormatTool.format0D$default(this.getY(), null, 2, null)} Z:${FormatTool.format0D$default(
                     this.getZ(), null, 2, null
                  )} "
               ) as Component
            )
         if (launchVector == null) {
            canAim = false
            component = Component.translatable("tips.superbwarfare.mortar.out_of_range")
         } else {
            val var19: Float = -(VehicleVecUtils.getXRotFromVector(launchVector).toFloat())
            val var22: java.lang.Float = if (launchVector2 != null) VehicleVecUtils.getXRotFromVector(launchVector2).toFloat() else null
            val angle2: Float = -var22
            if (var19 < -this.getTurretMaxPitch() || var19 > -this.getTurretMinPitch()) {
               if (!(angle2 > -this.getTurretMaxPitch()) || !(angle2 < -this.getTurretMinPitch())) {
                  component = Component.translatable("tips.superbwarfare.mortar.warn", new Object[]{this.getDisplayName()})
                  if (entity is Player) {
                     (entity as Player).displayClientMessage(location.copy().append(component as Component).withStyle(ChatFormatting.RED) as Component, false)
                  }

                  return
               }

               component = Component.translatable("tips.superbwarfare.ballistics.warn2")
               canAim = false
            }

            if (var19 < -this.getTurretMaxPitch()) {
               component = Component.translatable("tips.superbwarfare.ballistics.warn")
               canAim = false
            }
         }

         if (canAim) {
            this.setLockTurret(false)
            if (launchVector != null) {
               val var23: Vector3f = launchVector.toVector3f()
               if (var23 != null) {
                  this.setShootVec(var23)
               }
            }
         } else if (entity is Player) {
            (entity as Player).displayClientMessage(location.copy().append(component as Component).withStyle(ChatFormatting.RED) as Component, false)
         }
      }
   }

   public open fun resetTarget(weaponName: String) {
      if (!this.isWreck()) {
         val distance: Double = this.getTargetPos().getCenter().distanceTo(this.getShootPos(weaponName, 1.0F))
         var var10000: Vec3 = this.getTargetPos().getCenter()
         val randomPos: Vec3 = VectorToolKt.randomPos(var10000, this.getRadius()).add(0.0, -1.0 - 0.0015 * distance, 0.0)
         var10000 = this.getShootPos(weaponName, 1.0F)
         var10000 = TrajectoryCalculator.calculateLaunchVector(
            var10000, randomPos, this.getProjectileVelocity(weaponName).toDouble(), this.getProjectileGravity(weaponName).toDouble(), this.getDepressed()
         )
         if (var10000 != null) {
            val angle: Float = -(VehicleVecUtils.getXRotFromVector(var10000).toFloat())
            if (angle > -this.getTurretMaxPitch() && angle < -this.getTurretMinPitch()) {
               this.setShootVec(var10000.toVector3f())
            }
         }
      }
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (!this.isWreck()) {
         var gunData: Int = 0

         for (int controller = this.getMaxBarrel(); i < controller; i++) {
            val ammoCount: java.util.List = CollectionsKt.toMutableList(this.getBarrelAnim())
            if (gunData < ammoCount.size() && (ammoCount.get(gunData) as java.lang.Number).intValue() > 0) {
               ammoCount.set(gunData, (ammoCount.get(gunData) as java.lang.Number).intValue() - 1)
               this.setBarrelAnim(CollectionsKt.toList(ammoCount))
            }
         }

         val var6: GunData = this.getGunData("Main")
         val var7: Entity = this.getNthEntity(this.getTurretControllerIndex())
         if (var6 != null
            && this.level() is ServerLevel
            && var7 is Player
            && InventoryTool.countItem(var7, GunData.selectedAmmoConsumer$default(var6, null, 1, null).stack().getItem()) > 0) {
            val inStack: ItemStack = CollectionsKt.first(this.getItems() as java.util.List) as ItemStack
            val count: Int = inStack.getCount()
            if (count < Math.min(this.getMaxStackSize(), inStack.getMaxStackSize())) {
               val var10002: ItemStack = GunData.selectedAmmoConsumer$default(var6, null, 1, null).stack().copyWithCount(count + 1)
               this.setItem(0, var10002)
               InventoryTool.consumeItem(var7 as LivingEntity, GunData.selectedAmmoConsumer$default(var6, null, 1, null).stack().getItem(), 1)
            }
         }

         if (this.getDeltaMovement().horizontalDistanceSqr() > 0.007 && this !is Plz05Entity) {
            this.setLockTurret(true)
         }

         if (var7 != null) {
            this.setShootVec(var7.getViewVector(1.0F).toVector3f())
         } else if (!this.getLockTurret()) {
            this.turretAutoAimFromVector(Vec3(this.getShootVec()))
         }
      }
   }

   public override fun vehicleShootResult(living: LivingEntity?, weaponName: String): ShotResult {
      val effects: ArtilleryEntity.ArtilleryShotEffects = this.captureShotEffects(living)
      val result: ShotResult = super.vehicleShootResult(living, weaponName)
      if (result.isAccepted()) {
         this.emit(effects)
      }

      return result
   }

   public override fun vehicleShootResult(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?): ShotResult {
      val effects: ArtilleryEntity.ArtilleryShotEffects = this.captureShotEffects(living)
      val result: ShotResult = super.vehicleShootResult(living, uuid, targetPos)
      if (result.isAccepted()) {
         this.emit(effects)
      }

      return result
   }

   public open fun beforeShoot(living: LivingEntity?) {
      this.emit(this.captureShotEffects(living))
   }

   private fun captureShotEffects(living: LivingEntity?): com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity.ArtilleryShotEffects {
      val data: GunData = this.getGunData("Main")
      val barrelIndex: Int = if (data != null && data.ammo.get() > 0) data.ammo.get() - 1 else -1
      val animationTime: Int = if (data != null) data.get(GunProp.SHOOT_ANIMATION_TIME).intValue() else 0
      val direction: Level = if (living != null) living.level() else null
      return ArtilleryEntity.ArtilleryShotEffects(
         barrelIndex,
         animationTime,
         direction as? ServerLevel,
         if ((direction as? ServerLevel) != null) this.getShootVec("Main", 1.0F) else null,
         if ((direction as? ServerLevel) != null) this.getShootPos("Main", 1.0F) else null
      )
   }

   private fun com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity.ArtilleryShotEffects.emit() {
      if (`$this$emit`.getBarrelIndex() >= 0 && `$this$emit`.getBarrelIndex() < this.getBarrelAnim().size()) {
         val animCounters: java.util.List = CollectionsKt.toMutableList(this.getBarrelAnim())
         animCounters.set(`$this$emit`.getBarrelIndex(), `$this$emit`.getAnimationTime())
         this.setBarrelAnim(CollectionsKt.toList(animCounters))
      }

      if (`$this$emit`.getLevel() != null && `$this$emit`.getDirection() != null && `$this$emit`.getPosition() != null) {
         ParticleTool.spawnBigCannonMuzzleParticles(`$this$emit`.getDirection(), `$this$emit`.getPosition(), `$this$emit`.getLevel(), this)
      }
   }

   public open fun canBind(): Boolean {
      return false
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(ArtilleryEntity.class, ModSerializers.INT_LIST_SERIALIZER.get() as EntityDataSerializer)
      BARREL_ANIM = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.VECTOR3)
      SHOOT_VEC = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BOOLEAN)
      DEPRESSED = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BLOCK_POS)
      TARGET_POS = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.INT)
      RADIUS = var10000
      var10000 = SynchedEntityData.defineId(ArtilleryEntity.class, EntityDataSerializers.BOOLEAN)
      LOCK_TURRET = var10000
   }

   private data class ArtilleryShotEffects(barrelIndex: Int, animationTime: Int, level: ServerLevel?, direction: Vec3?, position: Vec3?) {
      public final val barrelIndex: Int
      public final val animationTime: Int
      public final val level: ServerLevel?
      public final val direction: Vec3?
      public final val position: Vec3?

      init {
         this.barrelIndex = barrelIndex
         this.animationTime = animationTime
         this.level = level
         this.direction = direction
         this.position = position
      }

      public operator fun component1(): Int {
         return this.barrelIndex
      }

      public operator fun component2(): Int {
         return this.animationTime
      }

      public operator fun component3(): ServerLevel? {
         return this.level
      }

      public operator fun component4(): Vec3? {
         return this.direction
      }

      public operator fun component5(): Vec3? {
         return this.position
      }

      public fun copy(
         barrelIndex: Int = this.barrelIndex,
         animationTime: Int = this.animationTime,
         level: ServerLevel? = this.level,
         direction: Vec3? = this.direction,
         position: Vec3? = this.position
      ): com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity.ArtilleryShotEffects {
         return ArtilleryEntity.ArtilleryShotEffects(barrelIndex, animationTime, level, direction, position)
      }

      public override fun toString(): String {
         return "ArtilleryShotEffects(barrelIndex=${this.barrelIndex}, animationTime=${this.animationTime}, level=${this.level}, direction=${this.direction}, position=${this.position})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (Integer.hashCode(this.barrelIndex) * 31 + Integer.hashCode(this.animationTime)) * 31
                              + (if (this.level == null) 0 else this.level.hashCode())
                        )
                        * 31
                     + (if (this.direction == null) 0 else this.direction.hashCode())
               )
               * 31
            + (if (this.position == null) 0 else this.position.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is ArtilleryEntity.ArtilleryShotEffects) {
            return false
         } else {
            val var2: ArtilleryEntity.ArtilleryShotEffects = other as ArtilleryEntity.ArtilleryShotEffects
            if (this.barrelIndex != (other as ArtilleryEntity.ArtilleryShotEffects).barrelIndex) {
               return false
            } else if (this.animationTime != var2.animationTime) {
               return false
            } else if (!(this.level == var2.level)) {
               return false
            } else if (!(this.direction == var2.direction)) {
               return false
            } else {
               return this.position == var2.position
            }
         }
      }
   }

   public companion object {
      public final val BARREL_ANIM: EntityDataAccessor<List<Int>>
      public final val SHOOT_VEC: EntityDataAccessor<Vector3f>
      public final val DEPRESSED: EntityDataAccessor<Boolean>
      public final val TARGET_POS: EntityDataAccessor<BlockPos>
      public final val RADIUS: EntityDataAccessor<Int>
      public final val LOCK_TURRET: EntityDataAccessor<Boolean>
   }
}
