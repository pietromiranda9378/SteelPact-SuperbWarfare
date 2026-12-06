package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics;
import com.atsuishio.superbwarfare.client.particle.AircraftCombatParticles;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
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
public final class AircraftWreckFire {
   @NotNull
   public static final AircraftWreckFire INSTANCE = new AircraftWreckFire();
   @NotNull
   private static final LinkedHashMap<UUID, AircraftWreckFire.Seen> seen = new LinkedHashMap<>();
   @Nullable
   private static Object level;
   private static long tick;

   private AircraftWreckFire() {
   }

   private final boolean broken(VehicleEntity vehicle) {
      return vehicle.isWreck() || AircraftWreckBreakup.mask(vehicle) != 0;
   }

   public final void observe(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Minecraft mc = Minecraft.getInstance();
      if (level != mc.level) {
         seen.clear();
         level = mc.level;
         tick = 0L;
      }

      if (vehicle.level() == mc.level && this.broken(vehicle)) {
         AircraftWreckFire.Seen old = seen.get(vehicle.getUUID());
         if (old != null) {
            old.setVehicle(vehicle);
            old.setObserved(tick);
         } else {
            if (seen.size() >= 32) {
               LinkedHashMap var10000 = seen;
               Set var10001 = seen.keySet();
               Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
               var10000.remove(CollectionsKt.first(var10001));
            }

            seen.put(vehicle.getUUID(), new AircraftWreckFire.Seen(vehicle, tick, null, null, 12, null));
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
         if (level != mc.level) {
            seen.clear();
            level = mc.level;
            tick = 0L;
         }

         if (mc.level != null && !mc.isPaused()) {
            int budget = (int)(tick++);
            seen.entrySet().removeIf(_a0 -> AircraftWreckFire.tick$lambda$0((Entry)_a0));
            budget = 0;
            budget = 64;

            for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)seen.entrySet()) {
               UUID uuid;
               AircraftWreckFire.Seen value;
               VehicleEntity vehicle;
               boolean var10000;
               label175: {
                  label174: {
                     uuid = (UUID)var5.getKey();
                     value = (AircraftWreckFire.Seen)var5.getValue();
                     vehicle = value.getVehicle();
                     if (vehicle.isWreck()) {
                        if (vehicle.onGround() || vehicle.isInFluidType() || vehicle.getAircraftWreckImpactTime() >= 0L) {
                           break label174;
                        }

                        VehicleType[] intensity = new VehicleType[]{VehicleType.AIRPLANE, VehicleType.HELICOPTER};
                        if (!CollectionsKt.contains(SetsKt.setOf(intensity), vehicle.getVehicleType())) {
                           break label174;
                        }
                     }

                     var10000 = false;
                     break label175;
                  }

                  var10000 = true;
               }

               boolean groundedWreck = var10000;
               if (groundedWreck) {
                  AircraftTerrainBox var66 = null;
                  float flame;
                  label212: {
                     long age = RangesKt.coerceAtLeast(vehicle.level().getGameTime() - vehicle.getAircraftWreckStart(), 0L);
                     flame = WreckDebrisPhysics.INSTANCE.flameStrength(age, uuid.getLeastSignificantBits());
                     AircraftTerrainContact var64 = vehicle.computed().getAircraftTerrainContact();
                     if (var64 != null) {
                        List var65 = var64.getWreckSections();
                        if (var65 != null) {
                           var66 = (AircraftTerrainBox)CollectionsKt.getOrNull(var65, 1);
                           break label212;
                        }
                     }

                     var66 = null;
                  }

                  AircraftTerrainBox section = var66;
                  double index = Math.floorMod(tick + uuid.getLeastSignificantBits(), 7L) / 6.0;
                  Vec3 local = section != null
                     ? new Vec3(
                        section.getMinimum().x + (section.getMaximum().x - section.getMinimum().x) * index,
                        (section.getMinimum().y + section.getMaximum().y) * 0.5,
                        section.getMinimum().z + (section.getMaximum().z - section.getMinimum().z) * (1 - index)
                     )
                     : new Vec3((index - 0.5) * vehicle.getBbWidth() * 0.6, vehicle.getBbHeight() * 0.5, (0.5 - index) * vehicle.getBbWidth() * 0.6);
                  Vector3d transformed = vehicle.getVehicleTransform(1.0F).transformPosition(new Vector3d(local.x, local.y, local.z));
                  double var67;
                  if (section == null) {
                     var67 = vehicle.getBoundingBox().maxY;
                  } else {
                     Matrix4d transform = vehicle.getVehicleTransform(1.0F);
                     Iterator var52 = ((Iterable)(new IntRange(0, 7))).iterator();
                     if (!var52.hasNext()) {
                        throw new NoSuchElementException();
                     }

                     int bits = ((IntIterator)var52).nextInt();
                     int $i$a$_maxOf_AircraftWreckFire$tick$surfaceY$1 = 0;
                     double travel = transform.transformPosition(
                           new Vector3d(
                              (bits & 1) == 0 ? section.getMinimum().x : section.getMaximum().x,
                              (bits & 2) == 0 ? section.getMinimum().y : section.getMaximum().y,
                              (bits & 4) == 0 ? section.getMinimum().z : section.getMaximum().z
                           )
                        )
                        .y;

                     while (var52.hasNext()) {
                        int bitsx = ((IntIterator)var52).nextInt();
                        int $i$a$_maxOf_AircraftWreckFire$tick$surfaceY$1x = 0;
                        double var29 = transform.transformPosition(
                              new Vector3d(
                                 (bitsx & 1) == 0 ? section.getMinimum().x : section.getMaximum().x,
                                 (bitsx & 2) == 0 ? section.getMinimum().y : section.getMaximum().y,
                                 (bitsx & 4) == 0 ? section.getMinimum().z : section.getMaximum().z
                              )
                           )
                           .y;
                        travel = Math.max(travel, var29);
                     }

                     var67 = travel;
                  }

                  double surfaceY = var67;
                  Vec3 point = new Vec3(transformed.x, Math.max(transformed.y, surfaceY + 0.08), transformed.z);
                  long phase = tick + uuid.getLeastSignificantBits();
                  VehicleType[] var55 = new VehicleType[]{VehicleType.AIRPLANE, VehicleType.HELICOPTER};
                  boolean groundVehicle = !CollectionsKt.contains(SetsKt.setOf(var55), vehicle.getVehicleType());
                  int lod = groundVehicle ? smokeLod(point.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition())) : 1;
                  if (budget > 0 && Math.floorMod(phase, 3L * lod) == 0L && flame > 0.01F) {
                     AircraftCombatParticles.INSTANCE.wreckFlame(point, flame);
                     budget += -1;
                  }

                  if (budget > 0 && Math.floorMod(phase, 2L * lod) == 0L) {
                     float diameter = groundVehicle ? 2.7F + (1 - flame) * 1.2F : 1.8F + (1 - flame) * 0.8F;
                     AircraftCombatParticles var68 = AircraftCombatParticles.INSTANCE;
                     Vec3 var69 = point.add(0.0, 0.2, 0.0);
                     Intrinsics.checkNotNullExpressionValue(var69, "add(...)");
                     var68.wreckSmoke(var69, diameter * smokeLodScale(lod));
                     budget += -1;
                  }

                  Vec3 travel = new Vec3(vehicle.getX() - vehicle.xo, 0.0, vehicle.getZ() - vehicle.zo);
                  Vec3 motion = vehicle.getDeltaMovement().horizontalDistance() >= travel.horizontalDistance() ? vehicle.getDeltaMovement() : travel;
                  Pair contact = section != null && vehicle.onGround() && budget > 0 && motion.horizontalDistance() > 0.02
                     ? this.belly(vehicle, section.getMinimum(), section.getMaximum())
                     : null;
                  if (contact != null) {
                     AircraftCombatParticles var70 = AircraftCombatParticles.INSTANCE;
                     Vec3 var10002 = value.getScrape();
                     Vec3 var10003 = (Vec3)contact.getFirst();
                     Intrinsics.checkNotNull(motion);
                     budget -= var70.scrape(var10002, var10003, motion, ((Number)contact.getSecond()).doubleValue(), Math.min(8, budget), tick);
                  }

                  value.setScrape(contact != null ? (Vec3)contact.getFirst() : null);
               } else {
                  double intensity = AircraftWreckFlightStrategy.Companion.noseDownIntensity$superbwarfare(vehicle.getXRot());
                  float flameScale = (float)(1 + intensity * 0.8);
                  int segments = 2 + (int)intensity;
                  List points = vehicle.isWreck() ? this.engines(vehicle) : CollectionsKt.emptyList();
                  Iterator phasex = points.iterator();
                  int localx = 0;

                  while (phasex.hasNext()) {
                     Vec3 var61 = null;
                     Vec3 pointx;
                     label197: {
                        int indexx = localx++;
                        pointx = (Vec3)phasex.next();
                        Vec3 var60 = (Vec3)CollectionsKt.getOrNull(value.getPrevious(), indexx);
                        if (var60 != null) {
                           Vec3 pointxx = var60;
                           int $i$a$_takeIf_AircraftWreckFire$tick$previous$1 = 0;
                           var61 = pointxx.distanceToSqr(pointx) < 256.0 ? pointxx : null;
                           if (var61 != null) {
                              break label197;
                           }
                        }

                        var61 = pointx;
                     }

                     Vec3 previous = var61;

                     for (int indexx = 0; indexx < segments; indexx++) {
                        int $i$a$_repeat_AircraftWreckFire$tick$2 = 0;
                        if (budget > 0) {
                           AircraftCombatParticles var62 = AircraftCombatParticles.INSTANCE;
                           Vec3 var10001 = previous.lerp(pointx, (double)(indexx + 1) / segments);
                           Intrinsics.checkNotNullExpressionValue(var10001, "lerp(...)");
                           var62.fire(var10001, 1.4F * flameScale, false);
                           budget += -1;
                        }
                     }

                     if (budget > 0) {
                        AircraftCombatParticles.INSTANCE.fire(pointx, 2.8F * (float)(1 + intensity * 0.25), true);
                        budget += -1;
                     }
                  }

                  value.setPrevious(points);
                  long phasexx = (tick + (uuid.getLeastSignificantBits() & 15L)) % 16;
                  int detached = AircraftWreckBreakup.mask(vehicle);
                  ResourceLocation[] var44 = new ResourceLocation[]{AircraftSurfaceModules.WING_LEFT, AircraftSurfaceModules.WING_RIGHT};
                  Iterator var42 = CollectionsKt.listOf(var44).iterator();
                  int var45 = 0;

                  while (var42.hasNext()) {
                     int indexxx = var45++;
                     ResourceLocation id = (ResourceLocation)var42.next();
                     if ((vehicle.isWreck() || (detached & 1 << indexxx) != 0) && ((detached & 1 << indexxx) != 0 || phasexx < 7 + (int)(intensity * 7))) {
                        Vec3 var63 = AircraftSurfaceModules.INSTANCE.wreckFirePosition(vehicle, id, 1.0F);
                        if (var63 != null) {
                           Vec3 pointxx = var63;
                           if (budget > 1) {
                              AircraftCombatParticles.INSTANCE.fire(pointxx, 1.1F * flameScale, false);
                              if (tick % 2L == 0L) {
                                 AircraftCombatParticles.INSTANCE.fire(pointxx, 2.1F * (float)(1 + intensity * 0.25), true);
                              }

                              budget -= 2;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final int smokeLod(double distanceSqr) {
      return distanceSqr < 4096.0 ? 1 : (distanceSqr < 25600.0 ? 2 : 4);
   }

   @JvmStatic
   public static final float smokeLodScale(int lod) {
      return (float)Math.sqrt(lod);
   }

   private final Pair<Vec3, Double> belly(VehicleEntity vehicle, Vec3 minimum, Vec3 maximum) {
      Matrix4d transform = vehicle.getVehicleTransform(1.0F);
      Iterable $this$map$iv = (Iterable)(new IntRange(0, 7));
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;
      java.util.Iterator _itCorner = $this$map$iv.iterator();

      while (_itCorner.hasNext()) {
         int item$iv$iv = ((IntIterator)_itCorner).nextInt();
         int $i$a$_map_AircraftWreckFire$belly$corners$1 = 0;
         Vector3d point = transform.transformPosition(
            new Vector3d(
               (item$iv$iv & 1) == 0 ? minimum.x : maximum.x, (item$iv$iv & 2) == 0 ? minimum.y : maximum.y, (item$iv$iv & 4) == 0 ? minimum.z : maximum.z
            )
         );
         destination$iv$iv.add(new Vec3(point.x, point.y, point.z));
      }

      List corners = (List)destination$iv$iv;
      Iterator var24 = corners.iterator();
      if (!var24.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Vec3 it = (Vec3)var24.next();
         int $i$a$_minOf_AircraftWreckFire$belly$low$1 = 0;
         double var32 = it.y;

         while (var24.hasNext()) {
            Vec3 itx = (Vec3)var24.next();
            int $i$a$_minOf_AircraftWreckFire$belly$low$1x = 0;
            double point = itx.y;
            var32 = Math.min(var32, point);
         }

         double low = var32;
         Iterable $this$filter$iv = corners;
         $i$f$mapTo = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            Vec3 itx = (Vec3)element$iv$iv;
            int $i$a$_filter_AircraftWreckFire$belly$touching$1 = 0;
            if (itx.y <= low + 0.2) {
               destination$iv$ivx.add(element$iv$iv);
            }
         }

         List touching = (List)destination$iv$ivx;
         Iterable var29 = touching;
         int $i$f$fold = 0;
         Vec3 accumulator$iv = Vec3.ZERO;

         for (Object element$iv : var29) {
            Vec3 var46 = (Vec3)element$iv;
            int $i$a$_fold_AircraftWreckFire$belly$center$1 = 0;
            accumulator$iv = accumulator$iv.add(var46);
         }

         Vec3 center = accumulator$iv.scale(1.0 / touching.size());
         Iterator var36 = touching.iterator();
         if (!var36.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Vec3 itx = (Vec3)var36.next();
            int $i$a$_maxOf_AircraftWreckFire$belly$spread$1 = 0;
            double var47 = Math.hypot(itx.x - center.x, itx.z - center.z);

            while (var36.hasNext()) {
               Vec3 itxx = (Vec3)var36.next();
               int $i$a$_maxOf_AircraftWreckFire$belly$spread$1x = 0;
               double var20 = Math.hypot(itxx.x - center.x, itxx.z - center.z);
               var47 = Math.max(var47, var20);
            }

            return TuplesKt.to(new Vec3(center.x, low + 0.06, center.z), var47);
         }
      }
   }

   private final List<Vec3> engines(VehicleEntity vehicle) {
      DefaultVehicleResource resource = VehicleResource.getDefault(vehicle);
      DefaultVehicleResource.AfterburnerResource afterburner = resource.getAfterburnerPresentation();
      List var47;
      if (Intrinsics.areEqual(afterburner != null ? afterburner.frame : null, "VEHICLE_LOCAL_BLOCKS")) {
         Object[] $this$orEmpty$iv = afterburner.outlets;
         int $i$f$orEmpty = 0;
         if ($this$orEmpty$iv == null) {
            $this$orEmpty$iv = new DefaultVehicleResource.AfterburnerResource.Outlet[0];
         }

         List taken1 = kotlin.collections.ArraysKt.take($this$orEmpty$iv, 4);
         $i$f$orEmpty = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : taken1) {
            int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            DefaultVehicleResource.AfterburnerResource.Outlet it = (DefaultVehicleResource.AfterburnerResource.Outlet)element$iv$iv$iv;
            int $i$a$_mapNotNull_AircraftWreckFire$engines$locals$1 = 0;
            Vec3 var46 = INSTANCE.vector(it.position, false);
            if (var46 != null) {
               Object it$iv$iv = var46;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         var47 = (List)destination$iv$iv;
      } else {
         var47 = CollectionsKt.emptyList();
      }

      List locals = var47;
      if (locals.isEmpty()) {
         Object[] var50 = null;
         label69: {
            DefaultVehicleResource.EngineExhaustResource var48 = resource.getEngineExhaust();
            if (var48 != null) {
               DefaultVehicleResource.EngineExhaustResource $i$f$map = var48;
               int $i$a$_takeIf_AircraftWreckFire$engines$1 = 0;
               DefaultVehicleResource.EngineExhaustResource var49 = Intrinsics.areEqual($i$f$map.getParent(), "HULL") ? $i$f$map : null;
               if (var49 != null) {
                  var50 = var49.getOrigins();
                  break label69;
               }
            }

            var50 = null;
         }

         Object[] $this$orEmpty$iv = var50;
         int $i$f$orEmpty = 0;
         if ($this$orEmpty$iv == null) {
            $this$orEmpty$iv = new DefaultVehicleResource.EngineExhaustResource.Origin[0];
         }

         List taken2 = kotlin.collections.ArraysKt.take($this$orEmpty$iv, 4);
         $i$f$orEmpty = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$ivx : taken2) {
            int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            DefaultVehicleResource.EngineExhaustResource.Origin it = (DefaultVehicleResource.EngineExhaustResource.Origin)element$iv$iv$ivx;
            int $i$a$_mapNotNull_AircraftWreckFire$engines$2 = 0;
            Vec3 var52 = INSTANCE.vector(it.getPosition(), true);
            if (var52 != null) {
               Object it$iv$iv = var52;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         locals = (List)destination$iv$iv;
      }

      if (locals.isEmpty()) {
         locals = CollectionsKt.listOf(new Vec3(0.0, vehicle.getBbHeight() * 0.45, -vehicle.getBbWidth() * 0.35));
      }

      Matrix4d transform = vehicle.getVehicleTransform(1.0F);
      Iterable $this$map$iv = locals;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         Vec3 var39 = (Vec3)item$iv$iv;
         int $i$a$_map_AircraftWreckFire$engines$3 = 0;
         Vector3d point = transform.transformPosition(new Vector3d(var39.x, var39.y, var39.z));
         destination$iv$iv.add(new Vec3(point.x, point.y, point.z));
      }

      return (List<Vec3>)destination$iv$iv;
   }

   private final Vec3 vector(double[] values, boolean flipZ) {
      if (values != null) {
         boolean var19;
         label61: {
            int $i$a$_takeIf_AircraftWreckFire$vector$1 = 0;
            if (values.length == 3) {
               double[] $this$all$iv = values;
               int $i$f$all = 0;
               int var9 = 0;
               int var10 = values.length;

               while (true) {
                  if (var9 >= var10) {
                     var19 = true;
                     break;
                  }

                  double element$iv = $this$all$iv[var9];
                  int $i$a$_all_AircraftWreckFire$vector$1$1 = 0;
                  if (Double.isInfinite(element$iv) || Double.isNaN(element$iv) || !(Math.abs(element$iv) <= 64.0)) {
                     var19 = false;
                     break;
                  }

                  var9++;
               }

               if (var19) {
                  var19 = true;
                  break label61;
               }
            }

            var19 = false;
         }

         double[] var3 = var19 ? values : null;
         if (var3 != null) {
            int $i$a$_let_AircraftWreckFire$vector$2 = 0;
            return new Vec3(var3[0], var3[1], var3[2] * (flipZ ? -1 : 1));
         }
      }

      return null;
   }

   private static final boolean tick$lambda$0(Entry var0) {
      Intrinsics.checkNotNullParameter(var0, "<destruct>");
      Object var10000 = var0.getValue();
      Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
      AircraftWreckFire.Seen value = (AircraftWreckFire.Seen)var10000;
      return value.getVehicle().isRemoved() || !INSTANCE.broken(value.getVehicle()) || tick - value.getObserved() > 4L;
   }

   private static final boolean tick$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class Seen {
      @NotNull
      private VehicleEntity vehicle;
      private long observed;
      @NotNull
      private List<? extends Vec3> previous;
      @Nullable
      private Vec3 scrape;

      public Seen(@NotNull VehicleEntity vehicle, long observed, @NotNull List<? extends Vec3> previous, @Nullable Vec3 scrape) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(previous, "previous");
         this.vehicle = vehicle;
         this.observed = observed;
         this.previous = previous;
         this.scrape = scrape;
      }

      // $VF: synthetic method
      public Seen(VehicleEntity var1, long var2, List var4, Vec3 var5, int var6, DefaultConstructorMarker var7) {
      this(var1, var2, ((var6 & 4) != 0 ? (CollectionsKt.emptyList()) : var4), ((var6 & 8) != 0 ? (null) : var5));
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

      @NotNull
      public final List<Vec3> getPrevious() {
         return (List<Vec3>)(Object)((List<Vec3>)(Object)(this.previous));
      }

      public final void setPrevious(@NotNull List<? extends Vec3> var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.previous = var1;
      }

      @Nullable
      public final Vec3 getScrape() {
         return this.scrape;
      }

      public final void setScrape(@Nullable Vec3 var1) {
         this.scrape = var1;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      public final long component2() {
         return this.observed;
      }

      @NotNull
      public final List<Vec3> component3() {
         return (List<Vec3>)(Object)((List<Vec3>)(Object)(this.previous));
      }

      @Nullable
      public final Vec3 component4() {
         return this.scrape;
      }

      @NotNull
      public final AircraftWreckFire.Seen copy(@NotNull VehicleEntity vehicle, long observed, @NotNull List<? extends Vec3> previous, @Nullable Vec3 scrape) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(previous, "previous");
         return new AircraftWreckFire.Seen(vehicle, observed, previous, scrape);
      }

      // $VF: synthetic method
      public static AircraftWreckFire.Seen copy$default(AircraftWreckFire.Seen var0, VehicleEntity var1, long var2, List var4, Vec3 var5, int var6, Object var7) {
         if ((var6 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.observed;
         }

         if ((var6 & 4) != 0) {
            var4 = var0.previous;
         }

         if ((var6 & 8) != 0) {
            var5 = var0.scrape;
         }

         return var0.copy(var1, var2, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Seen(vehicle=" + this.vehicle + ", observed=" + this.observed + ", previous=" + this.previous + ", scrape=" + this.scrape + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         result = result * 31 + Long.hashCode(this.observed);
         result = result * 31 + this.previous.hashCode();
         return result * 31 + (this.scrape == null ? 0 : this.scrape.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftWreckFire.Seen var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (this.observed != var2.observed) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.previous, var2.previous) ? false : Intrinsics.areEqual(this.scrape, var2.scrape);
         }
      }
   }
}
