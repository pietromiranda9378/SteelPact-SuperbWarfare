package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckCollisions
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseProvider
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.Type63Entity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.SpritePixelHelper
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.ArrayList
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.Direction.Axis
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.tags.BlockTags
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.entity.vehicle.Minecart
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.VoxelShape
import org.joml.Math
import org.joml.Matrix4d
import org.joml.Quaternionfc
import org.joml.Vector3d
import org.joml.Vector4d

public object VehicleMotionUtils {
   public fun supportEntities(vehicle: VehicleEntity) {
      if (!vehicle.isRemoved()) {
         if (vehicle !is DeckSurfaceEntity) {
            if ((!vehicle.enableAABB() || vehicle.usesAircraftPhysicalCollision$superbwarfare()) && vehicle !is Type63Entity) {
               val `$this$forEach$iv`: java.lang.Iterable
               for (Object element$iv : $this$forEach$iv) {
                  val e: Entity = `element$iv` as Entity
                  if (`element$iv` as Entity is Player && vehicle.level().isClientSide) {
                     vehicle.support(e)
                  } else if (!vehicle.level().isClientSide) {
                     vehicle.support(e)
                  }
               }
            }
         }
      }
   }

   public fun support(vehicle: VehicleEntity, entity: Entity) {
      if (entity !is DroneEntity) {
         if (!vehicle.enableAABB() || vehicle.usesAircraftPhysicalCollision$superbwarfare()) {
            if (!entity.noPhysics && !vehicle.noPhysics) {
               if (entity is TurretWreckEntity) {
                  (entity as TurretWreckEntity).setSupportByVehicle(true)
               }

               val feetPos: Vec3 = entity.position().subtract(Vec3(0.0, 0.1, 0.0))
               val lowPos: Vec3 = feetPos.add(0.0, (double)(entity.getEyeHeight() / 4.toFloat()), 0.0)
               val midPos: Vec3 = feetPos.add(0.0, (double)(entity.getEyeHeight() / 2.toFloat()), 0.0)
               val eyePos: Vec3 = feetPos.add(0.0, entity.getEyeHeight().toDouble(), 0.0)

               for (OBB obb : vehicle.entityCollisionObbs$superbwarfare()) {
                  if (obb.contains(feetPos) && !entity.noPhysics && !vehicle.noPhysics) {
                     val var23: Double = Math.max(entity.getDeltaMovement().y, 0.0)
                     if (var23 == 0.0) {
                        entity.setOnGround(true)
                     }

                     val var28: Double = obb.getEmbeddingDepth(feetPos)
                     if (entity is VehicleEntity) {
                        val var31: Vec3 = (entity as VehicleEntity).getDeltaMovement()
                        val carrier: Vec3 = vehicle.getDeltaMovement()
                        val var34: Double = if (var23 + var28 <= 0.4F) 0.0 else Math.min(var28 * 0.5, 0.25)
                        val grip: Double = if (carrier.horizontalDistanceSqr() < 1.0) 0.5 else 0.0
                        (entity as VehicleEntity)
                           .setDeltaMovement(
                              Vec3(
                                 var31.x + (carrier.x - var31.x) * grip, Math.max(Math.max(var31.y, carrier.y), var34), var31.z + (carrier.z - var31.z) * grip
                              )
                           )
                     } else {
                        entity.setDeltaMovement(vehicle.getDeltaMovement().add(0.0, if (var23 + var28 <= 0.4F) 0.0 else var28 * 1.1, 0.0))
                     }

                     entity.fallDistance = 0.0F
                  } else {
                     label101: {
                        if (!obb.contains(midPos)) {
                           if (!obb.contains(lowPos)) {
                              if (!obb.contains(eyePos)) {
                                 break label101
                              }
                           }
                        }

                        entity.setSprinting(false)
                        var aabb: Double = entity.getX() - obb.center.x
                        var axes: Double = entity.getZ() - obb.center.z
                        var force: Double = Mth.absMax(aabb, axes)
                        if (force >= 0.01) {
                           force = Math.sqrt(force)
                           aabb = aabb / force
                           axes = axes / force
                           var vec: Double = 1 / force
                           if (1 / force > 1.0) {
                              vec = 1.0
                           }

                           aabb = aabb * vec
                           axes = axes * vec
                           aabb = aabb * 0.12
                           axes = axes * 0.12
                           if (entity.isPushable()) {
                              entity.push(aabb, 0.0, axes)
                           }
                           continue
                        }
                     }

                     val var22: AABB = entity.getBoundingBox()
                     val var10000: OBB.Companion = OBB.Companion
                     if (var10000.isColliding(obb, var22)) {
                        val face: Int = obb.getEmbeddingFace(midPos)
                        val var27: Array<Vector3d> = obb.getAxes()
                        val var10001: Int = Math.abs(face)
                        val var35: Vector3d = var27[var10001 - 1]
                        if (face < 0) {
                           var35.negate()
                        }

                        if (entity is Player && entity.onGround() && (entity as Player).isCrouching() && entity.level() is ServerLevel) {
                           val var36: Vec3 = vehicle.getDeltaMovement()
                              .add(OBB.Companion.vector3dToVec3(var35).normalize().multiply(-1.0, 0.0, -1.0))
                              .normalize()
                              .scale((entity as Player).getDeltaMovement().length())
                           vehicle.setDeltaMovement(var36)
                        }

                        entity.setSprinting(false)
                        if (entity.isPushable()) {
                           var var30: Double = entity.getDeltaMovement().horizontalDistance() * 2
                           if (vehicle.getDeltaMovement().length() > 0.01 && Math.abs(face) != 2) {
                              var30 = 0.2
                           }

                           val var32: Vec3 = OBB.Companion.vector3dToVec3(var35).scale(var30)
                           entity.setPos(entity.position().add(Vec3(var32.x, 0.0, var32.z)))
                           vehicle.hasImpulse = true
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public fun crushEntities(vehicle: VehicleEntity) {
      if (vehicle.canCrushEntities()) {
         if (!vehicle.isRemoved()) {
            if (!(vehicle.getDeltaMovement().lengthSqr() < 0.09)) {
               val vec3: Vec3 = vehicle.getDeltaMovement()
               val var19: java.util.List
               if (vehicle.enableAABB() && !vehicle.usesAircraftPhysicalCollision$superbwarfare()) {
                  var19 = vehicle.level()
                     .getEntities(EntityTypeTest.forClass(Entity.class), vehicle.getBoundingBox().move(vec3), VehicleMotionUtils::crushEntities$lambda$10)
                     .stream()
                     .filter(VehicleMotionUtils::crushEntities$lambda$12)
                     .toList()
               } else {
                  val frontBox: AABB = this.calculateCombinedAABBOptimized(vehicle)
                  var19 = vehicle.level()
                     .getEntities(
                        EntityTypeTest.forClass(Entity.class),
                        if (vehicle.usesAircraftPhysicalCollision$superbwarfare()) frontBox.expandTowards(vec3) else frontBox,
                        VehicleMotionUtils::crushEntities$lambda$6
                     )
                     .stream()
                     .filter(VehicleMotionUtils::crushEntities$lambda$8)
                     .toList()
               }

               for (Entity entity : var19) {
                  val var23: VehicleEntityContacts.Contact
                  if (vehicle.usesAircraftPhysicalCollision$superbwarfare()) {
                     val var10000: VehicleEntityContacts = VehicleEntityContacts.INSTANCE
                     var23 = var10000.find(vehicle, var22, vec3)
                     if (var23 == null) {
                        continue
                     }
                  } else {
                     var23 = null
                  }

                  val entitySize: Double = var22.getBoundingBox().getSize()
                  val thisSize: Double = vehicle.getBoundingBox().getSize()
                  val v0: Vec3 = vec3.subtract(var22.getDeltaMovement())
                  val var10001: Vec3 = vehicle.position().vectorTo(var22.position())
                  if (!(VectorToolKt.angleTo(v0, var10001) > 90.0)
                     && (var22 !is LivingEntity || !(var22 as LivingEntity).hasEffect(ModMobEffects.STRIKE_PROTECTION.get() as MobEffect))) {
                     val f: Double = Mth.clamp(entitySize / thisSize, 0.25, 4.0)
                     val f1: Double = Mth.clamp(thisSize / entitySize, 0.25, if (var22 is LivingEntity) 4.0 else 1.0)
                     val length: Float = v0.length().toFloat()
                     val velAdd: Vec3 = v0.normalize().scale(0.8 * length.toDouble())
                     if (!(length <= 0.3)) {
                        vehicle.level().playSound(null, vehicle, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, vehicle.getSoundSource(), 1.0F, 1.0F)
                        if (var22 is LivingEntity) {
                           val var24: RegistryAccess = vehicle.level().registryAccess()
                           DamageHandlerKt.forceHurt(
                              var22,
                              ModDamageTypes.causeVehicleStrikeDamage(
                                 var24, vehicle, if (vehicle.getFirstPassenger() == null) vehicle else vehicle.getFirstPassenger()
                              ),
                              (float)(f1 * 80.toDouble() * (Mth.abs(length).toDouble() - 0.3) * (Mth.abs(length).toDouble() - 0.3))
                           )
                        } else if (var23 == null || var23.getOtherBody()) {
                           val var25: RegistryAccess = vehicle.level().registryAccess()
                           var22.hurt(
                              ModDamageTypes.causeVehicleStrikeDamage(
                                 var25, vehicle, if (vehicle.getFirstPassenger() == null) vehicle else vehicle.getFirstPassenger()
                              ),
                              (float)(f1 * 60.toDouble() * (Mth.abs(length).toDouble() - 0.3) * (Mth.abs(length).toDouble() - 0.3))
                           )
                        }

                        if (var22 !is TargetEntity) {
                           vehicle.pushNew((double)-0.3F * f * velAdd.x, (double)-0.3F * f * velAdd.y, (double)-0.3F * f * velAdd.z)
                        }

                        val vec31: Vec3 = vehicle.getDeltaMovement().normalize().scale(velAdd.length())
                        var22.push(f1 * vec31.x, f1 * vec31.y, f1 * vec31.z)
                     }
                  }
               }
            }
         }
      }
   }

   public fun calculateCombinedAABBOptimized(vehicle: VehicleEntity): AABB {
      val obbList: AircraftCollisionSnapshot = vehicle.getAircraftCollisionSnapshot(1.0F)
      if (obbList != null) {
         return obbList.getQueryBounds()
      } else if (vehicle.enableAABB()) {
         val var10000: AABB = vehicle.getBoundingBox()
         return var10000
      } else {
         val var11: java.util.List = vehicle.getOBBs()
         val min: Vector3d = Vector3d(java.lang.Double.MAX_VALUE, java.lang.Double.MAX_VALUE, java.lang.Double.MAX_VALUE)
         val max: Vector3d = Vector3d(-java.lang.Double.MAX_VALUE, -java.lang.Double.MAX_VALUE, -java.lang.Double.MAX_VALUE)

         for (OBB obb : obbList) {
            for (Vector3d vertex : obb.getVertices()) {
               min.x = Math.min(min.x, vertex.x)
               min.y = Math.min(min.y, vertex.y)
               min.z = Math.min(min.z, vertex.z)
               max.x = Math.max(max.x, vertex.x)
               max.y = Math.max(max.y, vertex.y)
               max.z = Math.max(max.z, vertex.z)
            }
         }

         return AABB(OBB.Companion.vector3dToVec3(min), OBB.Companion.vector3dToVec3(max))
      }
   }

   public fun collideBlocks(vehicle: VehicleEntity) {
      if (VehicleConfig.COLLISION_DESTROY_SOFT_BLOCKS.get() as java.lang.Boolean
         || VehicleConfig.COLLISION_DESTROY_NORMAL_BLOCKS.get() as java.lang.Boolean
         || VehicleConfig.COLLISION_DESTROY_HARD_BLOCKS.get() as java.lang.Boolean
         || VehicleConfig.COLLISION_DESTROY_BLOCKS_BEASTLY.get() as java.lang.Boolean) {
         val collisionLevel: CollisionLevel = vehicle.computed().getCollisionLevel()
         val limits: java.util.List = collisionLevel.getPowerLimits()
         val power: Float = vehicle.getPower()
         val motion: Double = vehicle.getDeltaMovement().horizontalDistance()
         val flags: BooleanArray = new boolean[]{
            VehicleConfig.COLLISION_DESTROY_SOFT_BLOCKS.get() as java.lang.Boolean && collisionLevel.getLevel() >= 1,
            VehicleConfig.COLLISION_DESTROY_NORMAL_BLOCKS.get() as java.lang.Boolean && collisionLevel.getLevel() >= 2,
            VehicleConfig.COLLISION_DESTROY_HARD_BLOCKS.get() as java.lang.Boolean && collisionLevel.getLevel() >= 3,
            VehicleConfig.COLLISION_DESTROY_BLOCKS_BEASTLY.get() as java.lang.Boolean && collisionLevel.getLevel() >= 4
         }

         for (int i = 0; i < flags.length && i < limits.size(); i++) {
            val aabb: CollisionLevel.Limit = limits.get(var10) as CollisionLevel.Limit
            flags[var10] &= if (aabb.equals()) power >= aabb.power() || motion >= aabb.motion() else power > aabb.power() || motion > aabb.motion()
         }

         if (!vehicle.enableAABB()) {
            BlockPos.betweenClosedStream(this.calculateCombinedAABBOptimized(vehicle)).forEach(VehicleMotionUtils::collideBlocks$lambda$15)
         }

         BlockPos.betweenClosedStream(vehicle.getBoundingBox().inflate(0.25, 0.0, 0.25).move(vehicle.getDeltaMovement()).move(0.0, 0.5, 0.0))
            .forEach(VehicleMotionUtils::collideBlocks$lambda$17)
      }
   }

   public fun handleVehicleMoveOnDragonTeeth(vehicle: VehicleEntity) {
      if (!vehicle.isFixedWingFlightVehicle()) {
         val aabb: AABB = vehicle.getBoundingBox()
         val var10000: BlockPos = vehicle.level()
            .findSupportingBlock(vehicle, AABB(aabb.minX, aabb.minY - 1.0E-6, aabb.minZ, aabb.maxX, aabb.minY, aabb.maxZ))
            .orElse(null) as BlockPos
         if (var10000 != null) {
            if (vehicle.level().getBlockState(var10000).is(ModBlocks.DRAGON_TEETH.get() as Block)) {
               vehicle.setPower(vehicle.getPower() * 0.8F)
               val var10001: Vec3 = vehicle.getDeltaMovement().multiply(-0.1, 0.0, -0.1)
               vehicle.setDeltaMovement(var10001)
            }
         }
      }
   }

   public fun bounceHorizontal(vehicle: VehicleEntity, direction: Direction) {
      val var10000: Axis = direction.getAxis()
      switch (var10000 == null ? -1 : VehicleMotionUtils.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         case 1:
            val var3: Vec3 = vehicle.getDeltaMovement().multiply(0.8, 0.99, 0.99)
            vehicle.setDeltaMovement(var3)
            break
         case 2:
            val var10001: Vec3 = vehicle.getDeltaMovement().multiply(0.99, 0.99, 0.8)
            vehicle.setDeltaMovement(var10001)
         default:
      }
   }

   public fun bounceVertical(vehicle: VehicleEntity, direction: Direction) {
      if (!vehicle.level().isClientSide) {
         vehicle.level().playSound(null, vehicle, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, vehicle.getSoundSource(), 1.0F, 1.0F)
      }

      vehicle.setCollisionCoolDown(4)
      vehicle.setCrash(true)
      if (direction.getAxis() === Axis.Y) {
         val var10001: Vec3 = vehicle.getDeltaMovement().multiply(0.9, -0.8, 0.9)
         vehicle.setDeltaMovement(var10001)
      }
   }

   public fun terrainCompact(vehicle: VehicleEntity, positions: MutableList<Vec3>) {
      val provider: VehiclePoseProvider = vehicle.resolveVehiclePoseProvider()
      val mutatesLegacyPose: Boolean = !vehicle.getFlightStrategyOwnsAttitudeThisTick()
         && (provider == null || provider.usesLegacyBasePose() && !vehicle.level().isClientSide)
      if (vehicle.level().isClientSide || mutatesLegacyPose) {
         val previousPitch: Float = vehicle.getXRot()
         val previousRoll: Float = vehicle.getRoll()
         if (vehicle.computed().getTerrainCompatFitPlane() && vehicle.onGround()) {
            this.fitTerrainSupportPlane(vehicle, positions, mutatesLegacyPose)
            terrainCompact$settleGroundAttitude(mutatesLegacyPose, vehicle, previousPitch, previousRoll)
         } else {
            if (vehicle.onGround()) {
               val transform: Matrix4d = vehicle.getWheelsTransform(1.0F)

               for (Vec3 vec3 : positions) {
                  val vector4d: Vector4d = VehicleVecUtils.transformPosition(transform, vec3.x, vec3.y - 0.02, vec3.z)
                  val p: Vec3 = Vec3(vector4d.x, vector4d.y, vector4d.z)
                  val level: Level = vehicle.level()
                  val res: BlockHitResult = level.clip(
                     ClipContext(p, p.add(0.0, -128.0, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, vehicle)
                  )
                  var blockPos: BlockPos = BlockPos.containing(p as Position)
                  val blockPosUp: BlockPos = BlockPos.containing(p.add(0.0, 1.0, 0.0) as Position)
                  if (level.getBlockState(blockPosUp).canOcclude()) {
                     blockPos = blockPosUp
                  }

                  val state: BlockState = level.getBlockState(blockPos)
                  val shape: VoxelShape = state.getCollisionShape(level as BlockGetter, blockPos)
                  this.emitTerrainContactEffects(vehicle, p, state)
                  val deckTop: Double = DeckCollisions.surfaceBelow(level, p.x, p.y + 0.5, p.z, 20.5, vehicle)
                  val heightY: Double = if (!shape.isEmpty())
                     p.y - (shape.max(Axis.Y) + blockPos.getY())
                     else
                     (
                        if (java.lang.Double.isNaN(deckTop) || res.getType() === Type.BLOCK && !(deckTop >= res.getLocation().y))
                           (if (res.getType() === Type.BLOCK && level.noCollision(AABB(p, p))) Mth.clamp(p.y - res.getLocation().y, 0.0, 20.0) else 0.0)
                           else
                           Mth.clamp(p.y - deckTop, 0.0, 20.0)
                     )
                  if (mutatesLegacyPose) {
                     this.updateTerrainCompact(vehicle, p, heightY)
                  }
               }
            } else if (vehicle.isInFluidType() && mutatesLegacyPose) {
               vehicle.setXRot(vehicle.getXRot() * 0.9F)
               vehicle.setZRot(vehicle.getRoll() * 0.9F)
            }

            terrainCompact$settleGroundAttitude(mutatesLegacyPose, vehicle, previousPitch, previousRoll)
         }
      }
   }

   private fun fitTerrainSupportPlane(vehicle: VehicleEntity, positions: List<Vec3>, mutate: Boolean) {
      val transform: Matrix4d = vehicle.getWheelsTransform(1.0F)
      val contacts: ArrayList = ArrayList(RangesKt.coerceAtMost(positions.size(), 16))
      val slope: java.lang.Iterable = CollectionsKt.take(positions, 16)
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         val local: Vec3 = `element$iv$iv$iv` as Vec3
         val world: Vector4d = VehicleVecUtils.transformPosition(
            transform, (`element$iv$iv$iv` as Vec3).x, (`element$iv$iv$iv` as Vec3).y, (`element$iv$iv$iv` as Vec3).z
         )
         val point: Vec3 = Vec3(world.x, world.y, world.z)
         val level: Level = vehicle.level()
         val hit: BlockHitResult = level.clip(
            ClipContext(point.add(0.0, 1.5, 0.0), point.add(0.0, -3.0, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, vehicle)
         )
         val deckTop: Double = DeckCollisions.surfaceBelow(level, point.x, point.y + 1.5, point.z, 4.5, vehicle)
         val var10000: Vec3
         if (java.lang.Double.isNaN(deckTop) || hit.getType() === Type.BLOCK && !(deckTop >= hit.getLocation().y)) {
            if (hit.getType() != Type.BLOCK) {
               var10000 = null
            } else {
               val var29: VehicleMotionUtils = INSTANCE
               val var10002: Vec3 = hit.getLocation()
               val var10003: BlockState = level.getBlockState(hit.getBlockPos())
               var29.emitTerrainContactEffects(vehicle, var10002, var10003)
               contacts.add(TuplesKt.to(local, hit.getLocation().y - vehicle.getY()))
               var10000 = Vec3(local.x, hit.getLocation().y - vehicle.getY() - local.y, local.z)
            }
         } else {
            contacts.add(TuplesKt.to(local, deckTop - vehicle.getY()))
            var10000 = Vec3(local.x, deckTop - vehicle.getY() - local.y, local.z)
         }

         if (var10000 != null) {
            `destination$iv$iv`.add(var10000)
         }
      }

      val samples: java.util.List = `destination$iv$iv` as java.util.List
      if (mutate) {
         vehicle.getTerrainSupportPose().setContacts(contacts)
         val var30: Vec3 = TerrainSupportPlane.INSTANCE.fit(samples)
         if (var30 != null) {
            vehicle.setXRot(
               VehicleEngineUtils.lerpAngle(vehicle.getXRot(), RangesKt.coerceIn((float)(-Math.toDegrees(Math.atan2(var30.z, 1.0))), -40.0F, 40.0F), 0.15F)
            )
            vehicle.setZRot(
               VehicleEngineUtils.lerpAngle(vehicle.getRoll(), RangesKt.coerceIn(Math.toDegrees.toFloat()(Math.atan2(var30.x, 1.0)), -40.0F, 40.0F), 0.15F)
            )
         }
      }
   }

   public fun emitTerrainContactEffects(vehicle: VehicleEntity, contact: Vec3, state: BlockState) {
      if (vehicle.level().isClientSide && !(vehicle.getDeltaMovement().horizontalDistanceSqr() <= 0.01)) {
         if (!state.is(BlockTags.SAND) && !state.is(BlockTags.SNOW)) {
            var var10: ParticleOptions = (BlockParticleOption(ParticleTypes.BLOCK, state)) as ParticleOptions
            var var13: Vec3 = contact.add(0.0, 0.1, 0.0)
            var var15: Level = vehicle.level()
            vehicle.addRandomParticle(var10, var13, 0.2F, var15, 0.0F, 1)
            if (vehicle.getEngineInfo() is EngineInfo.Track
               && vehicle.drift()
               && vehicle.getDeltaMovement().horizontalDistanceSqr() > 4.0E-4
               && state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
               var10 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
               var10 = var10
               var13 = contact.add(0.0, 0.1, 0.0)
               var15 = vehicle.level()
               vehicle.addRandomParticle(var10, var13, 0.25F, var15, 0.08F, 1)
            }
         } else {
            val sprite: TextureAtlasSprite = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state).getParticleIcon()
            val var10000: SpritePixelHelper = SpritePixelHelper.INSTANCE
            val color: Int = var10000.getRandomPixelRGB(sprite, 0)
            val speed: Float = Math.min.toFloat()(vehicle.getDeltaMovement().length(), 0.5)
            val var10001: ParticleOptions = CustomCloudOption(
               color, 70, 1.0F + 7.0F * speed + Math.random().toFloat() * 2, Math.random().toFloat() * -0.12F, false, false
            )
            val var10002: Vec3 = contact.add(0.0, 0.2, 0.0).subtract(vehicle.getDeltaMovement().scale(1.5))
            val var10004: Level = vehicle.level()
            val var10006: Vec3 = vehicle.getDeltaMovement().scale(60.0)
            vehicle.addRandomParticle(var10001, var10002, speed, var10004, 1, var10006)
         }
      }
   }

   private fun updateTerrainCompact(entity: VehicleEntity, landingTarget: Vec3, heightY: Double) {
      val currentPos: Vec3 = entity.position()
      val horizontalOffset: Vec3 = Vec3(landingTarget.x - currentPos.x, 0.0, landingTarget.z - currentPos.z)
      val horizontalDistance: Double = horizontalOffset.length()
      val horizontalDirection: Vec3 = if (horizontalDistance > 0.0) horizontalOffset.normalize() else Vec3.ZERO
      val targetTilt: Float = Math.min.toFloat()(heightY * 9.toDouble() * entity.data().compute().getTerrainCompatRotateRate().toDouble() * horizontalDistance, 45.0)
      val yawRad: Float = Math.toRadians(-entity.getYRot())
      val localDirection: Vec3 = Vec3(
         horizontalDirection.x * Math.cos(yawRad) - horizontalDirection.z * Math.sin(yawRad),
         0.0,
         horizontalDirection.x * Math.sin(yawRad) + horizontalDirection.z * Math.cos(yawRad)
      )
      val targetXRot: Float = (-localDirection.z * targetTilt).toFloat()
      val targetZRot: Float = (localDirection.x * targetTilt).toFloat()
      entity.setXRot(VehicleEngineUtils.lerpAngle(entity.getXRot(), -targetXRot, 0.01F))
      entity.setZRot(VehicleEngineUtils.lerpAngle(entity.getRoll(), -targetZRot, 0.01F))
   }

   public fun getWheelsTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      transform.translate(
         Mth.lerp(partialTicks.toDouble(), vehicle.xo, vehicle.getX()),
         Mth.lerp(partialTicks.toDouble(), vehicle.yo, vehicle.getY()),
         Mth.lerp(partialTicks.toDouble(), vehicle.zo, vehicle.getZ())
      )
      transform.rotate(com.mojang.math.Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, vehicle.yRotO, vehicle.getYRot())) as Quaternionfc)
      return transform
   }

   @JvmStatic
   fun `supportEntities$lambda$0`(`$vehicle`: VehicleEntity, entity: Entity): Boolean {
      if (entity != `$vehicle` && entity != `$vehicle`.getFirstPassenger()) {
         if (entity.getVehicle() == null && entity !is DeckSurfaceEntity) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   fun `supportEntities$lambda$1`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `supportEntities$lambda$2`(`$vehicle`: VehicleEntity, entity: Entity): Boolean {
      if (entity.isAlive()) {
         val var10002: Vec3 = `$vehicle`.getDeltaMovement()
         if (`$vehicle`.isInObb(entity, var10002)) {
            var var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
            if (entity !is VehicleEntity
               && entity !is Boat
               && entity !is Minecart
               && (entity !is TurretWreckEntity || (entity as TurretWreckEntity).tickCount <= 5)
               && (entity !is LivingEntity || entity is Player && (entity as Player).isSpectator())) {
               var10000 = (ResourceLocation)VehicleConfig.COLLISION_ENTITY_WHITELIST.get()
               if (!CollectionsKt.contains(var10000 as java.lang.Iterable, var10000.toString())) {
                  return false
               }
            }

            return true
         }
      }

      return false
   }

   @JvmStatic
   fun `supportEntities$lambda$3`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `crushEntities$lambda$5`(`$vehicle`: VehicleEntity, entity: Entity): Boolean {
      if (entity != `$vehicle` && entity != `$vehicle`.getFirstPassenger()) {
         if (entity.getVehicle() == null) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   fun `crushEntities$lambda$6`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `crushEntities$lambda$7`(`$vehicle`: VehicleEntity, `$vec3`: Vec3, entity: Entity): Boolean {
      if (entity.isAlive()) {
         if (`$vehicle`.isInObb(entity, `$vec3`)) {
            var var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
            if (entity is VehicleEntity) {
               return false
            }

            if (entity !is Boat
               && entity !is Minecart
               && (entity !is TurretWreckEntity || (entity as TurretWreckEntity).tickCount <= 5)
               && (entity !is LivingEntity || entity is Player && (entity as Player).isSpectator())) {
               var10000 = (ResourceLocation)VehicleConfig.COLLISION_ENTITY_WHITELIST.get()
               if (!CollectionsKt.contains(var10000 as java.lang.Iterable, var10000.toString())) {
                  return false
               }
            }

            return true
         }
      }

      return false
   }

   @JvmStatic
   fun `crushEntities$lambda$8`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `crushEntities$lambda$9`(`$vehicle`: VehicleEntity, entity: Entity): Boolean {
      if (entity != `$vehicle` && entity != `$vehicle`.getFirstPassenger()) {
         if (entity.getVehicle() == null) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   fun `crushEntities$lambda$10`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `crushEntities$lambda$11`(entity: Entity): Boolean {
      if (entity.isAlive() && entity !is VehicleEntity) {
         var var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
         if (entity !is Boat
            && entity !is Minecart
            && (entity !is TurretWreckEntity || (entity as TurretWreckEntity).tickCount <= 5)
            && (entity !is LivingEntity || entity is Player && (entity as Player).isSpectator())) {
            var10000 = (ResourceLocation)VehicleConfig.COLLISION_ENTITY_WHITELIST.get()
            if (!CollectionsKt.contains(var10000 as java.lang.Iterable, var10000.toString())) {
               return false
            }
         }

         return true
      } else {
         return false
      }
   }

   @JvmStatic
   fun `crushEntities$lambda$12`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `collideBlocks$lambda$14`(`$vehicle`: VehicleEntity, `$flags`: BooleanArray, pos: BlockPos): Unit {
      val state: BlockState = `$vehicle`.level().getBlockState(pos)
      val var10002: Vec3 = `$vehicle`.getDeltaMovement()
      if (`$vehicle`.isInObb(pos, var10002)
         && (
            `$flags`[0] && state.is(ModTags.Blocks.SOFT_COLLISION)
               || `$flags`[1] && state.is(ModTags.Blocks.NORMAL_COLLISION)
               || `$flags`[2] && state.is(ModTags.Blocks.HARD_COLLISION)
               || `$flags`[3] && (state.getBlock().defaultDestroyTime() > 0.0F || state.getBlock().defaultDestroyTime() <= 4.0F)
         )) {
         `$vehicle`.level().destroyBlock(pos, true)
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `collideBlocks$lambda$15`(`$tmp0`: Function1, p0: Any) {
      `$tmp0`.invoke(p0)
   }

   @JvmStatic
   fun `collideBlocks$lambda$16`(`$vehicle`: VehicleEntity, `$flags`: BooleanArray, pos: BlockPos): Unit {
      val state: BlockState = `$vehicle`.level().getBlockState(pos)
      if (`$flags`[0] && state.is(ModTags.Blocks.SOFT_COLLISION)
         || `$flags`[1] && state.is(ModTags.Blocks.NORMAL_COLLISION)
         || `$flags`[2] && state.is(ModTags.Blocks.HARD_COLLISION)
         || `$flags`[3] && (state.getBlock().defaultDestroyTime() > 0.0F || state.getBlock().defaultDestroyTime() <= 4.0F)) {
         `$vehicle`.level().destroyBlock(pos, true)
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `collideBlocks$lambda$17`(`$tmp0`: Function1, p0: Any) {
      `$tmp0`.invoke(p0)
   }

   @JvmStatic
   fun `terrainCompact$settleGroundAttitude`(mutatesLegacyPose: Boolean, `$vehicle`: VehicleEntity, previousPitch: Float, previousRoll: Float) {
      if (mutatesLegacyPose) {
         val atRest: Boolean = GroundRestPolicy.INSTANCE
            .isAtRest(
               `$vehicle`.onGround(),
               `$vehicle`.isInFluidType(),
               `$vehicle`.getDeltaMovement().horizontalDistanceSqr(),
               `$vehicle`.forwardInputDown() || `$vehicle`.backInputDown() || `$vehicle`.leftInputDown() || `$vehicle`.rightInputDown()
            )
         `$vehicle`.setXRot(GroundRestPolicy.INSTANCE.settleAngle(previousPitch, `$vehicle`.getXRot(), atRest))
         `$vehicle`.setZRot(GroundRestPolicy.INSTANCE.settleAngle(previousRoll, `$vehicle`.getRoll(), atRest))
      }
   }
}
