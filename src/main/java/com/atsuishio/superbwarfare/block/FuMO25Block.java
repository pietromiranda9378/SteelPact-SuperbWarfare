package com.atsuishio.superbwarfare.block;

import com.atsuishio.superbwarfare.block.entity.FuMO25BlockEntity;
import com.atsuishio.superbwarfare.init.ModBlockEntities;
import com.atsuishio.superbwarfare.tools.SeekTool;
import java.util.UUID;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FuMO25Block extends BaseEntityBlock {
   @NotNull
   public static final FuMO25Block.Companion Companion = new FuMO25Block.Companion(null);
   @JvmField
   @NotNull
   public static final BooleanProperty POWERED;

   public FuMO25Block() {
      super(Properties.of().sound(SoundType.METAL).strength(3.0F).requiresCorrectToolForDrops());
      this.registerDefaultState((BlockState)((BlockState)super.stateDefinition.any()).setValue((Property)POWERED, false));
   }

   @NotNull
   public InteractionResult use(
      @NotNull BlockState state,
      @NotNull Level level,
      @NotNull BlockPos pos,
      @NotNull Player player,
      @NotNull InteractionHand hand,
      @NotNull BlockHitResult hit
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      Intrinsics.checkNotNullParameter(hit, "hit");
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         BlockEntity blockEntity = level.getBlockEntity(pos);
         if (blockEntity instanceof FuMO25BlockEntity) {
            UUID uuid = ((FuMO25BlockEntity)blockEntity).getOwnerUUID();
            if (uuid != null && !Intrinsics.areEqual(uuid, player.getUUID())) {
               Player owner = level.getPlayerByUUID(uuid);
               if (owner != null && !SeekTool.IS_FRIENDLY.test(owner, player)) {
                  return InteractionResult.FAIL;
               }
            }

            player.openMenu((MenuProvider)blockEntity);
         }

         return InteractionResult.CONSUME;
      }
   }

   @NotNull
   public VoxelShape getShape(@NotNull BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
      Intrinsics.checkNotNullParameter(pState, "pState");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pContext, "pContext");
      VoxelShape var10000 = Shapes.or(BaseEntityBlock.box(1.0, 0.0, 1.0, 15.0, 6.0, 15.0), BaseEntityBlock.box(6.0, 6.0, 6.0, 10.0, 58.0, 10.0));
      Intrinsics.checkNotNullExpressionValue(var10000, "or(...)");
      return var10000;
   }

   @NotNull
   public RenderShape getRenderShape(@NotNull BlockState pState) {
      Intrinsics.checkNotNullParameter(pState, "pState");
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   @Nullable
   public BlockEntity newBlockEntity(@NotNull BlockPos pPos, @NotNull BlockState pState) {
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pState, "pState");
      return new FuMO25BlockEntity(pPos, pState);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      @NotNull Level pLevel, @NotNull BlockState pState, @NotNull BlockEntityType<T> pBlockEntityType
   ) {
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      Intrinsics.checkNotNullParameter(pState, "pState");
      Intrinsics.checkNotNullParameter(pBlockEntityType, "pBlockEntityType");
      if (!pLevel.isClientSide) {
         BlockEntityType var10001 = (BlockEntityType)ModBlockEntities.FUMO_25.get();
         FuMO25BlockEntity.Companion var4 = FuMO25BlockEntity.Companion;
         return BaseEntityBlock.createTickerHelper(pBlockEntityType, var10001, new BlockEntityTicker(var4) {
            // $VF: synthetic field
            final FuMO25BlockEntity.Companion $tmp0;

            {
               this.$tmp0 = $tmp0;
            }

            public final void tick(Level p0, BlockPos p1, BlockState p2, FuMO25BlockEntity p3) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               Intrinsics.checkNotNullParameter(p1, "p1");
               Intrinsics.checkNotNullParameter(p2, "p2");
               Intrinsics.checkNotNullParameter(p3, "p3");
               this.$tmp0.serverTick(p0, p1, p2, p3);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public void tick(Level p0, BlockPos p1, BlockState p2, BlockEntity p3) {
               this.tick(p0, p1, p2, (FuMO25BlockEntity)p3);
            }
         });
      } else {
         return null;
      }
   }

   public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @Nullable LivingEntity placer, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(stack, "stack");
      super.setPlacedBy(level, pos, state, placer, stack);
      if (placer != null) {
         BlockEntity var7 = level.getBlockEntity(pos);
         FuMO25BlockEntity var10000 = var7 instanceof FuMO25BlockEntity ? (FuMO25BlockEntity)var7 : null;
         if ((var7 instanceof FuMO25BlockEntity ? (FuMO25BlockEntity)var7 : null) != null) {
            FuMO25BlockEntity entity = var10000;
            entity.setOwnerUUID(placer.getUUID());
         }
      }
   }

   public void onRemove(@NotNull BlockState pState, @NotNull Level pLevel, @NotNull BlockPos pPos, @NotNull BlockState pNewState, boolean pMovedByPiston) {
      Intrinsics.checkNotNullParameter(pState, "pState");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pNewState, "pNewState");
      if (!pState.is(pNewState.getBlock())) {
         BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
         if (blockEntity instanceof FuMO25BlockEntity) {
            pLevel.updateNeighbourForOutputSignal(pPos, (Block)this);
         }
      }

      super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
   }

   protected void createBlockStateDefinition(@NotNull Builder<Block, BlockState> pBuilder) {
      Intrinsics.checkNotNullParameter(pBuilder, "pBuilder");
      Property[] var2 = new Property[]{POWERED};
      pBuilder.add(var2);
   }

   @Nullable
   public BlockState getStateForPlacement(@NotNull BlockPlaceContext pContext) {
      Intrinsics.checkNotNullParameter(pContext, "pContext");
      return (BlockState)this.defaultBlockState().setValue((Property)POWERED, false);
   }

   static {
      BooleanProperty var10000 = BooleanProperty.create("powered");
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      POWERED = var10000;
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
