package com.atsuishio.superbwarfare.api.weapon;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.PacketLimitProfiles;
import com.atsuishio.superbwarfare.network.message.receive.FlightRoundStateMessage;
import com.atsuishio.superbwarfare.serialization.ByteBufDecoder;
import com.atsuishio.superbwarfare.serialization.ByteBufEncoder;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.SerializationStrategy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.PacketDistributor.PacketTarget;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class FlightRoundVisuals {
   @NotNull
   public static final FlightRoundVisuals INSTANCE = new FlightRoundVisuals();
   @NotNull
   private static final WeakHashMap<Entity, FlightRoundVisuals.Active> active = new WeakHashMap<>();
   @Nullable
   private static Consumer<FlightRoundStateMessage> receiver;
   @Nullable
   private static FlightRoundSampleProvider sampleProvider;
   @Nullable
   private static Predicate<UUID> replayOwner;
   @Nullable
   private static FlightRoundSampleProvider previousSampleProvider;
   @Nullable
   private static Consumer<FlightRoundSpawn> spawnReceiver;
   @NotNull
   private static final LinkedHashSet<UUID> awaitingClient = new LinkedHashSet<>();
   @NotNull
   private static final LinkedHashSet<UUID> nativeClient = new LinkedHashSet<>();
   @Nullable
   private static FlightRoundAgeSampleProvider ageSampleProvider;

   private FlightRoundVisuals() {
   }

   @SubscribeEvent
   public final void stopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      active.clear();
   }

   @JvmStatic
   public static final void setAgeSampleProvider(@NotNull FlightRoundAgeSampleProvider provider) {
      Intrinsics.checkNotNullParameter(provider, "provider");
      ageSampleProvider = provider;
   }

   @JvmStatic
   @NotNull
   public static final FlightRoundClientSample clientAgeSample(@NotNull UUID id, float partial, double age) {
      Intrinsics.checkNotNullParameter(id, "id");
      if (!Double.isInfinite(age) && !Double.isNaN(age) && !(age < 0.0) && !(age > 12000.0)) {
         if (ageSampleProvider != null) {
            FlightRoundClientSample var10000 = ageSampleProvider.sample(id, partial, age);
            if (var10000 != null) {
               return var10000;
            }
         }

         return FlightRoundClientSample.UNOWNED;
      } else {
         return FlightRoundClientSample.WAITING;
      }
   }

   @JvmStatic
   public static final boolean usesNativeClientPresentation(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return nativeClient.contains(id);
   }

   @JvmStatic
   public static final void useNativeClientPresentation(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      awaitingClient.remove(id);
      nativeClient.add(id);

      while (nativeClient.size() > 4096) {
         Iterator var10000 = nativeClient.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         Iterator it = var10000;
         it.next();
         it.remove();
      }
   }

   @JvmStatic
   public static final void setSpawnReceiver(@NotNull Consumer<FlightRoundSpawn> receiver) {
      Intrinsics.checkNotNullParameter(receiver, "receiver");
      spawnReceiver = receiver;
   }

   @JvmStatic
   public static final void clearClientMarkers() {
      awaitingClient.clear();
      nativeClient.clear();
   }

   @JvmStatic
   public static final void writeSpawn(@NotNull Entity round, @NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      FlightRoundVisuals.Active state = active.get(round);
      buffer.writeBoolean(state != null);
      if (state != null) {
         new ByteBufEncoder(buffer, PacketLimitProfiles.FIRED_VISUAL)
            .encodeSerializableValue(
               (SerializationStrategy)FlightRoundSpawn.Companion.serializer(),
               new FlightRoundSpawn(state.getSource().getId(), state.getFrame(), state.getLaunch(), CollectionsKt.toList(state.getStates()))
            );
      }
   }

   @JvmStatic
   public static final void readSpawn(@NotNull Entity round, @NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      if (buffer.readBoolean()) {
         FlightRoundSpawn spawn = (FlightRoundSpawn)new ByteBufDecoder(buffer, PacketLimitProfiles.FIRED_VISUAL, 0, 4, null)
            .decodeSerializableValue((DeserializationStrategy)FlightRoundSpawn.Companion.serializer());
         if (!Intrinsics.areEqual(spawn.getLaunch().getProjectileId(), round.getUUID())) {
            int $i$a$_require_FlightRoundVisuals$readSpawn$1 = 0;
            String var5 = "Stamped projectile spawn identity mismatch";
            throw new IllegalArgumentException(var5.toString());
         } else {
            if (spawnReceiver != null) {
               spawnReceiver.accept(spawn);
            }

            if (!nativeClient.contains(round.getUUID())) {
               awaitingClient.add(round.getUUID());
            }

            while (awaitingClient.size() > 4096) {
               Iterator var10000 = awaitingClient.iterator();
               Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
               Iterator it = var10000;
               it.next();
               it.remove();
            }
         }
      }
   }

   @JvmStatic
   public static final void setPreviousSampleProvider(@NotNull FlightRoundSampleProvider provider) {
      Intrinsics.checkNotNullParameter(provider, "provider");
      previousSampleProvider = provider;
   }

   @JvmStatic
   @NotNull
   public static final FlightRoundClientSample clientPreviousSample(@NotNull UUID projectileId, float partialTicks) {
      Intrinsics.checkNotNullParameter(projectileId, "projectileId");
      FlightRoundClientSample current = clientSample(projectileId, partialTicks);
      if (current.getStatus() != FlightRoundSampleStatus.ACTIVE) {
         return current;
      } else {
         if (previousSampleProvider != null) {
            FlightRoundClientSample var10000 = previousSampleProvider.sample(projectileId, partialTicks);
            if (var10000 != null) {
               return var10000;
            }
         }

         return FlightRoundClientSample.WAITING;
      }
   }

   @JvmStatic
   public static final void setSampleProvider(@NotNull FlightRoundSampleProvider provider) {
      Intrinsics.checkNotNullParameter(provider, "provider");
      sampleProvider = provider;
   }

   @JvmStatic
   public static final void setReplayOwner(@NotNull Predicate<UUID> provider) {
      Intrinsics.checkNotNullParameter(provider, "provider");
      replayOwner = provider;
   }

   @JvmStatic
   public static final boolean ownsClientPresentation(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return !nativeClient.contains(id) && (awaitingClient.contains(id) || (replayOwner != null ? replayOwner.test(id) : false));
   }

   @JvmStatic
   @NotNull
   public static final FlightRoundClientSample clientSample(@NotNull UUID projectileId, float partialTicks) {
      Intrinsics.checkNotNullParameter(projectileId, "projectileId");
      if (nativeClient.contains(projectileId)) {
         return FlightRoundClientSample.UNOWNED;
      } else {
         FlightRoundClientSample var10000;
         label31: {
            if (sampleProvider != null) {
               var10000 = sampleProvider.sample(projectileId, partialTicks);
               if (var10000 != null) {
                  break label31;
               }
            }

            var10000 = FlightRoundClientSample.UNOWNED;
         }

         FlightRoundClientSample sample = var10000;
         if (sample.getStatus() == FlightRoundSampleStatus.ACTIVE || sample.getStatus() == FlightRoundSampleStatus.ENDED) {
            awaitingClient.remove(projectileId);
         }

         return sample.getStatus() == FlightRoundSampleStatus.UNOWNED && awaitingClient.contains(projectileId) ? FlightRoundClientSample.WAITING : sample;
      }
   }

   @JvmStatic
   public static final void setReceiver(@NotNull Consumer<FlightRoundStateMessage> value) {
      Intrinsics.checkNotNullParameter(value, "value");
      receiver = value;
   }

   @JvmStatic
   public static final void receive(@NotNull FlightRoundStateMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      if (receiver != null) {
         receiver.accept(message);
      }
   }

   @JvmStatic
   public static final void prepare(@NotNull Entity round, @NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      Entity var10000 = parameters.ammoSupplier;
      if (parameters.ammoSupplier == null) {
         var10000 = parameters.shooter != null ? parameters.shooter.getRootVehicle() : null;
      }

      Entity profile = var10000;
      VehicleEntity var47 = profile instanceof VehicleEntity ? (VehicleEntity)profile : null;
      if ((profile instanceof VehicleEntity ? (VehicleEntity)profile : null) != null) {
         VehicleEntity source = var47;
         if (source.usesStampedFlightPresentation() && source.level() instanceof ServerLevel && active.size() < 4096) {
            if (round instanceof ProjectileEntity
               || round instanceof SmallCannonShellEntity
               || round instanceof SmallRocketEntity
               || round instanceof MediumRocketEntity) {
               FiredVisualFrameReference var48 = FiredVisualFrameReference.Companion.from(parameters.frameReference);
               if (var48 != null) {
                  FiredVisualFrameReference frame = var48;
                  ResolvedProjectileProfile var49 = ProjectileProfiles.resolve(round);
                  if (var49 != null) {
                     ResolvedProjectileProfile profilex = var49;
                     FastThrowableProjectile fast = round instanceof FastThrowableProjectile ? (FastThrowableProjectile)round : null;
                     ProjectileEntity var50 = round instanceof ProjectileEntity ? (ProjectileEntity)round : null;
                     double var51;
                     if ((round instanceof ProjectileEntity ? (ProjectileEntity)round : null) != null) {
                        var51 = var50.gravityPerTick();
                     } else {
                        Intrinsics.checkNotNull(fast);
                        var51 = fast.getGravityValue();
                     }

                     double gravity = var51;
                     ProjectileEntity var52 = round instanceof ProjectileEntity ? (ProjectileEntity)round : null;
                     int var53;
                     if ((round instanceof ProjectileEntity ? (ProjectileEntity)round : null) != null) {
                        var53 = var52.presentationLifetime();
                     } else {
                        Intrinsics.checkNotNull(fast);
                        var53 = RangesKt.coerceIn(fast.getLifeValue() + 1, 1, 12000);
                     }

                     int life = var53;
                     long tick = source.level().getGameTime();
                     UUID var54 = round.getUUID();
                     Intrinsics.checkNotNullExpressionValue(var54, "getUUID(...)");
                     UUID var10001 = source.getUUID();
                     Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
                     long var10003 = tick + 1L;
                     Vec3 var10004 = round.position();
                     Intrinsics.checkNotNullExpressionValue(var10004, "position(...)");
                     Vec3 var10005 = round.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var10005, "getDeltaMovement(...)");
                     boolean var10007 = fast != null;
                     CompoundTag var12 = ProjectileProfiles.presentationSnapshot(profilex);
                     ResourceLocation var27 = profilex.getId();
                     boolean var25 = var10007;
                     Vec3 var22 = var10005;
                     Vec3 var21 = var10004;
                     long var19 = var10003;
                     UUID var16 = var10001;
                     UUID var15 = var54;
                     int $i$a$_also_FlightRoundVisuals$prepare$launch$1 = 0;
                     ProjectileTerrainPayload.Companion.from(round).stampReplay$superbwarfare(var12);
                     Unit var28 = Unit.INSTANCE;
                     Tag var10010 = (Tag)var12;
                     int var29 = AircraftRoundConsolidation.weight(round);
                     long var30 = ProjectileProfiles.shotSequence(round);
                     Tag var32 = var10010;
                     FlightRoundLaunch launch = new FlightRoundLaunch(var15, var16, tick, var19, var21, var22, gravity, var25, life, var27, var32, var30, var29);
                     active.put(
                        round,
                        new FlightRoundVisuals.Active(
                           source, launch, frame, null, launch.getPosition(), launch.getVelocity(), tick, false, 0L, 0.0, null, 1928, null
                        )
                     );
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final boolean isEnrolled(@NotNull Entity round) {
      Intrinsics.checkNotNullParameter(round, "round");
      return active.containsKey(round);
   }

   @JvmStatic
   public static final void abort(@NotNull Entity round) {
      Intrinsics.checkNotNullParameter(round, "round");
      active.remove(round);
   }

   @NotNull
   public final List<FlightRoundLaunch> capture(@Nullable VehicleEntity source, @NotNull List<UUID> ids) {
      Intrinsics.checkNotNullParameter(ids, "ids");
      Level $i$f$mapNotNull = source != null ? source.level() : null;
      ServerLevel var10000 = $i$f$mapNotNull instanceof ServerLevel ? (ServerLevel)$i$f$mapNotNull : null;
      if (($i$f$mapNotNull instanceof ServerLevel ? (ServerLevel)$i$f$mapNotNull : null) == null) {
         return CollectionsKt.emptyList();
      } else {
         ServerLevel level = var10000;
         if (source.usesStampedFlightPresentation() && ids.size() <= 64) {
            Iterable $this$mapNotNull$iv = ids;
            int $i$f$mapNotNullx = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            int $i$f$forEach = 0;

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               UUID id = (UUID)element$iv$iv$iv;
               int $i$a$_mapNotNull_FlightRoundVisuals$capture$1 = 0;
               Entity var22 = level.getEntity(id);
               FlightRoundLaunch var24;
               if (var22 != null) {
                  Entity it = var22;
                  int $i$a$_let_FlightRoundVisuals$capture$1$1 = 0;
                  FlightRoundVisuals.Active var23 = active.get(it);
                  var24 = var23 != null ? var23.getLaunch() : null;
               } else {
                  var24 = null;
               }

               if (var24 != null) {
                  Object it$iv$iv = var24;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            return (List<FlightRoundLaunch>)destination$iv$iv;
         } else {
            return CollectionsKt.emptyList();
         }
      }
   }

   @JvmStatic
   public static final void pause(@NotNull Entity round, boolean held) {
      Intrinsics.checkNotNullParameter(round, "round");
      FlightRoundVisuals.Active var10000 = active.get(round);
      if (var10000 != null) {
         FlightRoundVisuals.Active state = var10000;
         if (state.getHeld() != held) {
            state.setHeld(held);
            FlightRoundVisuals var3 = INSTANCE;
            UUID var10004 = round.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
            UUID var10005 = state.getSource().getUUID();
            Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
            double var10006 = RangesKt.coerceAtLeast(round.level().getGameTime() - 1.0, state.getLaunch().getLaunchServerTick());
            Vec3 var10007 = round.position();
            Intrinsics.checkNotNullExpressionValue(var10007, "position(...)");
            Vec3 var10008 = round.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10008, "getDeltaMovement(...)");
            var3.send(state, new FlightRoundStateMessage(var10004, var10005, var10006, var10007, var10008, false, round.tickCount, held, false, 256, null));
         }
      }
   }

   @JvmStatic
   public static final void beginStep(@NotNull Entity round) {
      Intrinsics.checkNotNullParameter(round, "round");
      FlightRoundVisuals.Active var10000 = active.get(round);
      if (var10000 != null) {
         FlightRoundVisuals.Active state;
         Vec3 position;
         Vec3 velocity;
         double time;
         double age;
         label17: {
            state = var10000;
            position = round.position();
            velocity = round.getDeltaMovement();
            long now = round.level().getGameTime();
            time = state.getLastStepWorldEnd() == now ? now : now - 1.0;
            age = RangesKt.coerceAtLeast(round.tickCount - 1, 0);
            if (!state.getHeld()) {
               FlightRoundStepBoundary var10 = state.getBoundary();
               Intrinsics.checkNotNull(position);
               Intrinsics.checkNotNull(velocity);
               if (!var10.changedBeforeStep(position, velocity)) {
                  break label17;
               }
            }

            FlightRoundVisuals var11 = INSTANCE;
            UUID var10004 = round.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
            UUID var10005 = state.getSource().getUUID();
            Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
            Intrinsics.checkNotNull(position);
            Intrinsics.checkNotNull(velocity);
            var11.send(state, new FlightRoundStateMessage(var10004, var10005, time, position, velocity, false, age, false, false, 256, null));
         }

         state.setHeld(false);
         state.setStepStart(position);
         state.setStepVelocity(velocity);
         state.setStepTime(time);
         state.setStepAge(age);
      }
   }

   @JvmStatic
   public static final void endStep(@NotNull Entity round) {
      Intrinsics.checkNotNullParameter(round, "round");
      FlightRoundVisuals.Active var10000 = active.get(round);
      if (var10000 != null) {
         FlightRoundVisuals.Active state = var10000;
         if (!round.isRemoved()) {
            Vec3 expectedPosition = state.getStepStart().add(state.getStepVelocity());
            Vec3 expectedVelocity = state.getLaunch().getFastThrowable()
               ? NominalProjectileMotion.afterFastThrowableAirStep(state.getStepVelocity(), state.getLaunch().getGravity())
               : NominalProjectileMotion.afterStep(state.getStepVelocity(), state.getLaunch().getGravity());
            if (expectedPosition.distanceToSqr(round.position()) > 1.0E-12
               || expectedVelocity.distanceToSqr(round.getDeltaMovement()) > 1.0E-12
               || round.tickCount % 12 == 0
               || state.getStepTime() == round.level().getGameTime()) {
               FlightRoundVisuals var4 = INSTANCE;
               UUID var10004 = round.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
               UUID var10005 = state.getSource().getUUID();
               Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
               double var10006 = round.level().getGameTime();
               Vec3 var10007 = round.position();
               Intrinsics.checkNotNullExpressionValue(var10007, "position(...)");
               Vec3 var10008 = round.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10008, "getDeltaMovement(...)");
               var4.send(state, new FlightRoundStateMessage(var10004, var10005, var10006, var10007, var10008, false, round.tickCount, false, false, 384, null));
            }

            FlightRoundStepBoundary var5 = state.getBoundary();
            Vec3 var10001 = round.position();
            Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
            Vec3 var10002 = round.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
            var5.complete(var10001, var10002);
            state.setLastStepWorldEnd(round.level().getGameTime());
         }
      }
   }

   @JvmStatic
   public static final void end(@NotNull Entity round, @Nullable Vec3 impact) {
      Intrinsics.checkNotNullParameter(round, "round");
      FlightRoundVisuals.Active var10000 = active.remove(round);
      if (var10000 != null) {
         FlightRoundVisuals.Active state = var10000;
         Vec3 var10 = impact;
         if (impact == null) {
            var10 = round.position();
         }

         Vec3 position = var10;
         double length = state.getStepVelocity().lengthSqr();
         double fraction = impact != null && length > 1.0E-12
            ? RangesKt.coerceIn(impact.subtract(state.getStepStart()).dot(state.getStepVelocity()) / length, 0.0, 1.0)
            : 1.0;
         double time = impact != null && state.getStepTime() < round.level().getGameTime() ? state.getStepTime() + fraction : round.level().getGameTime();
         FlightRoundVisuals var11 = INSTANCE;
         UUID var10004 = round.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
         UUID var10005 = state.getSource().getUUID();
         Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
         double var10006 = RangesKt.coerceAtLeast(time, state.getLaunch().getLaunchServerTick());
         Intrinsics.checkNotNull(position);
         var11.send(
            state,
            new FlightRoundStateMessage(
               var10004,
               var10005,
               var10006,
               position,
               state.getStepVelocity(),
               true,
               impact != null ? state.getStepAge() + fraction : round.tickCount,
               false,
               impact != null,
               128,
               null
            )
         );
      }
   }

   private final void send(FlightRoundVisuals.Active state, FlightRoundStateMessage message) {
      state.getStates().add(message);

      while (state.getStates().size() > 64) {
         state.getStates().remove(0);
      }

      PacketTarget var10000 = PacketDistributor.TRACKING_ENTITY_AND_SELF.with(FlightRoundVisuals::send$lambda$4);
      Intrinsics.checkNotNullExpressionValue(var10000, "with(...)");
      MinecraftUtil.sendPacketTo(var10000, message);
   }

   private static final Entity send$lambda$4(FlightRoundVisuals.Active $state) {
      Intrinsics.checkNotNullParameter($state, "$state");
      return $state.getSource();
   }

      private static final class Active {
      @NotNull
      private final VehicleEntity source;
      @NotNull
      private final FlightRoundLaunch launch;
      @NotNull
      private final FiredVisualFrameReference frame;
      @NotNull
      private final List<FlightRoundStateMessage> states;
      @NotNull
      private Vec3 stepStart;
      @NotNull
      private Vec3 stepVelocity;
      private double stepTime;
      private boolean held;
      private long lastStepWorldEnd;
      private double stepAge;
      @NotNull
      private final FlightRoundStepBoundary boundary;

      public Active(
         @NotNull VehicleEntity source,
         @NotNull FlightRoundLaunch launch,
         @NotNull FiredVisualFrameReference frame,
         @NotNull List<FlightRoundStateMessage> states,
         @NotNull Vec3 stepStart,
         @NotNull Vec3 stepVelocity,
         double stepTime,
         boolean held,
         long lastStepWorldEnd,
         double stepAge,
         @NotNull FlightRoundStepBoundary boundary
      ) {
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(launch, "launch");
         Intrinsics.checkNotNullParameter(frame, "frame");
         Intrinsics.checkNotNullParameter(states, "states");
         Intrinsics.checkNotNullParameter(stepStart, "stepStart");
         Intrinsics.checkNotNullParameter(stepVelocity, "stepVelocity");
         Intrinsics.checkNotNullParameter(boundary, "boundary");
         super();
         this.source = source;
         this.launch = launch;
         this.frame = frame;
         this.states = states;
         this.stepStart = stepStart;
         this.stepVelocity = stepVelocity;
         this.stepTime = stepTime;
         this.held = held;
         this.lastStepWorldEnd = lastStepWorldEnd;
         this.stepAge = stepAge;
         this.boundary = boundary;
      }

      // $VF: synthetic method
      public Active(
         VehicleEntity var1,
         FlightRoundLaunch var2,
         FiredVisualFrameReference var3,
         List var4,
         Vec3 var5,
         Vec3 var6,
         double var7,
         boolean var9,
         long var10,
         double var12,
         FlightRoundStepBoundary var14,
         int var15,
         DefaultConstructorMarker var16
      ) {
         if ((var15 & 8) != 0) {
            var4 = new ArrayList();
         }

         if ((var15 & 128) != 0) {
            var9 = false;
         }

         if ((var15 & 256) != 0) {
            var10 = Long.MIN_VALUE;
         }

         if ((var15 & 512) != 0) {
            var12 = 0.0;
         }

         if ((var15 & 1024) != 0) {
            var14 = new FlightRoundStepBoundary(var2.getPosition(), var2.getVelocity());
         }

         this(var1, var2, var3, var4, var5, var6, var7, var9, var10, var12, var14);
      }

      @NotNull
      public final VehicleEntity getSource() {
         return this.source;
      }

      @NotNull
      public final FlightRoundLaunch getLaunch() {
         return this.launch;
      }

      @NotNull
      public final FiredVisualFrameReference getFrame() {
         return this.frame;
      }

      @NotNull
      public final List<FlightRoundStateMessage> getStates() {
         return this.states;
      }

      @NotNull
      public final Vec3 getStepStart() {
         return this.stepStart;
      }

      public final void setStepStart(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.stepStart = <set-?>;
      }

      @NotNull
      public final Vec3 getStepVelocity() {
         return this.stepVelocity;
      }

      public final void setStepVelocity(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.stepVelocity = <set-?>;
      }

      public final double getStepTime() {
         return this.stepTime;
      }

      public final void setStepTime(double var1) {
         this.stepTime = <set-?>;
      }

      public final boolean getHeld() {
         return this.held;
      }

      public final void setHeld(boolean var1) {
         this.held = <set-?>;
      }

      public final long getLastStepWorldEnd() {
         return this.lastStepWorldEnd;
      }

      public final void setLastStepWorldEnd(long var1) {
         this.lastStepWorldEnd = <set-?>;
      }

      public final double getStepAge() {
         return this.stepAge;
      }

      public final void setStepAge(double var1) {
         this.stepAge = <set-?>;
      }

      @NotNull
      public final FlightRoundStepBoundary getBoundary() {
         return this.boundary;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.source;
      }

      @NotNull
      public final FlightRoundLaunch component2() {
         return this.launch;
      }

      @NotNull
      public final FiredVisualFrameReference component3() {
         return this.frame;
      }

      @NotNull
      public final List<FlightRoundStateMessage> component4() {
         return this.states;
      }

      @NotNull
      public final Vec3 component5() {
         return this.stepStart;
      }

      @NotNull
      public final Vec3 component6() {
         return this.stepVelocity;
      }

      public final double component7() {
         return this.stepTime;
      }

      public final boolean component8() {
         return this.held;
      }

      public final long component9() {
         return this.lastStepWorldEnd;
      }

      public final double component10() {
         return this.stepAge;
      }

      @NotNull
      public final FlightRoundStepBoundary component11() {
         return this.boundary;
      }

      @NotNull
      public final FlightRoundVisuals.Active copy(
         @NotNull VehicleEntity source,
         @NotNull FlightRoundLaunch launch,
         @NotNull FiredVisualFrameReference frame,
         @NotNull List<FlightRoundStateMessage> states,
         @NotNull Vec3 stepStart,
         @NotNull Vec3 stepVelocity,
         double stepTime,
         boolean held,
         long lastStepWorldEnd,
         double stepAge,
         @NotNull FlightRoundStepBoundary boundary
      ) {
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(launch, "launch");
         Intrinsics.checkNotNullParameter(frame, "frame");
         Intrinsics.checkNotNullParameter(states, "states");
         Intrinsics.checkNotNullParameter(stepStart, "stepStart");
         Intrinsics.checkNotNullParameter(stepVelocity, "stepVelocity");
         Intrinsics.checkNotNullParameter(boundary, "boundary");
         return new FlightRoundVisuals.Active(source, launch, frame, states, stepStart, stepVelocity, stepTime, held, lastStepWorldEnd, stepAge, boundary);
      }

      // $VF: synthetic method
      public static FlightRoundVisuals.Active copy$default(
         FlightRoundVisuals.Active var0,
         VehicleEntity var1,
         FlightRoundLaunch var2,
         FiredVisualFrameReference var3,
         List var4,
         Vec3 var5,
         Vec3 var6,
         double var7,
         boolean var9,
         long var10,
         double var12,
         FlightRoundStepBoundary var14,
         int var15,
         Object var16
      ) {
         if ((var15 & 1) != 0) {
            var1 = var0.source;
         }

         if ((var15 & 2) != 0) {
            var2 = var0.launch;
         }

         if ((var15 & 4) != 0) {
            var3 = var0.frame;
         }

         if ((var15 & 8) != 0) {
            var4 = var0.states;
         }

         if ((var15 & 16) != 0) {
            var5 = var0.stepStart;
         }

         if ((var15 & 32) != 0) {
            var6 = var0.stepVelocity;
         }

         if ((var15 & 64) != 0) {
            var7 = var0.stepTime;
         }

         if ((var15 & 128) != 0) {
            var9 = var0.held;
         }

         if ((var15 & 256) != 0) {
            var10 = var0.lastStepWorldEnd;
         }

         if ((var15 & 512) != 0) {
            var12 = var0.stepAge;
         }

         if ((var15 & 1024) != 0) {
            var14 = var0.boundary;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9, var10, var12, var14);
      }

      @NotNull
      @Override
      public String toString() {
         return "Active(source="
            + this.source
            + ", launch="
            + this.launch
            + ", frame="
            + this.frame
            + ", states="
            + this.states
            + ", stepStart="
            + this.stepStart
            + ", stepVelocity="
            + this.stepVelocity
            + ", stepTime="
            + this.stepTime
            + ", held="
            + this.held
            + ", lastStepWorldEnd="
            + this.lastStepWorldEnd
            + ", stepAge="
            + this.stepAge
            + ", boundary="
            + this.boundary
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.source.hashCode();
         result = result * 31 + this.launch.hashCode();
         result = result * 31 + this.frame.hashCode();
         result = result * 31 + this.states.hashCode();
         result = result * 31 + this.stepStart.hashCode();
         result = result * 31 + this.stepVelocity.hashCode();
         result = result * 31 + Double.hashCode(this.stepTime);
         result = result * 31 + Boolean.hashCode(this.held);
         result = result * 31 + Long.hashCode(this.lastStepWorldEnd);
         result = result * 31 + Double.hashCode(this.stepAge);
         return result * 31 + this.boundary.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightRoundVisuals.Active var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.source, var2.source)) {
            return false;
         } else if (!Intrinsics.areEqual(this.launch, var2.launch)) {
            return false;
         } else if (!Intrinsics.areEqual(this.frame, var2.frame)) {
            return false;
         } else if (!Intrinsics.areEqual(this.states, var2.states)) {
            return false;
         } else if (!Intrinsics.areEqual(this.stepStart, var2.stepStart)) {
            return false;
         } else if (!Intrinsics.areEqual(this.stepVelocity, var2.stepVelocity)) {
            return false;
         } else if (Double.compare(this.stepTime, var2.stepTime) != 0) {
            return false;
         } else if (this.held != var2.held) {
            return false;
         } else if (this.lastStepWorldEnd != var2.lastStepWorldEnd) {
            return false;
         } else {
            return Double.compare(this.stepAge, var2.stepAge) != 0 ? false : Intrinsics.areEqual(this.boundary, var2.boundary);
         }
      }
   }
}
