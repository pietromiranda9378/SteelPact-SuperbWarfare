package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSurfaceDamage;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleIndex;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftSurfaceProjectileIndex;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.special.RepairToolItem;
import com.atsuishio.superbwarfare.world.phys.EntityResult;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.text.Charsets;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class AircraftSurfaceTestScenario {
   @NotNull
   public static final AircraftSurfaceTestScenario INSTANCE = new AircraftSurfaceTestScenario();
   private static final UUID identity;
   @Nullable
   private static AircraftSurfaceTestScenario.Run active;

   private AircraftSurfaceTestScenario() {
   }

   private final boolean allowed(ServerPlayer p) {
      MinecraftServer s = p.server;
      int $i$a$_let_AircraftSurfaceTestScenario$allowed$1 = 0;
      return DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")
         && s.isDedicatedServer()
         && !s.usesAuthentication()
         && Intrinsics.areEqual(s.getLocalIp(), "127.0.0.1")
         && s.getPort() == 25579
         && s.getPlayerCount() == 1
         && Intrinsics.areEqual(p.getGameProfile().getName(), "BvpDiagnostics")
         && Intrinsics.areEqual(p.getUUID(), identity)
         && p.getAbilities().instabuild
         && !p.isSpectator()
         && Intrinsics.areEqual(p.level().dimension(), Level.OVERWORLD)
         && Files.isRegularFile(s.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"));
   }

   @SubscribeEvent
   public static void __sub_register_1(@NotNull RegisterCommandsEvent e) {
      INSTANCE.register(e);
   }

   public final void register(@NotNull RegisterCommandsEvent e) {
      Intrinsics.checkNotNullParameter(e, "e");
      LiteralArgumentBuilder root = (LiteralArgumentBuilder)Commands.literal("sbw_aircraft_surface_test")
         .requires(AircraftSurfaceTestScenario::register$lambda$1);
      Pair[] verb = new Pair[]{TuplesKt.to("start", "berts_vehicle_pack:mig_19s"), TuplesKt.to("start_native", "superbwarfare:a_10a")};

      for (Entry var10 : (java.util.Set<Entry>)(java.util.Set)MapsKt.mapOf(verb).entrySet()) {
         String name = (String)var10.getKey();
         String type = (String)var10.getValue();
         root.then(Commands.literal(name).executes(_a0 -> AircraftSurfaceTestScenario.register$lambda$2(type, _a0)));
      }

      String[] var11 = new String[]{"pose", "status", "pilot", "ground_pilot", "land", "repair", "field_repair", "gap", "cancel"};

      for (String name : CollectionsKt.listOf(var11)) {
         root.then(Commands.literal(name).executes(_a0 -> AircraftSurfaceTestScenario.register$lambda$3(name, _a0)));
      }

      String[] var13 = new String[]{"shoot", "probe", "damage"};

      for (String verbx : CollectionsKt.listOf(var13)) {
         LiteralArgumentBuilder branch = Commands.literal(verbx);

         for (ResourceLocation id : AircraftSurfaceModules.ids) {
            branch.then(Commands.literal(id.getPath()).executes(_a0 -> AircraftSurfaceTestScenario.register$lambda$4(verbx, id, _a0)));
         }

         root.then((ArgumentBuilder)branch);
      }

      e.getDispatcher().register(root);
   }

   private final int control(ServerPlayer p, String command, ResourceLocation id) {
      if (active == null) {
         return 0;
      } else {
         AircraftSurfaceTestScenario.Run run = active;
         if (this.allowed(p) && run.getPlayer() == p) {
            byte var5;
            try {
               run.command(command, id);
               var5 = 1;
            } catch (Exception var8) {
               Object[] var7 = new Object[]{"command", command, "reason", var8.getMessage()};
               run.record("COMMAND_REJECTED", var7);
               p.sendSystemMessage((Component)Component.literal("SURFACE rejected: " + var8.getMessage()));
               var5 = 0;
            }

            return var5;
         } else {
            return 0;
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_2(@NotNull ServerTickEvent e) {
      INSTANCE.tick(e);
   }

   public final void tick(@NotNull ServerTickEvent e) {
      Intrinsics.checkNotNullParameter(e, "e");
      if (e.phase == Phase.END) {
         if (active != null) {
            AircraftSurfaceTestScenario.Run run = active;
            int $i$a$_let_AircraftSurfaceTestScenario$tick$1 = 0;

            try {
               run.tick();
            } catch (Exception var5) {
               AircraftSurfaceTestScenario.Run.finish$default(run, "FAILED: " + var5.getMessage(), false, 2, null);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopping_3(@NotNull ServerStoppingEvent e) {
      INSTANCE.stopping(e);
   }

   public final void stopping(@NotNull ServerStoppingEvent e) {
      Intrinsics.checkNotNullParameter(e, "e");
      if (active != null) {
         active.finish("SERVER_STOPPING", true);
      }
   }

   private static final boolean register$lambda$1(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int register$lambda$2(String $type, CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      Intrinsics.checkNotNullParameter($type, "$type");
      ServerPlayer p = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      AircraftSurfaceTestScenario var10000 = INSTANCE;
      Intrinsics.checkNotNull(p);
      if (var10000.allowed(p) && active == null && !EliteDiagnostics.isServerEnabled()) {
         AircraftSurfaceTestScenario.Run run = new AircraftSurfaceTestScenario.Run(p, $type);
         active = run;

         byte var4;
         try {
            run.prepare();
            var4 = 1;
         } catch (Exception var6) {
            AircraftSurfaceTestScenario.Run.finish$default(run, "PREPARE_FAILED: " + var6.getMessage(), false, 2, null);
            var4 = 0;
         }

         return var4;
      } else {
         return 0;
      }
   }

   private static final int register$lambda$3(String $name, CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      Intrinsics.checkNotNullParameter($name, "$name");
      AircraftSurfaceTestScenario var10000 = INSTANCE;
      ServerPlayer var10001 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPlayerOrException(...)");
      return var10000.control(var10001, $name, null);
   }

   private static final int register$lambda$4(String $verb, ResourceLocation $id, CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      Intrinsics.checkNotNullParameter($verb, "$verb");
      Intrinsics.checkNotNullParameter($id, "$id");
      AircraftSurfaceTestScenario var10000 = INSTANCE;
      ServerPlayer var10001 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPlayerOrException(...)");
      return var10000.control(var10001, $verb, $id);
   }

   static {
      byte[] var10000 = "OfflinePlayer:BvpDiagnostics".getBytes(Charsets.UTF_8);
      Intrinsics.checkNotNullExpressionValue(var10000, "getBytes(...)");
      identity = UUID.nameUUIDFromBytes(var10000);
   }

         private static final class Run {
      @NotNull
      private final ServerPlayer player;
      @NotNull
      private final String type;
      private final ServerLevel level;
      private final Vec3 oldPosition;
      private final float oldYaw;
      private final float oldPitch;
      private final boolean oldFlying;
      @NotNull
      private final Vec3 home;
      @NotNull
      private final LinkedHashMap<BlockPos, BlockState> saved;
      @NotNull
      private final List<Entity> owned;
      private VehicleEntity target;
      private VehicleEntity weapon;
      private int ticks;
      private int settle;
      @Nullable
      private ResourceLocation damaging;
      private int damageTicks;
      private boolean repairing;
      private float damageHealth;
      private int shotsWithoutProgress;
      private int actionSequence;
      private boolean capture;
      private boolean frozen;
      @Nullable
      private String finishing;
      private int cleanupTicks;
      @NotNull
      private final LinkedHashMap<UUID, Entity> pending;
      @NotNull
      private final RepairToolItem tool;
      @NotNull
      private final GunData toolData;

      public Run(@NotNull ServerPlayer player, @NotNull String type) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(type, "type");
         this.player = player;
         this.type = type;
         this.level = this.player.serverLevel();
         this.oldPosition = this.player.position();
         this.oldYaw = this.player.getYRot();
         this.oldPitch = this.player.getXRot();
         this.oldFlying = this.player.getAbilities().flying;
         this.home = new Vec3(4200.5, 221.0, 7200.5);
         this.saved = new LinkedHashMap<>();
         this.owned = new ArrayList<>();
         this.actionSequence = 1000000;
         this.pending = new LinkedHashMap<>();
         Object var10001 = ModItems.REPAIR_TOOL.get();
         Intrinsics.checkNotNull(var10001, "null cannot be cast to non-null type com.atsuishio.superbwarfare.item.gun.special.RepairToolItem");
         this.tool = (RepairToolItem)var10001;
         this.toolData = GunData.Companion.from$default(GunData.Companion, new ItemStack((ItemLike)this.tool), null, 2, null);
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      @NotNull
      public final String getType() {
         return this.type;
      }

      public final void record(@NotNull String event, @NotNull Object... fields) {
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(fields, "fields");
         EliteDiagnostics.record((Entity)this.player, "aircraft_surface_test", event, Arrays.copyOf(fields, fields.length));
      }

      private final VehicleEntity spawn(String id, Vec3 pos) {
         Entity var10000 = ((EntityType)BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation(id)).orElseThrow()).create((Level)this.level);
         Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity");
         VehicleEntity vehicle = (VehicleEntity)var10000;
         vehicle.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
         vehicle.addTag("sbw_aircraft_surface_test");
         this.owned.add(vehicle);
         if (!this.level.addFreshEntity(vehicle)) {
            String var4 = "Check failed.";
            throw new IllegalStateException(var4.toString());
         } else {
            UUID var5 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var5, "getUUID(...)");
            EliteDiagnostics.includeServerEntity(var5);
            return vehicle;
         }
      }

      public final void prepare() {
         ServerPlayer var10000 = this.player;
         EliteDiagnostics var10001 = EliteDiagnostics.INSTANCE;
         MinecraftServer var10002 = this.player.server;
         Intrinsics.checkNotNullExpressionValue(this.player.server, "server");
         var10000.sendSystemMessage((Component)Component.literal(var10001.startForEntities(var10002, SetsKt.setOf(this.player.getUUID()))));
         this.capture = EliteDiagnostics.isServerEnabled();
         if (!this.capture) {
            String var6 = "Check failed.";
            throw new IllegalStateException(var6.toString());
         } else {
            this.player.teleportTo(this.level, this.home.x + 15, this.home.y + 6, this.home.z, 90.0F, 15.0F);
            this.player.getAbilities().flying = true;
            this.player.onUpdateAbilities();

            for (int x = -20; x < 21; x++) {
               for (int z = -20; z < 21; z++) {
                  BlockPos pos = BlockPos.containing((Position)this.home.add(x, -2.0, z));
                  if (this.level.getBlockEntity(pos) != null) {
                     int $i$a$_check_AircraftSurfaceTestScenario$Run$prepare$1 = 0;
                     String var7 = "Refuses block entities";
                     throw new IllegalStateException(var7.toString());
                  }

                  this.saved.put(pos, this.level.getBlockState(pos));
                  this.level.setBlock(pos, Blocks.BEDROCK.defaultBlockState(), 3);
               }
            }

            this.target = this.spawn(this.type, this.home);
            Vec3 var10003 = this.home.add(16.0, 0.0, 16.0);
            Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
            this.weapon = this.spawn("superbwarfare:t_90a", var10003);
            VehicleEntity var8 = this.weapon;
            if (this.weapon == null) {
               Intrinsics.throwUninitializedPropertyAccessException("weapon");
               var8 = null;
            }

            var8.canUpdate(false);
            this.settle = 60;
            Object[] var5 = new Object[6];
            var5[0] = "vehicle";
            VehicleEntity var10004 = this.target;
            if (this.target == null) {
               Intrinsics.throwUninitializedPropertyAccessException("target");
               var10004 = null;
            }

            var5[1] = var10004.getUUID();
            var5[2] = "type";
            var5[3] = this.type;
            var5[4] = "home";
            var5[5] = this.home;
            this.record("PREPARED", var5);
         }
      }

      public final void command(@NotNull String command, @Nullable ResourceLocation id) {
         Intrinsics.checkNotNullParameter(command, "command");
         if (Intrinsics.areEqual(command, "cancel")) {
            finish$default(this, "CANCELLED", false, 2, null);
         } else if (!this.resolveOwned()) {
            int $i$a$_check_AircraftSurfaceTestScenario$Run$command$1 = 0;
            String var18 = "Owned aircraft/weapon residency pending";
            throw new IllegalStateException(var18.toString());
         } else {
            boolean var35 = false;
            VehicleEntity var10000 = this.target;
            if (this.target == null) {
               Intrinsics.throwUninitializedPropertyAccessException("target");
               var10000 = null;
            }

            label335: {
               if (!var10000.isRemoved()) {
                  var10000 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10000 = null;
                  }

                  if (!var10000.isWreck()) {
                     var35 = true;
                     break label335;
                  }
               }

               var35 = false;
            }

            if (!var35) {
               int $i$a$_check_AircraftSurfaceTestScenario$Run$command$2 = 0;
               String var16 = "Target unavailable; cancel and restart";
               throw new IllegalStateException(var16.toString());
            } else {
               switch (command.hashCode()) {
                  case -1367724422:
                     if (command.equals("cancel")) {
                        finish$default(this, "CANCELLED", false, 2, null);
                     }
                     break;
                  case -1339126929:
                     if (command.equals("damage")) {
                        if (this.settle != 0 || this.player.isPassenger()) {
                           String var32 = "Check failed.";
                           throw new IllegalStateException(var32.toString());
                        }

                        if (id == null) {
                           String var14 = "Required value was null.";
                           throw new IllegalArgumentException(var14.toString());
                        }

                        this.damaging = id;
                        this.damageTicks = 0;
                        this.repairing = false;
                        VehicleEntity var67 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var67 = null;
                        }

                        VehicleModuleState var68 = var67.getVehicleModuleState(id);
                        if (var68 == null) {
                           String var31 = "Required value was null.";
                           throw new IllegalArgumentException(var31.toString());
                        }

                        this.damageHealth = var68.getHealth();
                        this.shotsWithoutProgress = 0;
                     }
                     break;
                  case -934535283:
                     if (command.equals("repair")) {
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        if (!var10000.onGround()) {
                           int $i$a$_check_AircraftSurfaceTestScenario$Run$command$4 = 0;
                           String var30 = "Repair requires actual ground contact; use land first";
                           throw new IllegalStateException(var30.toString());
                        }

                        this.damaging = null;
                        this.repairing = true;
                     }
                     break;
                  case -892481550:
                     if (command.equals("status")) {
                        this.status();
                     }
                     break;
                  case 102102:
                     if (command.equals("gap")) {
                        if (this.settle != 0 || this.player.isPassenger()) {
                           String var28 = "Check failed.";
                           throw new IllegalStateException(var28.toString());
                        }

                        this.fire(null, true, false);
                     }
                     break;
                  case 3314155:
                     if (command.equals("land")) {
                        this.player.stopRiding();
                        this.damaging = null;
                        this.repairing = false;
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.moveTo(this.home.x, this.home.y + 1, this.home.z, 0.0F, 0.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.applyVehicleFlightAttitude(0.0F, 0.0F, 0.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setDeltaMovement(Vec3.ZERO);
                        this.frozen = false;
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.canUpdate(true);
                        this.settle = 80;
                        this.player.teleportTo(this.level, this.home.x + 15, this.home.y + 6, this.home.z, 90.0F, 15.0F);
                     }
                     break;
                  case 3446929:
                     if (command.equals("pose")) {
                        if (this.settle != 0 || this.repairing || this.damaging != null) {
                           String var27 = "Check failed.";
                           throw new IllegalStateException(var27.toString());
                        }

                        this.frozen = true;
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.canUpdate(false);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.applyVehicleFlightAttitude(25.0F, 12.0F, 30.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setFlap2LRot(20.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setFlap2LRotO(20.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setFlap2RRot(-20.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setFlap2RRotO(-20.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setFlap3Rot(15.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setFlap3RotO(15.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.updateOBB();
                        VehicleEntity var66 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var66 = null;
                        }

                        AircraftSurfaceProjectileIndex.INSTANCE.update(var66);
                        Object[] var13 = new Object[]{"yaw", 25, "pitch", 12, "roll", 30, "native_elevator_left", 20, "native_elevator_right", -20};
                        this.record("POSE", var13);
                     }
                     break;
                  case 106669752:
                     if (command.equals("pilot")) {
                        this.damaging = null;
                        this.repairing = false;
                        this.frozen = false;
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.canUpdate(true);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.moveTo(this.home.x, this.home.y + 80, this.home.z, 0.0F, 0.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.applyVehicleFlightAttitude(0.0F, 0.0F, 0.0F);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setDeltaMovement(new Vec3(0.0, 0.0, 4.0));
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.setOnGround(false);
                        VehicleEntity var65 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var65 = null;
                        }

                        if (!this.player.startRiding(var65, true)) {
                           String var26 = "Check failed.";
                           throw new IllegalStateException(var26.toString());
                        }

                        Object[] var12 = new Object[]{"vehicle", null};
                        VehicleEntity var72 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var72 = null;
                        }

                        var12[1] = var72.getUUID();
                        this.record("PILOT", var12);
                     }
                     break;
                  case 106940336:
                     if (command.equals("probe")) {
                        if (this.settle != 0 || this.player.isPassenger()) {
                           String var25 = "Check failed.";
                           throw new IllegalStateException(var25.toString());
                        }

                        if (id == null) {
                           String var11 = "Required value was null.";
                           throw new IllegalArgumentException(var11.toString());
                        }

                        this.fire(id, false, true);
                     }
                     break;
                  case 109413407:
                     if (command.equals("shoot")) {
                        if (this.settle != 0 || this.player.isPassenger()) {
                           String var24 = "Check failed.";
                           throw new IllegalStateException(var24.toString());
                        }

                        if (id == null) {
                           String var10 = "Required value was null.";
                           throw new IllegalArgumentException(var10.toString());
                        }

                        this.fire(id, false, false);
                     }
                     break;
                  case 177758720:
                     if (command.equals("ground_pilot")) {
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        if (!var10000.onGround()) {
                           int $i$a$_check_AircraftSurfaceTestScenario$Run$command$3 = 0;
                           String var23 = "Ground pilot requires actual ground contact";
                           throw new IllegalStateException(var23.toString());
                        }

                        this.damaging = null;
                        this.repairing = false;
                        this.frozen = false;
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        var10000.canUpdate(true);
                        VehicleEntity var64 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var64 = null;
                        }

                        if (!this.player.startRiding(var64, true)) {
                           String var21 = "Check failed.";
                           throw new IllegalStateException(var21.toString());
                        }

                        Object[] var9 = new Object[]{"vehicle", null};
                        VehicleEntity var10004 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10004 = null;
                        }

                        var9[1] = var10004.getUUID();
                        this.record("GROUND_PILOT", var9);
                     }
                     break;
                  case 236932722:
                     if (command.equals("field_repair")) {
                        boolean var38 = false;
                        Entity var36 = this.player.getVehicle();
                        VehicleEntity var10001 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10001 = null;
                        }

                        label323: {
                           if (var36 == var10001) {
                              var10000 = this.target;
                              if (this.target == null) {
                                 Intrinsics.throwUninitializedPropertyAccessException("target");
                                 var10000 = null;
                              }

                              if (var10000.onGround()) {
                                 var38 = true;
                                 break label323;
                              }
                           }

                           var38 = false;
                        }

                        if (!var38) {
                           int $i$a$_check_AircraftSurfaceTestScenario$Run$command$5 = 0;
                           String var20 = "Requires grounded mounted fixture pilot";
                           throw new IllegalStateException(var20.toString());
                        }

                        ResourceLocation action = new ResourceLocation("berts_vehicle_pack", "field_repair");
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        Player var62 = (Player)this.player;
                        VehicleEntity var10002 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10002 = null;
                        }

                        int var69 = var10002.getId();
                        this.actionSequence++;
                        boolean pressed = var10000.requestVehicleActionInput(var62, var69, action, this.actionSequence, true);
                        var10000 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10000 = null;
                        }

                        Player var63 = (Player)this.player;
                        var10002 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10002 = null;
                        }

                        int var71 = var10002.getId();
                        this.actionSequence++;
                        boolean released = var10000.requestVehicleActionInput(var63, var71, action, this.actionSequence, false);
                        Object[] var7 = new Object[]{"pressed_accepted", pressed, "released_accepted", released};
                        this.record("FIELD_REPAIR_INPUT", var7);
                        if (!pressed || !released) {
                           int $i$a$_check_AircraftSurfaceTestScenario$Run$command$6 = 0;
                           String var33 = "Production action input rejected";
                           throw new IllegalStateException(var33.toString());
                        }
                     }
               }
            }
         }
      }

      private final void fire(ResourceLocation id, boolean gap, boolean small) {
         Vec3 var39;
         if (gap) {
            Iterable $this$map$iv = (Iterable)(new IntRange(2, 12));
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;
            Iterator name = $this$map$iv.iterator();

            while (name.hasNext()) {
               int item$iv$iv = ((IntIterator)name).nextInt();
               int $i$a$_map_AircraftSurfaceTestScenario$Run$fire$center$1 = 0;
               destination$iv$iv.add(this.home.add(item$iv$iv, 5.0, -item$iv$iv));
            }

            $this$map$iv = (List)destination$iv$iv;
            $i$f$map = 0;
            Iterator direction = $this$map$iv.iterator();

            Vec3 var10001;
            Vec3 var10002;
            Vec3 _pFound = null;
            VehicleEntity _tgt = null;
            do {
               _tgt = null;
               if (!direction.hasNext()) {
                  throw new NoSuchElementException("Collection contains no element matching the predicate.");
               }

               Object _elem_861 = direction.next();
               Vec3 p = (Vec3)_elem_861;
               _pFound = p;
               int $i$a$_first_AircraftSurfaceTestScenario$Run$fire$center$2 = 0;
               _tgt = this.target;
               if (this.target == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("target");
                  _tgt = null;
               }

               var10001 = p.add(0.0, 0.0, -6.0);
               Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
               var10002 = p.add(0.0, 0.0, 6.0);
               Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
            } while (AircraftSurfaceModules.clipProjectile(_tgt, var10001, var10002) != null);

            var39 = _pFound;
         } else {
            VehicleEntity var40 = this.target;
            if (this.target == null) {
               Intrinsics.throwUninitializedPropertyAccessException("target");
               var40 = null;
            }

            if (id == null) {
               String var24 = "Required value was null.";
               throw new IllegalArgumentException(var24.toString());
            }

            var39 = AircraftSurfaceModules.smokePosition(var40, id, 1.0F);
            if (var39 == null) {
               throw new IllegalStateException(("No surface geometry " + id).toString());
            }
         }

         Vec3 center = var39;
         if (gap) {
            var39 = new Vec3(0.0, 0.0, -1.0);
         } else {
            VehicleEntity var51 = this.target;
            if (this.target == null) {
               Intrinsics.throwUninitializedPropertyAccessException("target");
               var51 = null;
            }

            var39 = center.subtract(var51.position()).normalize();
         }

         Vec3 outward = var39;
         Vec3 muzzle = center.add(outward.scale(6.0));
         Vec3 direction = outward.scale(-1.0);
         VehicleEntity var42 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var42 = null;
         }

         Intrinsics.checkNotNull(muzzle);
         Intrinsics.checkNotNull(center);
         ProjectileCollisionTarget.Hit contact = var42.clipProjectile(muzzle, center);
         ResourceLocation var44;
         if (contact != null) {
            int $i$a$_let_AircraftSurfaceTestScenario$Run$fire$predicted$1 = 0;
            AircraftSurfaceModules var43 = AircraftSurfaceModules.INSTANCE;
            VehicleEntity var52 = this.target;
            if (this.target == null) {
               Intrinsics.throwUninitializedPropertyAccessException("target");
               var52 = null;
            }

            Vec3 var10003 = contact.point();
            Intrinsics.checkNotNullExpressionValue(var10003, "point(...)");
            Intrinsics.checkNotNull(direction);
            var44 = var43.contactModule(var52, muzzle, var10003, direction);
         } else {
            var44 = null;
         }

         ResourceLocation predicted = var44;
         Object[] var31 = new Object[]{"surface", id, "predicted_surface", predicted, "hit", contact != null ? contact.point() : null, "aim", center};
         this.record("SHOT_PREFLIGHT", var31);
         String name = small ? "MachineGun" : "Cannon";
         VehicleEntity var45 = this.weapon;
         if (this.weapon == null) {
            Intrinsics.throwUninitializedPropertyAccessException("weapon");
            var45 = null;
         }

         var45.modifyGunData(name, AircraftSurfaceTestScenario.Run::fire$lambda$10);
         VehicleEntity var46 = this.weapon;
         if (this.weapon == null) {
            Intrinsics.throwUninitializedPropertyAccessException("weapon");
            var46 = null;
         }

         GunData var47 = var46.getGunData(name);
         if (var47 == null) {
            throw new IllegalStateException(("Missing " + name).toString());
         } else {
            GunData gun = var47;
            Object[] var34 = new Object[12];
            var34[0] = "surface";
            var34[1] = id;
            var34[2] = "gap";
            var34[3] = gap;
            var34[4] = "hull";
            VehicleEntity var10004 = this.target;
            if (this.target == null) {
               Intrinsics.throwUninitializedPropertyAccessException("target");
               var10004 = null;
            }

            var34[5] = var10004.getHealth();
            var34[6] = "states";
            var34[7] = this.states();
            var34[8] = "muzzle";
            var34[9] = muzzle;
            var34[10] = "aim";
            var34[11] = center;
            this.record("BEFORE_SHOT", var34);
            VehicleEntity var48 = this.weapon;
            if (this.weapon == null) {
               Intrinsics.throwUninitializedPropertyAccessException("weapon");
               var48 = null;
            }

            VehicleMuzzleFrame var49 = var48.resolveMuzzleFrame(name, 1.0F);
            if (var49 == null) {
               throw new IllegalStateException(("No muzzle frame for weapon " + name).toString());
            } else {
               VehicleMuzzleFrame frame = var49;
               ShootParameters var53;
               VehicleEntity var54 = this.weapon;
               if (this.weapon == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("weapon");
                  var54 = null;
               }

               Entity var55 = var54;
               Entity var56 = (Entity)this.player;
               ServerLevel var10005 = this.level;
               Intrinsics.checkNotNullExpressionValue(this.level, "level");
               Intrinsics.checkNotNull(direction);
               var53 = new ShootParameters(var55, var56, var10005, muzzle, direction, gun, 0.0, true, null, null, true, null, null, frame.getFrameReference(), null, null, null);
               ShotResult shot = gun.shootWithResult(var53);
               if (!shot.isAccepted()) {
                  int $i$a$_check_AircraftSurfaceTestScenario$Run$fire$2 = 0;
                  String var38 = "Shot rejected " + shot.getReason();
                  throw new IllegalStateException(var38.toString());
               } else {
                  for (UUID uuid : shot.getSpawnedProjectileIds()) {
                     Entity var18 = this.level.getEntity(uuid);
                     Projectile var50 = var18 instanceof Projectile ? (Projectile)var18 : null;
                     if ((var18 instanceof Projectile ? (Projectile)var18 : null) == null) {
                        throw new IllegalStateException("Missing projectile".toString());
                     }

                     Projectile entity = var50;
                     this.owned.add(entity);
                     EliteDiagnostics.includeServerEntity(uuid);
                     Object[] var17 = new Object[10];
                     var17[0] = "projectile";
                     var17[1] = uuid;
                     var17[2] = "target";
                     var10004 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var10004 = null;
                     }

                     var17[3] = var10004.getUUID();
                     var17[4] = "surface";
                     var17[5] = id;
                     var17[6] = "gap";
                     var17[7] = gap;
                     var17[8] = "small";
                     var17[9] = small;
                     this.record("SHOT", var17);
                  }
               }
            }
         }
      }

      private final String states() {
         return CollectionsKt.joinToString((Iterable)AircraftSurfaceModules.ids, ";", "", "", -1, "...", _a0 -> AircraftSurfaceTestScenario.Run.states$lambda$12(this, (ResourceLocation)_a0));
      }

      private final void status() {
         VehicleEntity var10001 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10001 = null;
         }

         FixedWingSurfaceDamage damage = FixedWingSurfaceDamage.Companion.from(var10001);
         VehicleEntity var10000 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10000 = null;
         }

         VehicleFlightInstrumentSnapshot flight = var10000.getVehicleFlightInstrumentSnapshot(1.0F);
         Object[] var3 = new Object[26];
         var3[0] = "vehicle";
         VehicleEntity var10004 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10004 = null;
         }

         var3[1] = var10004.getUUID();
         var3[2] = "hull";
         var10004 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10004 = null;
         }

         var3[3] = var10004.getHealth();
         var3[4] = "modules";
         var3[5] = this.states();
         var3[6] = "grounded";
         var10004 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10004 = null;
         }

         var3[7] = var10004.onGround();
         var3[8] = "position";
         var10004 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10004 = null;
         }

         var3[9] = var10004.position();
         var3[10] = "roll";
         var10004 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10004 = null;
         }

         var3[11] = var10004.getRoll();
         var3[12] = "pitch";
         var10004 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10004 = null;
         }

         var3[13] = var10004.getXRot();
         var3[14] = "yaw";
         var10004 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10004 = null;
         }

         var3[15] = var10004.getYRot();
         var3[16] = "roll_authority";
         var3[17] = damage.getRollAuthority();
         var3[18] = "pitch_authority";
         var3[19] = damage.getPitchAuthority();
         var3[20] = "yaw_authority";
         var3[21] = damage.getYawAuthority();
         var3[22] = "roll_bias";
         var3[23] = damage.getRollBiasDegreesPerSecond();
         var3[24] = "flight";
         var3[25] = flight.encode();
         this.record("STATE", var3);
         ServerPlayer var4 = this.player;
         var10001 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10001 = null;
         }

         float var6 = var10001.getHealth();
         VehicleEntity var10002 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10002 = null;
         }

         var4.sendSystemMessage((Component)Component.literal("SURFACE hull=" + var6 + " ground=" + var10002.onGround() + " " + this.states()));
      }

      private final boolean resolveOwned() {
         if (this.target != null && this.weapon != null) {
            VehicleEntity var10001 = this.target;
            if (this.target == null) {
               Intrinsics.throwUninitializedPropertyAccessException("target");
               var10001 = null;
            }

            VehicleEntity var10000 = resolveOwned$current(this, var10001, "target");
            if (var10000 == null) {
               return false;
            } else {
               VehicleEntity currentTarget = var10000;
               var10001 = this.weapon;
               if (this.weapon == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("weapon");
                  var10001 = null;
               }

               var10000 = resolveOwned$current(this, var10001, "weapon");
               if (var10000 == null) {
                  return false;
               } else {
                  VehicleEntity currentWeapon = var10000;
                  this.target = currentTarget;
                  this.weapon = currentWeapon;
                  var10000 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10000 = null;
                  }

                  var10000.canUpdate(!this.frozen);
                  var10000 = this.weapon;
                  if (this.weapon == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("weapon");
                     var10000 = null;
                  }

                  var10000.canUpdate(false);
                  var10000 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10000 = null;
                  }

                  if (!var10000.isRemoved()) {
                     var10000 = this.weapon;
                     if (this.weapon == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("weapon");
                        var10000 = null;
                     }

                     if (!var10000.isRemoved()) {
                        return true;
                     }
                  }

                  return false;
               }
            }
         } else {
            return false;
         }
      }

      public final void tick() {
         if (this.finishing != null) {
            this.cleanup(false);
         } else {
            int $this$all$iv = this.ticks++;
            if (!AircraftSurfaceTestScenario.INSTANCE.allowed(this.player) || this.ticks > 6000) {
               finish$default(this, "GATE_OR_TIMEOUT", false, 2, null);
            } else if (this.resolveOwned()) {
               if (this.settle > 0) {
                  this.settle += -1;
                  if (this.settle == 0) {
                     this.frozen = true;
                     VehicleEntity var10000 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var10000 = null;
                     }

                     var10000.canUpdate(false);
                     this.status();
                  }
               }

               if (this.ticks % 20 == 0) {
                  this.status();
               }

               label147:
               if (this.damaging != null) {
                  ResourceLocation id = this.damaging;
                  int $i$a$_let_AircraftSurfaceTestScenario$Run$tick$1 = 0;
                  VehicleEntity var18 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var18 = null;
                  }

                  VehicleModuleState var19 = var18.getVehicleModuleState(id);
                  float health = var19 != null ? var19.getHealth() : 0.0F;
                  if (health < this.damageHealth) {
                     this.damageHealth = health;
                     this.shotsWithoutProgress = 0;
                  }

                  var18 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var18 = null;
                  }

                  if (!var18.isWreck()) {
                     var18 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var18 = null;
                     }

                     if (!AircraftSurfaceModules.damaged(var18, id)) {
                        this.damageTicks++;
                        if (this.damageTicks <= 1200 && this.shotsWithoutProgress < 3) {
                           if (this.ticks % 3 == 0) {
                              this.fire(id, false, true);
                              int var16 = this.shotsWithoutProgress++;
                           }
                           break label147;
                        }
                     }
                  }

                  Object[] var6 = new Object[8];
                  var6[0] = "surface";
                  var6[1] = id;
                  var6[2] = "destroyed";
                  VehicleEntity var10004 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10004 = null;
                  }

                  var6[3] = AircraftSurfaceModules.damaged(var10004, id);
                  var6[4] = "ticks";
                  var6[5] = this.damageTicks;
                  var6[6] = "no_progress";
                  var6[7] = this.shotsWithoutProgress >= 3;
                  this.record("DAMAGE_STOP", var6);
                  this.damaging = null;
                  this.status();
               }

               if (this.repairing) {
                  VehicleEntity var22 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var22 = null;
                  }

                  if (!var22.onGround()) {
                     int $i$a$_check_AircraftSurfaceTestScenario$Run$tick$2 = 0;
                     String var12 = "Lost ground during tool repair";
                     throw new IllegalStateException(var12.toString());
                  }

                  RepairToolItem var23 = this.tool;
                  Entity var10001 = (Entity)this.player;
                  ServerLevel var10002 = this.level;
                  GunData var10003 = this.toolData;
                  EntityResult var31;
                  VehicleEntity var10006 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10006 = null;
                  }

                  Entity var32 = var10006;
                  VehicleEntity var10007 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10007 = null;
                  }

                  Vec3 var34 = var10007.position();
                  Intrinsics.checkNotNullExpressionValue(var34, "position(...)");
                  var31 = new EntityResult(var32, var34, false, false, null);
                  Vec3 var10005 = this.player.position();
                  var10006 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10006 = null;
                  }

                  var23.onRayHitEntity(var10001, var10002, var10003, var31, var10005, var10006.position().subtract(this.player.position()).normalize());
                  var $this$all$ivx = AircraftSurfaceModules.ids;
                  int $i$f$all = 0;
                  boolean var27;
                  if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                     var27 = true;
                  } else {
                     label169: {
                        for (Object element$iv : $this$all$ivx) {
                           ResourceLocation idx = (ResourceLocation)element$iv;
                           int $i$a$_all_AircraftSurfaceTestScenario$Run$tick$3 = 0;
                           var22 = this.target;
                           if (this.target == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("target");
                              var22 = null;
                           }

                           VehicleModuleState var25 = var22.getVehicleModuleState(idx);
                           boolean var26;
                           if (var25 != null) {
                              VehicleModuleState it = var25;
                              int $i$a$_let_AircraftSurfaceTestScenario$Run$tick$3$1 = 0;
                              var26 = !it.getDestroyed() && it.getHealth() >= it.getMaxHealth();
                           } else {
                              var26 = true;
                           }

                           if (!var26) {
                              var27 = false;
                              break label169;
                           }
                        }

                        var27 = true;
                     }
                  }

                  if (var27) {
                     var22 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var22 = null;
                     }

                     float var29 = var22.getHealth();
                     VehicleEntity var30 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var30 = null;
                     }

                     if (var29 >= var30.getMaxHealth()) {
                        this.repairing = false;
                        Object[] var10 = new Object[]{"modules", this.states()};
                        this.record("TOOL_REPAIR_COMPLETE", var10);
                        this.status();
                     }
                  }
               }
            }
         }
      }

      public final void finish(@NotNull String reason, boolean force) {
         Intrinsics.checkNotNullParameter(reason, "reason");
         if (AircraftSurfaceTestScenario.active == this) {
            if (this.finishing == null) {
               this.finishing = reason;
               this.player.stopRiding();
               Iterable $this$forEach$iv = this.owned;
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  Entity it = (Entity)element$iv;
                  int $i$a$_forEach_AircraftSurfaceTestScenario$Run$finish$1 = 0;
                  this.pending.put(it.getUUID(), it);
               }
            }

            this.cleanup(force);
         }
      }

      // $VF: synthetic method
      public static void finish$default(AircraftSurfaceTestScenario.Run var0, String var1, boolean var2, int var3, Object var4) {
         if ((var3 & 2) != 0) {
            var2 = false;
         }

         var0.finish(var1, var2);
      }

      private final void cleanup(boolean force) {
         int iterator = this.cleanupTicks++;
         Iterator iteratorx = this.pending.entrySet().iterator();

         while (iteratorx.hasNext()) {
            Object var10000 = iteratorx.next();
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            Entry $this$forEach$iv = (Entry)var10000;
            var10000 = $this$forEach$iv.getKey();
            Intrinsics.checkNotNullExpressionValue(var10000, "component1(...)");
            UUID id = (UUID)var10000;
            var10000 = $this$forEach$iv.getValue();
            Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
            Entity previous = (Entity)var10000;
            var10000 = this.level.getEntity(id);
            if (var10000 == null) {
               int $i$a$_takeIf_AircraftSurfaceTestScenario$Run$cleanup$entity$1 = 0;
               var10000 = !previous.isRemoved() ? previous : null;
            }

            Entity entity = (Entity)var10000;
            if (entity != null || (previous.removalReason != null ? previous.removalReason.shouldDestroy() : false) || !force) {
               if (entity == null && (previous.removalReason != null ? !previous.removalReason.shouldDestroy() : true) && !force) {
                  ChunkPos chunk = previous.chunkPosition();
                  this.level.getChunk(chunk.x, chunk.z);
                  entity = this.level.getEntity(id);
                  if (entity == null) {
                     if (this.cleanupTicks < 3 || !this.level.areEntitiesLoaded(chunk.toLong())) {
                        continue;
                     }

                     if (previous instanceof VehicleEntity) {
                        var10000 = FarVehicleIndex.Companion;
                        ServerLevel var10001 = this.level;
                        Intrinsics.checkNotNullExpressionValue(this.level, "level");
                        if (((FarVehicleIndex.Companion)var10000).get(var10001).getPositions().containsKey(id)) {
                           continue;
                        }
                     }
                  }
               }

               if (entity != null && !entity.isRemoved()) {
                  entity.discard();
               }

               iteratorx.remove();
            }
         }

         if (this.pending.isEmpty() || this.cleanupTicks >= 200 || force) {
            AircraftSurfaceTestScenario.active = null;
            Map $this$forEach$ivx = this.saved;
            int $i$f$forEach = 0;

            for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)$this$forEach$ivx.entrySet()) {
               int $i$a$_forEach_AircraftSurfaceTestScenario$Run$cleanup$1 = 0;
               BlockPos pos = (BlockPos)element$iv.getKey();
               BlockState state = (BlockState)element$iv.getValue();
               this.level.setBlock(pos, state, 3);
            }

            this.player.teleportTo(this.level, this.oldPosition.x, this.oldPosition.y, this.oldPosition.z, this.oldYaw, this.oldPitch);
            this.player.getAbilities().flying = this.oldFlying;
            this.player.onUpdateAbilities();
            Object[] var13 = new Object[]{
               "reason", this.finishing, "owned", this.owned.size(), "cleanup_complete", this.pending.isEmpty(), "cleanup_pending", null, null, null
            };
            Set var10004 = this.pending.keySet();
            Intrinsics.checkNotNullExpressionValue(var10004, "<get-keys>(...)");
            var13[7] = CollectionsKt.joinToString(var10004, ",", "", "", -1, "...", null);
            var13[8] = "cleanup_ticks";
            var13[9] = this.cleanupTicks;
            this.record("FINISHED", var13);
            if (this.capture) {
               ServerPlayer var22 = this.player;
               EliteDiagnostics var23 = EliteDiagnostics.INSTANCE;
               MinecraftServer var10002 = this.player.server;
               Intrinsics.checkNotNullExpressionValue(this.player.server, "server");
               var22.sendSystemMessage((Component)Component.literal(var23.stop(var10002)));
            }
         }
      }

      private static final void fire$lambda$10(GunData gun) {
         Intrinsics.checkNotNullParameter(gun, "gun");
         gun.resetStatus();
         gun.reload.setPendingProgressPercent(0);
         gun.ammo.set(10);
         gun.virtualAmmo.set(100);
         gun.selectedAmmoType.set(0);
         gun.projectileBeltPhase.set(0);
         gun.fireIndex.reset();
      }

      private static final CharSequence states$lambda$12(AircraftSurfaceTestScenario.Run this$0, ResourceLocation id) {
         Intrinsics.checkNotNullParameter(this$0, "this$0");
         Intrinsics.checkNotNullParameter(id, "id");
         VehicleEntity var10000 = this$0.target;
         if (this$0.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10000 = null;
         }

         VehicleModuleState s = var10000.getVehicleModuleState(id);
         return id + ":" + (s != null ? s.getHealth() : null) + "/" + (s != null ? s.getMaxHealth() : null) + ":" + (s != null ? s.getDestroyed() : null);
      }

      private static final VehicleEntity resolveOwned$current(AircraftSurfaceTestScenario.Run this$0, VehicleEntity previous, String role) {
         Entity var5 = this$0.level.getEntity(previous.getUUID());
         VehicleEntity var10000 = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
         if ((var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null) == null) {
            return null;
         } else {
            VehicleEntity live = var10000;
            if (!live.getTags().contains("sbw_aircraft_surface_test")) {
               int $i$a$_check_AircraftSurfaceTestScenario$Run$resolveOwned$current$1 = 0;
               String var7 = "Owned " + role + " lost fixture tag";
               throw new IllegalStateException(var7.toString());
            } else {
               if (live != previous) {
                  this$0.owned.add(live);
                  Object[] var4 = new Object[]{
                     "role", role, "entity", live.getUUID(), "position", live.position(), "previous_removal", previous.removalReason, "age", live.tickCount
                  };
                  this$0.record("OWNED_REBOUND", var4);
               }

               return live;
            }
         }
      }
   }
}
