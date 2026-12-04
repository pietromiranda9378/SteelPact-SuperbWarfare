package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.ClientVisualTerrainContacts
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.projectile.LoadedProjectileFlight
import com.atsuishio.superbwarfare.api.projectile.ProjectileClearTerrain
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.api.projectile.ClientVisualTerrainContacts.Read
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.client.particle.BlastEffects
import com.atsuishio.superbwarfare.compat.voxy.ClientVoxyProjectileTerrain
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import java.util.HashMap
import java.util.UUID
import java.util.function.Predicate
import kotlin.jvm.functions.Function1
import kotlin.jvm.functions.Function2
import kotlin.jvm.internal.Intrinsics
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.level.LevelEvent.Unload
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object ClientProjectileTerrainImpacts {
   private final var world: ClientLevel?

   private final val contacts: ClientVisualTerrainContacts<
      com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Step,
      com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Contact
   > =
      ClientVisualTerrainContacts(
         (
            Function1<ClientProjectileTerrainImpacts.Step, ClientVisualTerrainContacts.Read<ClientProjectileTerrainImpacts.Contact>>(INSTANCE) {
               {
                  super(
                     1,
                     receiver,
                     ClientProjectileTerrainImpacts::class.java,
                     "read",
                     "read(Lcom/atsuishio/superbwarfare/client/ClientProjectileTerrainImpacts$Step;)Lcom/atsuishio/superbwarfare/api/projectile/ClientVisualTerrainContacts$Read;",
                     0
                  )
               }

               public final ClientVisualTerrainContacts.Read<ClientProjectileTerrainImpacts.Contact> invoke(ClientProjectileTerrainImpacts.Step p0) {
                  return ClientProjectileTerrainImpacts.access$read(this.receiver as ClientProjectileTerrainImpacts, p0)
               }
            }
         ) as Function1,
         (
            Function2<UUID, ClientProjectileTerrainImpacts.Contact, Unit>(INSTANCE) {
               {
                  super(
                     2,
                     receiver,
                     ClientProjectileTerrainImpacts::class.java,
                     "emit",
                     "emit(Ljava/util/UUID;Lcom/atsuishio/superbwarfare/client/ClientProjectileTerrainImpacts$Contact;)V",
                     0
                  )
               }

               public final void invoke(UUID p0, ClientProjectileTerrainImpacts.Contact p1) {
                  ClientProjectileTerrainImpacts.access$emit(this.receiver as ClientProjectileTerrainImpacts, p0, p1)
               }
            }
         ) as Function2,
         <unrepresentable>.INSTANCE
      )

   private final var impactPresenter: Predicate<ClientTerrainImpact>?
   private final val tracking: HashMap<UUID, Int> = HashMap()
   private final val recentDistances: DoubleArray = new double[32]
   private final var distanceIndex: Int
   private final var renderRadius: Int
   private final val columns: Long2ObjectOpenHashMap<LevelChunk?> = Long2ObjectOpenHashMap()
   private final var columnTick: Long = java.lang.Long.MIN_VALUE

   @JvmStatic
   public fun setImpactPresenter(presenter: Predicate<ClientTerrainImpact>) {
      impactPresenter = presenter
   }

   private fun column(level: ClientLevel, x: Int, z: Int): LevelChunk? {
      if (level.getGameTime() != columnTick) {
         columns.clear()
         columnTick = level.getGameTime()
      }

      val key: Long = ChunkPos.asLong(x, z)
      val cached: LevelChunk = columns.get(key) as LevelChunk
      if (cached == null && !columns.containsKey(key)) {
         val loaded: LevelChunk = level.getChunkSource().getChunkNow(x, z)
         if (columns.size() < 16384) {
            columns.put(key, loaded)
         }

         return loaded
      } else {
         return cached
      }
   }

   internal fun crossesGap(level: ClientLevel, from: Vec3, to: Vec3): Boolean {
      this.attach(level)
      val `this_$iv`: LoadedProjectileFlight = LoadedProjectileFlight.INSTANCE
      var `x$iv$iv`: Int = LoadedProjectileFlight.access$column(LoadedProjectileFlight.INSTANCE, from.x)
      var `z$iv$iv`: Int = LoadedProjectileFlight.access$column(`this_$iv`, from.z)
      val `lastX$iv$iv`: Int = LoadedProjectileFlight.access$column(`this_$iv`, to.x)
      val `lastZ$iv$iv`: Int = LoadedProjectileFlight.access$column(`this_$iv`, to.z)
      val `stepX$iv$iv`: Int = Intrinsics.compare(`lastX$iv$iv`, `x$iv$iv`)
      val `stepZ$iv$iv`: Int = Intrinsics.compare(`lastZ$iv$iv`, `z$iv$iv`)
      val `dx$iv$iv`: Double = Math.abs(to.x - from.x)
      val `dz$iv$iv`: Double = Math.abs(to.z - from.z)

      var var10000: Boolean
      while (true) {
         if (INSTANCE.column(level, `x$iv$iv`, `z$iv$iv`) == null) {
            var10000 = true
            break
         }

         if (`x$iv$iv` == `lastX$iv$iv` && `z$iv$iv` == `lastZ$iv$iv`) {
            var10000 = false
            break
         }

         if (`x$iv$iv` == `lastX$iv$iv`) {
            `z$iv$iv` += `stepZ$iv$iv`
         } else if (`z$iv$iv` == `lastZ$iv$iv`) {
            `x$iv$iv` += `stepX$iv$iv`
         } else {
            val `boundaryX$iv$iv`: Double = ((double)`x$iv$iv` + (if (`stepX$iv$iv` > 0) 1 else 0)) * 16.0
            val `boundaryZ$iv$iv`: Double = ((double)`z$iv$iv` + (if (`stepZ$iv$iv` > 0) 1 else 0)) * 16.0
            val `alongX$iv$iv`: Double = Math.abs(`boundaryX$iv$iv` - from.x) * `dz$iv$iv`
            val `alongZ$iv$iv`: Double = Math.abs(`boundaryZ$iv$iv` - from.z) * `dx$iv$iv`
            if (`alongX$iv$iv` <= `alongZ$iv$iv`) {
               `x$iv$iv` += `stepX$iv$iv`
            }

            if (`alongZ$iv$iv` <= `alongX$iv$iv`) {
               `z$iv$iv` += `stepZ$iv$iv`
            }
         }
      }

      return var10000
   }

   private fun observe(point: Vec3) {
      val mc: Minecraft = Minecraft.getInstance()
      val distance: Double = point.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition())
      val nativeRange: Double = RangesKt.coerceAtLeast(mc.options.getEffectiveRenderDistance() - 1, 1) * 16.0
      if (!(distance <= nativeRange * nativeRange) && !(distance <= recentDistances[distanceIndex])) {
         recentDistances[distanceIndex] = distance
         renderRadius = Math.max(renderRadius, Math.ceil.toInt()(Math.sqrt(distance)) + 32)
      }
   }

   @JvmStatic
   public fun projectionRadius(): Int {
      return renderRadius
   }

   private fun reset() {
      contacts.clear()
      columns.clear()
      columnTick = java.lang.Long.MIN_VALUE
      tracking.clear()
      ArraysKt.fill$default(recentDistances, 0.0, 0, 0, 6, null)
      renderRadius = 0
   }

   private fun read(context: com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Step): Read<
         com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Contact
      > {
      if (world == null) {
         return new ClientVisualTerrainContacts.Read<>(null, false, 3, null)
      } else {
         var level: ClientLevel
         var var45: BlockHitResult
         run label130@{
            level = world
            if (context.getVisualOnly()) {
               val result: ProjectileClearTerrain = ProjectileClearTerrain.INSTANCE
               val var10000: Vec3 = context.getFrom()
               val var42: Vec3 = context.getTo()
               var var43: ProjectileClearTerrain.Coverage
               if (result.withinLimit$superbwarfare(var10000) && result.withinLimit$superbwarfare(var42)) {
                  val `x0$iv$iv`: Int = Mth.floor(Math.min(var10000.x, var42.x) - 2.0) shr 4
                  val `x1$iv$iv`: Int = Mth.floor(Math.max(var10000.x, var42.x) + 2.0) shr 4
                  val `z0$iv$iv`: Int = Mth.floor(Math.min(var10000.z, var42.z) - 2.0) shr 4
                  val `z1$iv$iv`: Int = Mth.floor(Math.max(var10000.z, var42.z) + 2.0) shr 4
                  val `y0$iv$iv`: Int = Mth.floor(Math.min(var10000.y, var42.y) - 2.0) shr 4
                  val `y1$iv$iv`: Int = Mth.floor(Math.max(var10000.y, var42.y) + 2.0) shr 4
                  label121@
                  if (((long)`x1$iv$iv` - `x0$iv$iv` + 1L) * ((long)`z1$iv$iv` - `z0$iv$iv` + 1L) <= 256L
                     && ((long)`x1$iv$iv` - `x0$iv$iv` + 1L) * ((long)`z1$iv$iv` - `z0$iv$iv` + 1L) * ((long)`y1$iv$iv` - `y0$iv$iv` + 1L) <= 512L) {
                     var `coverage$iv$iv`: ProjectileClearTerrain.Coverage = ProjectileClearTerrain.Coverage.NO_RESIDENT_COLUMN
                     var `x$iv$iv`: Int = `x0$iv$iv`
                     if (`x0$iv$iv` <= `x1$iv$iv`) {
                        while (true) {
                           var `z$iv$iv`: Int = `z0$iv$iv`
                           if (`z0$iv$iv` <= `z1$iv$iv`) {
                              while (true) {
                                 val `chunk$iv`: LevelChunk = INSTANCE.column(level, `x$iv$iv`, `z$iv$iv`)
                                 val var44: ProjectileClearTerrain.Coverage
                                 if (`chunk$iv` == null) {
                                    var44 = ProjectileClearTerrain.Coverage.NO_RESIDENT_COLUMN
                                 } else {
                                    val `bottom$iv`: Int = Math.max(`y0$iv$iv`, (level as Level).getMinSection())
                                    val `top$iv`: Int = Math.min(`y1$iv$iv`, (level as Level).getMaxSection() - 1)
                                    var var41: Int = `bottom$iv`
                                    if (`bottom$iv` <= `top$iv`) {
                                       while (true) {
                                          if (!`chunk$iv`.getSection(var41 - (level as Level).getMinSection()).hasOnlyAir()) {
                                             var43 = ProjectileClearTerrain.Coverage.UNKNOWN
                                             break@label121
                                          }

                                          if (var41 == `top$iv`) {
                                             break
                                          }

                                          var41++
                                       }
                                    }

                                    var44 = ProjectileClearTerrain.Coverage.ONLY_AIR
                                 }

                                 switch (ProjectileClearTerrain.WhenMappings.$EnumSwitchMapping$0[var44.ordinal()]) {
                                    case 1:
                                       var43 = ProjectileClearTerrain.Coverage.UNKNOWN
                                       break@label121
                                    case 2:
                                       `coverage$iv$iv` = ProjectileClearTerrain.Coverage.ONLY_AIR
                                    case 3:
                                       break
                                    default:
                                       throw NoWhenBranchMatchedException()
                                 }

                                 if (`z$iv$iv` == `z1$iv$iv`) {
                                    break
                                 }

                                 `z$iv$iv`++
                              }
                           }

                           if (`x$iv$iv` == `x1$iv$iv`) {
                              break
                           }

                           `x$iv$iv`++
                        }
                     }

                     var43 = `coverage$iv$iv`
                  } else {
                     var43 = ProjectileClearTerrain.Coverage.UNKNOWN
                  }
               } else {
                  var43 = ProjectileClearTerrain.Coverage.UNKNOWN
               }

               if (var43 === ProjectileClearTerrain.Coverage.UNKNOWN) {
                  val var34: BlockHitResult = level.clip(context)
                  var45 = if (var34.getType() != Type.MISS) var34 else null
                  return@label130
               }
            }

            var45 = null
         }

         val var35: ClientVoxyProjectileTerrain.Result = ClientVoxyProjectileTerrain.trace(
            level as Level, context, ClientProjectileTerrainImpacts::read$lambda$3
         )
         if (var35.getPending()) {
            return new ClientVisualTerrainContacts.Read<>(null, true, 1, null)
         } else {
            var45 = var35.getHit()
            if (var45 == null) {
               return new ClientVisualTerrainContacts.Read<>(
                  if (var45 != null) ClientProjectileTerrainImpacts.Contact(var45, null, context) else null, false, 2, null
               )
            } else if (!context.getVisualOnly()) {
               val var38: BlockHitResult = level.clip(context)
               val var39: Double = if (var38.getType() === Type.MISS)
                  java.lang.Double.POSITIVE_INFINITY
                  else
                  context.getFrom().distanceToSqr(var38.getLocation())
               return new ClientVisualTerrainContacts.Read<>(
                  if (ClientVisualTerrainContacts.Companion.cachedFirst$superbwarfare(context.getFrom().distanceToSqr(var45.getLocation()), var39))
                     ClientProjectileTerrainImpacts.Contact(var45, var35.getState(), context)
                     else
                     null,
                  false,
                  2,
                  null
               )
            } else {
               return new ClientVisualTerrainContacts.Read<>(
                  if (var45 != null && !(context.getFrom().distanceToSqr(var45.getLocation()) < context.getFrom().distanceToSqr(var45.getLocation())))
                     ClientProjectileTerrainImpacts.Contact(var45, null, context)
                     else
                     ClientProjectileTerrainImpacts.Contact(var45, var35.getState(), context),
                  false,
                  2,
                  null
               )
            }
         }
      }
   }

   private fun emit(id: UUID, contact: com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Contact) {
      val hit: BlockHitResult = contact.getHit()
      val step: ClientProjectileTerrainImpacts.Step = contact.getStep()
      if (step.getVisualOnly()) {
         val var33: ClientProjectileVisuals = ClientProjectileVisuals.INSTANCE
         val var35: Vec3 = hit.getLocation()
         var33.terrainContact$superbwarfare(id, var35)
      } else if (world != null) {
         val level: ClientLevel = world
         if (world === Minecraft.getInstance().level) {
            val var10000: BlockState = contact.getState()
            if (var10000 == null) {
               val `$this$emit_u24lambda_u245`: ClientProjectileTerrainImpacts = this
               Mod.LOGGER.error("[SBW PROJECTILE] Missing Voxy impact material at {}; skipping visual terrain impact", hit.getBlockPos())
            } else {
               val projectile: Entity = step.getProjectile()
               val var10001: Vec3 = hit.getLocation()
               this.observe(var10001)
               var var32: ClientLevel = level
               var var34: UUID = id
               var var10002: BlockHitResult = hit
               var var10003: BlockState = var10000
               val var10004: Vec3 = step.getTo().subtract(step.getFrom()).normalize()
               var var10005: Entity = projectile
               var var10006: ResolvedProjectileProfile = step.getProfile()
               if (var10006 == null) {
                  if (projectile != null) {
                     val var20: ResolvedProjectileProfile = ProjectileProfiles.resolve(projectile)
                     var32 = level
                     var34 = id
                     var10002 = hit
                     var10003 = var10000
                     var10005 = projectile
                     var10006 = var20
                  } else {
                     var10006 = null
                  }
               }

               var var10007: ProjectileTerrainPayload = step.getPayload()
               if (var10007 == null) {
                  var10007 = if (projectile != null) ProjectileTerrainPayload.Companion.from(projectile) else null
                  if (var10007 == null) {
                     var10007 = ProjectileTerrainPayload.EMPTY
                  }
               }

               val impact: ClientTerrainImpact = ClientTerrainImpact(var32, var34, var10002, var10003, var10004, var10005, var10006, var10007)
               if (impactPresenter == null || !impactPresenter.test(impact)) {
                  BlastEffects.INSTANCE.onTerrainImpact$superbwarfare(impact)
               }
            }
         }
      }
   }

   private fun attach(level: ClientLevel) {
      if (world != level) {
         this.reset()
         world = level
      }
   }

   @JvmStatic
   public fun available(level: ClientLevel): Boolean {
      INSTANCE.attach(level)
      return ClientVoxyProjectileTerrain.available(level as Level)
   }

   @JvmStatic
   public fun hidden(id: UUID): Boolean {
      return ClientVisualTerrainContacts.ended$default(contacts, id, 0L, 2, null)
   }

   @JvmStatic
   public fun ended(id: UUID): Boolean {
      return contacts.ended(id, (if (world != null) world.getGameTime() else 0L) + 200.toLong())
   }

   internal fun hasTerminal(entity: Entity): Boolean {
      if (entity.level() === world) {
         val var10000: ClientVisualTerrainContacts = contacts
         val var10001: UUID = entity.getUUID()
         if (var10000.hasTerminal(var10001)) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   public fun hidden(entity: Entity): Boolean {
      if (entity.level() === world && entity is FarProjectileAccess) {
         val var10000: UUID = entity.getUUID()
         if (hidden(var10000)) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   public fun ended(entity: Entity): Boolean {
      if (entity.level() === world && entity is FarProjectileAccess) {
         val var10000: UUID = entity.getUUID()
         if (ended(var10000)) {
            return true
         }
      }

      return false
   }

   internal fun confirmedNative(level: ClientLevel, entity: Entity, step: Int) {
      if (!entity.isRemoved() && entity is FarProjectileAccess) {
         this.attach(level)
         val id: UUID = entity.getUUID()
         val var10000: ClientVisualTerrainContacts = contacts
         if (var10000.hasPending(id) || ClientVoxyProjectileTerrain.available(level as Level)) {
            contacts.confirmedNative(id, level.getGameTime() + RangesKt.coerceAtLeast(step.toLong() - entity.tickCount.toLong(), 0L) + 200L)
         }
      }
   }

   @JvmStatic
   public fun extendedFlight(id: UUID, alreadyExtended: Boolean): Boolean {
      if (world == null) {
         return false
      } else {
         val level: ClientLevel = world
         val var10000: Int = tracking.get(id)
         if (var10000 != null) {
            val var7: Entity = level.getEntity(var10000.toInt())
            if (var7 != null) {
               if (!var7.isRemoved() && var7.getUUID() == id) {
                  if ((var7 as? FarProjectileAccess) != null && (var7 as? FarProjectileAccess).farProjectileUsesBulletTtl()) {
                     return false
                  }

                  val chunk: ChunkPos = var7.chunkPosition()
                  return alreadyExtended || level.getChunkSource().getChunkNow(chunk.x, chunk.z) == null
               }

               return false
            }
         }

         return false
      }
   }

   @SubscribeEvent
   public fun joined(event: EntityJoinLevelEvent) {
      val var4: Level = event.getLevel()
      val var10000: ClientLevel = var4 as? ClientLevel
      if ((var4 as? ClientLevel) != null) {
         val entity: Entity = event.getEntity()
         if (entity is Projectile && entity is FarProjectileAccess) {
            this.attach(var10000)
            tracking.put(entity.getUUID(), entity.getId())
         }
      }
   }

   @SubscribeEvent
   public fun left(event: EntityLeaveLevelEvent) {
      val entity: Entity = event.getEntity()
      if (event.getLevel() === world && entity is FarProjectileAccess) {
         tracking.remove(entity.getUUID(), entity.getId())
      }
   }

   @JvmStatic
   public fun moved(entity: Entity) {
      if (entity !is FastThrowableProjectile || !MunitionFlightClient.playing(entity as FastThrowableProjectile)) {
         presented(entity)
      }
   }

   @JvmStatic
   public fun presented(entity: Entity) {
      val to: Level = entity.level()
      val var10000: ClientLevel = to as? ClientLevel
      if ((to as? ClientLevel) != null) {
         if (entity is Projectile && entity is FarProjectileAccess && !entity.isRemoved() && available(var10000)) {
            val var5: ClientProjectileTerrainImpacts = INSTANCE
            val var10001: Vec3 = entity.position()
            var5.observe(var10001)
            if (entity !is ProjectileEntity || (entity as ProjectileEntity).clipsClientVisualTerrain()) {
               val from: Vec3 = Vec3(entity.xo, entity.yo, entity.zo)
               val var4: Vec3 = entity.position()
               if (!(from.distanceToSqr(var4) < 1.0E-12)) {
                  val var6: ClientVisualTerrainContacts = contacts
                  val var8: UUID = entity.getUUID()
                  if (!ClientVisualTerrainContacts.ended$default(var6, var8, 0L, 2, null)) {
                     val var7: UUID = entity.getUUID()
                     if (FlightRoundVisuals.ownsClientPresentation(var7)) {
                        return
                     }

                     val var9: UUID = entity.getUUID()
                     sweep(var10000, var9, from, var4, (entity as FarProjectileAccess).farProjectileLifetimeTicks(), entity)
                     return
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun sweep(level: ClientLevel, id: UUID, from: Vec3, to: Vec3, lifetime: Int, entity: Entity?) {
      INSTANCE.sweep(level, id, lifetime, ClientProjectileTerrainImpacts.Step(from, to, entity, false, false, null, null, 120, null))
   }

   @JvmStatic
   public fun sweepReplay(
      level: ClientLevel,
      id: UUID,
      from: Vec3,
      to: Vec3,
      lifetime: Int,
      profile: ResolvedProjectileProfile,
      payload: ProjectileTerrainPayload
   ) {
      INSTANCE.sweep(level, id, lifetime, ClientProjectileTerrainImpacts.Step(from, to, null, false, false, profile, payload, 24, null))
   }

   private fun sweep(level: ClientLevel, id: UUID, lifetime: Int, context: com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Step) {
      if (!(context.getFrom().distanceToSqr(context.getTo()) < 1.0E-12) && !contacts.hasTerminal(id)) {
         if (context.getProjectile() == null) {
            val var10001: Vec3 = context.getTo()
            this.observe(var10001)
         }

         contacts.step(id, context, level.getGameTime() + RangesKt.coerceIn(lifetime, 1, 12000).toLong() + 200L)
         if (!contacts.hasTerminal(id)) {
            val var10000: ClientVoxyProjectileTerrain = ClientVoxyProjectileTerrain.INSTANCE
            val var5: Level = level as Level
            val var10002: Vec3 = context.getFrom()
            val var10003: Vec3 = context.getTo()
            var10000.prefetch$superbwarfare(var5, var10002, var10003, ClientProjectileTerrainImpacts::sweep$lambda$8)
         }
      }
   }

   internal fun visualStep(level: ClientLevel, id: UUID, from: Vec3, to: Vec3, ticks: Int, fast: Boolean) {
      if (!ProjectileClearTerrain.INSTANCE.outsideTerrainHeight$superbwarfare(from, to, level.getMinBuildHeight(), level.getMaxBuildHeight())) {
         this.attach(level)
         contacts.step(id, ClientProjectileTerrainImpacts.Step(from, to, null, true, !fast, null, null, 96, null), level.getGameTime() + ticks.toLong() + 200L)
      }
   }

   internal fun visualEnded(id: UUID) {
      if (contacts.hasPending(id)) {
         contacts.confirmedNative(id, (if (world != null) world.getGameTime() else 0L) + 200.toLong())
      }
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         if (world != null) {
            contacts.tick(world.getGameTime())
            distanceIndex = (distanceIndex + 1) % recentDistances.length
            val prior: Double = recentDistances[distanceIndex]
            recentDistances[distanceIndex] = 0.0
            if (prior > 0.0) {
               val var10000: java.lang.Double = ArraysKt.maxOrNull(recentDistances)
               val highest: Double = var10000 ?: 0.0
               renderRadius = if (highest == 0.0) 0 else Math.ceil.toInt()(Math.sqrt(highest)) + 32
            }
         }
      }
   }

   @SubscribeEvent
   public fun unloaded(event: Unload) {
      if (event.getLevel() === world) {
         this.reset()
         world = null
      }
   }

   @JvmStatic
   fun `read$lambda$3`(`$context`: ClientProjectileTerrainImpacts.Step, `$level`: ClientLevel, x: Int, z: Int): Boolean {
      return if (`$context`.getVisualOnly()) INSTANCE.column(`$level`, x, z) != null else `$level`.getChunkSource().getChunkNow(x, z) != null
   }

   @JvmStatic
   fun `sweep$lambda$8`(`$level`: ClientLevel, x: Int, z: Int): Boolean {
      return INSTANCE.column(`$level`, x, z) != null
   }

   private class Contact(hit: BlockHitResult, state: BlockState?, step: com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Step) {
      public final val hit: BlockHitResult
      public final val state: BlockState?
      public final val step: com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Step

      init {
         this.hit = hit
         this.state = state
         this.step = step
      }
   }

   private class Step(from: Vec3,
      to: Vec3,
      projectile: Entity?,
      visualOnly: Boolean = false,
      nativeBullet: Boolean = false,
      profile: ResolvedProjectileProfile? = null,
      payload: ProjectileTerrainPayload? = null
   ) : ClipContext(from, to, Block.COLLIDER, Fluid.NONE, projectile) {
      public final val projectile: Entity?
      public final val visualOnly: Boolean
      public final val nativeBullet: Boolean
      public final val profile: ResolvedProjectileProfile?
      public final val payload: ProjectileTerrainPayload?

      init {
         this.projectile = projectile
         this.visualOnly = visualOnly
         this.nativeBullet = nativeBullet
         this.profile = profile
         this.payload = payload
      }

      public open fun getBlockShape(state: BlockState, level: BlockGetter, pos: BlockPos): VoxelShape {
         val var10000: VoxelShape
         if (this.nativeBullet && ProjectileEntity.Companion.isNominalBlockIgnored(state)) {
            var10000 = Shapes.empty()
         } else {
            var10000 = super.getBlockShape(state, level, pos)
         }

         return var10000
      }

      public fun join(next: com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Step): com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts.Step? {
         if (this.nativeBullet == next.nativeBullet
            && this.visualOnly == next.visualOnly
            && this.projectile === next.projectile
            && this.profile === next.profile
            && this.payload == next.payload
            && this.getTo() == next.getFrom()) {
            val var10000: ClientVisualTerrainContacts.Companion = ClientVisualTerrainContacts.Companion
            val var10001: Vec3 = this.getFrom()
            var var10002: Vec3 = this.getTo()
            var var10003: Vec3 = next.getTo()
            if (var10000.straightContinuation$superbwarfare(var10001, var10002, var10003)) {
               var10002 = this.getFrom()
               var10003 = next.getTo()
               return ClientProjectileTerrainImpacts.Step(
                  var10002, var10003, this.projectile, this.visualOnly, this.nativeBullet, this.profile, this.payload
               )
            }
         }

         return null
      }
   }
}
