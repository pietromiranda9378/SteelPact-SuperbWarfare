package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.config.server.SpawnConfig;
import com.atsuishio.superbwarfare.entity.effect.TransientLightEntity;
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity;
import com.atsuishio.superbwarfare.entity.living.SenpaiEntity;
import com.atsuishio.superbwarfare.entity.living.SteelCoilEntity;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.entity.projectile.Agm65Entity;
import com.atsuishio.superbwarfare.entity.projectile.Blu43Entity;
import com.atsuishio.superbwarfare.entity.projectile.C4Entity;
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.ClaymoreEntity;
import com.atsuishio.superbwarfare.entity.projectile.EDDEntity;
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity;
import com.atsuishio.superbwarfare.entity.projectile.GrapeshotEntity;
import com.atsuishio.superbwarfare.entity.projectile.GunGrenadeEntity;
import com.atsuishio.superbwarfare.entity.projectile.HandGrenadeEntity;
import com.atsuishio.superbwarfare.entity.projectile.IglaMissileEntity;
import com.atsuishio.superbwarfare.entity.projectile.JavelinMissileEntity;
import com.atsuishio.superbwarfare.entity.projectile.Kh39Entity;
import com.atsuishio.superbwarfare.entity.projectile.M18SmokeGrenadeEntity;
import com.atsuishio.superbwarfare.entity.projectile.MedicalKitEntity;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.MelonBombEntity;
import com.atsuishio.superbwarfare.entity.projectile.Mk82Entity;
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.PrismaticBoltEntity;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.Ptkm1rEntity;
import com.atsuishio.superbwarfare.entity.projectile.PtkmProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.RgoGrenadeEntity;
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketStandardEntity;
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketTBGEntity;
import com.atsuishio.superbwarfare.entity.projectile.Ru9m336MissileEntity;
import com.atsuishio.superbwarfare.entity.projectile.Sc250Entity;
import com.atsuishio.superbwarfare.entity.projectile.Sc50Entity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmokeDecoyEntity;
import com.atsuishio.superbwarfare.entity.projectile.SuperStarProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SwarmDroneEntity;
import com.atsuishio.superbwarfare.entity.projectile.TaserBulletEntity;
import com.atsuishio.superbwarfare.entity.projectile.Tm62Entity;
import com.atsuishio.superbwarfare.entity.projectile.WhitePhosphorusProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.A10Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Ah6Entity;
import com.atsuishio.superbwarfare.entity.vehicle.AnnihilatorEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Bl132Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Bmp2Entity;
import com.atsuishio.superbwarfare.entity.vehicle.BradleyEntity;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Hpj11Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Ju87Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Kv16Entity;
import com.atsuishio.superbwarfare.entity.vehicle.LaserTowerEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Lav150Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Lav25Entity;
import com.atsuishio.superbwarfare.entity.vehicle.LavAdEntity;
import com.atsuishio.superbwarfare.entity.vehicle.M1A2Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Mi28Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Mk42Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Mle1934Entity;
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Plz05Entity;
import com.atsuishio.superbwarfare.entity.vehicle.PrismTankEntity;
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpEntity;
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpHmgEntity;
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpRocketEntity;
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpTowEntity;
import com.atsuishio.superbwarfare.entity.vehicle.SpeedboatEntity;
import com.atsuishio.superbwarfare.entity.vehicle.T90aEntity;
import com.atsuishio.superbwarfare.entity.vehicle.TinySpeedboatEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Tom6Entity;
import com.atsuishio.superbwarfare.entity.vehicle.TowEntity;
import com.atsuishio.superbwarfare.entity.vehicle.TruckEntity;
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Type63Entity;
import com.atsuishio.superbwarfare.entity.vehicle.VehicleAssemblingTableVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.WaveforceTowerEntity;
import com.atsuishio.superbwarfare.entity.vehicle.WheelChairEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Yx100Entity;
import com.atsuishio.superbwarfare.entity.vehicle.Ztz99aEntity;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(bus = Bus.MOD)
public final class ModEntities {
   @NotNull
   public static final ModEntities INSTANCE = new ModEntities();
   @NotNull
   private static final DeferredRegister<EntityType<?>> REGISTRY;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<TargetEntity>> TARGET;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<DPSGeneratorEntity>> DPS_GENERATOR;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SenpaiEntity>> SENPAI;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SteelCoilEntity>> STEEL_COIL;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<TransientLightEntity>> TRANSIENT_LIGHT;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<FlareDecoyEntity>> FLARE_DECOY;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<PrismaticBoltEntity>> PRISMATIC_BOLT;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SmokeDecoyEntity>> SMOKE_DECOY;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<ClaymoreEntity>> CLAYMORE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Blu43Entity>> BLU_43;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Tm62Entity>> TM_62;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Ptkm1rEntity>> PTKM_1R;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<C4Entity>> C4;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<MedicalKitEntity>> MEDICAL_KIT;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<EDDEntity>> EDD;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<TaserBulletEntity>> TASER_BULLET;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<WhitePhosphorusProjectileEntity>> WHITE_PHOSPHORUS_PROJECTILE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SuperStarProjectileEntity>> SUPER_STAR_PROJECTILE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SmallCannonShellEntity>> SMALL_CANNON_SHELL;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<RpgRocketTBGEntity>> RPG_ROCKET_TBG;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<RpgRocketStandardEntity>> RPG_ROCKET_STANDARD;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<MortarShellEntity>> MORTAR_SHELL;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<ProjectileEntity>> PROJECTILE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<CannonShellEntity>> CANNON_SHELL;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<GunGrenadeEntity>> GUN_GRENADE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<GrapeshotEntity>> GRAPESHOT;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<MelonBombEntity>> MELON_BOMB;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<PtkmProjectileEntity>> PTKM_PROJECTILE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<HandGrenadeEntity>> HAND_GRENADE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<RgoGrenadeEntity>> RGO_GRENADE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<M18SmokeGrenadeEntity>> M18_SMOKE_GRENADE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<JavelinMissileEntity>> JAVELIN_MISSILE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<IglaMissileEntity>> IGLA_MISSILE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Ru9m336MissileEntity>> RU_9M336_MISSILE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Agm65Entity>> AGM_65;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Kh39Entity>> KH_39;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SmallRocketEntity>> SMALL_ROCKET;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<MediumRocketEntity>> MEDIUM_ROCKET;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<WireGuideMissileEntity>> WIRE_GUIDE_MISSILE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SwarmDroneEntity>> SWARM_DRONE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Mk82Entity>> MK_82;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Sc250Entity>> SC_250;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Sc50Entity>> SC_50;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Type63Entity>> TYPE_63;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Mk42Entity>> MK_42;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Hpj11Entity>> HPJ_11;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Mle1934Entity>> MLE_1934;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Bl132Entity>> BL_132;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<AnnihilatorEntity>> ANNIHILATOR;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<LaserTowerEntity>> LASER_TOWER;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<WaveforceTowerEntity>> WAVEFORCE_TOWER;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<TowEntity>> TOW;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SpeedboatEntity>> SPEEDBOAT;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<TinySpeedboatEntity>> TINY_SPEEDBOAT;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<WheelChairEntity>> WHEEL_CHAIR;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Lav150Entity>> LAV_150;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<LavAdEntity>> LAV_AD;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Lav25Entity>> LAV_25;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Bmp2Entity>> BMP_2;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<BradleyEntity>> BRADLEY;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Ztz99aEntity>> ZTZ_99A;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<T90aEntity>> T_90A;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<M1A2Entity>> M_1A_2;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Yx100Entity>> YX_100;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<PrismTankEntity>> PRISM_TANK;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Plz05Entity>> PLZ_05;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Tom6Entity>> TOM_6;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Ah6Entity>> AH_6;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Mi28Entity>> MI_28;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Kv16Entity>> KV_16;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<Ju87Entity>> JU_87;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<A10Entity>> A_10A;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<DroneEntity>> DRONE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<MortarEntity>> MORTAR;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<VehicleAssemblingTableVehicleEntity>> VEHICLE_ASSEMBLING_TABLE;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SodayoPickUpEntity>> SODAYO_PICK_UP;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SodayoPickUpHmgEntity>> SODAYO_PICK_UP_HMG;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SodayoPickUpRocketEntity>> SODAYO_PICK_UP_ROCKET;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<SodayoPickUpTowEntity>> SODAYO_PICK_UP_TOW;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<TruckEntity>> TRUCK;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityType<TurretWreckEntity>> TURRET_WRECK;
   private static final int BALLISTIC_UPDATE_INTERVAL = 20;

   private ModEntities() {
   }

   @NotNull
   public final DeferredRegister<EntityType<?>> getREGISTRY() {
      return REGISTRY;
   }

   private final <T extends Entity> RegistryObject<EntityType<T>> register(String name, Builder<T> entityTypeBuilder) {
      RegistryObject var10000 = REGISTRY.register(name, ModEntities::register$lambda$1);
      Intrinsics.checkNotNullExpressionValue(var10000, "register(...)");
      return var10000;
   }

   private final <T extends Entity> Builder<T> misc(Function2<? super EntityType<T>, ? super Level, ? extends T> entity) {
      Builder var10000 = Builder.of(ModEntities::misc$lambda$2, MobCategory.MISC);
      Intrinsics.checkNotNullExpressionValue(var10000, "of(...)");
      return var10000;
   }

   private final <T extends Entity> Builder<T> vehicle(Function2<? super EntityType<T>, ? super Level, ? extends T> entity) {
      Builder var10000 = this.misc(entity).setTrackingRange(512).setUpdateInterval(1).fireImmune();
      Intrinsics.checkNotNullExpressionValue(var10000, "fireImmune(...)");
      return var10000;
   }

   private final <T extends Entity> Builder<T> fastProjectile(
      Function2<? super EntityType<T>, ? super Level, ? extends T> entity, boolean receiveVelocityUpdates
   ) {
      Builder var10000 = this.misc(entity).setShouldReceiveVelocityUpdates(receiveVelocityUpdates).setTrackingRange(64).setUpdateInterval(1).noSave();
      Intrinsics.checkNotNullExpressionValue(var10000, "noSave(...)");
      return var10000;
   }

   // $VF: synthetic method
   static Builder fastProjectile$default(ModEntities var0, Function2 var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      return var0.fastProjectile(var1, var2);
   }

   private final <T extends Entity> Builder<T> ballisticProjectile(Function2<? super EntityType<T>, ? super Level, ? extends T> entity) {
      Builder var10000 = fastProjectile$default(this, entity, false, 2, null).setUpdateInterval(20);
      Intrinsics.checkNotNullExpressionValue(var10000, "setUpdateInterval(...)");
      return var10000;
   }

   @SubscribeEvent
   public final void onRegisterSpawnPlacement(@NotNull SpawnPlacementRegisterEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.register((EntityType)SENPAI.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::onRegisterSpawnPlacement$lambda$3, Operation.OR);
      event.register(
         (EntityType)STEEL_COIL.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::onRegisterSpawnPlacement$lambda$4, Operation.OR
      );
   }

   @SubscribeEvent
   public final void registerAttributes(@NotNull EntityAttributeCreationEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.put((EntityType)TARGET.get(), TargetEntity.Companion.createAttributes().build());
      event.put((EntityType)DPS_GENERATOR.get(), DPSGeneratorEntity.Companion.createAttributes().build());
      event.put((EntityType)SENPAI.get(), SenpaiEntity.Companion.createAttributes().build());
      event.put((EntityType)STEEL_COIL.get(), SteelCoilEntity.Companion.createAttributes().build());
   }

   private static final EntityType register$lambda$1(Builder $entityTypeBuilder, String $name) {
      Intrinsics.checkNotNullParameter($entityTypeBuilder, "$entityTypeBuilder");
      Intrinsics.checkNotNullParameter($name, "$name");
      return $entityTypeBuilder.build($name);
   }

   private static final Entity misc$lambda$2(Function2 $tmp0, EntityType p0, Level p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Entity)$tmp0.invoke(p0, p1);
   }

   private static final boolean onRegisterSpawnPlacement$lambda$3(
      EntityType entityType, ServerLevelAccessor world, MobSpawnType reason, BlockPos pos, RandomSource random
   ) {
      Intrinsics.checkNotNull(world);
      return world.getDifficulty() != Difficulty.PEACEFUL
         && (Boolean)SpawnConfig.SPAWN_SENPAI.get()
         && Monster.isDarkEnoughToSpawn(world, pos, random)
         && Mob.checkMobSpawnRules(entityType, (LevelAccessor)world, reason, pos, random);
   }

   private static final boolean onRegisterSpawnPlacement$lambda$4(
      EntityType entityType, ServerLevelAccessor world, MobSpawnType reason, BlockPos pos, RandomSource random
   ) {
      Intrinsics.checkNotNull(world);
      return world.getDifficulty() != Difficulty.PEACEFUL
         && (Boolean)SpawnConfig.SPAWN_STEEL_COIL.get()
         && Monster.isDarkEnoughToSpawn(world, pos, random)
         && Mob.checkMobSpawnRules(entityType, (LevelAccessor)world, reason, pos, random);
   }

   static {
      DeferredRegister var10000 = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "superbwarfare");
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      REGISTRY = var10000;
      ModEntities var0 = INSTANCE;
      Builder var10002 = Builder.of(TargetEntity::new, MobCategory.CREATURE).setTrackingRange(64).setUpdateInterval(3).fireImmune().sized(0.875F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TARGET = var0.register("target", var10002);
      ModEntities var1 = INSTANCE;
      var10002 = Builder.of(DPSGeneratorEntity::new, MobCategory.CREATURE).setTrackingRange(64).setUpdateInterval(3).fireImmune().sized(0.875F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      DPS_GENERATOR = var1.register("dps_generator", var10002);
      ModEntities var2 = INSTANCE;
      var10002 = Builder.of(SenpaiEntity::new, MobCategory.MONSTER).setTrackingRange(64).setUpdateInterval(3).sized(0.65F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SENPAI = var2.register("senpai", var10002);
      ModEntities var3 = INSTANCE;
      var10002 = Builder.of(SteelCoilEntity::new, MobCategory.MONSTER).setTrackingRange(64).setUpdateInterval(3).sized(2.0F, 2.0F).fireImmune();
      Intrinsics.checkNotNullExpressionValue(var10002, "fireImmune(...)");
      STEEL_COIL = var3.register("steel_coil", var10002);
      ModEntities var4 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).noSave().noSummon().sized(0.05F, 0.05F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TRANSIENT_LIGHT = var4.register("transient_light", var10002);
      ModEntities var5 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).noSave().sized(1.0F, 1.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      FLARE_DECOY = var5.register("flare_decoy", var10002);
      ModEntities var6 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).noSave().noSummon().fireImmune().sized(0.05F, 0.05F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      PRISMATIC_BOLT = var6.register("prismatic_bolt", var10002);
      ModEntities var7 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).noSave().sized(5.5F, 5.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SMOKE_DECOY = var7.register("smoke_decoy", var10002);
      ModEntities var8 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(0.25F, 0.25F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      CLAYMORE = var8.register("claymore", var10002);
      ModEntities var9 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(32).setUpdateInterval(1).sized(0.12F, 0.05F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      BLU_43 = var9.register("blu_43", var10002);
      ModEntities var10 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(32).setUpdateInterval(1).sized(0.5F, 0.15F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TM_62 = var10.register("tm_62", var10002);
      ModEntities var11 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(0.2F, 0.7F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      PTKM_1R = var11.register("ptkm_1r", var10002);
      ModEntities var12 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      C4 = var12.register("c4", var10002);
      ModEntities var13 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(0.4F, 0.2F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MEDICAL_KIT = var13.register("medical_kit", var10002);
      ModEntities var14 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(10).setUpdateInterval(Integer.MAX_VALUE).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      EDD = var14.register("edd", var10002);
      ModEntities var15 = INSTANCE;
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.25F, 0.25F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TASER_BULLET = var15.register("taser_bullet", var10002);
      ModEntities var16 = INSTANCE;
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.1F, 0.1F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      WHITE_PHOSPHORUS_PROJECTILE = var16.register("white_phosphorus_projectile", var10002);
      ModEntities var17 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SUPER_STAR_PROJECTILE = var17.register("super_star_projectile", var10002);
      ModEntities var18 = INSTANCE;
      var10002 = INSTANCE.ballisticProjectile(<unrepresentable>.INSTANCE).sized(0.25F, 0.25F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SMALL_CANNON_SHELL = var18.register("small_cannon_shell", var10002);
      ModEntities var19 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      RPG_ROCKET_TBG = var19.register("rpg_rocket_tbg", var10002);
      ModEntities var20 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      RPG_ROCKET_STANDARD = var20.register("rpg_rocket_standard", var10002);
      ModEntities var21 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MORTAR_SHELL = var21.register("mortar_shell", var10002);
      ModEntities var22 = INSTANCE;
      var10002 = INSTANCE.ballisticProjectile(<unrepresentable>.INSTANCE).sized(0.25F, 0.25F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      PROJECTILE = var22.register("projectile", var10002);
      ModEntities var23 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      CANNON_SHELL = var23.register("cannon_shell", var10002);
      ModEntities var24 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      GUN_GRENADE = var24.register("gun_grenade", var10002);
      ModEntities var25 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      GRAPESHOT = var25.register("grapeshot", var10002);
      ModEntities var26 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(1.0F, 1.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MELON_BOMB = var26.register("melon_bomb", var10002);
      ModEntities var27 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      PTKM_PROJECTILE = var27.register("ptkm_projectile", var10002);
      ModEntities var28 = INSTANCE;
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.3F, 0.3F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      HAND_GRENADE = var28.register("hand_grenade", var10002);
      ModEntities var29 = INSTANCE;
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.3F, 0.3F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      RGO_GRENADE = var29.register("rgo_grenade", var10002);
      ModEntities var30 = INSTANCE;
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.3F, 0.3F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      M18_SMOKE_GRENADE = var30.register("m18_smoke_grenade", var10002);
      ModEntities var31 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      JAVELIN_MISSILE = var31.register("javelin_missile", var10002);
      ModEntities var32 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      IGLA_MISSILE = var32.register("igla_9k38_missile", var10002);
      ModEntities var33 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      RU_9M336_MISSILE = var33.register("ru_9m336_missile", var10002);
      ModEntities var34 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      AGM_65 = var34.register("agm_65", var10002);
      ModEntities var35 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      KH_39 = var35.register("kh_39", var10002);
      ModEntities var36 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SMALL_ROCKET = var36.register("small_rocket", var10002);
      ModEntities var37 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MEDIUM_ROCKET = var37.register("medium_rocket", var10002);
      ModEntities var38 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).fireImmune().sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      WIRE_GUIDE_MISSILE = var38.register("wire_guide_missile", var10002);
      ModEntities var39 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).fireImmune().sized(0.5F, 0.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SWARM_DRONE = var39.register("swarm_drone", var10002);
      ModEntities var40 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.8F, 0.8F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MK_82 = var40.register("mk_82", var10002);
      ModEntities var41 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.7F, 0.7F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SC_250 = var41.register("sc_250", var10002);
      ModEntities var42 = INSTANCE;
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.4F, 0.4F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SC_50 = var42.register("sc_50", var10002);
      ModEntities var43 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.0F, 1.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TYPE_63 = var43.register("type_63", var10002);
      ModEntities var44 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.4F, 3.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MK_42 = var44.register("mk_42", var10002);
      ModEntities var45 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.8F, 2.4F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      HPJ_11 = var45.register("hpj_11", var10002);
      ModEntities var46 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.5F, 2.8F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MLE_1934 = var46.register("mle_1934", var10002);
      ModEntities var47 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(7.0F, 4.4375F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      BL_132 = var47.register("bl_132", var10002);
      ModEntities var48 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(13.0F, 4.2F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      ANNIHILATOR = var48.register("annihilator", var10002);
      ModEntities var49 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(0.9F, 1.65F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      LASER_TOWER = var49.register("laser_tower", var10002);
      ModEntities var50 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.75F, 3.3F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      WAVEFORCE_TOWER = var50.register("waveforce_tower", var10002);
      ModEntities var51 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(0.5F, 1.35F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TOW = var51.register("tow", var10002);
      ModEntities var52 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.0F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SPEEDBOAT = var52.register("speedboat", var10002);
      ModEntities var53 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.4F, 0.6F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TINY_SPEEDBOAT = var53.register("tiny_speedboat", var10002);
      ModEntities var54 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.0F, 1.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      WHEEL_CHAIR = var54.register("wheel_chair", var10002);
      ModEntities var55 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.8F, 2.45F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      LAV_150 = var55.register("lav_150", var10002);
      ModEntities var56 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.8F, 2.35F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      LAV_AD = var56.register("lav_ad", var10002);
      ModEntities var57 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.8F, 2.35F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      LAV_25 = var57.register("lav_25", var10002);
      ModEntities var58 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.6F, 2.1F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      BMP_2 = var58.register("bmp_2", var10002);
      ModEntities var59 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.6F, 2.3F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      BRADLEY = var59.register("bradley", var10002);
      ModEntities var60 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.62F, 2.2F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      ZTZ_99A = var60.register("ztz_99a", var10002);
      ModEntities var61 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.62F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      T_90A = var61.register("t_90a", var10002);
      ModEntities var62 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.62F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      M_1A_2 = var62.register("m_1a_2", var10002);
      ModEntities var63 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(5.75F, 4.0625F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      YX_100 = var63.register("yx_100", var10002);
      ModEntities var64 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(5.0F, 2.6F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      PRISM_TANK = var64.register("prism_tank", var10002);
      ModEntities var65 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.6F, 3.25F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      PLZ_05 = var65.register("plz_05", var10002);
      ModEntities var66 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.05F, 1.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TOM_6 = var66.register("tom_6", var10002);
      ModEntities var67 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.25F, 2.175F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      AH_6 = var67.register("ah_6", var10002);
      ModEntities var68 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.375F, 3.375F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MI_28 = var68.register("mi_28", var10002);
      ModEntities var69 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.0F, 1.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      KV_16 = var69.register("kv_16", var10002);
      ModEntities var70 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.0F, 2.5F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      JU_87 = var70.register("ju_87", var10002);
      ModEntities var71 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.375F, 2.625F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      A_10A = var71.register("a_10a", var10002);
      ModEntities var72 = INSTANCE;
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(512).setUpdateInterval(1).sized(0.6F, 0.2F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      DRONE = var72.register("drone", var10002);
      ModEntities var73 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(0.8F, 1.4F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      MORTAR = var73.register("mortar", var10002);
      ModEntities var74 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.0F, 1.875F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      VEHICLE_ASSEMBLING_TABLE = var74.register("vehicle_assembling_table", var10002);
      ModEntities var75 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SODAYO_PICK_UP = var75.register("sodayo_pick_up", var10002);
      ModEntities var76 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SODAYO_PICK_UP_HMG = var76.register("sodayo_pick_up_hmg", var10002);
      ModEntities var77 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SODAYO_PICK_UP_ROCKET = var77.register("sodayo_pick_up_rocket", var10002);
      ModEntities var78 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 2.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      SODAYO_PICK_UP_TOW = var78.register("sodayo_pick_up_tow", var10002);
      ModEntities var79 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.6F, 3.0F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TRUCK = var79.register("truck", var10002);
      ModEntities var80 = INSTANCE;
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 1.2F);
      Intrinsics.checkNotNullExpressionValue(var10002, "sized(...)");
      TURRET_WRECK = var80.register("turret_wreck", var10002);
   }
}
