package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import java.util.ArrayList;
import java.util.List;
import kotlin.ExceptionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class ClientBallisticArrival {
   @NotNull
   public static final ClientBallisticArrival INSTANCE = new ClientBallisticArrival();
   @NotNull
   private static final ArrayList<Entity> pending = new ArrayList<>();
   @NotNull
   private static final ArrayList<Entity> stepping = new ArrayList<>();
   private static long lastOutsideBundleReport = Long.MIN_VALUE;
   private static int unreported;

   private ClientBallisticArrival() {
   }

   public final void arrived$superbwarfare(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      pending.add(entity);
   }

   @JvmStatic
   public static final void bundleHandled() {
      if (!pending.isEmpty()) {
         ArrivalSteps this_$iv = ArrivalSteps.INSTANCE;
         List pending$iv = pending;
         List batch$iv = stepping;
         int $i$f$run = 0;
         if (!batch$iv.isEmpty()) {
            int $i$a$_check_ArrivalSteps$run$1$iv = 0;
            String var18 = "Arrival steps re-entered while " + batch$iv.size() + " arrival(s) were being stepped";
            throw new IllegalStateException(var18.toString());
         } else {
            batch$iv.addAll(pending$iv);
            pending$iv.clear();
            IllegalStateException failure$iv = null;

            try {
               for (Object item$iv : batch$iv) {
                  try {
                     Entity it = (Entity)item$iv;
                     int $i$a$_run_ClientBallisticArrival$bundleHandled$1 = 0;
                     INSTANCE.step(it);
                  } catch (Exception var15) {
                     Entity itx = (Entity)item$iv;
                     int $i$a$_run_ClientBallisticArrival$bundleHandled$2 = 0;
                     String var10000 = "[SBW PROJECTILE] Arrival step of " + EntityType.getKey(itx.getType()) + " " + itx.getStringUUID() + " failed";
                     Throwable var11 = var15;
                     String var12 = var10000;
                     IllegalStateException named$iv = new IllegalStateException(var12, var11);
                     if (failure$iv == null) {
                        failure$iv = named$iv;
                     } else {
                        ExceptionsKt.addSuppressed(failure$iv, named$iv);
                     }
                  }
               }
            } finally {
               batch$iv.clear();
            }

            if (failure$iv != null) {
               int $i$a$_let_ArrivalSteps$run$2$iv = 0;
               throw failure$iv;
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tickStarted_1(@NotNull ClientTickEvent event) {
      INSTANCE.tickStarted(event);
   }

   public final void tickStarted(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START && !pending.isEmpty()) {
         unreported = unreported + pending.size();
         long now = System.nanoTime();
         if (lastOutsideBundleReport == Long.MIN_VALUE || now - lastOutsideBundleReport > 10000000000L) {
            lastOutsideBundleReport = now;
            Mod.LOGGER
               .error(
                  "[SBW PROJECTILE] {} ballistic round(s) arrived outside a pairing bundle (e.g. {} {}); their arrival step was not taken, so they show one tick parked at the spawn point",
                  unreported,
                  EntityType.getKey(pending.get(0).getType()),
                  pending.get(0).getStringUUID()
               );
            unreported = 0;
         }

         pending.clear();
      }
   }

   private final void step(Entity entity) {
      if (!entity.isRemoved()) {
         if (entity instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()) {
            if (!(entity instanceof ProjectileEntity) || !((ProjectileEntity)entity).isImpactShrapnel()) {
               Level var3 = entity.level();
               ClientLevel var10000 = var3 instanceof ClientLevel ? (ClientLevel)var3 : null;
               if ((var3 instanceof ClientLevel ? (ClientLevel)var3 : null) == null) {
                  throw new IllegalStateException(
                     ("Ballistic round " + entity.getUUID() + " read its spawn data in a non-client level " + entity.level()).toString()
                  );
               } else {
                  ClientLevel level = var10000;
                  if (level.getEntity(entity.getId()) != entity) {
                     int $i$a$_check_ClientBallisticArrival$step$1 = 0;
                     String var5 = "Ballistic round " + entity.getUUID() + " (id " + entity.getId() + ") arrived without being in its client level";
                     throw new IllegalStateException(var5.toString());
                  } else {
                     level.tickNonPassenger(entity);
                  }
               }
            }
         }
      }
   }
}
