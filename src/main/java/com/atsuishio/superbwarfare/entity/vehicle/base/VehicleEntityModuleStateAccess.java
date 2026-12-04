package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleAdapter;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleProviders;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleEntityModuleStateAccess implements VehicleModuleStateAccess {
   @NotNull
   private final VehicleEntity vehicle;

   public VehicleEntityModuleStateAccess(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
   }

   @Override
   public boolean isClientSide() {
      return this.vehicle.level().isClientSide;
   }

   @Nullable
   @Override
   public VehicleModuleDefinition providedDefinition(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return VehicleModuleProviders.resolve(this.vehicle, id);
   }

   @Nullable
   @Override
   public VehicleModuleDefinition definition(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.vehicle.getVehicleModuleDefinition(id);
   }

   @Nullable
   @Override
   public VehicleModuleState state(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.vehicle.getVehicleModuleState(id);
   }

   @Nullable
   @Override
   public VehicleModuleState setState(@NotNull ResourceLocation id, double health, boolean destroyed) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.vehicle.setVehicleModuleState(id, health, destroyed);
   }

   @Override
   public float legacyMaximum(@NotNull VehicleModuleAdapter adapter) {
      Intrinsics.checkNotNullParameter(adapter, "adapter");

      return switch (adapter) {
         case LEGACY_TURRET -> this.vehicle.getTurretMaxHealth();
         case LEGACY_RUNNING_GEAR_LEFT, LEGACY_RUNNING_GEAR_RIGHT -> this.vehicle.getWheelMaxHealth();
         case LEGACY_ENGINE_MAIN, LEGACY_ENGINE_SUB -> this.vehicle.getEngineMaxHealth();
         case GENERIC -> throw new IllegalStateException("Generic modules do not use legacy storage".toString());
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @NotNull
   @Override
   public LegacyVehicleModuleState legacyState(@NotNull VehicleModuleAdapter adapter) {
      Intrinsics.checkNotNullParameter(adapter, "adapter");

      return switch (adapter) {
         case LEGACY_TURRET -> new LegacyVehicleModuleState(this.vehicle.getTurretHealth(), this.vehicle.getTurretDamaged());
         case LEGACY_RUNNING_GEAR_LEFT -> new LegacyVehicleModuleState(this.vehicle.getLeftWheelHealth(), this.vehicle.getLeftWheelDamaged());
         case LEGACY_RUNNING_GEAR_RIGHT -> new LegacyVehicleModuleState(this.vehicle.getRightWheelHealth(), this.vehicle.getRightWheelDamaged());
         case LEGACY_ENGINE_MAIN -> new LegacyVehicleModuleState(this.vehicle.getMainEngineHealth(), this.vehicle.getMainEngineDamaged());
         case LEGACY_ENGINE_SUB -> new LegacyVehicleModuleState(this.vehicle.getSubEngineHealth(), this.vehicle.getSubEngineDamaged());
         case GENERIC -> throw new IllegalStateException("Generic modules do not use legacy storage".toString());
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @Override
   public void writeLegacyState(@NotNull VehicleModuleAdapter adapter, float health, boolean destroyed) {
      Intrinsics.checkNotNullParameter(adapter, "adapter");
      switch (adapter) {
         case LEGACY_TURRET:
            this.vehicle.setTurretHealth(health);
            this.vehicle.setTurretDamaged(destroyed);
            break;
         case LEGACY_RUNNING_GEAR_LEFT:
            this.vehicle.setLeftWheelHealth(health);
            this.vehicle.setLeftWheelDamaged(destroyed);
            break;
         case LEGACY_RUNNING_GEAR_RIGHT:
            this.vehicle.setRightWheelHealth(health);
            this.vehicle.setRightWheelDamaged(destroyed);
            break;
         case LEGACY_ENGINE_MAIN:
            this.vehicle.setMainEngineHealth(health);
            this.vehicle.setMainEngineDamaged(destroyed);
            break;
         case LEGACY_ENGINE_SUB:
            this.vehicle.setSubEngineHealth(health);
            this.vehicle.setSubEngineDamaged(destroyed);
            break;
         case GENERIC:
            throw new IllegalStateException("Generic modules do not use legacy storage".toString());
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   @NotNull
   @Override
   public String snapshot() {
      Object var10000 = this.vehicle.getEntityData().get(VehicleEntity.MODULE_STATE_SNAPSHOT);
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (String)var10000;
   }

   @Override
   public void publishSnapshot(@NotNull String payload) {
      Intrinsics.checkNotNullParameter(payload, "payload");
      this.vehicle.publishModuleStateSnapshot$superbwarfare(payload);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleModuleAdapter.values().length];

         try {
            var0[VehicleModuleAdapter.LEGACY_TURRET.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[VehicleModuleAdapter.LEGACY_RUNNING_GEAR_LEFT.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleModuleAdapter.LEGACY_RUNNING_GEAR_RIGHT.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleModuleAdapter.LEGACY_ENGINE_MAIN.ordinal()] = 4;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleModuleAdapter.LEGACY_ENGINE_SUB.ordinal()] = 5;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleModuleAdapter.GENERIC.ordinal()] = 6;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
