package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingExternalPilot;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.render.VehicleChunkTicketPolicy;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class TestAircraftManager {
   @NotNull
   public static final TestAircraftManager INSTANCE = new TestAircraftManager();
   @NotNull
   public static final String TAG = "sbw_test_aircraft";
   @NotNull
   private static final String DATA = "SbwTestAircraft";
   private static final long WRECK_TICKS = 600L;
   private static final double STUCK_SPEED = 0.2;
   private static final int STUCK_TICKS = 100;
   @NotNull
   private static final int[] TICKET_AHEAD;
   private static final TicketType<UUID> ticket = TicketType.create("sbw_test_aircraft", TestAircraftManager::ticket$lambda$0, 40);
   @NotNull
   private static final IdentityHashMap<VehicleEntity, TestAircraftManager.Run> runs = new IdentityHashMap<>();
   @NotNull
   private static final Random random = new Random();

   private TestAircraftManager() {
   }

   public final int live() {
      Collection var10000 = runs.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      var $this$count$iv = var10000;
      int $i$f$count = 0;
      int var8;
      if (((Collection)$this$count$iv).isEmpty()) {
         var8 = 0;
      } else {
         int count$iv = 0;

         for (Object element$iv : $this$count$iv) {
            TestAircraftManager.Run it = (TestAircraftManager.Run)element$iv;
            int $i$a$_count_TestAircraftManager$live$1 = 0;
            if (it.getWreckedAt() == null) {
               if (++count$iv < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         var8 = count$iv;
      }

      return var8;
   }

   @NotNull
   public final String spawn(
      @NotNull CommandSourceStack source, @NotNull TestAircraftRoster.Era era, @NotNull TestAircraftRoster.Role role, int distance, int amount
   ) {
      Intrinsics.checkNotNullParameter(source, "source");
      Intrinsics.checkNotNullParameter(era, "era");
      Intrinsics.checkNotNullParameter(role, "role");
      if (!TestAircraftPlacement.INSTANCE.validDistance(distance)) {
         int $i$a$_require_TestAircraftManager$spawn$1 = 0;
         String var31 = "Distance must be 0..1000 blocks.";
         throw new IllegalArgumentException(var31.toString());
      } else if (!TestAircraftPlacement.INSTANCE.validAmount(amount)) {
         int $i$a$_require_TestAircraftManager$spawn$2 = 0;
         String var29 = "Amount must be 1..5.";
         throw new IllegalArgumentException(var29.toString());
      } else if (this.live() + amount > 20) {
         int $i$a$_require_TestAircraftManager$spawn$3 = 0;
         String var27 = INSTANCE.live() + " test aircraft are flying; the limit is 20. Wait for them to expire or use /sbw test terminate.";
         throw new IllegalArgumentException(var27.toString());
      } else {
         ServerLevel level;
         ServerPlayer player;
         Vec3 var10000;
         label195: {
            level = source.getLevel();
            Entity origin = source.getEntity();
            player = origin instanceof ServerPlayer ? (ServerPlayer)origin : null;
            if (player != null) {
               var10000 = player.position();
               if (var10000 != null) {
                  break label195;
               }
            }

            var10000 = source.getPosition();
         }

         Vec3 origin = var10000;
         List notes = new ArrayList();
         Iterable $this$filter$iv = TestAircraftRoster.INSTANCE.ids(era, role);
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            String id = (String)element$iv$iv;
            int $i$a$_filter_TestAircraftManager$spawn$candidates$1 = 0;
            ResourceLocation key = ResourceLocation.tryParse(id);
            boolean var21 = key != null && ForgeRegistries.ENTITY_TYPES.containsKey(key);
            int $i$a$_also_TestAircraftManager$spawn$candidates$1$1 = 0;
            if (!var21) {
               notes.add(id + " is not registered");
            }

            if (var21) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List candidates = CollectionsKt.toMutableList((Collection & List)destination$iv$iv);
         if (candidates.isEmpty()) {
            $i$f$filter = 0;
            String var36 = "No "
               + era.getId()
               + " "
               + role.getId()
               + " is registered ("
               + CollectionsKt.joinToString(notes, ", ", "", "", -1, "...", null)
               + ").";
            throw new IllegalArgumentException(var36.toString());
         } else {
            double[] bearings = TestAircraftPlacement.INSTANCE.bearings(amount, random);
            $i$f$filter = random.nextBoolean() ? 1 : -1;
            List picks = CollectionsKt.toMutableList(TestAircraftPlacement.INSTANCE.picks(CollectionsKt.toList(candidates), amount, random));
            destination$iv$iv = new ArrayList();

            for (int index = 0; index < amount; index++) {
               VehicleEntity vehicle = null;
               FixedWingFlightStrategy strategy = null;

               while (vehicle == null && !candidates.isEmpty()) {
                  VehicleFlightStrategy var56 = null;
                  Object var54 = null;
                  label173: {
                     String var53 = (String)CollectionsKt.getOrNull(picks, index);
                     if (var53 != null) {
                        String var50 = var53;
                        int $i$a$_takeIf_TestAircraftManager$spawn$id$1 = 0;
                        var54 = candidates.contains(var50) ? var50 : null;
                        if (var54 != null) {
                           break label173;
                        }
                     }

                     var54 = (String)candidates.get(random.nextInt(candidates.size()));
                  }

                  String idx;
                  VehicleEntity created;
                  label166: {
                     idx = ((String)var54);
                     EntityType var55 = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(idx));
                     Entity var48 = var55 != null ? var55.create((Level)level) : null;
                     created = var48 instanceof VehicleEntity ? (VehicleEntity)var48 : null;
                     if (created != null) {
                        int $i$a$_takeIf_TestAircraftManager$spawn$flight$1 = 0;
                        VehicleEntity it = created.getVehicleType() == VehicleType.AIRPLANE ? created : null;
                        if (it != null) {
                           var56 = it.resolveVehicleFlightStrategy();
                           break label166;
                        }
                     }

                     var56 = null;
                  }

                  VehicleFlightStrategy var51 = var56;
                  FixedWingFlightStrategy flight = var51 instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)var51 : null;
                  if (created != null && flight != null) {
                     vehicle = created;
                     strategy = flight;
                  } else {
                     if (created != null) {
                        created.discard();
                     }

                     candidates.remove(idx);
                     notes.add(idx + " has no fixed-wing flight model");
                     if (index < picks.size()) {
                        picks.set(index, "");
                     }
                  }
               }

               if (vehicle == null || strategy == null) {
                  break;
               }

               Intrinsics.checkNotNull(level);
               Intrinsics.checkNotNull(origin);
               String result = this.place(source, level, player, origin, vehicle, strategy, era, role, distance, bearings[index], $i$f$filter, index, amount);
               if (result == null) {
                  notes.add("slot " + (index + 1) + ": no airspace there");
               } else {
                  destination$iv$iv.add(result);
               }
            }

            if (destination$iv$iv.isEmpty()) {
               int $i$a$_require_TestAircraftManager$spawn$5 = 0;
               String var42 = "No test aircraft spawned"
                  + (notes.isEmpty() ? "" : " (" + CollectionsKt.joinToString(notes, "; ", "", "", -1, "...", null) + ")")
                  + ".";
               throw new IllegalArgumentException(var42.toString());
            } else {
               StringBuilder var39 = new StringBuilder();
               int $i$a$_buildString_TestAircraftManager$spawn$6 = 0;
               var39.append("Spawned " + destination$iv$iv.size() + " " + era.getId() + " " + role.getId() + (destination$iv$iv.size() == 1 ? "" : "s") + ": ");
               var39.append(CollectionsKt.joinToString(destination$iv$iv, ", ", "", "", -1, "...", null));
               var39.append(distance == 0 ? ", right above you." : ", " + distance + " blocks out.");
               var39.append(" They despawn in 5:00, or use /sbw test terminate.");
               if (!notes.isEmpty()) {
                  var39.append(
                     " Skipped: " + CollectionsKt.joinToString(CollectionsKt.distinct(notes), "; ", "", "", -1, "...", null) + "."
                  );
               }

               String var57 = var39.toString();
               Intrinsics.checkNotNullExpressionValue(var57, "toString(...)");
               return var57;
            }
         }
      }
   }

   private final String place(
      CommandSourceStack source,
      ServerLevel level,
      ServerPlayer player,
      Vec3 origin,
      VehicleEntity vehicle,
      FixedWingFlightStrategy strategy,
      TestAircraftRoster.Era era,
      TestAircraftRoster.Role role,
      int distance,
      double bearing,
      int direction,
      int index,
      int amount
   ) {
      Pair var15 = TestAircraftPlacement.INSTANCE.offset(distance, bearing);
      double dx = ((Number)var15.component1()).doubleValue();
      double dz = ((Number)var15.component2()).doubleValue();
      double x = origin.x + dx;
      double z = origin.z + dz;
      BlockPos column = BlockPos.containing(x, origin.y, z);
      if (!level.getWorldBorder().isWithinBounds(column)) {
         vehicle.discard();
         return null;
      } else {
         double terrain = level.getHeight(Types.MOTION_BLOCKING, column.getX(), column.getZ());
         boolean bomber = role == TestAircraftRoster.Role.BOMBER;
         Double var10000 = TestAircraftPlacement.INSTANCE.altitude(origin.y, terrain, bomber, index, amount, level.getMaxBuildHeight());
         if (var10000 != null) {
            net.minecraft.nbt.CompoundTag var46 = null;
            double y = var10000;
            float heading = (float)TestAircraftPlacement.INSTANCE.heading(bearing, distance, direction);
            double speed = TestAircraftPilotLogic.INSTANCE.cruiseSpeed(strategy.getHandling());
            vehicle.moveTo(x, y, z, heading, 0.0F);
            vehicle.applyVehicleFlightAttitude(heading, 0.0F, 0.0F);
            vehicle.setDeltaMovement(Vec3.directionFromRotation(0.0F, heading).scale(speed / 20.0));
            vehicle.setOnGround(false);
            vehicle.setLastDriverUUID("");
            vehicle.setInvulnerable(false);
            TestAircraftManager var45 = this;

            try {
               TestAircraftManager $this$place_u24lambda_u2413 = var45;
               int $i$a$_runCatching_TestAircraftManager$place$1 = 0;
               vehicle.setEnergy(vehicle.getMaxEnergy());
               $this$place_u24lambda_u2413 = (TestAircraftManager)((Object)(Unit.INSTANCE));
            } catch (Throwable var43) {
               Object it = ((Object)(ResultKt.createFailure(var43)));
            }

            if (vehicle.hasFixedWingLandingGear()) {
               vehicle.setGearUp(true);
               vehicle.setSynchedGearRot(1.0F);
            }

            CompoundTag var40;
            String var41;
            String var54;
            label59: {
               vehicle.addTag("sbw_test_aircraft");
               CompoundTag var53 = vehicle.getPersistentData();
               var46 = new CompoundTag();
               var41 = "SbwTestAircraft";
               var40 = var53;
               int $i$a$_also_TestAircraftManager$place$2 = 0;
               var46.putLong("SpawnTick", level.getGameTime());
               if (player != null) {
                  UUID var10002 = player.getUUID();
                  if (var10002 != null) {
                     var54 = var10002.toString();
                     if (var54 != null) {
                        break label59;
                     }
                  }
               }

               var54 = "";
            }

            var46.putString("Anchor", var54);
            var46.putString("Era", era.getId());
            var46.putString("Role", role.getId());
            Unit var42 = Unit.INSTANCE;
            var40.put(var41, (Tag)var46);
            double stagger = 15.0 * index;
            TestAircraftArea area = this.area(origin, distance, stagger, level);
            TestAircraftPilot pilot = new TestAircraftPilot(role == TestAircraftRoster.Role.FIGHTER, random.nextLong(), direction, area);
            TestAircraftManager.Run run = new TestAircraftManager.Run(
               vehicle, level, pilot, player != null ? player.getUUID() : null, origin, level.getGameTime(), distance, stagger
            );
            runs.put(vehicle, run);
            FixedWingExternalPilot.Companion.register(vehicle, pilot);

            try {
               this.updateTickets(run);
               if (!level.addFreshEntity(vehicle)) {
                  int $i$a$_require_TestAircraftManager$place$3 = 0;
                  String var52 = "The server rejected the aircraft spawn.";
                  throw new IllegalArgumentException(var52.toString());
               }

               vehicle.setHealth(vehicle.getMaxHealth());
            } catch (Exception var44) {
               this.remove(run, true);
               throw var44;
            }

            Mod.LOGGER.info("Test aircraft {} spawned by {} at {} {} {}", vehicle.getType().getDescriptionId(), source.getTextName(), (int)x, (int)y, (int)z);
            return vehicle.getType().getDescription().getString();
         } else {
            TestAircraftManager $this$place_u24lambda_u2412 = this;
            int $i$a$_run_TestAircraftManager$place$y$1 = 0;
            vehicle.discard();
            return null;
         }
      }
   }

   private final TestAircraftArea area(Vec3 anchor, int distance, double stagger, ServerLevel level) {
      return new TestAircraftArea(
         anchor.x,
         anchor.y,
         anchor.z,
         TestAircraftPlacement.INSTANCE.orbitRadius(distance),
         TestAircraftPlacement.INSTANCE.leashRadius(distance),
         TestAircraftPilotLogic.INSTANCE.ceiling(anchor.y, level.getMaxBuildHeight()),
         stagger
      );
   }

   @NotNull
   public final String terminate(@NotNull MinecraftServer server) {
      Intrinsics.checkNotNullParameter(server, "server");
      HashSet removed = new HashSet();
      Collection<TestAircraftManager.Run> var10000 = runs.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");

      for (TestAircraftManager.Run run : CollectionsKt.toList(var10000)) {
         if (!run.getVehicle().isRemoved()) {
            removed.add(run.getVehicle().getUUID());
         }

         Intrinsics.checkNotNull(run);
         this.remove(run, true);
      }

      for (ServerLevel level : server.getAllLevels()) {
         Iterable<Entity> var9 = level.getAllEntities();
         Intrinsics.checkNotNullExpressionValue(var9, "getAllEntities(...)");

         for (Entity entity : CollectionsKt.toList(var9)) {
            if (entity.getTags().contains("sbw_test_aircraft") && !entity.isRemoved()) {
               removed.add(entity.getUUID());
               entity.discard();
            }
         }
      }

      return "Removed " + removed.size() + " test aircraft.";
   }

   private final void updateTickets(TestAircraftManager.Run run) {
      VehicleEntity vehicle = run.getVehicle();
      Vec3 motion = vehicle.getDeltaMovement();
      VehicleChunkTicketPolicy var10000 = VehicleChunkTicketPolicy.INSTANCE;
      ServerLevel var10001 = run.getLevel();
      ChunkPos var10002 = vehicle.chunkPosition();
      Intrinsics.checkNotNullExpressionValue(var10002, "chunkPosition(...)");
      boolean covered = var10000.coverage(var10001, var10002) == VehicleChunkTicketPolicy.Coverage.PLAYER_TICKING;
      LinkedHashSet var19;
      if (covered) {
         var19 = new LinkedHashSet();
      } else {
         int[] $this$mapTo$iv = TICKET_AHEAD;
         var destination$iv = new LinkedHashSet();
         int $i$f$mapTo = 0;
         int var9 = 0;

         for (int var10 = $this$mapTo$iv.length; var9 < var10; var9++) {
            int item$iv = $this$mapTo$iv[var9];
            int $i$a$_mapTo_TestAircraftManager$updateTickets$needed$1 = 0;
            destination$iv.add(new ChunkPos(BlockPos.containing((Position)vehicle.position().add(motion.scale(item$iv)))));
         }

         var19 = (LinkedHashSet)destination$iv;
      }

      LinkedHashSet<ChunkPos> needed = var19;

      for (ChunkPos old : SetsKt.minus(run.getTickets(), needed)) {
         run.getLevel().getChunkSource().removeRegionTicket(ticket, old, 2, vehicle.getUUID());
      }

      Iterator var20 = needed.iterator();
      Intrinsics.checkNotNullExpressionValue(var20, "iterator(...)");
      Iterator var16 = var20;

      while (var16.hasNext()) {
         Object var21 = var16.next();
         Intrinsics.checkNotNullExpressionValue(var21, "next(...)");
         ChunkPos pos = (ChunkPos)var21;
         if (!run.getTickets().contains(pos) || run.getLevel().getGameTime() % 20L == 0L) {
            run.getLevel().getChunkSource().addRegionTicket(ticket, pos, 2, vehicle.getUUID());
         }
      }

      run.getTickets().clear();
      run.getTickets().addAll(needed);
   }

   private final void remove(TestAircraftManager.Run run, boolean discard) {
      runs.remove(run.getVehicle());
      FixedWingExternalPilot.Companion.unregister(run.getVehicle());

      for (ChunkPos pos : run.getTickets()) {
         run.getLevel().getChunkSource().removeRegionTicket(ticket, pos, 2, run.getVehicle().getUUID());
      }

      run.getTickets().clear();
      if (discard && !run.getVehicle().isRemoved()) {
         run.getVehicle().discard();
      }
   }

   private final ServerPlayer anchorPlayer(TestAircraftManager.Run run) {
      UUID var10000 = run.getAnchorPlayer();
      if (var10000 != null) {
         UUID it = var10000;
         int $i$a$_let_TestAircraftManager$anchorPlayer$1 = 0;
         ServerPlayer var6 = run.getLevel().getServer().getPlayerList().getPlayer(it);
         if (var6 != null) {
            ServerPlayer var2 = var6;
            $i$a$_let_TestAircraftManager$anchorPlayer$1 = 0;
            return var2.level() == run.getLevel() ? var2 : null;
         }
      }

      return null;
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START && !runs.isEmpty()) {
         Collection<TestAircraftManager.Run> var10000 = runs.values();
         Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");

         for (TestAircraftManager.Run run : CollectionsKt.toList(var10000)) {
            VehicleEntity vehicle = run.getVehicle();
            long now = run.getLevel().getGameTime();
            if (vehicle.isRemoved()) {
               Intrinsics.checkNotNull(run);
               this.remove(run, false);
            } else if (!vehicle.isWreck() && !(vehicle.getHealth() <= 0.0F)) {
               if (TestAircraftPlacement.INSTANCE.expired(run.getSpawnTick(), now)) {
                  Intrinsics.checkNotNull(run);
                  this.remove(run, true);
               } else {
                  ImmutableList var20 = vehicle.passengers;
                  Intrinsics.checkNotNullExpressionValue(vehicle.passengers, "passengers");
                  Iterable $this$any$iv = (Iterable)var20;
                  int $i$f$any = 0;
                  boolean var21;
                  if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                     var21 = false;
                  } else {
                     Iterator it = $this$any$iv.iterator();

                     while (true) {
                        if (!it.hasNext()) {
                           var21 = false;
                           break;
                        }

                        Object element$iv = it.next();
                        Entity itx = (Entity)element$iv;
                        int $i$a$_any_TestAircraftManager$tick$1 = 0;
                        if (itx instanceof Player) {
                           var21 = true;
                           break;
                        }
                     }
                  }

                  if (var21) {
                     vehicle.removeTag("sbw_test_aircraft");
                     vehicle.getPersistentData().remove("SbwTestAircraft");
                     Intrinsics.checkNotNull(run);
                     this.remove(run, false);
                     ServerPlayer var23 = this.anchorPlayer(run);
                     if (var23 != null) {
                        var23.sendSystemMessage(
                           (Component)Component.literal(vehicle.getType().getDescription().getString() + " was boarded and is no longer a test aircraft.")
                        );
                     }
                  } else if (run.getPilot().getFaulted()) {
                     Mod.LOGGER.warn("Test aircraft {} removed: its pilot produced a non-finite command", vehicle.getUUID());
                     Intrinsics.checkNotNull(run);
                     this.remove(run, true);
                  } else {
                     run.setSlowTicks(!vehicle.onGround() && vehicle.getDeltaMovement().length() < 0.2 ? run.getSlowTicks() + 1 : 0);
                     if (run.getSlowTicks() >= 100) {
                        Mod.LOGGER.warn("Test aircraft {} removed: stuck below {} blocks per tick for 5 s", vehicle.getUUID(), 0.2);
                        Intrinsics.checkNotNull(run);
                        this.remove(run, true);
                     } else {
                        Intrinsics.checkNotNull(run);
                        ServerPlayer var22 = this.anchorPlayer(run);
                        if (var22 != null) {
                           ServerPlayer it = var22;
                           int $i$a$_let_TestAircraftManager$tick$2 = 0;
                           run.setAnchor(it.position());
                        }

                        run.getPilot().setArea(this.area(run.getAnchor(), run.getDistance(), run.getStagger(), run.getLevel()));
                        this.updateTickets(run);
                     }
                  }
               }
            } else {
               Long var18 = run.getWreckedAt();
               long var19;
               if (var18 != null) {
                  var19 = var18;
               } else {
                  int $i$a$_also_TestAircraftManager$tick$since$1 = 0;
                  run.setWreckedAt(now);
                  FixedWingExternalPilot.Companion.unregister(vehicle);
                  var19 = now;
               }

               long since = var19;
               if (now - since >= 600L) {
                  Intrinsics.checkNotNull(run);
                  this.remove(run, true);
               } else {
                  Intrinsics.checkNotNull(run);
                  this.updateTickets(run);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_joined_2(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.joined(event);
   }

   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getLevel() instanceof ServerLevel && event.getEntity().getTags().contains("sbw_test_aircraft") && !runs.containsKey(event.getEntity())) {
         event.setCanceled(true);
         event.getEntity().discard();
      }
   }

   @SubscribeEvent
   public static void __sub_stopping_3(@NotNull ServerStoppingEvent event) {
      INSTANCE.stopping(event);
   }

   public final void stopping(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Collection var10000 = runs.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      Iterable $this$forEach$iv = CollectionsKt.toList(var10000);
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         TestAircraftManager.Run it = (TestAircraftManager.Run)element$iv;
         int $i$a$_forEach_TestAircraftManager$stopping$1 = 0;
         TestAircraftManager var8 = INSTANCE;
         Intrinsics.checkNotNull(it);
         var8.remove(it, true);
      }

      runs.clear();
      FixedWingExternalPilot.Companion.clear();
   }

   private static final int ticket$lambda$0(UUID a, UUID b) {
      return a.compareTo(b);
   }

   static {
      int[] var0 = new int[]{0, 1, 2, 5};
      TICKET_AHEAD = var0;
   }

      private static final class Run {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final ServerLevel level;
      @NotNull
      private final TestAircraftPilot pilot;
      @Nullable
      private final UUID anchorPlayer;
      @NotNull
      private Vec3 anchor;
      private final long spawnTick;
      private final int distance;
      private final double stagger;
      @NotNull
      private final Set<ChunkPos> tickets;
      @Nullable
      private Long wreckedAt;
      private int slowTicks;

      public Run(
         @NotNull VehicleEntity vehicle,
         @NotNull ServerLevel level,
         @NotNull TestAircraftPilot pilot,
         @Nullable UUID anchorPlayer,
         @NotNull Vec3 anchor,
         long spawnTick,
         int distance,
         double stagger
      ) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(pilot, "pilot");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         this.vehicle = vehicle;
         this.level = level;
         this.pilot = pilot;
         this.anchorPlayer = anchorPlayer;
         this.anchor = anchor;
         this.spawnTick = spawnTick;
         this.distance = distance;
         this.stagger = stagger;
         this.tickets = new LinkedHashSet<>();
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final ServerLevel getLevel() {
         return this.level;
      }

      @NotNull
      public final TestAircraftPilot getPilot() {
         return this.pilot;
      }

      @Nullable
      public final UUID getAnchorPlayer() {
         return this.anchorPlayer;
      }

      @NotNull
      public final Vec3 getAnchor() {
         return this.anchor;
      }

      public final void setAnchor(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.anchor = var1;
      }

      public final long getSpawnTick() {
         return this.spawnTick;
      }

      public final int getDistance() {
         return this.distance;
      }

      public final double getStagger() {
         return this.stagger;
      }

      @NotNull
      public final Set<ChunkPos> getTickets() {
         return this.tickets;
      }

      @Nullable
      public final Long getWreckedAt() {
         return this.wreckedAt;
      }

      public final void setWreckedAt(@Nullable Long var1) {
         this.wreckedAt = var1;
      }

      public final int getSlowTicks() {
         return this.slowTicks;
      }

      public final void setSlowTicks(int var1) {
         this.slowTicks = var1;
      }
   }
}
