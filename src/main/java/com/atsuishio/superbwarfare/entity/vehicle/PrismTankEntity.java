package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PrismTankEntity extends GeoVehicleEntity {
   public PrismTankEntity(@NotNull EntityType<PrismTankEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      super.noCulling = true;
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> PrismTankEntity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   public final void hitBlock(@NotNull Vec3 pos, @NotNull GunData gunData, @Nullable Entity shooter) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(gunData, "gunData");
      Level var5 = this.level();
      ServerLevel var10000 = var5 instanceof ServerLevel ? (ServerLevel)var5 : null;
      if ((var5 instanceof ServerLevel ? (ServerLevel)var5 : null) != null) {
         ServerLevel serverLevel = var10000;
         if (gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue() > 0.0) {
            this.findNearEntity(pos, gunData, shooter);
            SimpleParticleType var10001 = ParticleTypes.END_ROD;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.END_ROD, "END_ROD");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 24, 0.0, 0.0, 0.0, 0.2, true);
            var10001 = ParticleTypes.LAVA;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.LAVA, "LAVA");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 8, 0.0, 0.0, 0.0, 0.4, true);
         } else {
            SimpleParticleType var7 = ParticleTypes.END_ROD;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.END_ROD, "END_ROD");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var7, pos.x, pos.y, pos.z, 4, 0.0, 0.0, 0.0, 0.05, true);
            var7 = ParticleTypes.LAVA;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.LAVA, "LAVA");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var7, pos.x, pos.y, pos.z, 2, 0.0, 0.0, 0.0, 0.15, true);
         }
      }
   }

   public final void hitEntity(@NotNull Vec3 pos, @NotNull GunData gunData, @Nullable Entity shooter) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(gunData, "gunData");
      Level var5 = this.level();
      ServerLevel var10000 = var5 instanceof ServerLevel ? (ServerLevel)var5 : null;
      if ((var5 instanceof ServerLevel ? (ServerLevel)var5 : null) != null) {
         ServerLevel serverLevel = var10000;
         if (gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue() > 0.0) {
            this.findNearEntity(pos, gunData, shooter);
            SimpleParticleType var10001 = ParticleTypes.END_ROD;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.END_ROD, "END_ROD");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 24, 0.0, 0.0, 0.0, 0.2, true);
            var10001 = ParticleTypes.LAVA;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.LAVA, "LAVA");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 8, 0.0, 0.0, 0.0, 0.4, true);
         } else {
            SimpleParticleType var7 = ParticleTypes.END_ROD;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.END_ROD, "END_ROD");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var7, pos.x, pos.y, pos.z, 4, 0.0, 0.0, 0.0, 0.05, true);
            var7 = ParticleTypes.LAVA;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.LAVA, "LAVA");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var7, pos.x, pos.y, pos.z, 2, 0.0, 0.0, 0.0, 0.15, true);
         }
      }
   }

   public final void findNearEntity(@NotNull Vec3 vec, @NotNull GunData gunData, @Nullable Entity shooter) {
      Intrinsics.checkNotNullParameter(vec, "vec");
      Intrinsics.checkNotNullParameter(gunData, "gunData");
      Level var6 = this.level();
      ServerLevel var10000 = var6 instanceof ServerLevel ? (ServerLevel)var6 : null;
      if ((var6 instanceof ServerLevel ? (ServerLevel)var6 : null) != null) {
         ServerLevel serverLevel = var10000;
         double aoeDamage = gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue();
         double range = gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue();

         for (Entity e : new SeekTool.Builder(this).withinRange(vec, range).notItsVehicle().baseFilter().smokeFilter().noVehicle().differentTeam().build()) {
            double dis = vec.distanceTo(e.getEyePosition());

            for (float i = 0.0F; i < dis; i += 0.2F) {
               Vec3 toVec = vec.vectorTo(e.getEyePosition()).normalize();
               Vec3 pos = vec.add(toVec.scale(i));
               SimpleParticleType var10001 = ParticleTypes.END_ROD;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.END_ROD, "END_ROD");
               ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0, true);
            }

            SimpleParticleType var18 = ParticleTypes.LAVA;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.LAVA, "LAVA");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var18, e.getX(), e.getEyeY(), e.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true);
            RegistryAccess var19 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var19, "registryAccess(...)");
            DamageHandlerKt.forceHurt(
               e, ModDamageTypes.causeLaserDamage(var19, this, shooter), (float)(aoeDamage - Mth.clamp(dis / range, 0.0, 0.75) * aoeDamage)
            );
            if (shooter instanceof ServerPlayer) {
               Holder holder = Holder.direct(ModSounds.INDICATION.get());
               ((ServerPlayer)shooter)
                  .connection
                  .send(
                     (Packet)(
                        new ClientboundSoundPacket(
                           holder,
                           SoundSource.PLAYERS,
                           ((ServerPlayer)shooter).getX(),
                           ((ServerPlayer)shooter).getY(),
                           ((ServerPlayer)shooter).getZ(),
                           1.0F,
                           1.0F,
                           ((ServerPlayer)shooter).level().random.nextLong()
                        )
                     )
                  );
               MinecraftUtil.sendPacket((Player)shooter, new ClientIndicatorMessage(0, 5));
            }
         }
      }
   }

   @Override
   public float getWheelMaxHealth() {
      return 100.0F;
   }

   @Override
   public float getEngineMaxHealth() {
      return 150.0F;
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   @Override
   public Component firstPersonAmmoComponent(@NotNull GunData data, @Nullable Player player) {
      Intrinsics.checkNotNullParameter(data, "data");
      String name = data.get(GunProp.NAME);
      if (name != null && !StringsKt.isBlank(name)) {
         Object[] var4 = new Object[]{(int)(25 + data.heat.get()) + " °C"};
         MutableComponent var5 = Component.translatable(name, var4);
         Intrinsics.checkNotNullExpressionValue(var5, "translatable(...)");
         return (Component)var5;
      } else {
         MutableComponent var10000 = Component.empty();
         Intrinsics.checkNotNullExpressionValue(var10000, "empty(...)");
         return (Component)var10000;
      }
   }

   private static final float getDamageModifier$lambda$0(PrismTankEntity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.2F) * damage;
   }
}
