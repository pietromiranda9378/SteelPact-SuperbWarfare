package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects;
import com.atsuishio.superbwarfare.init.ModEntities;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

public class FlareDecoyEntity extends Entity {
   @NotNull
   public static final FlareDecoyEntity.Companion Companion = new FlareDecoyEntity.Companion(null);
   private int countermeasureLifetimeTicks;
   public static final double AIR_DRAG_PER_TICK = 0.89;
   public static final double GRAVITY_PER_TICK = 0.018;
   public static final double MAX_RENDER_DISTANCE_SQR = 1.024E7;

   public final int getCountermeasureLifetimeTicks() {
      return this.countermeasureLifetimeTicks;
   }

   public final void setCountermeasureLifetimeTicks(int var1) {
      this.countermeasureLifetimeTicks = <set-?>;
   }

   public FlareDecoyEntity(@NotNull EntityType<? extends FlareDecoyEntity> type, @NotNull Level world) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      super(type, world);
      this.countermeasureLifetimeTicks = 200;
   }

   public FlareDecoyEntity(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      super((EntityType)ModEntities.FLARE_DECOY.get(), level);
      this.countermeasureLifetimeTicks = 200;
   }

   @NotNull
   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      Packet var10000 = NetworkHooks.getEntitySpawningPacket(this);
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntitySpawningPacket(...)");
      return var10000;
   }

   protected void readAdditionalSaveData(@NotNull CompoundTag compoundTag) {
      Intrinsics.checkNotNullParameter(compoundTag, "compoundTag");
   }

   protected void addAdditionalSaveData(@NotNull CompoundTag compoundTag) {
      Intrinsics.checkNotNullParameter(compoundTag, "compoundTag");
   }

   protected void defineSynchedData() {
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance <= 1.024E7;
   }

   public void tick() {
      super.tick();
      FlareDecoyEntity.Companion var10001 = Companion;
      Vec3 var10002 = this.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
      this.setDeltaMovement(var10001.stepMotion(var10002));
      this.move(MoverType.SELF, this.getDeltaMovement());
      if (this.level().isClientSide()) {
         AircraftCountermeasureEffects.INSTANCE.flareTrail(this);
      }

      if (super.tickCount >= RangesKt.coerceIn(this.countermeasureLifetimeTicks, 1, 200) || this.isInWater() || this.onGround()) {
         this.discard();
      }
   }

   public final void decoyShoot(@NotNull Entity entity, @NotNull Vec3 shootVec, float pVelocity, float pInaccuracy) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(shootVec, "shootVec");
      Vec3 vec3 = shootVec.normalize()
         .add(
            super.random.triangle(0.0, 0.0172275 * pInaccuracy),
            super.random.triangle(0.0, 0.0172275 * pInaccuracy),
            super.random.triangle(0.0, 0.0172275 * pInaccuracy)
         )
         .scale(pVelocity);
      this.setDeltaMovement(entity.getDeltaMovement().scale(0.75).add(vec3));
      double d0 = vec3.horizontalDistance();
      this.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI));
      this.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI));
      super.yRotO = this.getYRot();
      super.xRotO = this.getXRot();
   }

   @JvmStatic
   @NotNull
   public static final Vec3 stepMotion(@NotNull Vec3 velocity) {
      return Companion.stepMotion(velocity);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final Vec3 stepMotion(@NotNull Vec3 velocity) {
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         return new Vec3(velocity.x * 0.89, velocity.y * 0.89 - 0.018, velocity.z * 0.89);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
