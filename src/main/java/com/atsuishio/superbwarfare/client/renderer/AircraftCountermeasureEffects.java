package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.api.aircraft.KinematicCountermeasureState;
import com.atsuishio.superbwarfare.client.FarEffectsClient;
import com.atsuishio.superbwarfare.client.particle.AircraftCombatParticles;
import com.atsuishio.superbwarfare.client.particle.ChaffBurstParticle;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition;
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector3d;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftCountermeasureEffects {
   @NotNull
   public static final AircraftCountermeasureEffects INSTANCE = new AircraftCountermeasureEffects();
   @NotNull
   private static final LinkedHashMap<UUID, AircraftCountermeasureEffects.Seen> seen = new LinkedHashMap<>();
   @Nullable
   private static Object level;
   private static long budgetTick = Long.MIN_VALUE;
   private static int budget;
   private static final int TICK_BUDGET = 320;

   private AircraftCountermeasureEffects() {
   }

   private final boolean admit(int cost) {
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 == null) {
         return false;
      } else {
         ClientLevel current = var10000;
         if (level != current) {
            seen.clear();
            level = current;
            budgetTick = Long.MIN_VALUE;
         }

         if (budgetTick != current.getGameTime()) {
            budgetTick = current.getGameTime();
            budget = 320;
         }

         if (budget < cost) {
            return false;
         } else {
            budget -= cost;
            return true;
         }
      }
   }

   public final void flareTrail(@NotNull FlareDecoyEntity flare) {
      Intrinsics.checkNotNullParameter(flare, "flare");
      Minecraft mc = Minecraft.getInstance();
      Vec3 previous = new Vec3(flare.xo, flare.yo, flare.zo);
      Vec3 point = flare.position();
      if (!(previous.distanceToSqr(point) > 256.0)) {
         Vec3 camPos = mc.gameRenderer.getMainCamera().getPosition();
         double distSqr = point.distanceToSqr(camPos);
         float brightness = RangesKt.coerceIn((float)KinematicCountermeasureState.Companion.flareBrightness(flare.tickCount), 0.15F, 1.0F);
         int samples = distSqr < 25600.0 ? 4 : (distSqr < 302500.0 ? 2 : 1);
         if (this.admit(samples + 1)) {
            float flameDiameter = 0.85F + 0.55F * brightness;

            for (int smokeSize = 0; smokeSize < samples; smokeSize++) {
               int $i$a$_repeat_AircraftCountermeasureEffects$flareTrail$1 = 0;
               double t = (double)smokeSize / samples;
               AircraftCombatParticles var10000 = AircraftCombatParticles.INSTANCE;
               Vec3 var10001 = previous.lerp(point, t);
               Intrinsics.checkNotNullExpressionValue(var10001, "lerp(...)");
               var10000.fire(var10001, flameDiameter, false);
            }

            float smokeSize = 1.25F + RangesKt.coerceAtMost(flare.tickCount, 40) / 40.0F * 0.9F;
            Vec3 smokeDrift = new Vec3(0.0, 0.008, 0.0);
            AircraftCombatParticles var17 = AircraftCombatParticles.INSTANCE;
            ParticleOptions var18 = new CustomCloudOption(0.95F, 0.94F, 0.9F, 52, smokeSize, 0.0F, false, false);
            Intrinsics.checkNotNull(point);
            AircraftCombatParticles.emit$default(var17, var18, point, smokeDrift, null, 8, null);
         }
      }
   }

   public final void observe(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Minecraft mc = Minecraft.getInstance();
      if (level != mc.level) {
         seen.clear();
         level = mc.level;
         budgetTick = Long.MIN_VALUE;
      }

      if (vehicle.level() == mc.level && !vehicle.isWreck()) {
         if (vehicle.isChaffEmitting()) {
            if (mc.level != null) {
               long now = mc.level.getGameTime();
               AircraftCountermeasureEffects.Seen old = seen.get(vehicle.getUUID());
               if (old != null) {
                  old.setVehicle(vehicle);
                  old.setObserved(now);
               } else {
                  if (seen.size() >= 48) {
                     LinkedHashMap var10000 = seen;
                     Set var10001 = seen.keySet();
                     Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
                     var10000.remove(CollectionsKt.first(var10001));
                  }

                  seen.put(vehicle.getUUID(), new AircraftCountermeasureEffects.Seen(vehicle, now, 0, 0L, 12, null));
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level == null) {
            seen.clear();
            level = null;
         } else if (!mc.isPaused()) {
            ClientLevel var10000 = mc.level;
            Intrinsics.checkNotNull(mc.level);
            long now = var10000.getGameTime();
            if (level != mc.level) {
               seen.clear();
               level = mc.level;
               budgetTick = Long.MIN_VALUE;
            }

            seen.entrySet().removeIf(_a0 -> AircraftCountermeasureEffects.tick$lambda$1(now, (Entry)_a0));

            for (Object var11 : seen.values()) {
               Intrinsics.checkNotNullExpressionValue(var11, "next(...)");
               AircraftCountermeasureEffects.Seen value = (AircraftCountermeasureEffects.Seen)var11;
               VehicleEntity vehicle = value.getVehicle();
               int seq = vehicle.getChaffBurstSeq();
               boolean seqAdvanced = value.getLastChaffSeq() != seq;
               boolean legacySustain = vehicle.getCountermeasureCartridges() == null && now >= value.getNextSustainedBurst();
               if (seqAdvanced || legacySustain) {
                  value.setLastChaffSeq(seq);
                  value.setNextSustainedBurst(now + 8L);
                  Intrinsics.checkNotNull(mc);
                  this.spawnChaffBurst(mc, vehicle, RangesKt.coerceIn(vehicle.getChaffLevel(), 0, 12) / 12.0F);
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void onFarCountermeasures(@NotNull VehicleEntity vehicle, @Nullable String previous, @NotNull String current) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(current, "current");
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && !mc.isPaused()) {
         CharSequence var10000 = current;
         char[] prev = new char[]{','};
         List cur = StringsKt.split(var10000, prev, false, 0);
         if (cur.size() >= 5) {
            List var14;
            if (previous != null) {
               var10000 = previous;
               char[] curFlareSeq = new char[]{','};
               var14 = StringsKt.split(var10000, curFlareSeq, false, 0);
            } else {
               var14 = null;
            }

            List prevx = var14;
            Integer var15 = StringsKt.toIntOrNull((String)cur.get(0));
            if (var15 != null) {
               int var12 = var15;
               Integer var16 = StringsKt.toIntOrNull((String)cur.get(1));
               if (var16 != null) {
                  Integer var21 = null;
                  Object var19 = null;
                  int curChaffSeq;
                  float chaffStrength;
                  label54: {
                     curChaffSeq = var16;
                     Integer var17 = StringsKt.toIntOrNull((String)cur.get(4));
                     chaffStrength = RangesKt.coerceIn(var17 != null ? var17 : 4, 1, 12) / 12.0F;
                     if (prevx != null) {
                        String var18 = (String)CollectionsKt.getOrNull(prevx, 0);
                        if (var18 != null) {
                           var19 = StringsKt.toIntOrNull(var18);
                           break label54;
                        }
                     }

                     var19 = null;
                  }

                  Integer prevFlareSeq;
                  label49: {
                     prevFlareSeq = ((Integer)var19);
                     if (prevx != null) {
                        String var20 = (String)CollectionsKt.getOrNull(prevx, 1);
                        if (var20 != null) {
                           var21 = StringsKt.toIntOrNull(var20);
                           break label49;
                        }
                     }

                     var21 = null;
                  }

                  Integer prevChaffSeq = var21;
                  if (prevFlareSeq != null && var12 != prevFlareSeq) {
                     INSTANCE.spawnFarFlareBurst(vehicle);
                  }

                  if (prevChaffSeq != null && curChaffSeq != prevChaffSeq) {
                     AircraftCountermeasureEffects var22 = INSTANCE;
                     Intrinsics.checkNotNull(mc);
                     var22.spawnChaffBurst(mc, vehicle, chaffStrength);
                  }
               }
            }
         }
      }
   }

   private final void spawnFarFlareBurst(VehicleEntity vehicle) {
      AircraftCountermeasureDefinition var10000 = AircraftCountermeasures.Companion.definition(vehicle);
      if (var10000 != null) {
         AircraftCountermeasureDefinition definition = var10000;
         Matrix4d transform = vehicle.getVehicleTransform(1.0F);
         Vec3[] var5 = new Vec3[]{definition.getFlareLeftPos(), definition.getFlareRightPos()};
         Iterator var4 = CollectionsKt.listOf(var5).iterator();
         int var12 = 0;

         while (var4.hasNext()) {
            int index = var12++;
            Vec3 local = (Vec3)var4.next();
            if (!this.admit(4)) {
               break;
            }

            Vector3d point = transform.transformPosition(new Vector3d(local.x, local.y, local.z));
            Vec3 localDir = AircraftCountermeasures.Companion.ejectionLocalDirection(local, index);
            Vector3d worldDir = transform.transformDirection(new Vector3d(localDir.x, localDir.y, localDir.z)).normalize();
            Vec3 drift = vehicle.getDeltaMovement().scale(0.35).add(worldDir.x * 0.45, worldDir.y * 0.45 - 0.05, worldDir.z * 0.45);
            AircraftCombatParticles var13 = AircraftCombatParticles.INSTANCE;
            ParticleOptions var10001 = new CustomCloudOption(1.0F, 0.9F, 0.55F, 22, 3.2F, 0.0F, true, true);
            Vec3 var10002 = new Vec3(point.x, point.y, point.z);
            Intrinsics.checkNotNull(drift);
            AircraftCombatParticles.emit$default(var13, var10001, var10002, drift, null, 8, null);
            AircraftCombatParticles var14 = AircraftCombatParticles.INSTANCE;
            var10001 = new CustomCloudOption(0.95F, 0.94F, 0.9F, 44, 2.4F, 0.0F, false, false);
            var10002 = new Vec3(point.x - worldDir.x * 0.4, point.y - worldDir.y * 0.4, point.z - worldDir.z * 0.4);
            Vec3 var10003 = drift.scale(0.4);
            Intrinsics.checkNotNullExpressionValue(var10003, "scale(...)");
            AircraftCombatParticles.emit$default(var14, var10001, var10002, var10003, null, 8, null);
         }
      }
   }

   private final void spawnChaffBurst(Minecraft mc, VehicleEntity vehicle, float strength) {
      AircraftCountermeasureDefinition var10000 = AircraftCountermeasures.Companion.definition(vehicle);
      if (var10000 != null) {
         AircraftCountermeasureDefinition definition = var10000;
         Matrix4d transform = vehicle.getVehicleTransform(1.0F);
         Vec3[] var7 = new Vec3[]{definition.getFlareLeftPos(), definition.getFlareRightPos()};
         Iterator var6 = CollectionsKt.listOf(var7).iterator();
         int var24 = 0;

         while (var6.hasNext()) {
            int index = var24++;
            Vec3 local = (Vec3)var6.next();
            if (!this.admit(4)) {
               break;
            }

            Vector3d point = transform.transformPosition(new Vector3d(local.x, local.y, local.z));
            Vec3 localDir = AircraftCountermeasures.Companion.ejectionLocalDirection(local, index);
            Vector3d worldDir = transform.transformDirection(new Vector3d(localDir.x, localDir.y, localDir.z)).normalize();
            Vec3 eject = new Vec3(worldDir.x, worldDir.y, worldDir.z).scale(0.38);
            Vec3 drift = vehicle.getDeltaMovement().scale(0.22).add(eject);
            Particle var16 = mc.particleEngine
               .createParticle((ParticleOptions)ModParticleTypes.CHAFF_BURST.get(), point.x, point.y, point.z, drift.x, drift.y, drift.z);
            ChaffBurstParticle foil = var16 instanceof ChaffBurstParticle ? (ChaffBurstParticle)var16 : null;
            if (foil != null) {
               foil.setStrength(strength);
               FarEffectsClient.retainParticle$default(FarEffectsClient.INSTANCE, (Particle)foil, false, 2, null);
            }

            byte var25 = 3;

            for (int var17 = 0; var17 < var25; var17++) {
               int $i$a$_repeat_AircraftCountermeasureEffects$spawnChaffBurst$1 = 0;
               double spread = 0.65 + var17 * 0.55;
               Vec3 puffPos = new Vec3(point.x + worldDir.x * spread, point.y + worldDir.y * spread, point.z + worldDir.z * spread);
               Vec3 puffMotion = drift.scale(0.55 + var17 * 0.15);
               AircraftCombatParticles var26 = AircraftCombatParticles.INSTANCE;
               ParticleOptions var10001 = new CustomCloudOption(0.78F, 0.8F, 0.84F, 34 + var17 * 6, 2.1F + strength * 2.2F, 0.0F, false, false);
               Intrinsics.checkNotNull(puffMotion);
               AircraftCombatParticles.emit$default(var26, var10001, puffPos, puffMotion, null, 8, null);
            }
         }
      }
   }

   private static final boolean tick$lambda$1(long $now, Entry var2) {
      Intrinsics.checkNotNullParameter(var2, "<destruct>");
      Object var10000 = var2.getValue();
      Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
      AircraftCountermeasureEffects.Seen value = (AircraftCountermeasureEffects.Seen)var10000;
      return value.getVehicle().isRemoved() || value.getVehicle().isWreck() || !value.getVehicle().isChaffEmitting() || $now - value.getObserved() > 4L;
   }

   private static final boolean tick$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class Seen {
      @NotNull
      private VehicleEntity vehicle;
      private long observed;
      private int lastChaffSeq;
      private long nextSustainedBurst;

      public Seen(@NotNull VehicleEntity vehicle, long observed, int lastChaffSeq, long nextSustainedBurst) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         this.vehicle = vehicle;
         this.observed = observed;
         this.lastChaffSeq = lastChaffSeq;
         this.nextSustainedBurst = nextSustainedBurst;
      }

      // $VF: synthetic method
      public Seen(VehicleEntity var1, long var2, int var4, long var5, int var7, DefaultConstructorMarker var8) {
      this(var1, var2, ((var7 & 4) != 0 ? (-1) : var4), ((var7 & 8) != 0 ? (0L) : var5));
   }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      public final void setVehicle(@NotNull VehicleEntity var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.vehicle = var1;
      }

      public final long getObserved() {
         return this.observed;
      }

      public final void setObserved(long var1) {
         this.observed = var1;
      }

      public final int getLastChaffSeq() {
         return this.lastChaffSeq;
      }

      public final void setLastChaffSeq(int var1) {
         this.lastChaffSeq = var1;
      }

      public final long getNextSustainedBurst() {
         return this.nextSustainedBurst;
      }

      public final void setNextSustainedBurst(long var1) {
         this.nextSustainedBurst = var1;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      public final long component2() {
         return this.observed;
      }

      public final int component3() {
         return this.lastChaffSeq;
      }

      public final long component4() {
         return this.nextSustainedBurst;
      }

      @NotNull
      public final AircraftCountermeasureEffects.Seen copy(@NotNull VehicleEntity vehicle, long observed, int lastChaffSeq, long nextSustainedBurst) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return new AircraftCountermeasureEffects.Seen(vehicle, observed, lastChaffSeq, nextSustainedBurst);
      }

      // $VF: synthetic method
      public static AircraftCountermeasureEffects.Seen copy$default(
         AircraftCountermeasureEffects.Seen var0, VehicleEntity var1, long var2, int var4, long var5, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.observed;
         }

         if ((var7 & 4) != 0) {
            var4 = var0.lastChaffSeq;
         }

         if ((var7 & 8) != 0) {
            var5 = var0.nextSustainedBurst;
         }

         return var0.copy(var1, var2, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Seen(vehicle="
            + this.vehicle
            + ", observed="
            + this.observed
            + ", lastChaffSeq="
            + this.lastChaffSeq
            + ", nextSustainedBurst="
            + this.nextSustainedBurst
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         result = result * 31 + Long.hashCode(this.observed);
         result = result * 31 + Integer.hashCode(this.lastChaffSeq);
         return result * 31 + Long.hashCode(this.nextSustainedBurst);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftCountermeasureEffects.Seen var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (this.observed != var2.observed) {
            return false;
         } else {
            return this.lastChaffSeq != var2.lastChaffSeq ? false : this.nextSustainedBurst == var2.nextSustainedBurst;
         }
      }
   }
}
