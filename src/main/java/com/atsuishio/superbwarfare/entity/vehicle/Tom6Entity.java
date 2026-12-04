package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.data.DefaultDataSupplier;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.VehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public class Tom6Entity extends GeoVehicleEntity {
   public Tom6Entity(@NotNull EntityType<Tom6Entity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   public final boolean getHasMelon() {
      GunData var10000 = this.getWeaponData();
      return var10000 != null ? var10000.hasEnoughAmmoToShoot(this) : false;
   }

   @NotNull
   @Override
   public DefaultVehicleData computeProperties(@NotNull VehicleData data, @NotNull DefaultVehicleData rawData) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(rawData, "rawData");
      if (this.getHasMelon()) {
         rawData.setDestroyInfo(
            new DestroyInfo(
               rawData.getDestroyInfo().getCrashPassengers(),
               rawData.getDestroyInfo().getExplodePassengers(),
               rawData.getDestroyInfo().getExplodeBlocks(),
               this.getMelonExplosionDamage(),
               this.getMelonExplosionRadius(),
               ParticleTool.ParticleType.HUGE
            )
         );
      }

      DefaultVehicleData var10000 = super.computeProperties(data, rawData);
      Intrinsics.checkNotNullExpressionValue(var10000, "computeProperties(...)");
      return var10000;
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      GunData var10000 = this.getWeaponData();
      if (var10000 == null) {
         return super.interact(player, hand);
      } else {
         GunData data = var10000;
         if (this.getHasMelon()) {
            return super.interact(player, hand);
         } else {
            ItemStack stack = player.getMainHandItem();
            AmmoConsumer var6 = GunData.selectedAmmoConsumer$default(data, null, 1, null);
            Intrinsics.checkNotNull(stack);
            if (!var6.isAmmoItem(stack)) {
               return super.interact(player, hand);
            } else {
               Level level = this.level();
               if (level instanceof ServerLevel) {
                  this.modifyGunData("MelonBomb", _a0 -> Tom6Entity.interact$lambda$0(player, _a0));
                  ((ServerLevel)level).playSound(player, this.getOnPos(), SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 1.0F, 1.0F);
               }

               return InteractionResult.SUCCESS;
            }
         }
      }
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      Entity passenger = this.getFirstPassenger();
      if (this.upInputDown() && !this.onGround() && this.getHasMelon() && passenger instanceof Player) {
         Matrix4d transform = this.getVehicleTransform(1.0F);
         Vector4d worldPosition = this.transformPosition(transform, 0.0, 0.3, 0.0);
         Level var5 = this.level();
         ServerLevel var10000 = var5 instanceof ServerLevel ? (ServerLevel)var5 : null;
         if ((var5 instanceof ServerLevel ? (ServerLevel)var5 : null) == null) {
            return;
         }

         ServerLevel level = var10000;
         this.modifyGunData("MelonBomb", Tom6Entity::afterVehicleTick$lambda$1);
         this.level().playSound(null, this.getOnPos(), SoundEvents.IRON_DOOR_OPEN, SoundSource.PLAYERS, 1.0F, 1.0F);
         this.setUpInputDown(false);
      }
   }

   @Nullable
   public final GunData getWeaponData() {
      return this.getGunData("MelonBomb");
   }

   public final float getMelonExplosionDamage() {
      GunData var10000 = this.getWeaponData();
      return var10000 != null ? (float)var10000.get(GunProp.EXPLOSION_DAMAGE).doubleValue() : 0.0F;
   }

   public final float getMelonExplosionRadius() {
      GunData var10000 = this.getWeaponData();
      return var10000 != null ? (float)var10000.get(GunProp.EXPLOSION_RADIUS).doubleValue() : 0.0F;
   }

   @Override
   public boolean engineRunning() {
      return this.getFirstPassenger() != null && Math.abs(this.getDeltaMovement().length()) > 0.0;
   }

   @Override
   public float getEngineSoundVolume() {
      return (float)this.getDeltaMovement().length();
   }

   @Override
   public double getSensitivity(double original, boolean zoom, int seatIndex, boolean isOnGround) {
      return VehicleFreeCameraController.isActive() ? 0.0 : 0.6;
   }

   @Override
   public boolean useAircraftCamera(int seatIndex) {
      return VehicleFreeCameraController.isActive() && !ClientEventHandler.zoom;
   }

   @Override
   public double getMouseSensitivity() {
      return VehicleFreeCameraController.isActive() ? 0.3 : 0.0;
   }

   private static final void interact$lambda$0(Player $player, GunData data) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(data, "data");
      GunData.reloadAmmo$default(data, (Entity)$player, false, 2, null);
   }

   private static final void afterVehicleTick$lambda$1(Tom6Entity this$0, Entity $passenger, ServerLevel $level, Vector4d $worldPosition, GunData data) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($worldPosition, "$worldPosition");
      Intrinsics.checkNotNullParameter(data, "data");
      Entity var10003 = this$0;
      Vec3 var10006 = new Vec3($worldPosition.x, $worldPosition.y, $worldPosition.z);
      Vec3 var10007 = this$0.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10007, "getDeltaMovement(...)");
      data.shoot(
         new ShootParameters(
            var10003, $passenger, $level, var10006, var10007, data, 0.0, false, null, null, false, null, null, null, null, null, null, 130048, null
         )
      );
   }

   // $VF: synthetic method
   // $VF: bridge method
   @Override
   public Object computeProperties(DefaultDataSupplier data, Object rawData) {
      return this.computeProperties((VehicleData)data, (DefaultVehicleData)rawData);
   }
}
