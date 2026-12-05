package com.atsuishio.superbwarfare.block.entity;

import com.atsuishio.superbwarfare.block.FuMO25Block;
import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModBlockEntities;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData;
import com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import java.util.List;
import java.util.UUID;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FuMO25BlockEntity extends BlockEntity implements MenuProvider {
   @NotNull
   public static final FuMO25BlockEntity.Companion Companion = new FuMO25BlockEntity.Companion(null);
   @NotNull
   private LazyOptional<EnergyStorage> energyHandler;
   @NotNull
   private FuMO25BlockEntity.FuncType type;
   private boolean powered;
   private int tickO;
   private int tick;
   @Nullable
   private UUID ownerUUID;
   @NotNull
   private final ContainerEnergyData dataAccess;
   public static final int MAX_ENERGY = 1000000;
   public static final int DEFAULT_RANGE = 96;
   public static final int MAX_RANGE = 128;
   public static final int GLOW_RANGE = 64;
   public static final int DEFAULT_ENERGY_COST = 256;
   public static final int MAX_ENERGY_COST = 1024;
   public static final int DEFAULT_MIN_ENERGY = 64000;
   public static final int MAX_DATA_COUNT = 5;

   public FuMO25BlockEntity(@NotNull BlockPos pPos, @NotNull BlockState pBlockState) {
      super((BlockEntityType)ModBlockEntities.FUMO_25.get(), pPos, pBlockState);
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pBlockState, "pBlockState");
      LazyOptional var10001 = LazyOptional.of(FuMO25BlockEntity::energyHandler$lambda$0);
      Intrinsics.checkNotNullExpressionValue(var10001, "of(...)");
      this.energyHandler = var10001;
      this.type = FuMO25BlockEntity.FuncType.NORMAL;
      this.dataAccess = new ContainerEnergyData() {
         @Override
         public long get(int index) {
            return switch (index) {
               case 0 -> {
                  Long var2 = FuMO25BlockEntity.this.energyHandler.map(x -> (long)x.getEnergyStored()).orElse(0L);
                  Intrinsics.checkNotNullExpressionValue(var2, "orElse(...)");
                  yield var2.longValue();
               }
               case 1 -> FuMO25BlockEntity.this.getFuncType().ordinal();
               case 2 -> FuMO25BlockEntity.this.getPowered() ? 1L : 0L;
               case 3 -> FuMO25BlockEntity.this.getTick();
               case 4 -> FuMO25BlockEntity.this.getTickO();
               default -> 0L;
            };
         }

         @Override
         public void set(int index, long value) {
            switch (index) {
               case 0:
                  FuMO25BlockEntity.this.energyHandler.ifPresent(x -> x.receiveEnergy((int)value, false));
                  break;
               case 1:
                  FuMO25BlockEntity.this.setFuncType((FuMO25BlockEntity.FuncType)FuMO25BlockEntity.FuncType.getEntries().get((int)value));
                  break;
               case 2:
                  FuMO25BlockEntity.this.setPowered(value == 1L);
                  break;
               case 3:
                  FuMO25BlockEntity.this.setTick((int)value);
                  break;
               case 4:
                  FuMO25BlockEntity.this.setTickO((int)value);
            }
         }

         @Override
         public int getCount() {
            return 5;
         }

         private static final Long get$lambda$0(EnergyStorage it) {
            Intrinsics.checkNotNullParameter(it, "it");
            return (long)it.getEnergyStored();
         }

         private static final Long get$lambda$1(Function1 $tmp0, Object p0) {
            Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
            Intrinsics.checkNotNullParameter(p0, "p0");
            return (Long)$tmp0.invoke(p0);
         }

         private static final Unit set$lambda$2(long $value, EnergyStorage it) {
            Intrinsics.checkNotNullParameter(it, "it");
            it.receiveEnergy((int)$value, false);
            return Unit.INSTANCE;
         }

         private static final void set$lambda$3(Function1 $tmp0, Object p0) {
            Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
            Intrinsics.checkNotNullParameter(p0, "p0");
            $tmp0.invoke(p0);
         }
      };
   }

   @NotNull
   public final FuMO25BlockEntity.FuncType getFuncType() {
      return this.type;
   }

   public final void setFuncType(@NotNull FuMO25BlockEntity.FuncType var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      this.type = var1;
   }

   public final boolean getPowered() {
      return this.powered;
   }

   public final void setPowered(boolean var1) {
      this.powered = var1;
   }

   public final int getTickO() {
      return this.tickO;
   }

   public final void setTickO(int var1) {
      this.tickO = var1;
   }

   public final int getTick() {
      return this.tick;
   }

   public final void setTick(int var1) {
      this.tick = var1;
   }

   @Nullable
   public final UUID getOwnerUUID() {
      return this.ownerUUID;
   }

   public final void setOwnerUUID(@Nullable UUID var1) {
      this.ownerUUID = var1;
   }

   @NotNull
   protected final ContainerEnergyData getDataAccess() {
      return this.dataAccess;
   }

   private final void setGlowEffect() {
      if (this.type == FuMO25BlockEntity.FuncType.GLOW) {
         if (super.level != null) {
            Level level = super.level;
            BlockPos pos = this.getBlockPos();
            List entities = SeekTool.getEntitiesWithinRange(pos, level, 64.0);
            Intrinsics.checkNotNull(entities);
            Iterable $this$forEach$iv = entities;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               Entity it = (Entity)element$iv;
               int $i$a$_forEach_FuMO25BlockEntity$setGlowEffect$1 = 0;
               if (it instanceof LivingEntity) {
                  ((LivingEntity)it).addEffect(new MobEffectInstance(MobEffects.GLOWING, 110, 0, true, false));
               }
            }
         }
      }
   }

   public void load(@NotNull CompoundTag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      super.load(tag);
      if (tag.contains("Energy")) {
         this.getCapability(ForgeCapabilities.ENERGY).ifPresent(_a0 -> FuMO25BlockEntity.load$lambda$2(tag, (IEnergyStorage)_a0));
      }

      this.type = (FuMO25BlockEntity.FuncType)FuMO25BlockEntity.FuncType.getEntries().get(RangesKt.coerceIn(tag.getInt("Type"), 0, 3));
      this.powered = tag.getBoolean("Powered");
      this.tick = tag.getInt("Tick");
      this.tickO = tag.getInt("TickO");
      if (tag.contains("OwnerUUID")) {
         this.ownerUUID = tag.getUUID("OwnerUUID");
      }
   }

   protected void saveAdditional(@NotNull CompoundTag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      super.saveAdditional(tag);
      this.getCapability(ForgeCapabilities.ENERGY).ifPresent(_a0 -> FuMO25BlockEntity.saveAdditional$lambda$4(tag, (IEnergyStorage)_a0));
      tag.putInt("Type", this.type.ordinal());
      tag.putBoolean("Powered", this.powered);
      tag.putInt("Tick", this.tick);
      tag.putInt("TickO", this.tickO);
      if (this.ownerUUID != null) {
         UUID it = this.ownerUUID;
         int $i$a$_let_FuMO25BlockEntity$saveAdditional$2 = 0;
         tag.putUUID("OwnerUUID", it);
      }
   }

   @NotNull
   public Component getDisplayName() {
      MutableComponent var10000 = Component.empty();
      Intrinsics.checkNotNullExpressionValue(var10000, "empty(...)");
      return (Component)var10000;
   }

   @Nullable
   public AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull Player pPlayer) {
      Intrinsics.checkNotNullParameter(pPlayerInventory, "pPlayerInventory");
      Intrinsics.checkNotNullParameter(pPlayer, "pPlayer");
      if (super.level == null) {
         return null;
      } else {
         Level var10004 = super.level;
         Intrinsics.checkNotNull(super.level);
         ContainerLevelAccess var4 = ContainerLevelAccess.create(var10004, this.getBlockPos());
         Intrinsics.checkNotNullExpressionValue(var4, "create(...)");
         return new FuMO25Menu(pContainerId, pPlayerInventory, var4, this.dataAccess);
      }
   }

   public final void sync() {
      if (super.level != null) {
         Level level = super.level;
         if (!level.isClientSide) {
            this.setChanged();
            level.sendBlockUpdated(super.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         }
      }
   }

   @NotNull
   public CompoundTag getUpdateTag() {
      CompoundTag tag = new CompoundTag();
      this.saveAdditional(tag);
      return tag;
   }

   @NotNull
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      ClientboundBlockEntityDataPacket var10000 = ClientboundBlockEntityDataPacket.create(this);
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      return (Packet<ClientGamePacketListener>)var10000;
   }

   public void handleUpdateTag(@Nullable CompoundTag tag) {
      if (tag != null) {
         int $i$a$_let_FuMO25BlockEntity$handleUpdateTag$1 = 0;
         this.load(tag);
      }
   }

   public void onDataPacket(@NotNull Connection net, @NotNull ClientboundBlockEntityDataPacket pkt) {
      Intrinsics.checkNotNullParameter(net, "net");
      Intrinsics.checkNotNullParameter(pkt, "pkt");
      this.handleUpdateTag(pkt.getTag());
   }

   @NotNull
   public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
      Intrinsics.checkNotNullParameter(cap, "cap");
      if (cap == ForgeCapabilities.ENERGY) {
         LazyOptional var3 = this.energyHandler.cast();
         Intrinsics.checkNotNullExpressionValue(var3, "cast(...)");
         return var3;
      } else {
         LazyOptional var10000 = super.getCapability(cap, side);
         Intrinsics.checkNotNullExpressionValue(var10000, "getCapability(...)");
         return var10000;
      }
   }

   public void invalidateCaps() {
      super.invalidateCaps();
      this.energyHandler.invalidate();
   }

   public void reviveCaps() {
      super.reviveCaps();
      this.energyHandler = LazyOptional.of(FuMO25BlockEntity::reviveCaps$lambda$8);
   }

   private static final EnergyStorage energyHandler$lambda$0() {
      return new EnergyStorage(1000000);
   }

   private static final Unit load$lambda$2(CompoundTag $tag, IEnergyStorage it) {
      Intrinsics.checkNotNullParameter($tag, "$tag");
      Intrinsics.checkNotNullParameter(it, "it");
      ((EnergyStorage)it).deserializeNBT($tag.get("Energy"));
      return Unit.INSTANCE;
   }

   private static final void load$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final Unit saveAdditional$lambda$4(CompoundTag $tag, IEnergyStorage it) {
      Intrinsics.checkNotNullParameter($tag, "$tag");
      Intrinsics.checkNotNullParameter(it, "it");
      $tag.put("Energy", ((EnergyStorage)it).serializeNBT());
      return Unit.INSTANCE;
   }

   private static final void saveAdditional$lambda$5(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final EnergyStorage reviveCaps$lambda$8() {
      return new EnergyStorage(1000000);
   }

         public static final class Companion {
      private Companion() {
      }

      public final void serverTick(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull FuMO25BlockEntity blockEntity) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(state, "state");
         Intrinsics.checkNotNullParameter(blockEntity, "blockEntity");
         Integer energy = blockEntity.energyHandler.map(_a0 -> FuMO25BlockEntity.Companion.serverTick$lambda$0((EnergyStorage)_a0)).orElse(0);
         blockEntity.setTickO(blockEntity.getTick());
         if ((Boolean)state.getValue((Property)FuMO25Block.POWERED)) {
            int funcType = blockEntity.getTick();
            blockEntity.setTick(funcType + 1);
            blockEntity.sync();
         }

         FuMO25BlockEntity.FuncType funcType = blockEntity.getFuncType();
         int energyCost = funcType == FuMO25BlockEntity.FuncType.WIDER ? 1024 : 256;
         double f = Mth.sin(blockEntity.getTick() * (float) (Math.PI / 180.0));
         double f1 = -Mth.cos(blockEntity.getTick() * (float) (Math.PI / 180.0));
         Vec3 direct = new Vec3(f, 0.0, f1);
         if (energy < energyCost) {
            if ((Boolean)state.getValue((Property)FuMO25Block.POWERED)) {
               level.setBlockAndUpdate(pos, (BlockState)state.setValue((Property)FuMO25Block.POWERED, false));
               level.playSound(null, pos, (SoundEvent)ModSounds.RADAR_SEARCH_END.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
               blockEntity.setPowered(false);
               BlockEntity.setChanged(level, pos, state);
            }
         } else if (!(Boolean)state.getValue((Property)FuMO25Block.POWERED)) {
            if (energy >= 64000) {
               level.setBlockAndUpdate(pos, (BlockState)state.setValue((Property)FuMO25Block.POWERED, true));
               level.playSound(null, pos, (SoundEvent)ModSounds.RADAR_SEARCH_START.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
               blockEntity.setPowered(true);
               BlockEntity.setChanged(level, pos, state);
            }
         } else {
            blockEntity.energyHandler.ifPresent(_a0 -> FuMO25BlockEntity.Companion.serverTick$lambda$2(energyCost, (EnergyStorage)_a0));
            if (blockEntity.getTick() == 360) {
               level.playSound(null, pos, (SoundEvent)ModSounds.RADAR_SEARCH_IDLE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            if (blockEntity.getTick() % 100 == 0) {
               blockEntity.setGlowEffect();
            }

            UUID uuid = blockEntity.getOwnerUUID();
            if (uuid != null) {
               Player owner = level.getPlayerByUUID(uuid);
               if (owner != null && level instanceof ServerLevel) {
                  this.scanEntities((ServerLevel)level, pos, blockEntity, owner, direct);
               }
            }
         }

         int deltaT = Math.abs(blockEntity.getTick() - blockEntity.getTickO());

         while (blockEntity.getTick() > 360) {
            blockEntity.setTick(blockEntity.getTick() - 360);
            blockEntity.setTickO(blockEntity.getTick() - deltaT);
         }

         while (blockEntity.getTick() <= 0) {
            blockEntity.setTick(blockEntity.getTick() + 360);
            blockEntity.setTickO(deltaT + blockEntity.getTick());
         }
      }

      public final void scanEntities(
         @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull FuMO25BlockEntity blockEntity, @NotNull Player player, @NotNull Vec3 vec3
      ) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(blockEntity, "blockEntity");
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(vec3, "vec3");
         if ((Boolean)MiscConfig.SYNC_ENTITY_OVER_RANGE.get()) {
            int var10000 = level.getServer().getTickCount();
            Object var10001 = MiscConfig.SYNC_ENTITY_INTERVAL.get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            if (var10000 % ((Number)var10001).intValue() == 0) {
               int range = blockEntity.getFuncType() == FuMO25BlockEntity.FuncType.WIDER ? 2048 : 1024;
               long scanStarted = NetworkTelemetry.INSTANCE.isEnabled() ? System.nanoTime() : 0L;
               IntRef candidates = new IntRef();
               IntRef losChecks = new IntRef();
               Iterable var19 = level.getAllEntities();
               Intrinsics.checkNotNullExpressionValue(var19, "getAllEntities(...)");
               List hostileList = SequencesKt.toList(
                  SequencesKt.mapNotNull(CollectionsKt.asSequence(var19), _a0 -> FuMO25BlockEntity.Companion.scanEntities$lambda$4(candidates, range, pos, player, vec3, losChecks, level, (Entity)_a0))
               );
               int recipients = 0;
               List var20 = level.players();
               Intrinsics.checkNotNullExpressionValue(var20, "players(...)");
               Sequence $this$forEach$iv = SequencesKt.filter(CollectionsKt.asSequence(var20), _a0 -> FuMO25BlockEntity.Companion.scanEntities$lambda$5(player, ((ServerPlayer)_a0)));
               int $i$f$forEach = 0;

               for (Object element$iv : kotlin.sequences.SequencesKt.asIterable($this$forEach$iv)) {
                  ServerPlayer it = (ServerPlayer)element$iv;
                  int $i$a$_forEach_FuMO25BlockEntity$Companion$scanEntities$2 = 0;
                  recipients++;
                  Intrinsics.checkNotNull(it);
                  Player var21 = (Player)it;
                  ResourceLocation var10003 = level.dimension().location();
                  Intrinsics.checkNotNullExpressionValue(var10003, "location(...)");
                  MinecraftUtil.sendPacketTo(var21, new EntitySyncMessage(var10003, hostileList, false));
               }

               NetworkTelemetry.INSTANCE
                  .recordSystemWork(
                     "contact.fumo25",
                     candidates.element,
                     recipients,
                     hostileList.size(),
                     losChecks.element,
                     scanStarted == 0L ? 0L : System.nanoTime() - scanStarted
                  );
            }
         }
      }

      private static final Integer serverTick$lambda$0(EnergyStorage it) {
         Intrinsics.checkNotNullParameter(it, "it");
         return it.getEnergyStored();
      }

      private static final Integer serverTick$lambda$1(Function1 $tmp0, Object p0) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         Intrinsics.checkNotNullParameter(p0, "p0");
         return (Integer)$tmp0.invoke(p0);
      }

      private static final Unit serverTick$lambda$2(int $energyCost, EnergyStorage it) {
         Intrinsics.checkNotNullParameter(it, "it");
         it.extractEnergy($energyCost, false);
         return Unit.INSTANCE;
      }

      private static final void serverTick$lambda$3(Function1 $tmp0, Object p0) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         Intrinsics.checkNotNullParameter(p0, "p0");
         $tmp0.invoke(p0);
      }

      private static final EntitySyncMessage.SyncedEntity scanEntities$lambda$4(
         IntRef $candidates, int $range, BlockPos $pos, Player $player, Vec3 $vec3, IntRef $losChecks, ServerLevel $level, Entity it
      ) {
         boolean var13;
         label34: {
            label33: {
               Intrinsics.checkNotNullParameter($candidates, "$candidates");
               Intrinsics.checkNotNullParameter($pos, "$pos");
               Intrinsics.checkNotNullParameter($player, "$player");
               Intrinsics.checkNotNullParameter($vec3, "$vec3");
               Intrinsics.checkNotNullParameter($losChecks, "$losChecks");
               Intrinsics.checkNotNullParameter($level, "$level");
               int seekRange = $candidates.element++;
               double seekRangex = $range * $range
                  * (
                     it instanceof VehicleEntity && !((VehicleEntity)it).isWreck()
                        ? ((VehicleEntity)it).computed().trackDistanceMultiply * ((VehicleEntity)it).computed().trackDistanceMultiply
                        : 1.0
                  );
               if (!(it instanceof VehicleEntity)) {
                  VehicleConfig var10000 = VehicleConfig.INSTANCE;
                  EntityType var10001 = it.getType();
                  Intrinsics.checkNotNullExpressionValue(var10001, "getType(...)");
                  if (!var10000.inScanList(var10001)) {
                     break label33;
                  }
               }

               if (SeekTool.NOT_IN_SMOKE.test(it)
                  && it.distanceToSqr($pos.getX(), $pos.getY(), $pos.getZ()) <= seekRangex
                  && !SeekTool.IS_FRIENDLY.test($player, it)
                  && SeekTool.calculateAngle(new Vec3($pos.getX() + 0.5, $pos.getY() + 2.5, $pos.getZ() + 0.5), $vec3, it) < 60.0) {
                  var13 = true;
                  break label34;
               }
            }

            var13 = false;
         }

         boolean preLosMatch = var13;
         if (!preLosMatch) {
            return null;
         } else {
            int var11 = $losChecks.element++;
            Vec3 var14 = new Vec3($pos.getX() + 0.5, $pos.getY() + 2.5, $pos.getZ() + 0.5);
            Vec3 var15 = it.getEyePosition();
            Intrinsics.checkNotNullExpressionValue(var15, "getEyePosition(...)");
            if (!VectorTool.checkNoClip(var14, var15, (Level)$level)) {
               return null;
            } else {
               int var10002 = it.getId();
               ResourceLocation var10003 = ForgeRegistries.ENTITY_TYPES.getKey(it.getType());
               Intrinsics.checkNotNull(var10003);
               Vec3 var10004 = it.position();
               Intrinsics.checkNotNullExpressionValue(var10004, "position(...)");
               Vec3 var10005 = it.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10005, "getDeltaMovement(...)");
               CompoundTag var10006 = it.serializeNBT();
               Intrinsics.checkNotNullExpressionValue(var10006, "serializeNBT(...)");
               return new EntitySyncMessage.SyncedEntity(var10002, var10003, var10004, var10005, (Tag)var10006);
            }
         }
      }

      private static final boolean scanEntities$lambda$5(Player $player, ServerPlayer it) {
         Intrinsics.checkNotNullParameter($player, "$player");
         return SeekTool.IS_FRIENDLY.test($player, it);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum FuncType {
      NORMAL,
      WIDER,
      GLOW,
      GUIDE;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<FuMO25BlockEntity.FuncType> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final FuMO25BlockEntity.FuncType[] $values() {
         return new FuMO25BlockEntity.FuncType[]{NORMAL, WIDER, GLOW, GUIDE};
      }
   }
}
