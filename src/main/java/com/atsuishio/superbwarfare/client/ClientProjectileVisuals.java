package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfileTable;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation;
import com.atsuishio.superbwarfare.data.projectile.ProjectileTrailMode;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualContinuationMessage;
import com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualLaunchMessage;
import java.util.UUID;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.level.LevelEvent.Unload;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class ClientProjectileVisuals {
   @NotNull
   public static final ClientProjectileVisuals INSTANCE = new ClientProjectileVisuals();
   @Nullable
   private static ProjectileVisualRenderer renderer;
   @Nullable
   private static ClientLevel world;
   @NotNull
   private static final ProjectileVisualFlights flights = new ProjectileVisualFlights();
   private static long warnedAt = Long.MIN_VALUE;

   private ClientProjectileVisuals() {
   }

   @JvmStatic
   public static final void setRenderer(@NotNull ProjectileVisualRenderer value) {
      Intrinsics.checkNotNullParameter(value, "value");
      INSTANCE.reset();
      renderer = value;
   }

   private final void reset() {
      flights.clear();
      if (renderer != null) {
         renderer.clear();
      }

      world = null;
      warnedAt = Long.MIN_VALUE;
   }

   private final ClientLevel attach() {
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 == null) {
         return null;
      } else {
         ClientLevel level = var10000;
         if (world != level) {
            this.reset();
            world = level;
         }

         return level;
      }
   }

   public final void transfer$superbwarfare(@NotNull ProjectileVisualContinuationMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      ClientLevel var10000 = this.attach();
      if (var10000 != null) {
         ClientLevel level = var10000;
         Entity var9 = level.getEntity(message.getNativeId());
         if (var9 != null) {
            Entity nativeVal = var9;
            if (Intrinsics.areEqual(nativeVal.getUUID(), message.getId())
               && !nativeVal.isRemoved()
               && !ClientProjectileTerrainImpacts.INSTANCE.hasTerminal$superbwarfare(nativeVal)
               && (
                  (nativeVal instanceof SmoothedBallisticProjectile ? (SmoothedBallisticProjectile)nativeVal : null) != null
                     ? !(nativeVal instanceof SmoothedBallisticProjectile ? (SmoothedBallisticProjectile)nativeVal : null).clientImpactConfirmed()
                     : true
               )) {
               ProjectileEntity bullet = nativeVal instanceof ProjectileEntity ? (ProjectileEntity)nativeVal : null;
               SmallCannonShellEntity shell = nativeVal instanceof SmallCannonShellEntity ? (SmallCannonShellEntity)nativeVal : null;
               if (bullet != null || shell != null) {
                  ResolvedProjectileProfile profile = ProjectileProfiles.resolve(nativeVal);
                  float[] rgb = bullet != null ? bullet.tracerRgb() : null;
                  ProjectileVisualStyle style = new ProjectileVisualStyle(
                     shell != null,
                     rgb != null ? rgb[0] : 1.0F,
                     rgb != null ? rgb[1] : 0.87058824F,
                     rgb != null ? rgb[2] : 0.15294118F,
                     profile != null ? profile.getRenderScale() : 1.0F,
                     ProjectileTrailProviders.suppressesNativeLaunchFx(nativeVal)
                  );
                  UUID var10001 = nativeVal.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
                  long var10004 = ProjectileProfiles.shotSequence(nativeVal);
                  int var10005 = AircraftRoundConsolidation.weight(nativeVal);
                  int var10006 = nativeVal.tickCount;
                  Vec3 var10007 = new Vec3(nativeVal.xo, nativeVal.yo, nativeVal.zo);
                  Vec3 var10008 = nativeVal.position();
                  Intrinsics.checkNotNullExpressionValue(var10008, "position(...)");
                  Vec3 var10009 = nativeVal.getDeltaMovement();
                  Intrinsics.checkNotNullExpressionValue(var10009, "getDeltaMovement(...)");
                  float var10011;
                  if (bullet != null) {
                     var10011 = bullet.gravityPerTick();
                  } else {
                     Intrinsics.checkNotNull(shell);
                     var10011 = shell.getGravityValue();
                  }

                  this.begin(
                     var10001,
                     nativeVal,
                     profile,
                     var10004,
                     var10005,
                     var10006,
                     var10007,
                     var10008,
                     var10009,
                     style,
                     var10011,
                     message.getFlight() == 1 ? 12000 : RangesKt.coerceAtLeast((message.getFlight() >>> 1) - nativeVal.tickCount, 1),
                     message.getFlight() != 1 && (message.getFlight() & 1) != 0,
                     bullet != null ? bullet.clipsClientVisualTerrain() : true
                  );
               }
            }
         }
      }
   }

   public final void launch$superbwarfare(@NotNull ProjectileVisualLaunchMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      if (this.attach() != null) {
         ResolvedProjectileProfile var10000;
         if (message.getProfileHandle() == 0) {
            var10000 = null;
         } else {
            var10000 = ProjectileProfileTable.received(message.getProfileHandle());
            if (var10000 == null) {
               int $i$a$_requireNotNull_ClientProjectileVisuals$launch$profile$1 = 0;
               String var5 = "Missing projectile visual profile handle " + message.getProfileHandle() + " for " + message.getId();
               throw new IllegalArgumentException(var5.toString());
            }
         }

         ResolvedProjectileProfile profile = var10000;
         ProjectileVisualStyle style = new ProjectileVisualStyle(
            message.getFast(),
            message.getRed(),
            message.getGreen(),
            message.getBlue(),
            profile != null ? profile.getRenderScale() : 1.0F,
            profile != null && profile.getTrailMode() != ProjectileTrailMode.DEFAULT
         );
         this.begin(
            message.getId(),
            null,
            profile,
            message.getShotSequence(),
            1,
            0,
            message.getPosition(),
            message.getPosition(),
            message.getVelocity(),
            style,
            message.getGravity(),
            message.getFlight() >>> 1,
            (message.getFlight() & 1) != 0,
            message.getClipsTerrain()
         );
      }
   }

   private final void begin(
      UUID id,
      Entity var2,
      ResolvedProjectileProfile profile,
      long sequence,
      int weight,
      int age,
      Vec3 previous,
      Vec3 position,
      Vec3 velocity,
      ProjectileVisualStyle style,
      double gravity,
      int lifetime,
      boolean mayExtend,
      boolean terrain
   ) {
      if (!flights.contains(id)) {
         if (renderer != null) {
            ProjectileVisualRenderer output = renderer;
            boolean saturated = !flights.room(nativeVal != null);
            ProjectileVisualSeed var10000;
            if (saturated && nativeVal == null) {
               var10000 = null;
            } else {
               var10000 = output.begin(id, nativeVal, profile, sequence, weight, age, previous, position, velocity, style);
               if (var10000 == null) {
                  return;
               }
            }

            ProjectileVisualSeed seed = var10000;
            if (saturated
               && (
                  seed == null
                     || !(output instanceof ProjectileVisualBudget)
                     || !flights.reserveTransfer((Function1<? super UUID, Boolean>)(new Function1<UUID, Boolean>(output) {
                        public final Boolean invoke(UUID p0) {
                           Intrinsics.checkNotNullParameter(p0, "p0");
                           return ((ProjectileVisualBudget)this.receiver).canYield(p0);
                        }

                        // $VF: synthetic method
                        // $VF: bridge method
                        public Object invoke(Object p1) {
                           return this.invoke((UUID)p1);
                        }
                     }), (Function1<? super UUID, Unit>)(new Function1<UUID, Unit>(this) {
                        public final void invoke(UUID p0) {
                           Intrinsics.checkNotNullParameter(p0, "p0");
                           ((ClientProjectileVisuals)this.receiver).end(p0);
                        }

                        // $VF: synthetic method
                        // $VF: bridge method
                        public Object invoke(Object p1) {
                           this.invoke((UUID)p1);
                           return Unit.INSTANCE;
                        }
                     }))
               )) {
               if (seed != null) {
                  output.end(id);
               }

               ClientLevel var24 = world;
               Intrinsics.checkNotNull(world);
               long now = var24.getGameTime();
               if (warnedAt == Long.MIN_VALUE || now - warnedAt >= 200L) {
                  Mod.LOGGER.warn("Projectile visual capacity reached at tick {} for {}", now, id);
                  warnedAt = now;
               }
            } else {
               ProjectileVisualFlights var23 = flights;
               ProjectileVisualFlights.Flight var10001;
               if (seed == null) {
                  String now = "Required value was null.";
                  throw new IllegalStateException(now.toString());
               } else {
                  var10001 = new ProjectileVisualFlights.Flight(id, seed, style.getFast(), gravity, lifetime, terrain, nativeVal != null, mayExtend);
                  var23.add(var10001);
               }
            }
         }
      }
   }

   private final void end(UUID id) {
      ClientProjectileTerrainImpacts.INSTANCE.visualEnded$superbwarfare(id);
      if (renderer != null) {
         renderer.end(id);
      }
   }

   public final boolean terrainContact$superbwarfare(@NotNull UUID id, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(point, "point");
      return flights.contact(id, point);
   }

   @SubscribeEvent
   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && !Minecraft.getInstance().isPaused()) {
         if (world != null) {
            ClientLevel level = world;
            if (level != Minecraft.getInstance().level) {
               this.reset();
            } else if (renderer != null) {
               ProjectileVisualRenderer output = renderer;
               flights.tick(
                  level.getMinBuildHeight(),
                  ClientProjectileVisuals::tick$lambda$1,
                  ClientProjectileVisuals::tick$lambda$2,
                  (Function4<? super UUID, ? super Vec3, ? super Vec3, ? super Vec3, Unit>)(new Function4<UUID, Vec3, Vec3, Vec3, Unit>(output) {
                     public final void invoke(UUID p0, Vec3 p1, Vec3 p2, Vec3 p3) {
                        Intrinsics.checkNotNullParameter(p0, "p0");
                        Intrinsics.checkNotNullParameter(p1, "p1");
                        Intrinsics.checkNotNullParameter(p2, "p2");
                        Intrinsics.checkNotNullParameter(p3, "p3");
                        ((ProjectileVisualRenderer)this.receiver).advance(p0, p1, p2, p3);
                     }

                     // $VF: synthetic method
                     // $VF: bridge method
                     public Object invoke(Object p1, Object p2, Object p3, Object p4) {
                        this.invoke((UUID)p1, (Vec3)p2, (Vec3)p3, (Vec3)p4);
                        return Unit.INSTANCE;
                     }
                  }),
                  (Function1<? super UUID, Unit>)(new Function1<UUID, Unit>(this) {
                     public final void invoke(UUID p0) {
                        Intrinsics.checkNotNullParameter(p0, "p0");
                        ((ClientProjectileVisuals)this.receiver).end(p0);
                     }

                     // $VF: synthetic method
                     // $VF: bridge method
                     public Object invoke(Object p1) {
                        this.invoke((UUID)p1);
                        return Unit.INSTANCE;
                     }
                  })
               );
            }
         }
      }
   }

   @SubscribeEvent
   public final void unloaded(@NotNull Unload event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getLevel() == world) {
         this.reset();
      }
   }

   @SubscribeEvent
   public final void logout(@NotNull LoggingOut event) {
      Intrinsics.checkNotNullParameter(event, "event");
      this.reset();
   }

   private static final boolean tick$lambda$1(ClientLevel $level, Vec3 from, Vec3 to) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      return ClientProjectileTerrainImpacts.INSTANCE.crossesGap$superbwarfare($level, from, to);
   }

   private static final Unit tick$lambda$2(ClientLevel $level, UUID id, Vec3 from, Vec3 to, int ticks, boolean fast) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      ClientProjectileTerrainImpacts.INSTANCE.visualStep$superbwarfare($level, id, from, to, ticks, fast);
      return Unit.INSTANCE;
   }
}
