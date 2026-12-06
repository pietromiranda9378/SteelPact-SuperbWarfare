package com.atsuishio.superbwarfare.compat;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.SonicParticleBurst;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SoundBarrierCompat {
   @NotNull
   public static final SoundBarrierCompat INSTANCE = new SoundBarrierCompat();
   private static boolean unavailable;
   @NotNull
   private static final ThreadLocal<SoundBarrierCompat.Capture> capture = new ThreadLocal<>();
   @NotNull
   private static final Lazy nativeTick$delegate = LazyKt.lazy(SoundBarrierCompat::nativeTick_delegate$lambda$0);

   private SoundBarrierCompat() {
   }

   public final void commonSetup() {
      if (ModList.get().isLoaded("supersonic") && FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
         try {
            Class.forName("com.example.examplemod.network.PacketHandler").getMethod("register").invoke(null);
         } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
         }
      }
   }

   private final Method getNativeTick() {
      Lazy var1 = nativeTick$delegate;
      return (Method)var1.getValue();
   }

   @JvmStatic
   public static final boolean dispatching() {
      return capture.get() != null;
   }

   @JvmStatic
   @NotNull
   public static final Entity effectVehicle(@NotNull Entity original) {
      Intrinsics.checkNotNullParameter(original, "original");
      SoundBarrierCompat.Capture var10000 = capture.get();
      if (var10000 != null) {
         VehicleEntity var1 = var10000.getVehicle();
         if (var1 != null) {
            return var1;
         }
      }

      return original;
   }

   @JvmStatic
   public static final double effectSpeed(double original) {
      return dispatching() ? 111.12111111111112 : original;
   }

   @JvmStatic
   public static final boolean suppressAutomatic(@NotNull PlayerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (!dispatching()) {
         Entity var1 = event.player.getVehicle();
         if ((var1 instanceof VehicleEntity ? (VehicleEntity)var1 : null) != null
            ? (var1 instanceof VehicleEntity ? (VehicleEntity)var1 : null).isFixedWingFlightVehicle()
            : false) {
            return true;
         }
      }

      return false;
   }

   @JvmStatic
   public static final boolean collect(@NotNull ParticleOptions type, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
      Intrinsics.checkNotNullParameter(type, "type");
      SoundBarrierCompat.Capture var10000 = capture.get();
      if (var10000 == null) {
         return false;
      } else {
         SoundBarrierCompat.Capture active = var10000;
         if (!(type instanceof SimpleParticleType)) {
            return true;
         } else {
            ResourceLocation var37 = ForgeRegistries.PARTICLE_TYPES.getKey(((SimpleParticleType)type).getType());
            if (var37 != null) {
               String var38 = var37.toString();
               if (var38 != null) {
                  boolean var40 = false;
                  String id = var38;
                  SonicParticleBurst burst = new SonicParticleBurst(id, x, y, z, count, dx, dy, dz, speed);
                  int var39;
                  if (count > 0) {
                     List $this$indexOfFirst$iv = active.getBursts();
                     int $i$f$indexOfFirst = 0;
                     int index$iv = 0;
                     Iterator var23 = $this$indexOfFirst$iv.iterator();

                     while (true) {
                        if (!var23.hasNext()) {
                           var39 = -1;
                           break;
                        }

                        Object item$iv = var23.next();
                        SonicParticleBurst it = (SonicParticleBurst)item$iv;
                        int $i$a$_indexOfFirst_SoundBarrierCompat$collect$same$1 = 0;
                        if (Intrinsics.areEqual(SonicParticleBurst.copy$default(it, null, 0.0, 0.0, 0.0, count, 0.0, 0.0, 0.0, 0.0, 495, null), burst)
                           && it.getCount() > 0) {
                           var39 = index$iv;
                           break;
                        }

                        index$iv++;
                     }
                  } else {
                     var39 = -1;
                  }

                  int same = var39;
                  if (same >= 0) {
                     active.getBursts()
                        .set(
                           same,
                           SonicParticleBurst.copy$default(
                              burst, null, 0.0, 0.0, 0.0, active.getBursts().get(same).getCount() + count, 0.0, 0.0, 0.0, 0.0, 495, null
                           )
                        );
                  } else {
                     active.getBursts().add(burst);
                  }

                  label49: {
                     if (active.getBursts().size() <= 64) {
                        Iterable var29 = active.getBursts();
                        int var30 = 0;

                        for (Object var34 : var29) {
                           SonicParticleBurst var35 = (SonicParticleBurst)var34;
                           int $i$a$_sumOfInt_SoundBarrierCompat$collect$1 = 0;
                           int var28 = Math.max(1, var35.getCount());
                           var30 += var28;
                        }

                        if (var30 <= 512) {
                           var40 = true;
                           break label49;
                        }
                     }

                     var40 = false;
                  }

                  if (!var40) {
                     int $i$a$_check_SoundBarrierCompat$collect$2 = 0;
                     String var32 = "Unsupported SoundBarrier particle layout";
                     throw new IllegalStateException(var32.toString());
                  }

                  return true;
               }
            }

            return true;
         }
      }
   }

   @NotNull
   public final List<SonicParticleBurst> particles(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!unavailable && ModList.get().isLoaded("supersonic")) {
         Level data = vehicle.level();
         ServerLevel var10000 = data instanceof ServerLevel ? (ServerLevel)data : null;
         if ((data instanceof ServerLevel ? (ServerLevel)data : null) == null) {
            return CollectionsKt.emptyList();
         } else {
            ServerLevel level = var10000;
            if (dispatching()) {
               String var17 = "Check failed.";
               throw new IllegalStateException(var17.toString());
            } else {
               SoundBarrierCompat.Capture active = new SoundBarrierCompat.Capture(vehicle, null, 2, null);
               CompoundTag datax = vehicle.getPersistentData();
               Tag var21 = datax.get("is_supersonic");
               Tag oldState = var21 != null ? var21.copy() : null;
               Tag var22 = datax.get("last_sonic_boom");
               Tag oldTime = var22 != null ? var22.copy() : null;

               List var9;
               try {
                  capture.set(active);
                  datax.putBoolean("is_supersonic", false);
                  datax.putLong("last_sonic_boom", level.getGameTime() - 100);
                  Method var23 = this.getNativeTick();
                  Object[] var7 = new Object[]{new PlayerTickEvent(Phase.END, (Player)FakePlayerFactory.getMinecraft(level))};
                  var23.invoke(null, var7);
                  if (active.getBursts().isEmpty()) {
                     int $i$a$_check_SoundBarrierCompat$particles$1 = 0;
                     String var19 = "SoundBarrier did not supply its sonic effect";
                     throw new IllegalStateException(var19.toString());
                  }

                  return CollectionsKt.toList(active.getBursts());
               } catch (ReflectiveOperationException var13) {
                  unavailable = true;
                  LogManager.getLogger("SBW SoundBarrier compatibility").error("SoundBarrier effect dispatch failed; retaining the SBW fallback", var13);
                  return CollectionsKt.emptyList();
               } catch (IllegalStateException var14) {
                  unavailable = true;
                  LogManager.getLogger("SBW SoundBarrier compatibility").error("Unsupported SoundBarrier effect; retaining the SBW fallback", var14);
                  var9 = CollectionsKt.emptyList();
               } finally {
                  if (oldState == null) {
                     datax.remove("is_supersonic");
                  } else {
                     datax.put("is_supersonic", oldState);
                  }

                  if (oldTime == null) {
                     datax.remove("last_sonic_boom");
                  } else {
                     datax.put("last_sonic_boom", oldTime);
                  }

                  capture.remove();
               }

               return var9;
            }
         }
      } else {
         return CollectionsKt.emptyList();
      }
   }

   private static final Method nativeTick_delegate$lambda$0() {
      try {
         Class var10000 = Class.forName("com.example.examplemod.SonicEvents");
         Class[] var0 = new Class[]{PlayerTickEvent.class};
         return var10000.getMethod("onPlayerTick", var0);
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
   }

      private static final class Capture {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final List<SonicParticleBurst> bursts;

      public Capture(@NotNull VehicleEntity vehicle, @NotNull List<SonicParticleBurst> bursts) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(bursts, "bursts");
         this.vehicle = vehicle;
         this.bursts = bursts;
      }

      // $VF: synthetic method
      public Capture(VehicleEntity var1, List var2, int var3, DefaultConstructorMarker var4) {
      this(var1, ((var3 & 2) != 0 ? (new ArrayList()) : var2));
   }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final List<SonicParticleBurst> getBursts() {
         return this.bursts;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      @NotNull
      public final List<SonicParticleBurst> component2() {
         return this.bursts;
      }

      @NotNull
      public final SoundBarrierCompat.Capture copy(@NotNull VehicleEntity vehicle, @NotNull List<SonicParticleBurst> bursts) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(bursts, "bursts");
         return new SoundBarrierCompat.Capture(vehicle, bursts);
      }

      // $VF: synthetic method
      public static SoundBarrierCompat.Capture copy$default(SoundBarrierCompat.Capture var0, VehicleEntity var1, List var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.bursts;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Capture(vehicle=" + this.vehicle + ", bursts=" + this.bursts + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         return result * 31 + this.bursts.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SoundBarrierCompat.Capture var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.vehicle, var2.vehicle) ? false : Intrinsics.areEqual(this.bursts, var2.bursts);
         }
      }
   }
}
