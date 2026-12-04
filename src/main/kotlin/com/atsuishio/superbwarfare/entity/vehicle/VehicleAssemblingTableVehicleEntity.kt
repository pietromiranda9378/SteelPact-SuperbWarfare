package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.block.VehicleAssemblingTableBlock
import com.atsuishio.superbwarfare.block.property.BlockPart
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.inventory.menu.VehicleAssemblingMenu
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.HasCustomInventoryScreen
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.MenuConstructor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.Vec3
import net.minecraftforge.network.NetworkHooks

public open class VehicleAssemblingTableVehicleEntity(type: EntityType<*>, level: Level) : GeoVehicleEntity(type, level), HasCustomInventoryScreen, MenuProvider {
   public final var deltaXo: Float
      internal set

   public final var deltaYo: Float
      internal set

   public final var deltaX: Float
      internal set

   public final var deltaY: Float
      internal set

   public final var jumpCooldown: Int
      internal set

   public constructor(level: Level)  {
      val var10001: Any = ModEntities.VEHICLE_ASSEMBLING_TABLE.get()
      this(var10001 as EntityType<?>, level)
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (!player.getMainHandItem().is(ModTags.Items.TOOLS_CROWBAR) || player.isCrouching()) {
         return super.interact(player, hand)
      } else if (!this.level().isClientSide && this.getPassengers().isEmpty()) {
         val facing: Direction = this.getDirection()
         val currentPos: Vec3 = this.position()
         var var10000: Vec3
         switch (facing == null ? -1 : VehicleAssemblingTableVehicleEntity.WhenMappings.$EnumSwitchMapping$0[facing.ordinal()]) {
            case 1:
               var10000 = currentPos.add(-0.5, 0.0, -0.5)
               break
            case 2:
               var10000 = currentPos.add(0.5, 0.0, 0.5)
               break
            case 3:
               var10000 = currentPos.add(0.5, 0.0, -0.5)
               break
            case 4:
               var10000 = currentPos.add(-0.5, 0.0, 0.5)
               break
            default:
               var10000 = currentPos
         }

         val targetBlockPos: BlockPos = BlockPos.containing(var10000 as Position)
         var canPlace: Boolean = true

         for (BlockPart part : BlockPart.getEntries()) {
            if (!this.level().getBlockState(part.relative(targetBlockPos, facing)).canBeReplaced()) {
               canPlace = false
               break
            }
         }

         if (!canPlace) {
            player.displayClientMessage(
               Component.translatable("tips.superbwarfare.vehicle_assembling_table.warn").withStyle(ChatFormatting.RED) as Component, true
            )
            return InteractionResult.FAIL
         } else {
            for (BlockPart partx : BlockPart.getEntries()) {
               this.level()
                  .setBlock(
                     partx.relative(targetBlockPos, facing),
                     ((ModBlocks.VEHICLE_ASSEMBLING_TABLE.get() as Block)
                           .defaultBlockState()
                           .setValue(VehicleAssemblingTableBlock.FACING as Property, facing as java.lang.Comparable) as BlockState)
                        .setValue(VehicleAssemblingTableBlock.BLOCK_PART as Property, partx) as BlockState,
                     3
                  )
            }

            this.discard()
            return InteractionResult.SUCCESS
         }
      } else {
         return InteractionResult.PASS
      }
   }

   protected override fun beforeVehicleTick() {
      this.deltaXo = this.deltaX
      this.deltaYo = this.deltaY
      super.beforeVehicleTick()
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.jumpCooldown > 0) {
         this.jumpCooldown += -1
      }

      this.deltaX = this.getMouseMoveSpeedY()
      if (this.leftInputDown() && this.rightInputDown()) {
         this.deltaX = 0.0F
      } else if (this.leftInputDown()) {
         this.deltaX = -1.0F
      } else if (this.rightInputDown()) {
         this.deltaX = 1.0F
      }

      val var2: Float = if (this.onGround()) 0.85F else 0.9F
      var var10001: Vec3 = this.getDeltaMovement().multiply(var2.toDouble(), var2.toDouble(), var2.toDouble())
      this.setDeltaMovement(var10001)
      if (this.isInWater() && this.tickCount % 4 == 0) {
         var10001 = this.getDeltaMovement().multiply(0.6, 0.6, 0.6)
         this.setDeltaMovement(var10001)
         if (this.getLastTickSpeed() > 0.4) {
            val var4: RegistryAccess = this.level().registryAccess()
            this.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(var4, this, if (this.getFirstPassenger() == null) this else this.getFirstPassenger()),
               (float)(20.toDouble() * ((this.getLastTickSpeed() - 0.4) * (this.getLastTickSpeed() - 0.4)))
            )
         }
      }
   }

   public override fun travel() {
      val passenger: Entity = this.getFirstPassenger()
      this.setPower(this.getPower() * 0.95F)
      if (passenger == null || this.isInWater()) {
         this.setLeftInputDown(false)
         this.setRightInputDown(false)
         this.setForwardInputDown(false)
         this.setBackInputDown(false)
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.96, 1.0, 0.96))
      } else if (passenger is Player) {
         if (this.forwardInputDown()) {
            this.setPower(Math.min(this.getPower() + 0.1F, 1.0F))
         }

         this.setDeltaRot(this.getDeltaRot() * 0.8F)
         if (this.backInputDown()) {
            this.setPower(Math.max(this.getPower() - (if (this.getPower() > 0.0F) 0.1F else 0.01F), if (this.onGround()) -0.2F else 0.2F))
            if (this.rightInputDown()) {
               this.setDeltaRot(this.getDeltaRot() + 0.4F)
            } else if (this.leftInputDown()) {
               this.setDeltaRot(this.getDeltaRot() - 0.4F)
            }
         } else if (this.rightInputDown()) {
            this.setDeltaRot(this.getDeltaRot() - 0.4F)
         } else if (this.leftInputDown()) {
            this.setDeltaRot(this.getDeltaRot() + 0.4F)
         }

         if (this.downInputDown()) {
            this.setPower(0.0F)
         }

         if (this.upInputDown() && this.onGround() && this.jumpCooldown == 0) {
            this.jumpCooldown = 40
            val powerValue: Level = this.level()
            if (powerValue is ServerLevel) {
               (powerValue as ServerLevel).playSound(null, this.getOnPos(), ModSounds.WHEEL_CHAIR_JUMP.get() as SoundEvent, SoundSource.PLAYERS, 2.0F, 1.0F)
            }

            val diffX: Vec3 = this.getForward().multiply(1.0, 0.0, 1.0).normalize().scale(0.7)
            this.setDeltaMovement(this.getDeltaMovement().add(diffX.x, 1.0, diffX.z))
         }

         val var7: Float = RangesKt.coerceIn(Mth.wrapDegrees((passenger as Player).getYHeadRot() - this.getYRot()), -90.0F, 90.0F)
         val addX: Float = RangesKt.coerceIn(
            Math.min(Math.max.toFloat()(this.getDeltaMovement().length() - 0.1, 0.01), 0.9F)
               * RangesKt.coerceIn(Mth.wrapDegrees((passenger as Player).getXRot() - this.getXRot()), -60.0F, 60.0F),
            -4.0F,
            4.0F
         )
         val addZ: Float = this.getDeltaRot() - (if (this.onGround()) 0.0F else 0.01F) * var7 * this.getDeltaMovement().length().toFloat()
         this.setYRot(this.getYRot() + (float)(-RangesKt.coerceIn(50.toDouble() * this.getDeltaMovement().length(), 2.0, 4.0) * this.getDeltaRot().toDouble()))
         this.setXRot(RangesKt.coerceIn(this.getXRot() + addX, (float)(if (this.onGround()) -12 else -120), (float)(if (this.onGround()) 3 else 120)))
         this.setZRot(this.getRoll() - 0.2F * addZ)
      }

      val var8: Double = 0.05 * this.getPower()
      val var10001: Vec3 = this.getDeltaMovement().add(this.getForward().multiply(1.0, 0.0, 1.0).normalize().multiply(var8, var8, var8))
      this.setDeltaMovement(var10001)
   }

   public override fun destroy() {
      super.destroy()
      if (this.level() is ServerLevel) {
         val item: ItemEntity = ItemEntity(
            this.level(), this.getX(), this.getY(), this.getZ(), ItemStack(ModItems.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike)
         )
         item.setPickUpDelay(50)
         this.level().addFreshEntity(item as Entity)
      }

      this.discard()
   }

   public override fun getRetrieveItems(): MutableList<ItemStack> {
      return CollectionsKt.mutableListOf(new ItemStack[]{ItemStack(ModItems.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike)})
   }

   public override fun openCustomInventoryScreen(player: Player) {
      player.openMenu(this)
   }

   public override fun openMenu(player: Player) {
      if (player is ServerPlayer) {
         NetworkHooks.openScreen(player as ServerPlayer, (SimpleMenuProvider(this as MenuConstructor, Component.empty() as Component)) as MenuProvider)
      }
   }

   public override fun createMenu(pContainerId: Int, pPlayerInventory: Inventory, pPlayer: Player): AbstractContainerMenu? {
      val var10004: ContainerLevelAccess = ContainerLevelAccess.NULL
      return VehicleAssemblingMenu(pContainerId, pPlayerInventory, var10004, true)
   }
}
