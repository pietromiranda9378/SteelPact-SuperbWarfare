package com.atsuishio.superbwarfare.block;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.send.DoubleJumpMessage;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class JumpPadBlock extends Block {
   @NotNull
   public static final JumpPadBlock.Companion Companion = new JumpPadBlock.Companion(null);
   @JvmField
   @NotNull
   public static final BooleanProperty WATERLOGGED;
   @JvmField
   @NotNull
   public static final DirectionProperty FACING;
   @JvmField
   @NotNull
   public static final BooleanProperty ACTIVATED;
   private static final int ACTIVATION_TICKS = 4;

   public JumpPadBlock() {
      super(
         Properties.of()
            .forceSolidOn()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(3.0F, 8.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor(JumpPadBlock::_init_$lambda$0)
      );
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)super.stateDefinition.any()).setValue((Property)FACING, (Comparable)Direction.NORTH))
               .setValue((Property)WATERLOGGED, false))
            .setValue((Property)ACTIVATED, false)
      );
   }

   public boolean propagatesSkylightDown(@NotNull BlockState state, @NotNull BlockGetter reader, @NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(reader, "reader");
      Intrinsics.checkNotNullParameter(pos, "pos");
      return true;
   }

   @NotNull
   public VoxelShape getVisualShape(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos, @NotNull CollisionContext context) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(world, "world");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(context, "context");
      VoxelShape var10000 = Shapes.empty();
      Intrinsics.checkNotNullExpressionValue(var10000, "empty(...)");
      return var10000;
   }

   @NotNull
   public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos, @NotNull CollisionContext context) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(world, "world");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(context, "context");
      Direction var10000 = (Direction)state.getValue((Property)FACING);
      VoxelShape var17;
      switch (var10000 == null ? -1 : JumpPadBlock.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)var10000).ordinal()]) {
         case 1:
            VoxelShape var20 = Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
            VoxelShape[] var12 = new VoxelShape[]{
               Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
               Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
               Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
               Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
               Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
            };
            var17 = Shapes.or(var20, var12);
            Intrinsics.checkNotNullExpressionValue(var17, "or(...)");
            break;
         case 2:
            VoxelShape var19 = Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
            VoxelShape[] var11 = new VoxelShape[]{
               Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
               Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
               Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
               Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
               Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
            };
            var17 = Shapes.or(var19, var11);
            Intrinsics.checkNotNullExpressionValue(var17, "or(...)");
            break;
         case 3:
            VoxelShape var18 = Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
            VoxelShape[] var10 = new VoxelShape[]{
               Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
               Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
               Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
               Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
               Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
            };
            var17 = Shapes.or(var18, var10);
            Intrinsics.checkNotNullExpressionValue(var17, "or(...)");
            break;
         default:
            VoxelShape var13 = Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
            VoxelShape[] var6 = new VoxelShape[]{
               Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
               Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
               Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
               Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
               Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
            };
            Shapes.or(var13, var6);
            VoxelShape var14 = Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
            var6 = new VoxelShape[]{
               Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
               Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
               Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
               Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
               Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
            };
            Shapes.or(var14, var6);
            VoxelShape var15 = Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
            var6 = new VoxelShape[]{
               Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
               Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
               Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
               Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
               Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
            };
            Shapes.or(var15, var6);
            VoxelShape var16 = Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
            var6 = new VoxelShape[]{
               Block.box(14.0, -0.1, -0.25, 16.25, 3.25, 2.0),
               Block.box(14.0, -0.1, 14.0, 16.25, 3.25, 16.25),
               Block.box(-0.25, -0.1, 14.0, 2.0, 3.25, 16.25),
               Block.box(-0.25, -0.1, -0.25, 2.0, 3.25, 2.0),
               Block.box(1.0, 3.0, 1.0, 15.0, 4.0, 15.0)
            };
            VoxelShape var5 = Shapes.or(var16, var6);
            Intrinsics.checkNotNull(var5);
            var17 = var5;
      }

      return var17;
   }

   protected void createBlockStateDefinition(@NotNull Builder<Block, BlockState> builder) {
      Intrinsics.checkNotNullParameter(builder, "builder");
      Property[] var2 = new Property[]{FACING, WATERLOGGED, ACTIVATED};
      builder.add(var2);
   }

   @Nullable
   public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState()
               .setValue((Property)FACING, (Comparable)context.getHorizontalDirection().getOpposite()))
            .setValue((Property)WATERLOGGED, flag))
         .setValue((Property)ACTIVATED, false);
   }

   @NotNull
   public FluidState getFluidState(@NotNull BlockState state) {
      Intrinsics.checkNotNullParameter(state, "state");
      FluidState var10000;
      if ((Boolean)state.getValue((Property)WATERLOGGED)) {
         var10000 = Fluids.WATER.getSource(false);
         Intrinsics.checkNotNullExpressionValue(var10000, "getSource(...)");
      } else {
         var10000 = super.getFluidState(state);
         Intrinsics.checkNotNullExpressionValue(var10000, "getFluidState(...)");
      }

      return var10000;
   }

   @NotNull
   public BlockState rotate(@NotNull BlockState state, @NotNull Rotation rot) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(rot, "rot");
      Object var10000 = state.setValue((Property)FACING, (Comparable)rot.rotate((Direction)state.getValue((Property)FACING)));
      Intrinsics.checkNotNullExpressionValue(var10000, "setValue(...)");
      return (BlockState)var10000;
   }

   @NotNull
   public BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirrorIn) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(mirrorIn, "mirrorIn");
      BlockState var10000 = state.rotate(mirrorIn.getRotation((Direction)state.getValue((Property)FACING)));
      Intrinsics.checkNotNullExpressionValue(var10000, "rotate(...)");
      return var10000;
   }

   @NotNull
   public BlockState updateShape(
      @NotNull BlockState state,
      @NotNull Direction facing,
      @NotNull BlockState facingState,
      @NotNull LevelAccessor world,
      @NotNull BlockPos currentPos,
      @NotNull BlockPos facingPos
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(facing, "facing");
      Intrinsics.checkNotNullParameter(facingState, "facingState");
      Intrinsics.checkNotNullParameter(world, "world");
      Intrinsics.checkNotNullParameter(currentPos, "currentPos");
      Intrinsics.checkNotNullParameter(facingPos, "facingPos");
      if ((Boolean)state.getValue((Property)WATERLOGGED)) {
         world.scheduleTick(currentPos, (Fluid)Fluids.WATER, Fluids.WATER.getTickDelay((LevelReader)world));
      }

      BlockState var10000 = super.updateShape(state, facing, facingState, world, currentPos, facingPos);
      Intrinsics.checkNotNullExpressionValue(var10000, "updateShape(...)");
      return var10000;
   }

   public void entityInside(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(entity, "entity");
      super.entityInside(state, level, pos, entity);
      if (!(entity instanceof TargetEntity)) {
         if (entity.isShiftKeyDown()) {
            if (entity.onGround()) {
               entity.setDeltaMovement(new Vec3(5 * entity.getLookAngle().x, 1.5, 5 * entity.getLookAngle().z));
            } else {
               entity.setDeltaMovement(new Vec3(1.8 * entity.getLookAngle().x, 1.5, 1.8 * entity.getLookAngle().z));
            }
         } else {
            entity.setDeltaMovement(new Vec3(0.7 * entity.getDeltaMovement().x(), 1.7, 0.7 * entity.getDeltaMovement().z()));
         }

         if (!level.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
            Companion.setOutputPower((LevelAccessor)level, state, pos, 4);
         }

         if (!level.isClientSide()) {
            if (entity instanceof ServerPlayer) {
               DoubleJumpMessage.recordJumpPadBounce((ServerPlayer)entity, level.getGameTime());
            }

            level.playSound(null, BlockPos.containing(pos.getX(), pos.getY(), pos.getZ()), (SoundEvent)ModSounds.JUMP.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
         } else {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), (SoundEvent)ModSounds.JUMP.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
         }

         entity.passengers.stream().filter(_a0 -> JumpPadBlock.entityInside$lambda$1((Entity)_a0)).findFirst().ifPresent(_a0 -> JumpPadBlock.entityInside$lambda$4((Entity)_a0));
         if (entity instanceof Player && entity.level().isClientSide) {
            Mod.Companion.queueClientWork(2, JumpPadBlock::entityInside$lambda$6);
         }
      }
   }

   public boolean isSignalSource(@NotNull BlockState pState) {
      Intrinsics.checkNotNullParameter(pState, "pState");
      return true;
   }

   public int getSignal(@NotNull BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull Direction pDirection) {
      Intrinsics.checkNotNullParameter(pState, "pState");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pDirection, "pDirection");
      return Boolean.TRUE.equals(pState.getValue((Property)ACTIVATED)) ? 15 : 0;
   }

   public void tick(@NotNull BlockState pState, @NotNull ServerLevel pLevel, @NotNull BlockPos pPos, @NotNull RandomSource pRandom) {
      Intrinsics.checkNotNullParameter(pState, "pState");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pRandom, "pRandom");
      if ((Boolean)pState.getValue((Property)ACTIVATED)) {
         pLevel.setBlock(pPos, (BlockState)pState.setValue((Property)ACTIVATED, false), 3);
      }
   }

   private static final boolean _init_$lambda$0(BlockState var0, BlockGetter var1, BlockPos var2) {
      return false;
   }

   private static final boolean entityInside$lambda$1(Entity it) {
      return it instanceof Player && ((Player)it).level().isClientSide;
   }

   private static final boolean entityInside$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final void entityInside$lambda$4$lambda$3() {
      ClientEventHandler.canDoubleJump = true;
   }

   private static final Unit entityInside$lambda$4(Entity var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      Mod.Companion.queueClientWork(2, JumpPadBlock::entityInside$lambda$4$lambda$3);
      return Unit.INSTANCE;
   }

   private static final void entityInside$lambda$5(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final void entityInside$lambda$6() {
      ClientEventHandler.canDoubleJump = true;
   }

   static {
      BooleanProperty var10000 = BlockStateProperties.WATERLOGGED;
      Intrinsics.checkNotNullExpressionValue(BlockStateProperties.WATERLOGGED, "WATERLOGGED");
      WATERLOGGED = var10000;
      DirectionProperty var0 = HorizontalDirectionalBlock.FACING;
      Intrinsics.checkNotNullExpressionValue(HorizontalDirectionalBlock.FACING, "FACING");
      FACING = var0;
      var10000 = BooleanProperty.create("activated");
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      ACTIVATED = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      private final void setOutputPower(LevelAccessor pLevel, BlockState pState, BlockPos pPos, int pWaitTime) {
         pLevel.setBlock(pPos, (BlockState)pState.setValue((Property)JumpPadBlock.ACTIVATED, true), 3);
         pLevel.scheduleTick(pPos, pState.getBlock(), pWaitTime);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Direction.values().length];

         try {
            var0[Direction.NORTH.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Direction.EAST.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Direction.WEST.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
