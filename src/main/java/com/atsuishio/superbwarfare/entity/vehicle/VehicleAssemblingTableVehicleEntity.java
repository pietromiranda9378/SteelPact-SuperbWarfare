package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.block.VehicleAssemblingTableBlock;
import com.atsuishio.superbwarfare.block.property.BlockPart;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.init.ModBlocks;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.inventory.menu.VehicleAssemblingMenu;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VehicleAssemblingTableVehicleEntity extends GeoVehicleEntity implements HasCustomInventoryScreen, MenuProvider {
   private float deltaXo;
   private float deltaYo;
   private float deltaX;
   private float deltaY;
   private int jumpCooldown;

   public VehicleAssemblingTableVehicleEntity(@NotNull EntityType<?> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
   }

   public final float getDeltaXo() {
      return this.deltaXo;
   }

   public final void setDeltaXo(float var1) {
      this.deltaXo = <set-?>;
   }

   public final float getDeltaYo() {
      return this.deltaYo;
   }

   public final void setDeltaYo(float var1) {
      this.deltaYo = <set-?>;
   }

   public final float getDeltaX() {
      return this.deltaX;
   }

   public final void setDeltaX(float var1) {
      this.deltaX = <set-?>;
   }

   public final float getDeltaY() {
      return this.deltaY;
   }

   public final void setDeltaY(float var1) {
      this.deltaY = <set-?>;
   }

   public final int getJumpCooldown() {
      return this.jumpCooldown;
   }

   public final void setJumpCooldown(int var1) {
      this.jumpCooldown = <set-?>;
   }

   public VehicleAssemblingTableVehicleEntity(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.VEHICLE_ASSEMBLING_TABLE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      this((EntityType<?>)var10001, level);
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      if (!player.getMainHandItem().is(ModTags.Items.TOOLS_CROWBAR) || player.isCrouching()) {
         return super.interact(player, hand);
      } else if (!this.level().isClientSide && this.getPassengers().isEmpty()) {
         Direction facing = this.getDirection();
         Vec3 currentPos = this.position();

         Vec3 targetPos = switch (facing == null ? -1 : VehicleAssemblingTableVehicleEntity.WhenMappings.$EnumSwitchMapping$0[facing.ordinal()]) {
            case 1 -> currentPos.add(-0.5, 0.0, -0.5);
            case 2 -> currentPos.add(0.5, 0.0, 0.5);
            case 3 -> currentPos.add(0.5, 0.0, -0.5);
            case 4 -> currentPos.add(-0.5, 0.0, 0.5);
            default -> currentPos;
         };
         BlockPos targetBlockPos = BlockPos.containing((Position)targetPos);
         boolean canPlace = true;

         for (BlockPart part : BlockPart.getEntries()) {
            Intrinsics.checkNotNull(targetBlockPos);
            Intrinsics.checkNotNull(facing);
            BlockPos blockPos = part.relative(targetBlockPos, facing);
            BlockState blockState = this.level().getBlockState(blockPos);
            if (!blockState.canBeReplaced()) {
               canPlace = false;
               break;
            }
         }

         if (!canPlace) {
            player.displayClientMessage(
               (Component)Component.translatable("tips.superbwarfare.vehicle_assembling_table.warn").withStyle(ChatFormatting.RED), true
            );
            return InteractionResult.FAIL;
         } else {
            for (BlockPart partx : BlockPart.getEntries()) {
               Intrinsics.checkNotNull(targetBlockPos);
               Intrinsics.checkNotNull(facing);
               BlockPos blockPos = partx.relative(targetBlockPos, facing);
               BlockState state = (BlockState)((BlockState)((Block)ModBlocks.VEHICLE_ASSEMBLING_TABLE.get())
                     .defaultBlockState()
                     .setValue((Property)VehicleAssemblingTableBlock.FACING, (Comparable)facing))
                  .setValue((Property)VehicleAssemblingTableBlock.BLOCK_PART, partx);
               this.level().setBlock(blockPos, state, 3);
            }

            this.discard();
            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected void beforeVehicleTick() {
      this.deltaXo = this.deltaX;
      this.deltaYo = this.deltaY;
      super.beforeVehicleTick();
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.jumpCooldown > 0) {
         int f = this.jumpCooldown;
         this.jumpCooldown = f + -1;
      }

      this.deltaX = this.getMouseMoveSpeedY();
      if (this.leftInputDown() && this.rightInputDown()) {
         this.deltaX = 0.0F;
      } else if (this.leftInputDown()) {
         this.deltaX = -1.0F;
      } else if (this.rightInputDown()) {
         this.deltaX = 1.0F;
      }

      float f = this.onGround() ? 0.85F : 0.9F;
      Vec3 var10001 = this.getDeltaMovement().multiply(f, f, f);
      Intrinsics.checkNotNullExpressionValue(var10001, "multiply(...)");
      this.setDeltaMovement(var10001);
      if (this.isInWater() && super.tickCount % 4 == 0) {
         var10001 = this.getDeltaMovement().multiply(0.6, 0.6, 0.6);
         Intrinsics.checkNotNullExpressionValue(var10001, "multiply(...)");
         this.setDeltaMovement(var10001);
         if (this.getLastTickSpeed() > 0.4) {
            RegistryAccess var4 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var4, "registryAccess(...)");
            this.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(var4, this, this.getFirstPassenger() == null ? this : this.getFirstPassenger()),
               (float)(20 * ((this.getLastTickSpeed() - 0.4) * (this.getLastTickSpeed() - 0.4)))
            );
         }
      }
   }

   @Override
   public void travel() {
      Entity passenger = this.getFirstPassenger();
      this.setPower(this.getPower() * 0.95F);
      if (passenger == null || this.isInWater()) {
         this.setLeftInputDown(false);
         this.setRightInputDown(false);
         this.setForwardInputDown(false);
         this.setBackInputDown(false);
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.96, 1.0, 0.96));
      } else if (passenger instanceof Player) {
         if (this.forwardInputDown()) {
            this.setPower(Math.min(this.getPower() + 0.1F, 1.0F));
         }

         this.setDeltaRot(this.getDeltaRot() * 0.8F);
         if (this.backInputDown()) {
            this.setPower(Math.max(this.getPower() - (this.getPower() > 0.0F ? 0.1F : 0.01F), this.onGround() ? -0.2F : 0.2F));
            if (this.rightInputDown()) {
               this.setDeltaRot(this.getDeltaRot() + 0.4F);
            } else if (this.leftInputDown()) {
               this.setDeltaRot(this.getDeltaRot() - 0.4F);
            }
         } else if (this.rightInputDown()) {
            this.setDeltaRot(this.getDeltaRot() - 0.4F);
         } else if (this.leftInputDown()) {
            this.setDeltaRot(this.getDeltaRot() + 0.4F);
         }

         if (this.downInputDown()) {
            this.setPower(0.0F);
         }

         if (this.upInputDown() && this.onGround() && this.jumpCooldown == 0) {
            this.jumpCooldown = 40;
            Level level = this.level();
            if (level instanceof ServerLevel) {
               ((ServerLevel)level).playSound(null, this.getOnPos(), (SoundEvent)ModSounds.WHEEL_CHAIR_JUMP.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
            }

            Vec3 movement = this.getForward().multiply(1.0, 0.0, 1.0).normalize().scale(0.7);
            this.setDeltaMovement(this.getDeltaMovement().add(movement.x, 1.0, movement.z));
         }

         float diffY = RangesKt.coerceIn(Mth.wrapDegrees(((Player)passenger).getYHeadRot() - this.getYRot()), -90.0F, 90.0F);
         float diffX = RangesKt.coerceIn(Mth.wrapDegrees(((Player)passenger).getXRot() - this.getXRot()), -60.0F, 60.0F);
         float addX = RangesKt.coerceIn(Math.min((float)Math.max(this.getDeltaMovement().length() - 0.1, 0.01), 0.9F) * diffX, -4.0F, 4.0F);
         float addZ = this.getDeltaRot() - (this.onGround() ? 0.0F : 0.01F) * diffY * (float)this.getDeltaMovement().length();
         float yRotSync = (float)(-RangesKt.coerceIn(50 * this.getDeltaMovement().length(), 2.0, 4.0) * this.getDeltaRot());
         this.setYRot(this.getYRot() + yRotSync);
         this.setXRot(RangesKt.coerceIn(this.getXRot() + addX, this.onGround() ? -12 : -120, this.onGround() ? 3 : 120));
         this.setZRot(this.getRoll() - 0.2F * addZ);
      }

      double powerValue = 0.05 * this.getPower();
      Vec3 var10001 = this.getDeltaMovement().add(this.getForward().multiply(1.0, 0.0, 1.0).normalize().multiply(powerValue, powerValue, powerValue));
      Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
      this.setDeltaMovement(var10001);
   }

   @Override
   public void destroy() {
      super.destroy();
      if (this.level() instanceof ServerLevel) {
         ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack((ItemLike)ModItems.VEHICLE_ASSEMBLING_TABLE.get()));
         item.setPickUpDelay(50);
         this.level().addFreshEntity((Entity)item);
      }

      this.discard();
   }

   @NotNull
   @Override
   public List<ItemStack> getRetrieveItems() {
      ItemStack[] var1 = new ItemStack[]{new ItemStack((ItemLike)ModItems.VEHICLE_ASSEMBLING_TABLE.get())};
      return CollectionsKt.mutableListOf(var1);
   }

   @Override
   public void openCustomInventoryScreen(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      player.openMenu(this);
   }

   @Override
   public void openMenu(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (player instanceof ServerPlayer) {
         NetworkHooks.openScreen((ServerPlayer)player, (MenuProvider)(new SimpleMenuProvider((MenuConstructor)this, (Component)Component.empty())));
      }
   }

   @Nullable
   @Override
   public AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull Player pPlayer) {
      Intrinsics.checkNotNullParameter(pPlayerInventory, "pPlayerInventory");
      Intrinsics.checkNotNullParameter(pPlayer, "pPlayer");
      ContainerLevelAccess var10004 = ContainerLevelAccess.NULL;
      Intrinsics.checkNotNullExpressionValue(ContainerLevelAccess.NULL, "NULL");
      return new VehicleAssemblingMenu(pContainerId, pPlayerInventory, var10004, true);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Direction.values().length];

         try {
            var0[Direction.WEST.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[Direction.EAST.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Direction.NORTH.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Direction.SOUTH.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
