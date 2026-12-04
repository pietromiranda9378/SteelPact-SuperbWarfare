package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class EDDEntity extends HangingEntity implements OwnableEntity {
   @NotNull
   public static final EDDEntity.Companion Companion = new EDDEntity.Companion(null);
   private int corner;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Optional<UUID>> OWNER_UUID;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> LAST_ATTACKER_UUID;

   public final int getCorner() {
      return this.corner;
   }

   public final void setCorner(int var1) {
      this.corner = <set-?>;
   }

   @JvmOverloads
   public EDDEntity(@NotNull EntityType<? extends EDDEntity> type, @NotNull Level level, int corner) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      this.corner = corner;
   }

   // $VF: synthetic method
   public EDDEntity(EntityType var1, Level var2, int var3, int var4, DefaultConstructorMarker var5) {
      if ((var4 & 1) != 0) {
         var1 = (EntityType)ModEntities.EDD.get();
      }

      if ((var4 & 4) != 0) {
         var3 = 0;
      }

      this(var1, var2, var3);
   }

   @JvmOverloads
   public EDDEntity(@NotNull EntityType<? extends EDDEntity> type, @Nullable LivingEntity owner, @NotNull Level level, int corner) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      this.corner = corner;
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID());
      }
   }

   // $VF: synthetic method
   public EDDEntity(EntityType var1, LivingEntity var2, Level var3, int var4, int var5, DefaultConstructorMarker var6) {
      if ((var5 & 1) != 0) {
         var1 = (EntityType)ModEntities.EDD.get();
      }

      if ((var5 & 8) != 0) {
         var4 = 0;
      }

      this(var1, var2, var3, var4);
   }

   @JvmOverloads
   public EDDEntity(
      @NotNull EntityType<? extends EDDEntity> type,
      @Nullable LivingEntity owner,
      @NotNull Level level,
      @NotNull BlockPos pos,
      @NotNull Direction direction,
      int corner
   ) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(direction, "direction");
      super(type, level, pos);
      this.corner = corner;
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID());
      }

      this.setDirection(direction);
   }

   // $VF: synthetic method
   public EDDEntity(EntityType var1, LivingEntity var2, Level var3, BlockPos var4, Direction var5, int var6, int var7, DefaultConstructorMarker var8) {
      if ((var7 & 1) != 0) {
         var1 = (EntityType)ModEntities.EDD.get();
      }

      if ((var7 & 32) != 0) {
         var6 = 0;
      }

      this(var1, var2, var3, var4, var5, var6);
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      return source.getDirectEntity() instanceof EDDEntity ? false : super.hurt(source, amount);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      super.entityData.define(OWNER_UUID, Optional.empty());
      super.entityData.define(LAST_ATTACKER_UUID, "undefined");
   }

   protected float getEyeHeight(@NotNull Pose pPose, @NotNull EntityDimensions pDimensions) {
      Intrinsics.checkNotNullParameter(pPose, "pPose");
      Intrinsics.checkNotNullParameter(pDimensions, "pDimensions");
      return 0.0F;
   }

   public void addAdditionalSaveData(@NotNull CompoundTag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      super.addAdditionalSaveData(tag);
      tag.putInt("Corner", this.corner);
      tag.putString("LastAttacker", (String)super.entityData.get(LAST_ATTACKER_UUID));
      if (this.getOwnerUUID() != null) {
         UUID var10002 = this.getOwnerUUID();
         Intrinsics.checkNotNull(var10002);
         tag.putUUID("Owner", var10002);
      }

      tag.putByte("Facing", (byte)super.direction.get3DDataValue());
   }

   public void readAdditionalSaveData(@NotNull CompoundTag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      super.readAdditionalSaveData(tag);
      if (tag.contains("LastAttacker")) {
         super.entityData.set(LAST_ATTACKER_UUID, tag.getString("LastAttacker"));
      }

      if (tag.contains("Corner")) {
         this.corner = tag.getInt("Corner");
      }

      UUID uuid = null;
      if (tag.hasUUID("Owner")) {
         uuid = tag.getUUID("Owner");
      } else {
         String s = tag.getString("Owner");

         try {
            UUID var10000;
            if (this.getServer() == null) {
               var10000 = UUID.fromString(s);
            } else {
               MinecraftServer var8 = this.getServer();
               Intrinsics.checkNotNull(var8);
               var10000 = OldUsersConverter.convertMobOwnerIfNecessary(var8, s);
            }

            uuid = var10000;
         } catch (Exception var6) {
            Mod.LOGGER.error("Couldn't load owner UUID of {}: {}", this, var6);
            uuid = null;
         }
      }

      if (uuid != null) {
         try {
            this.setOwnerUUID(uuid);
         } catch (Throwable var5) {
         }
      }

      Direction var10001 = Direction.from3DDataValue(tag.getByte("Facing"));
      Intrinsics.checkNotNullExpressionValue(var10001, "from3DDataValue(...)");
      this.setDirection(var10001);
   }

   protected void setDirection(@NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      super.direction = direction;
      if (direction.getAxis().isHorizontal()) {
         this.setXRot(0.0F);
         this.setYRot(super.direction.get2DDataValue() * 90);
      } else {
         this.setXRot(-90 * direction.getAxisDirection().getStep());
         this.setYRot(0.0F);
      }

      super.xRotO = this.getXRot();
      super.yRotO = this.getYRot();
      this.recalculateBoundingBox();
   }

   public void recalculateBoundingBox() {
      if (super.direction != null) {
         Direction direction = super.direction;
         double d0 = 0.46875;
         double centerX = super.pos.getX() + 0.5 - direction.getStepX() * d0;
         double centerY = super.pos.getY() + 0.5 - direction.getStepY() * d0;
         double centerZ = super.pos.getZ() + 0.5 - direction.getStepZ() * d0;
         double halfWidth = this.getWidth() / 32.0;
         double halfHeight = this.getHeight() / 32.0;
         Vec3 cornerOffset = this.calculateCornerOffset(direction, this.corner, halfWidth, halfHeight);
         double finalX = centerX + cornerOffset.x;
         double finalY = centerY + cornerOffset.y;
         double finalZ = centerZ + cornerOffset.z;
         this.setPosRaw(finalX, finalY, finalZ);
         double dx = this.getWidth() / 32.0;
         double dy = this.getHeight() / 32.0;
         double dz = this.getWidth() / 32.0;
         Axis var10000 = direction.getAxis();
         switch (var10000 == null ? -1 : EDDEntity.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
            case 1:
               dx = 0.03125;
               break;
            case 2:
               dy = 0.03125;
               break;
            case 3:
               dz = 0.03125;
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }

         this.setBoundingBox(new AABB(finalX - dx, finalY - dy, finalZ - dz, finalX + dx, finalY + dy, finalZ + dz));
      }
   }

   private final Vec3 calculateCornerOffset(Direction direction, int corner, double width, double height) {
      if (0 <= corner ? corner >= 4 : true) {
         Vec3 var16 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         return var16;
      } else {
         boolean left = corner == 0 || corner == 1;
         boolean top = corner == 0 || corner == 3;
         double signY = top ? 1.0 : -1.0;
         Vec3 var10000;
         switch (direction) {
            case NORTH: {
               double signX = left ? 1.0 : -1.0;
               var10000 = new Vec3(signX * width, signY * height, 0.0);
               break;
            }
            case SOUTH: {
               double signX = left ? -1.0 : 1.0;
               var10000 = new Vec3(signX * width, signY * height, 0.0);
               break;
            }
            case WEST: {
               double signZ = left ? -1.0 : 1.0;
               var10000 = new Vec3(0.0, signY * height, signZ * width);
               break;
            }
            case EAST: {
               double signZ = left ? 1.0 : -1.0;
               var10000 = new Vec3(0.0, signY * height, signZ * width);
               break;
            }
            default:
               var10000 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         }

         return var10000;
      }
   }

   public int getWidth() {
      return 8;
   }

   public int getHeight() {
      return 8;
   }

   public void dropItem(@Nullable Entity pBrokenEntity) {
   }

   public void playPlacementSound() {
      this.playSound(SoundEvents.ITEM_FRAME_PLACE, 1.0F, 1.0F);
   }

   public boolean survives() {
      if (!this.level().noCollision((Entity)this)) {
         return false;
      } else {
         BlockState blockstate = this.level().getBlockState(super.pos.relative(super.direction.getOpposite()));
         return !blockstate.isSolid() && (!super.direction.getAxis().isHorizontal() || !DiodeBlock.isDiode(blockstate))
            ? false
            : this.level().getEntities((Entity)this, this.getBoundingBox(), HangingEntity.HANGING_ENTITY).isEmpty();
      }
   }

   @NotNull
   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      int data = this.corner * 10 + super.direction.get3DDataValue();
      return (Packet<ClientGamePacketListener>)(new ClientboundAddEntityPacket((Entity)this, data, this.getPos()));
   }

   public void recreateFromPacket(@NotNull ClientboundAddEntityPacket packet) {
      Intrinsics.checkNotNullParameter(packet, "packet");
      super.recreateFromPacket(packet);
      this.corner = packet.getData() / 10;
      Direction var10001 = Direction.from3DDataValue(packet.getData() % 10);
      Intrinsics.checkNotNullExpressionValue(var10001, "from3DDataValue(...)");
      this.setDirection(var10001);
   }

   public final void setOwnerUUID(@Nullable UUID pUuid) {
      super.entityData.set(OWNER_UUID, Optional.ofNullable(pUuid));
   }

   @Nullable
   public UUID getOwnerUUID() {
      return (UUID)((Optional)super.entityData.get(OWNER_UUID)).orElse(null);
   }

   public final boolean isOwnedBy(@Nullable LivingEntity pEntity) {
      return pEntity == this.getOwner();
   }

   public final boolean isFacingLeft() {
      return this.corner == 0 || this.corner == 1;
   }

   @NotNull
   public final Direction getFacingDirection() {
      return switch (super.direction == null ? -1 : EDDEntity.WhenMappings.$EnumSwitchMapping$1[super.direction.ordinal()]) {
         case 1 -> this.isFacingLeft() ? Direction.EAST : Direction.WEST;
         case 2 -> this.isFacingLeft() ? Direction.WEST : Direction.EAST;
         default -> this.isFacingLeft() ? Direction.NORTH : Direction.SOUTH;
         case 4 -> this.isFacingLeft() ? Direction.SOUTH : Direction.NORTH;
      };
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   private final void triggerExplode(Vec3 pos) {
      new CustomExplosion.Builder((Entity)this)
         .position(pos)
         .attacker((Entity)this.getOwner())
         .damage(((Number)ExplosionConfig.EDD_EXPLOSION_DAMAGE.get()).intValue())
         .radius(((Number)ExplosionConfig.EDD_EXPLOSION_RADIUS.get()).intValue())
         .keepBlock()
         .withParticleType(ParticleTool.ParticleType.MINI)
         .tntEquivalent(TntBlast.configuredCharge((Entity)this, ExplosionConfig.EDD_TNT_EQUIVALENT_KG, "superbwarfare:edd"))
         .explode();
      this.discard();
   }

   @NotNull
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      if (this.isOwnedBy((LivingEntity)player) && player.isShiftKeyDown()) {
         if (!this.level().isClientSide()) {
            this.discard();
         }

         if (!player.getAbilities().instabuild) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack((ItemLike)ModItems.EDD.get()));
         }
      }

      InteractionResult var10000 = InteractionResult.sidedSuccess(this.level().isClientSide());
      Intrinsics.checkNotNullExpressionValue(var10000, "sidedSuccess(...)");
      return var10000;
   }

   public void tick() {
      super.tick();
      Direction facing = this.getFacingDirection();
      AABB var10000 = this.getBoundingBox().expandTowards(this.getLookAngle().normalize().scale(0.5));
      Vector3f var10001 = facing.step();
      Intrinsics.checkNotNullExpressionValue(var10001, "step(...)");
      AABB aabb = var10000.expandTowards(VectorToolKt.toVec3(var10001).scale(((Number)ExplosionConfig.EDD_TRACE_RANGE.get()).intValue()));
      List $this$firstOrNull$iv = this.level().getEntitiesOfClass(Entity.class, aabb, EDDEntity::tick$lambda$1);
      Intrinsics.checkNotNullExpressionValue($this$firstOrNull$iv, "getEntitiesOfClass(...)");
      Iterable $this$firstOrNull$ivx = SequencesKt.toList(SequencesKt.filter(CollectionsKt.asSequence($this$firstOrNull$iv), EDDEntity::tick$lambda$2));
      int $i$f$firstOrNull = 0;
      Iterator var6 = $this$firstOrNull$ivx.iterator();

      while (true) {
         if (var6.hasNext()) {
            Object element$iv = var6.next();
            Entity it = (Entity)element$iv;
            int $i$a$_firstOrNull_EDDEntity$tick$entity$3 = 0;
            if (this.level().clip(new ClipContext(this.position(), it.position(), Block.COLLIDER, Fluid.NONE, null)).getType() == Type.BLOCK) {
               continue;
            }

            var11 = element$iv;
            break;
         }

         var11 = null;
         break;
      }

      Entity entity = (Entity)var11;
      if (entity != null) {
         Vec3 var13 = entity.position();
         Intrinsics.checkNotNullExpressionValue(var13, "position(...)");
         this.triggerExplode(var13);
         Level var12 = this.level();
         Intrinsics.checkNotNullExpressionValue(var12, "level(...)");
         Vec3 var14 = entity.position();
         Intrinsics.checkNotNullExpressionValue(var14, "position(...)");
         ParticleTool.spawnMiniExplosionParticles$default(var12, var14, false, 4, null);
         this.discard();
      }
   }

   @JvmOverloads
   public EDDEntity(@NotNull EntityType<? extends EDDEntity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this(type, level, 0, 4, null);
   }

   @JvmOverloads
   public EDDEntity(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      this(null, level, 0, 5, null);
   }

   @JvmOverloads
   public EDDEntity(@NotNull EntityType<? extends EDDEntity> type, @Nullable LivingEntity owner, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this(type, owner, level, 0, 8, null);
   }

   @JvmOverloads
   public EDDEntity(@Nullable LivingEntity owner, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      this(null, owner, level, 0, 9, null);
   }

   @JvmOverloads
   public EDDEntity(
      @NotNull EntityType<? extends EDDEntity> type, @Nullable LivingEntity owner, @NotNull Level level, @NotNull BlockPos pos, @NotNull Direction direction
   ) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(direction, "direction");
      this(type, owner, level, pos, direction, 0, 32, null);
   }

   @JvmOverloads
   public EDDEntity(@Nullable LivingEntity owner, @NotNull Level level, @NotNull BlockPos pos, @NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(direction, "direction");
      this(null, owner, level, pos, direction, 0, 33, null);
   }

   private static final boolean tick$lambda$0(Entity it) {
      return true;
   }

   private static final boolean tick$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean tick$lambda$2(EDDEntity this$0, Entity it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (!(it instanceof EDDEntity)
         && !(it instanceof TargetEntity)
         && !it.getType().is(ModTags.EntityTypes.DECOY)
         && !Intrinsics.areEqual(it, this$0.getOwner())
         && (!(it instanceof Player) || !((Player)it).isCreative() && !((Player)it).isSpectator())) {
         boolean var3;
         if ((Boolean)ExplosionConfig.FRIENDLY_MINES.get()) {
            if (this$0.getOwner() == null) {
               var3 = true;
            } else {
               label64: {
                  if (!Intrinsics.areEqual(this$0.getOwner(), it)) {
                     LivingEntity var4 = this$0.getOwner();
                     Intrinsics.checkNotNull(var4);
                     if (!var4.isAlliedTo(it)) {
                        var3 = true;
                        break label64;
                     }
                  }

                  var3 = false;
               }
            }
         } else {
            label63: {
               label44: {
                  if (this$0.getOwner() != null && !Intrinsics.areEqual(this$0.getOwner(), it)) {
                     LivingEntity var10000 = this$0.getOwner();
                     Intrinsics.checkNotNull(var10000);
                     if (!var10000.isAlliedTo(it)) {
                        break label44;
                     }
                  }

                  if (it.getTeam() != null) {
                     TDMSavedData.Companion var2 = TDMSavedData.Companion;
                     Intrinsics.checkNotNull(it);
                     if (!var2.enabledTDM(it)) {
                        var3 = false;
                        break label63;
                     }
                  }
               }

               var3 = true;
            }
         }

         if (var3) {
            return true;
         }
      }

      return false;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public EntityGetter level() {
      return (EntityGetter)this.level();
   }

   static {
      EntityDataAccessor var10000 = SynchedEntityData.defineId(EDDEntity.class, EntityDataSerializers.OPTIONAL_UUID);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      OWNER_UUID = var10000;
      var10000 = SynchedEntityData.defineId(EDDEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LAST_ATTACKER_UUID = var10000;
   }

      public static final class Companion {
      private Companion() {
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
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[Axis.values().length];

         try {
            var0[Axis.X.ordinal()] = 1;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[Axis.Y.ordinal()] = 2;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[Axis.Z.ordinal()] = 3;
         } catch (NoSuchFieldError var6) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[Direction.values().length];

         try {
            var0[Direction.NORTH.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[Direction.SOUTH.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Direction.WEST.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Direction.EAST.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
