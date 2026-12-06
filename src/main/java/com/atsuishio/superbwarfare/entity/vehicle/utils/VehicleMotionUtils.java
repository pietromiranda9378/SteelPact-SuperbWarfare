package com.atsuishio.superbwarfare.entity.vehicle.utils;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckCollisions;
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseProvider;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Type63Entity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts;
import com.atsuishio.superbwarfare.init.ModBlocks;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.SpritePixelHelper;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;
import org.joml.Matrix4d;
import org.joml.Quaternionfc;
import org.joml.Vector3d;
import org.joml.Vector4d;

public final class VehicleMotionUtils {
   @NotNull
   public static final VehicleMotionUtils INSTANCE = new VehicleMotionUtils();

   private VehicleMotionUtils() {
   }

   public final void supportEntities(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.isRemoved()) {
         if (!(vehicle instanceof DeckSurfaceEntity)) {
            if ((!vehicle.enableAABB() || vehicle.usesAircraftPhysicalCollision$superbwarfare()) && !(vehicle instanceof Type63Entity)) {
               AABB frontBox = this.calculateCombinedAABBOptimized(vehicle).inflate(1.0);
               List entities = vehicle.level()
                  .getEntities(EntityTypeTest.forClass(Entity.class), frontBox, _a0 -> VehicleMotionUtils.supportEntities$lambda$0(vehicle, (Entity)_a0))
                  .stream()
                  .filter(_a0 -> VehicleMotionUtils.supportEntities$lambda$2(vehicle, (Entity)_a0))
                  .toList();
               Intrinsics.checkNotNull(entities);
               Iterable $this$forEach$iv = entities;
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  Entity e = (Entity)element$iv;
                  int $i$a$_forEach_VehicleMotionUtils$supportEntities$1 = 0;
                  if (e instanceof Player && vehicle.level().isClientSide) {
                     vehicle.support(e);
                  } else if (!vehicle.level().isClientSide) {
                     Intrinsics.checkNotNull(e);
                     vehicle.support(e);
                  }
               }
            }
         }
      }
   }

   public final void support(@NotNull VehicleEntity vehicle, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!(entity instanceof DroneEntity)) {
         if (!vehicle.enableAABB() || vehicle.usesAircraftPhysicalCollision$superbwarfare()) {
            if (!entity.noPhysics && !vehicle.noPhysics) {
               if (entity instanceof TurretWreckEntity) {
                  ((TurretWreckEntity)entity).setSupportByVehicle(true);
               }

               Vec3 feetPos = entity.position().subtract(new Vec3(0.0, 0.1, 0.0));
               Vec3 lowPos = feetPos.add(0.0, entity.getEyeHeight() / 4, 0.0);
               Vec3 midPos = feetPos.add(0.0, entity.getEyeHeight() / 2, 0.0);
               Vec3 eyePos = feetPos.add(0.0, entity.getEyeHeight(), 0.0);

               for (OBB obb : vehicle.entityCollisionObbs$superbwarfare()) {
                  Intrinsics.checkNotNull(feetPos);
                  if (obb.contains(feetPos) && !entity.noPhysics && !vehicle.noPhysics) {
                     double gravity = Math.max(entity.getDeltaMovement().y, 0.0);
                     if (gravity == 0.0) {
                        entity.setOnGround(true);
                     }

                     double depth = obb.getEmbeddingDepth(feetPos);
                     if (entity instanceof VehicleEntity) {
                        Vec3 motion = ((VehicleEntity)entity).getDeltaMovement();
                        Vec3 carrier = vehicle.getDeltaMovement();
                        double lift = gravity + depth <= 0.4F ? 0.0 : Math.min(depth * 0.5, 0.25);
                        double grip = carrier.horizontalDistanceSqr() < 1.0 ? 0.5 : 0.0;
                        ((VehicleEntity)entity)
                           .setDeltaMovement(
                              new Vec3(
                                 motion.x + (carrier.x - motion.x) * grip,
                                 Math.max(Math.max(motion.y, carrier.y), lift),
                                 motion.z + (carrier.z - motion.z) * grip
                              )
                           );
                     } else {
                        entity.setDeltaMovement(vehicle.getDeltaMovement().add(0.0, gravity + depth <= 0.4F ? 0.0 : depth * 1.1, 0.0));
                     }

                     entity.fallDistance = 0.0F;
                  } else {
                     label101: {
                        Intrinsics.checkNotNull(midPos);
                        if (!obb.contains(midPos)) {
                           Intrinsics.checkNotNull(lowPos);
                           if (!obb.contains(lowPos)) {
                              Intrinsics.checkNotNull(eyePos);
                              if (!obb.contains(eyePos)) {
                                 break label101;
                              }
                           }
                        }

                        entity.setSprinting(false);
                        double dx = entity.getX() - obb.center.x;
                        double dz = entity.getZ() - obb.center.z;
                        double dMax = Mth.absMax(dx, dz);
                        if (dMax >= 0.01) {
                           dMax = Math.sqrt(dMax);
                           dx /= dMax;
                           dz /= dMax;
                           double d = 1 / dMax;
                           if (d > 1.0) {
                              d = 1.0;
                           }

                           dx *= d;
                           dz *= d;
                           dx *= 0.12;
                           dz *= 0.12;
                           if (entity.isPushable()) {
                              entity.push(dx, 0.0, dz);
                           }
                           continue;
                        }
                     }

                     AABB aabb = entity.getBoundingBox();
                     OBB.Companion var10000 = OBB.Companion;
                     Intrinsics.checkNotNull(aabb);
                     if (var10000.isColliding(obb, aabb)) {
                        int face = obb.getEmbeddingFace(midPos);
                        Vector3d[] axes = obb.getAxes();
                        int var10001 = Math.abs(face);
                        Vector3d var35 = axes[var10001 - 1];
                        Intrinsics.checkNotNull(axes[var10001 - 1]);
                        Vector3d support = var35;
                        if (face < 0) {
                           support.negate();
                        }

                        if (entity instanceof Player && entity.onGround() && ((Player)entity).isCrouching() && entity.level() instanceof ServerLevel) {
                           Vec3 var36 = vehicle.getDeltaMovement()
                              .add(OBB.Companion.vector3dToVec3(support).normalize().multiply(-1.0, 0.0, -1.0))
                              .normalize()
                              .scale(((Player)entity).getDeltaMovement().length());
                           Intrinsics.checkNotNullExpressionValue(var36, "scale(...)");
                           vehicle.setDeltaMovement(var36);
                        }

                        entity.setSprinting(false);
                        if (entity.isPushable()) {
                           double force = entity.getDeltaMovement().horizontalDistance() * 2;
                           if (vehicle.getDeltaMovement().length() > 0.01 && Math.abs(face) != 2) {
                              force = 0.2;
                           }

                           Vec3 vec = OBB.Companion.vector3dToVec3(support).scale(force);
                           vec = new Vec3(vec.x, 0.0, vec.z);
                           entity.setPos(entity.position().add(vec));
                           vehicle.hasImpulse = true;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final void crushEntities(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (vehicle.canCrushEntities()) {
         if (!vehicle.isRemoved()) {
            if (!(vehicle.getDeltaMovement().lengthSqr() < 0.09)) {
               Vec3 vec3 = vehicle.getDeltaMovement();
               List entities = null;
               if (vehicle.enableAABB() && !vehicle.usesAircraftPhysicalCollision$superbwarfare()) {
                  AABB frontBox = vehicle.getBoundingBox().move(vec3);
                  entities = vehicle.level()
                     .getEntities(EntityTypeTest.forClass(Entity.class), frontBox, _a0 -> VehicleMotionUtils.crushEntities$lambda$9(vehicle, (Entity)_a0))
                     .stream()
                     .filter(_a0 -> VehicleMotionUtils.crushEntities$lambda$11((Entity)_a0))
                     .toList();
               } else {
                  AABB currentBox = this.calculateCombinedAABBOptimized(vehicle);
                  AABB frontBox = vehicle.usesAircraftPhysicalCollision$superbwarfare() ? currentBox.expandTowards(vec3) : currentBox;
                  entities = vehicle.level()
                     .getEntities(EntityTypeTest.forClass(Entity.class), frontBox, _a0 -> VehicleMotionUtils.crushEntities$lambda$5(vehicle, (Entity)_a0))
                     .stream()
                     .filter(_a0 -> VehicleMotionUtils.crushEntities$lambda$7(vehicle, vec3, (Entity)_a0))
                     .toList();
               }

               for (Entity entity : (java.lang.Iterable<Entity>)(entities)) {
                  VehicleEntityContacts.Contact var23;
                  if (vehicle.usesAircraftPhysicalCollision$superbwarfare()) {
                     VehicleEntityContacts var10000 = VehicleEntityContacts.INSTANCE;
                     Intrinsics.checkNotNull(vec3);
                     var23 = var10000.find(vehicle, entity, vec3);
                     if (var23 == null) {
                        continue;
                     }
                  } else {
                     var23 = null;
                  }

                  VehicleEntityContacts.Contact physicalContact = var23;
                  double entitySize = entity.getBoundingBox().getSize();
                  double thisSize = vehicle.getBoundingBox().getSize();
                  Vec3 v0 = vec3.subtract(entity.getDeltaMovement());
                  Intrinsics.checkNotNull(v0);
                  Vec3 var10001 = vehicle.position().vectorTo(entity.position());
                  Intrinsics.checkNotNullExpressionValue(var10001, "vectorTo(...)");
                  if (!(VectorToolKt.angleTo(v0, var10001) > 90.0)
                     && (!(entity instanceof LivingEntity) || !((LivingEntity)entity).hasEffect((MobEffect)ModMobEffects.STRIKE_PROTECTION.get()))) {
                     double f = Mth.clamp(entitySize / thisSize, 0.25, 4.0);
                     double f1 = Mth.clamp(thisSize / entitySize, 0.25, entity instanceof LivingEntity ? 4.0 : 1.0);
                     float length = (float)v0.length();
                     Vec3 velAdd = v0.normalize().scale(0.8 * length);
                     if (!(length <= 0.3)) {
                        vehicle.level().playSound(null, vehicle, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), vehicle.getSoundSource(), 1.0F, 1.0F);
                        if (entity instanceof LivingEntity) {
                           RegistryAccess var24 = vehicle.level().registryAccess();
                           Intrinsics.checkNotNullExpressionValue(var24, "registryAccess(...)");
                           DamageHandlerKt.forceHurt(
                              entity,
                              ModDamageTypes.causeVehicleStrikeDamage(
                                 var24, vehicle, vehicle.getFirstPassenger() == null ? vehicle : vehicle.getFirstPassenger()
                              ),
                              (float)(f1 * 80 * (Mth.abs(length) - 0.3) * (Mth.abs(length) - 0.3))
                           );
                        } else if (physicalContact != null ? physicalContact.getOtherBody() : true) {
                           RegistryAccess var25 = vehicle.level().registryAccess();
                           Intrinsics.checkNotNullExpressionValue(var25, "registryAccess(...)");
                           entity.hurt(
                              ModDamageTypes.causeVehicleStrikeDamage(
                                 var25, vehicle, vehicle.getFirstPassenger() == null ? vehicle : vehicle.getFirstPassenger()
                              ),
                              (float)(f1 * 60 * (Mth.abs(length) - 0.3) * (Mth.abs(length) - 0.3))
                           );
                        }

                        if (!(entity instanceof TargetEntity)) {
                           vehicle.pushNew(-0.3F * f * velAdd.x, -0.3F * f * velAdd.y, -0.3F * f * velAdd.z);
                        }

                        Vec3 vec31 = vehicle.getDeltaMovement().normalize().scale(velAdd.length());
                        entity.push(f1 * vec31.x, f1 * vec31.y, f1 * vec31.z);
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public final AABB calculateCombinedAABBOptimized(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftCollisionSnapshot obbList = vehicle.getAircraftCollisionSnapshot(1.0F);
      if (obbList != null) {
         int $i$a$_let_VehicleMotionUtils$calculateCombinedAABBOptimized$1 = 0;
         return obbList.getQueryBounds();
      } else if (vehicle.enableAABB()) {
         AABB var10000 = vehicle.getBoundingBox();
         Intrinsics.checkNotNullExpressionValue(var10000, "getBoundingBox(...)");
         return var10000;
      } else {
         List obbListx = vehicle.getOBBs();
         Vector3d min = new Vector3d(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE);
         Vector3d max = new Vector3d(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE);

         for (OBB obb : (java.lang.Iterable<OBB>)(obbListx)) {
            Vector3d[] vertices = obb.getVertices();
            int var8 = 0;

            for (int var9 = vertices.length; var8 < var9; var8++) {
               Vector3d vertex = vertices[var8];
               min.x = Math.min(min.x, vertex.x);
               min.y = Math.min(min.y, vertex.y);
               min.z = Math.min(min.z, vertex.z);
               max.x = Math.max(max.x, vertex.x);
               max.y = Math.max(max.y, vertex.y);
               max.z = Math.max(max.z, vertex.z);
            }
         }

         return new AABB(OBB.Companion.vector3dToVec3(min), OBB.Companion.vector3dToVec3(max));
      }
   }

   public final void collideBlocks(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if ((Boolean)VehicleConfig.COLLISION_DESTROY_SOFT_BLOCKS.get()
         || (Boolean)VehicleConfig.COLLISION_DESTROY_NORMAL_BLOCKS.get()
         || (Boolean)VehicleConfig.COLLISION_DESTROY_HARD_BLOCKS.get()
         || (Boolean)VehicleConfig.COLLISION_DESTROY_BLOCKS_BEASTLY.get()) {
         CollisionLevel collisionLevel = vehicle.computed().getCollisionLevel();
         List limits = collisionLevel.getPowerLimits();
         float power = vehicle.getPower();
         double motion = vehicle.getDeltaMovement().horizontalDistance();
         boolean[] i = new boolean[]{
            (Boolean)VehicleConfig.COLLISION_DESTROY_SOFT_BLOCKS.get() && collisionLevel.getLevel() >= 1,
            (Boolean)VehicleConfig.COLLISION_DESTROY_NORMAL_BLOCKS.get() && collisionLevel.getLevel() >= 2,
            (Boolean)VehicleConfig.COLLISION_DESTROY_HARD_BLOCKS.get() && collisionLevel.getLevel() >= 3,
            (Boolean)VehicleConfig.COLLISION_DESTROY_BLOCKS_BEASTLY.get() && collisionLevel.getLevel() >= 4
         };
         boolean[] flags = i;

         for (int ix = 0; ix < flags.length && ix < limits.size(); ix++) {
            CollisionLevel.Limit limit = (CollisionLevel.Limit)limits.get(ix);
            flags[ix] &= limit.equals() ? power >= limit.power() || motion >= limit.motion() : power > limit.power() || motion > limit.motion();
         }

         if (!vehicle.enableAABB()) {
            AABB aabb = this.calculateCombinedAABBOptimized(vehicle);
            BlockPos.betweenClosedStream(aabb).forEach(_a0 -> VehicleMotionUtils.collideBlocks$lambda$14(vehicle, flags, (BlockPos)_a0));
         }

         AABB aabb = vehicle.getBoundingBox().inflate(0.25, 0.0, 0.25).move(vehicle.getDeltaMovement()).move(0.0, 0.5, 0.0);
         BlockPos.betweenClosedStream(aabb).forEach(_a0 -> VehicleMotionUtils.collideBlocks$lambda$16(vehicle, flags, (BlockPos)_a0));
      }
   }

   public final void handleVehicleMoveOnDragonTeeth(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.isFixedWingFlightVehicle()) {
         AABB aabb = vehicle.getBoundingBox();
         AABB aabb1 = new AABB(aabb.minX, aabb.minY - 1.0E-6, aabb.minZ, aabb.maxX, aabb.minY, aabb.maxZ);
         BlockPos var10000 = (BlockPos)vehicle.level().findSupportingBlock(vehicle, aabb1).orElse(null);
         if (var10000 != null) {
            BlockPos pos = var10000;
            BlockState state = vehicle.level().getBlockState(pos);
            if (state.is((Block)ModBlocks.DRAGON_TEETH.get())) {
               vehicle.setPower(vehicle.getPower() * 0.8F);
               Vec3 var10001 = vehicle.getDeltaMovement().multiply(-0.1, 0.0, -0.1);
               Intrinsics.checkNotNullExpressionValue(var10001, "multiply(...)");
               vehicle.setDeltaMovement(var10001);
            }
         }
      }
   }

   public final void bounceHorizontal(@NotNull VehicleEntity vehicle, @NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Axis var10000 = direction.getAxis();
      switch (var10000 == null ? -1 : VehicleMotionUtils.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)var10000).ordinal()]) {
         case 1:
            Vec3 var3 = vehicle.getDeltaMovement().multiply(0.8, 0.99, 0.99);
            Intrinsics.checkNotNullExpressionValue(var3, "multiply(...)");
            vehicle.setDeltaMovement(var3);
            break;
         case 2:
            Vec3 var10001 = vehicle.getDeltaMovement().multiply(0.99, 0.99, 0.8);
            Intrinsics.checkNotNullExpressionValue(var10001, "multiply(...)");
            vehicle.setDeltaMovement(var10001);
      }
   }

   public final void bounceVertical(@NotNull VehicleEntity vehicle, @NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(direction, "direction");
      if (!vehicle.level().isClientSide) {
         vehicle.level().playSound(null, vehicle, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), vehicle.getSoundSource(), 1.0F, 1.0F);
      }

      vehicle.setCollisionCoolDown(4);
      vehicle.setCrash(true);
      if (direction.getAxis() == Axis.Y) {
         Vec3 var10001 = vehicle.getDeltaMovement().multiply(0.9, -0.8, 0.9);
         Intrinsics.checkNotNullExpressionValue(var10001, "multiply(...)");
         vehicle.setDeltaMovement(var10001);
      }
   }

   public final void terrainCompact(@NotNull VehicleEntity vehicle, @NotNull List<Vec3> positions) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(positions, "positions");
      VehiclePoseProvider provider = vehicle.resolveVehiclePoseProvider();
      boolean mutatesLegacyPose = !vehicle.getFlightStrategyOwnsAttitudeThisTick()
         && (provider == null || provider.usesLegacyBasePose() && !vehicle.level().isClientSide);
      if (vehicle.level().isClientSide || mutatesLegacyPose) {
         float previousPitch = vehicle.getXRot();
         float previousRoll = vehicle.getRoll();
         if (vehicle.computed().getTerrainCompatFitPlane() && vehicle.onGround()) {
            this.fitTerrainSupportPlane(vehicle, positions, mutatesLegacyPose);
            terrainCompact$settleGroundAttitude(mutatesLegacyPose, vehicle, previousPitch, previousRoll);
         } else {
            if (vehicle.onGround()) {
               Matrix4d transform = vehicle.getWheelsTransform(1.0F);

               for (Vec3 vec3 : positions) {
                  Vector4d vector4d = VehicleVecUtils.transformPosition(transform, vec3.x, vec3.y - 0.02, vec3.z);
                  Vec3 p = new Vec3(vector4d.x, vector4d.y, vector4d.z);
                  Level level = vehicle.level();
                  BlockHitResult res = level.clip(
                     new ClipContext(p, p.add(0.0, -128.0, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, vehicle)
                  );
                  BlockPos blockPos = BlockPos.containing((Position)p);
                  BlockPos blockPosUp = BlockPos.containing((Position)p.add(0.0, 1.0, 0.0));
                  if (level.getBlockState(blockPosUp).canOcclude()) {
                     blockPos = blockPosUp;
                  }

                  BlockState state = level.getBlockState(blockPos);
                  VoxelShape shape = state.getCollisionShape((BlockGetter)level, blockPos);
                  Intrinsics.checkNotNull(state);
                  this.emitTerrainContactEffects(vehicle, p, state);
                  Intrinsics.checkNotNull(level);
                  double deckTop = DeckCollisions.surfaceBelow(level, p.x, p.y + 0.5, p.z, 20.5, vehicle);
                  double heightY = !shape.isEmpty()
                     ? p.y - (shape.max(Axis.Y) + blockPos.getY())
                     : (
                        Double.isNaN(deckTop) || res.getType() == Type.BLOCK && !(deckTop >= res.getLocation().y)
                           ? (res.getType() == Type.BLOCK && level.noCollision(new AABB(p, p)) ? Mth.clamp(p.y - res.getLocation().y, 0.0, 20.0) : 0.0)
                           : Mth.clamp(p.y - deckTop, 0.0, 20.0)
                     );
                  if (mutatesLegacyPose) {
                     this.updateTerrainCompact(vehicle, p, heightY);
                  }
               }
            } else if (vehicle.isInFluidType() && mutatesLegacyPose) {
               vehicle.setXRot(vehicle.getXRot() * 0.9F);
               vehicle.setZRot(vehicle.getRoll() * 0.9F);
            }

            terrainCompact$settleGroundAttitude(mutatesLegacyPose, vehicle, previousPitch, previousRoll);
         }
      }
   }

   private final void fitTerrainSupportPlane(VehicleEntity vehicle, List<? extends Vec3> positions, boolean mutate) {
      Matrix4d transform = vehicle.getWheelsTransform(1.0F);
      ArrayList contacts = new ArrayList(RangesKt.coerceAtMost(positions.size(), 16));
      Iterable $this$mapNotNull$iv = CollectionsKt.take(positions, 16);
      int $i$f$mapNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
         Vec3 local = (Vec3)element$iv$iv$iv;
         int $i$a$_mapNotNull_VehicleMotionUtils$fitTerrainSupportPlane$samples$1 = 0;
         Vector4d world = VehicleVecUtils.transformPosition(transform, local.x, local.y, local.z);
         Vec3 point = new Vec3(world.x, world.y, world.z);
         Level level = vehicle.level();
         BlockHitResult hit = level.clip(
            new ClipContext(point.add(0.0, 1.5, 0.0), point.add(0.0, -3.0, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, vehicle)
         );
         Intrinsics.checkNotNull(level);
         double deckTop = DeckCollisions.surfaceBelow(level, point.x, point.y + 1.5, point.z, 4.5, vehicle);
         Vec3 var10000;
         if (Double.isNaN(deckTop) || hit.getType() == Type.BLOCK && !(deckTop >= hit.getLocation().y)) {
            if (hit.getType() != Type.BLOCK) {
               var10000 = null;
            } else {
               VehicleMotionUtils var29 = INSTANCE;
               Vec3 var10002 = hit.getLocation();
               Intrinsics.checkNotNullExpressionValue(var10002, "getLocation(...)");
               BlockState var10003 = level.getBlockState(hit.getBlockPos());
               Intrinsics.checkNotNullExpressionValue(var10003, "getBlockState(...)");
               var29.emitTerrainContactEffects(vehicle, var10002, var10003);
               contacts.add(TuplesKt.to(local, hit.getLocation().y - vehicle.getY()));
               var10000 = new Vec3(local.x, hit.getLocation().y - vehicle.getY() - local.y, local.z);
            }
         } else {
            contacts.add(TuplesKt.to(local, deckTop - vehicle.getY()));
            var10000 = new Vec3(local.x, deckTop - vehicle.getY() - local.y, local.z);
         }

         if (var10000 != null) {
            Object it$iv$iv = var10000;
            int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      List samples = (List)destination$iv$iv;
      if (mutate) {
         vehicle.getTerrainSupportPose().setContacts(contacts);
         Vec3 var30 = TerrainSupportPlane.INSTANCE.fit(samples);
         if (var30 != null) {
            Vec3 slope = var30;
            vehicle.setXRot(
               VehicleEngineUtils.lerpAngle(vehicle.getXRot(), RangesKt.coerceIn((float)(-Math.toDegrees(Math.atan2(slope.z, 1.0))), -40.0F, 40.0F), 0.15F)
            );
            vehicle.setZRot(
               VehicleEngineUtils.lerpAngle(vehicle.getRoll(), RangesKt.coerceIn((float)Math.toDegrees(Math.atan2(slope.x, 1.0)), -40.0F, 40.0F), 0.15F)
            );
         }
      }
   }

   public final void emitTerrainContactEffects(@NotNull VehicleEntity vehicle, @NotNull Vec3 contact, @NotNull BlockState state) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(contact, "contact");
      Intrinsics.checkNotNullParameter(state, "state");
      if (vehicle.level().isClientSide && !(vehicle.getDeltaMovement().horizontalDistanceSqr() <= 0.01)) {
         if (!state.is(BlockTags.SAND) && !state.is(BlockTags.SNOW)) {
            BlockParticleOption particleData = new BlockParticleOption(ParticleTypes.BLOCK, state);
            ParticleOptions var10 = (ParticleOptions)particleData;
            Vec3 var13 = contact.add(0.0, 0.1, 0.0);
            Intrinsics.checkNotNullExpressionValue(var13, "add(...)");
            Level var15 = vehicle.level();
            Intrinsics.checkNotNullExpressionValue(var15, "level(...)");
            vehicle.addRandomParticle(var10, var13, 0.2F, var15, 0.0F, 1);
            if (vehicle.getEngineInfo() instanceof EngineInfo.Track
               && vehicle.drift()
               && vehicle.getDeltaMovement().horizontalDistanceSqr() > 4.0E-4
               && state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
               var10 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get();
               Intrinsics.checkNotNullExpressionValue(var10, "get(...)");
               var10 = var10;
               var13 = contact.add(0.0, 0.1, 0.0);
               Intrinsics.checkNotNullExpressionValue(var13, "add(...)");
               var15 = vehicle.level();
               Intrinsics.checkNotNullExpressionValue(var15, "level(...)");
               vehicle.addRandomParticle(var10, var13, 0.25F, var15, 0.08F, 1);
            }
         } else {
            BakedModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
            TextureAtlasSprite sprite = model.getParticleIcon();
            SpritePixelHelper var10000 = SpritePixelHelper.INSTANCE;
            Intrinsics.checkNotNull(sprite);
            int color = var10000.getRandomPixelRGB(sprite, 0);
            float speed = (float)Math.min(vehicle.getDeltaMovement().length(), 0.5);
            CustomCloudOption particleOption = new CustomCloudOption(
               color, 70, 1.0F + 7.0F * speed + (float)Math.random() * 2, (float)Math.random() * -0.12F, false, false
            );
            ParticleOptions var10001 = particleOption;
            Vec3 var10002 = contact.add(0.0, 0.2, 0.0).subtract(vehicle.getDeltaMovement().scale(1.5));
            Intrinsics.checkNotNullExpressionValue(var10002, "subtract(...)");
            Level var10004 = vehicle.level();
            Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
            Vec3 var10006 = vehicle.getDeltaMovement().scale(60.0);
            Intrinsics.checkNotNullExpressionValue(var10006, "scale(...)");
            vehicle.addRandomParticle(var10001, var10002, speed, var10004, 1, var10006);
         }
      }
   }

   private final void updateTerrainCompact(VehicleEntity entity, Vec3 landingTarget, double heightY) {
      Vec3 currentPos = entity.position();
      Vec3 horizontalOffset = new Vec3(landingTarget.x - currentPos.x, 0.0, landingTarget.z - currentPos.z);
      double horizontalDistance = horizontalOffset.length();
      Vec3 horizontalDirection = horizontalDistance > 0.0 ? horizontalOffset.normalize() : Vec3.ZERO;
      float tiltSmoothingFactor = 0.01F;
      float targetTilt = (float)Math.min(heightY * 9 * entity.data().compute().getTerrainCompatRotateRate() * horizontalDistance, 45.0);
      float yawRad = Math.toRadians(-entity.getYRot());
      Vec3 localDirection = new Vec3(
         horizontalDirection.x * Math.cos(yawRad) - horizontalDirection.z * Math.sin(yawRad),
         0.0,
         horizontalDirection.x * Math.sin(yawRad) + horizontalDirection.z * Math.cos(yawRad)
      );
      float targetXRot = (float)(-localDirection.z * targetTilt);
      float targetZRot = (float)(localDirection.x * targetTilt);
      entity.setXRot(VehicleEngineUtils.lerpAngle(entity.getXRot(), -targetXRot, tiltSmoothingFactor));
      entity.setZRot(VehicleEngineUtils.lerpAngle(entity.getRoll(), -targetZRot, tiltSmoothingFactor));
   }

   @NotNull
   public final Matrix4d getWheelsTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transform = new Matrix4d();
      transform.translate(
         Mth.lerp(partialTicks, vehicle.xo, vehicle.getX()),
         Mth.lerp(partialTicks, vehicle.yo, vehicle.getY()),
         Mth.lerp(partialTicks, vehicle.zo, vehicle.getZ())
      );
      transform.rotate((Quaternionfc)com.mojang.math.Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, vehicle.yRotO, vehicle.getYRot())));
      return transform;
   }

   private static final boolean supportEntities$lambda$0(VehicleEntity $vehicle, Entity entity) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      if (entity != $vehicle && entity != $vehicle.getFirstPassenger()) {
         Intrinsics.checkNotNull(entity);
         if (entity.getVehicle() == null && !(entity instanceof DeckSurfaceEntity)) {
            return true;
         }
      }

      return false;
   }

   private static final boolean supportEntities$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean supportEntities$lambda$2(VehicleEntity $vehicle, Entity entity) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNull(entity);
      if (entity.isAlive()) {
         Vec3 var10002 = $vehicle.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
         if ($vehicle.isInObb(entity, var10002)) {
            ResourceLocation var10000 = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
            ResourceLocation type = var10000;
            if (!(entity instanceof VehicleEntity)
               && !(entity instanceof Boat)
               && !(entity instanceof Minecart)
               && (!(entity instanceof TurretWreckEntity) || ((TurretWreckEntity)entity).tickCount <= 5)
               && (!(entity instanceof LivingEntity) || entity instanceof Player && ((Player)entity).isSpectator())) {
               var10000 = (ResourceLocation)VehicleConfig.COLLISION_ENTITY_WHITELIST.get();
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               if (!CollectionsKt.contains((Iterable)var10000, type.toString())) {
                  return false;
               }
            }

            return true;
         }
      }

      return false;
   }

   private static final boolean supportEntities$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean crushEntities$lambda$5(VehicleEntity $vehicle, Entity entity) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      if (entity != $vehicle && entity != $vehicle.getFirstPassenger()) {
         Intrinsics.checkNotNull(entity);
         if (entity.getVehicle() == null) {
            return true;
         }
      }

      return false;
   }

   private static final boolean crushEntities$lambda$6(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean crushEntities$lambda$7(VehicleEntity $vehicle, Vec3 $vec3, Entity entity) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      if (entity.isAlive()) {
         Intrinsics.checkNotNull(entity);
         Intrinsics.checkNotNull($vec3);
         if ($vehicle.isInObb(entity, $vec3)) {
            ResourceLocation var10000 = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
            ResourceLocation type = var10000;
            if (entity instanceof VehicleEntity) {
               return false;
            }

            if (!(entity instanceof Boat)
               && !(entity instanceof Minecart)
               && (!(entity instanceof TurretWreckEntity) || ((TurretWreckEntity)entity).tickCount <= 5)
               && (!(entity instanceof LivingEntity) || entity instanceof Player && ((Player)entity).isSpectator())) {
               var10000 = (ResourceLocation)VehicleConfig.COLLISION_ENTITY_WHITELIST.get();
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               if (!CollectionsKt.contains((Iterable)var10000, type.toString())) {
                  return false;
               }
            }

            return true;
         }
      }

      return false;
   }

   private static final boolean crushEntities$lambda$8(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean crushEntities$lambda$9(VehicleEntity $vehicle, Entity entity) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      if (entity != $vehicle && entity != $vehicle.getFirstPassenger()) {
         Intrinsics.checkNotNull(entity);
         if (entity.getVehicle() == null) {
            return true;
         }
      }

      return false;
   }

   private static final boolean crushEntities$lambda$10(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean crushEntities$lambda$11(Entity entity) {
      if (entity.isAlive() && !(entity instanceof VehicleEntity)) {
         ResourceLocation var10000 = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
         Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
         ResourceLocation type = var10000;
         if (!(entity instanceof Boat)
            && !(entity instanceof Minecart)
            && (!(entity instanceof TurretWreckEntity) || ((TurretWreckEntity)entity).tickCount <= 5)
            && (!(entity instanceof LivingEntity) || entity instanceof Player && ((Player)entity).isSpectator())) {
            var10000 = (ResourceLocation)VehicleConfig.COLLISION_ENTITY_WHITELIST.get();
            Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
            if (!CollectionsKt.contains((Iterable)var10000, type.toString())) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static final boolean crushEntities$lambda$12(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final Unit collideBlocks$lambda$14(VehicleEntity $vehicle, boolean[] $flags, BlockPos pos) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($flags, "$flags");
      BlockState state = $vehicle.level().getBlockState(pos);
      Intrinsics.checkNotNull(pos);
      Vec3 var10002 = $vehicle.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
      if ($vehicle.isInObb(pos, var10002)
         && (
            $flags[0] && state.is(ModTags.Blocks.SOFT_COLLISION)
               || $flags[1] && state.is(ModTags.Blocks.NORMAL_COLLISION)
               || $flags[2] && state.is(ModTags.Blocks.HARD_COLLISION)
               || $flags[3] && (state.getBlock().defaultDestroyTime() > 0.0F || state.getBlock().defaultDestroyTime() <= 4.0F)
         )) {
         $vehicle.level().destroyBlock(pos, true);
      }

      return Unit.INSTANCE;
   }

   private static final void collideBlocks$lambda$15(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit collideBlocks$lambda$16(VehicleEntity $vehicle, boolean[] $flags, BlockPos pos) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($flags, "$flags");
      BlockState state = $vehicle.level().getBlockState(pos);
      if ($flags[0] && state.is(ModTags.Blocks.SOFT_COLLISION)
         || $flags[1] && state.is(ModTags.Blocks.NORMAL_COLLISION)
         || $flags[2] && state.is(ModTags.Blocks.HARD_COLLISION)
         || $flags[3] && (state.getBlock().defaultDestroyTime() > 0.0F || state.getBlock().defaultDestroyTime() <= 4.0F)) {
         $vehicle.level().destroyBlock(pos, true);
      }

      return Unit.INSTANCE;
   }

   private static final void collideBlocks$lambda$17(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final void terrainCompact$settleGroundAttitude(boolean mutatesLegacyPose, VehicleEntity $vehicle, float previousPitch, float previousRoll) {
      if (mutatesLegacyPose) {
         boolean atRest = GroundRestPolicy.INSTANCE
            .isAtRest(
               $vehicle.onGround(),
               $vehicle.isInFluidType(),
               $vehicle.getDeltaMovement().horizontalDistanceSqr(),
               $vehicle.forwardInputDown() || $vehicle.backInputDown() || $vehicle.leftInputDown() || $vehicle.rightInputDown()
            );
         $vehicle.setXRot(GroundRestPolicy.INSTANCE.settleAngle(previousPitch, $vehicle.getXRot(), atRest));
         $vehicle.setZRot(GroundRestPolicy.INSTANCE.settleAngle(previousRoll, $vehicle.getRoll(), atRest));
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Axis.values().length];

         try {
            var0[Axis.X.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Axis.Z.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
