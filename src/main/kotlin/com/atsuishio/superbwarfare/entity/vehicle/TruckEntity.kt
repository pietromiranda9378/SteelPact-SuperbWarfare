package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level

public class TruckEntity(type: EntityType<TruckEntity>, world: Level) : GeoVehicleEntity(type, world) {
   public final var isGreen: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(GREEN, this, $$delegatedProperties[0])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(GREEN, this, $$delegatedProperties[0], var1)
      }


   protected override fun defineSynchedData() {
      super.defineSynchedData()
      this.entityData.define(GREEN, false)
   }

   @JvmStatic
   fun `isGreen$delegate`(var0: TruckEntity): Any {
      return GREEN
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putBoolean("Green", this.isGreen())
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.setGreen(compound.getBoolean("Green"))
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val stack: ItemStack = player.getMainHandItem()
      if (stack.getItem() === Items.LIME_DYE && !this.isGreen()) {
         this.setGreen(true)
         if (!player.isCreative()) {
            stack.shrink(1)
         }

         this.level().playSound(null, this, SoundEvents.BONE_MEAL_USE, this.getSoundSource(), 2.0F, 1.0F)
         val var4: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
         return var4
      } else if (stack.getItem() === Items.RED_DYE && this.isGreen()) {
         this.setGreen(false)
         if (!player.isCreative()) {
            stack.shrink(1)
         }

         this.level().playSound(null, this, SoundEvents.BONE_MEAL_USE, this.getSoundSource(), 2.0F, 1.0F)
         val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
         return var10000
      } else {
         return super.interact(player, hand)
      }
   }

   public override fun getDamageModifier(): DamageModifier {
      return super.getDamageModifier().custom(TruckEntity::getDamageModifier$lambda$0)
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.decoyInputDown()) {
         this.horn()
      }
   }

   @JvmStatic
   fun `getDamageModifier$lambda$0`(`this$0`: TruckEntity, source: DamageSource, damage: Float): Float {
      return `this$0`.getSourceAngle(source, 0.25F) * damage
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(TruckEntity.class, EntityDataSerializers.BOOLEAN)
      GREEN = var10000
   }

   public companion object {
      public final val GREEN: EntityDataAccessor<Boolean>
   }
}
