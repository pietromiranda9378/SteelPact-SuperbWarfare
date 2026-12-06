package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleIndex;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion;
import com.atsuishio.superbwarfare.api.weapon.ShotFrameReference;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolution;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionStatus;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltRound;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.SpreadBuilder;
import kotlin.ranges.IntRange;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class FarProjectileTestScenario {
   @NotNull
   public static final FarProjectileTestScenario INSTANCE = new FarProjectileTestScenario();
   private static final int X = 4104;
   private static final int Z = 6152;
   private static final int Y = 220;
   private static final int DISTANCE = 512;
   private static final UUID identity;
   @Nullable
   private static FarProjectileTestScenario.Run active;

   private FarProjectileTestScenario() {
   }

   private final boolean allowed(ServerPlayer player) {
      MinecraftServer server = player.server;
      return DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")
         && server.isDedicatedServer()
         && !server.usesAuthentication()
         && Intrinsics.areEqual(server.getLocalIp(), "127.0.0.1")
         && server.getPort() == 25579
         && server.getPlayerCount() == 1
         && Intrinsics.areEqual(player.getGameProfile().getName(), "BvpDiagnostics")
         && Intrinsics.areEqual(player.getUUID(), identity)
         && player.getAbilities().instabuild
         && !player.isSpectator()
         && Intrinsics.areEqual(player.level().dimension(), Level.OVERWORLD)
         && Files.isRegularFile(server.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"));
   }

   @SubscribeEvent
   public static void __sub_register_1(@NotNull RegisterCommandsEvent event) {
      INSTANCE.register(event);
   }

   public final void register(@NotNull RegisterCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LiteralArgumentBuilder command = (LiteralArgumentBuilder)Commands.literal("sbw_far_projectile_test")
         .requires(FarProjectileTestScenario::register$lambda$0);
      String[] kind = new String[]{"cannon", "bullet", "rocket", "aircraft_cannon", "aircraft_tracer", "aircraft_tracer_remote", "aircraft_tracer_pause"};

      for (String kindx : CollectionsKt.listOf(kind)) {
         LiteralArgumentBuilder branch = Commands.literal(kindx);
         String[] cover = new String[]{"clear", "wall", "denied"};

         for (String coverx : CollectionsKt.listOf(cover)) {
            branch.then(Commands.literal(coverx).executes(_a0 -> FarProjectileTestScenario.register$lambda$1(kindx, coverx, _a0)));
         }

         if (Intrinsics.areEqual(kindx, "bullet")) {
            branch.then(Commands.literal("aircraft").executes(_a0 -> FarProjectileTestScenario.register$lambda$2(kindx, _a0)));
         }

         command.then((ArgumentBuilder)branch);
      }

      command.then(Commands.literal("cancel").executes(FarProjectileTestScenario::register$lambda$3));
      event.getDispatcher().register(command);
   }

   @JvmStatic
   @JvmOverloads
   public static final int start(@NotNull ServerPlayer player, @NotNull String kind, boolean wall, boolean denied, boolean aircraft) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(kind, "kind");
      if (INSTANCE.allowed(player)) {
         String[] run = new String[]{"cannon", "bullet", "rocket", "aircraft_cannon", "aircraft_tracer", "aircraft_tracer_remote", "aircraft_tracer_pause"};
         if (CollectionsKt.listOf(run).contains(kind)) {
            if (active == null && !EliteDiagnostics.isServerEnabled()) {
               if (FarTerrainServer.INSTANCE.radius(player) < 536) {
                  player.sendSystemMessage(
                     (Component)Component.literal("FAR_PROJECTILE requires far radius>=536 (client/server view distance>=12); settings unchanged")
                  );
                  return 0;
               }

               FarProjectileTestScenario.Run runx = new FarProjectileTestScenario.Run(player, kind, wall, denied, aircraft);
               active = runx;

               try {
                  runx.prepare();
               } catch (Exception var7) {
                  runx.finish("PREPARE_FAILED: " + var7.getMessage());
               }

               return active == runx ? 1 : 0;
            }

            player.sendSystemMessage((Component)Component.literal("FAR_PROJECTILE refused: another fixture or capture is active"));
            return 0;
         }
      }

      return 0;
   }

   // $VF: synthetic method
   public static int start$default(ServerPlayer var0, String var1, boolean var2, boolean var3, boolean var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var3 = false;
      }

      if ((var5 & 16) != 0) {
         var4 = false;
      }

      return start(var0, var1, var2, var3, var4);
   }

   @SubscribeEvent
   public static void __sub_tick_2(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         if (active != null) {
            FarProjectileTestScenario.Run run = active;

            try {
               run.tick();
            } catch (Exception var4) {
               run.finish("FAILED: " + var4.getMessage());
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_joined_3(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.joined(event);
   }

   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         active.joined(event);
      }
   }

   @SubscribeEvent
   public static void __sub_stopping_4(@NotNull ServerStoppingEvent event) {
      INSTANCE.stopping(event);
   }

   public final void stopping(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         FarProjectileTestScenario.Run it = active;
         int $i$a$_let_FarProjectileTestScenario$stopping$1 = 0;
         it.finish("SERVER_STOPPING");
         it.cleanup(true);
      }
   }

   @JvmStatic
   @JvmOverloads
   public static final int start(@NotNull ServerPlayer player, @NotNull String kind, boolean wall, boolean denied) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(kind, "kind");
      return start$default(player, kind, wall, denied, false, 16, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final int start(@NotNull ServerPlayer player, @NotNull String kind, boolean wall) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(kind, "kind");
      return start$default(player, kind, wall, false, false, 24, null);
   }

   private static final boolean register$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int register$lambda$1(String $kind, String $cover, CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      Intrinsics.checkNotNullParameter($kind, "$kind");
      Intrinsics.checkNotNullParameter($cover, "$cover");
      ServerPlayer var10000 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPlayerOrException(...)");
      return start$default(var10000, $kind, Intrinsics.areEqual($cover, "wall"), Intrinsics.areEqual($cover, "denied"), false, 16, null);
   }

   private static final int register$lambda$2(String $kind, CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      Intrinsics.checkNotNullParameter($kind, "$kind");
      ServerPlayer var10000 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPlayerOrException(...)");
      return start(var10000, $kind, false, false, true);
   }

   private static final int register$lambda$3(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      FarProjectileTestScenario var10000 = INSTANCE;
      Intrinsics.checkNotNull(player);
      if (var10000.allowed(player) && (active != null ? active.getPlayer() : null) == player) {
         if (active != null) {
            active.finish("CANCELLED");
         }

         return 1;
      } else {
         return 0;
      }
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
      private final String kind;
      private final boolean wall;
      private final boolean denied;
      private final boolean aircraft;
      private final ServerLevel level;
      private final Vec3 oldPosition;
      private final float oldYaw;
      private final float oldPitch;
      private final boolean oldFlying;
      private final Vec3 oldVelocity;
      @NotNull
      private final LinkedHashMap<BlockPos, BlockState> saved;
      @NotNull
      private final List<Entity> owned;
      @NotNull
      private final List<Projectile> shots;
      private VehicleEntity target;
      private VehicleEntity weapon;
      private boolean capture;
      private int ticks;
      private int firedAt;
      private int terminalTicks;
      private int forcedPauseAt;
      private float hullBefore;
      private int farSamples;
      @NotNull
      private final Set<UUID> diskLoaded;
      @NotNull
      private String preconditionState;
      @Nullable
      private String finishReason;
      private int cleanupTicks;
      @NotNull
      private List<Entity> cleanupPending;
      @Nullable
      private Float terminalHull;
      @Nullable
      private Boolean terminalTargetRemoved;
      @NotNull
      private final Vec3 muzzle;

      public Run(@NotNull ServerPlayer player, @NotNull String kind, boolean wall, boolean denied, boolean aircraft) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(kind, "kind");
         this.player = player;
         this.kind = kind;
         this.wall = wall;
         this.denied = denied;
         this.aircraft = aircraft;
         this.level = this.player.serverLevel();
         this.oldPosition = this.player.position();
         this.oldYaw = this.player.getYRot();
         this.oldPitch = this.player.getXRot();
         this.oldFlying = this.player.getAbilities().flying;
         this.oldVelocity = this.player.getDeltaMovement();
         this.saved = new LinkedHashMap<>();
         this.owned = new ArrayList<>();
         this.shots = new ArrayList<>();
         this.firedAt = -1;
         this.forcedPauseAt = -1;
         this.diskLoaded = new LinkedHashSet<>();
         this.preconditionState = "";
         this.cleanupPending = new ArrayList<>();
         this.muzzle = new Vec3(4104.5, 221.25, 6152.5);
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      @NotNull
      public final String getKind() {
         return this.kind;
      }

      public final boolean getWall() {
         return this.wall;
      }

      public final boolean getDenied() {
         return this.denied;
      }

      public final boolean getAircraft() {
         return this.aircraft;
      }

      public final ServerLevel getLevel() {
         return this.level;
      }

      private final void record(String event, Object... fields) {
         Entity var10000 = (Entity)this.player;
         SpreadBuilder var3 = new SpreadBuilder(9);
         var3.add("kind");
         var3.add(this.kind);
         var3.add("wall");
         var3.add(this.wall);
         var3.add("denied");
         var3.add(this.denied);
         var3.add("target_aircraft");
         var3.add(this.aircraft);
         var3.addSpread(fields);
         EliteDiagnostics.record(var10000, "far_projectile_test", event, var3.toArray(new Object[var3.size()]));
      }

      public final void joined(@NotNull EntityJoinLevelEvent event) {
         Intrinsics.checkNotNullParameter(event, "event");
         Entity entity = event.getEntity();
         if (entity.level() == this.level) {
            var $this$none$iv = this.owned;
            int $i$f$none = 0;
            boolean var10000;
            if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
               var10000 = true;
            } else {
               Iterator var5 = $this$none$iv.iterator();

               while (true) {
                  if (!var5.hasNext()) {
                     var10000 = true;
                     break;
                  }

                  Object element$iv = var5.next();
                  Entity it = (Entity)element$iv;
                  int $i$a$_none_FarProjectileTestScenario$Run$joined$1 = 0;
                  if (Intrinsics.areEqual(it.getUUID(), entity.getUUID())) {
                     var10000 = false;
                     break;
                  }
               }
            }

            if (!var10000) {
               if (event.loadedFromDisk()) {
                  this.diskLoaded.add(entity.getUUID());
               }

               Object[] var9 = new Object[]{
                  "entity", entity.getUUID(), "from_disk", event.loadedFromDisk(), "age", entity.tickCount, "position", entity.position()
               };
               this.record("OWNED_ENTITY_LOADED", var9);
               return;
            }
         }
      }

      private final VehicleEntity resolveVehicle(VehicleEntity previous, String role) {
         Entity var5 = this.level.getEntity(previous.getUUID());
         VehicleEntity var10000 = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
         if ((var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null) == null) {
            return null;
         } else {
            VehicleEntity current = var10000;
            if (!current.getTags().contains("sbw_far_projectile_test")) {
               int $i$a$_check_FarProjectileTestScenario$Run$resolveVehicle$1 = 0;
               String var7 = "Owned " + role + " UUID lost fixture tag";
               throw new IllegalStateException(var7.toString());
            } else if (current.isRemoved()) {
               return null;
            } else {
               if (current != previous) {
                  this.owned.add(current);
                  Object[] var4 = new Object[]{
                     "role",
                     role,
                     "entity",
                     current.getUUID(),
                     "from_disk_observed",
                     this.diskLoaded.contains(current.getUUID()),
                     "age",
                     current.tickCount,
                     "previous_removed",
                     previous.isRemoved(),
                     "previous_removal_reason",
                     previous.removalReason
                  };
                  this.record("OWNED_ENTITY_REBOUND", var4);
               }

               return current;
            }
         }
      }

      private final VehicleEntity vehicle(String id) {
         EntityType type = (EntityType)BuiltInRegistries.ENTITY_TYPE
            .getOptional(StringsKt.contains(id, ':', false) ? new ResourceLocation(id) : new ResourceLocation("superbwarfare", id))
            .orElseThrow();
         Entity var3 = type.create((Level)this.level);
         VehicleEntity var10000 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
         if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) == null) {
            throw new IllegalStateException((id + " is not a vehicle").toString());
         } else {
            return var10000;
         }
      }

      private final void put(BlockPos pos, BlockState state) {
         if (this.level.getBlockEntity(pos) != null) {
            int $i$a$_check_FarProjectileTestScenario$Run$put$1 = 0;
            String var5 = "Fixture refuses block entities at " + pos;
            throw new IllegalStateException(var5.toString());
         } else {
            this.saved.putIfAbsent(pos.immutable(), this.level.getBlockState(pos));
            if (!this.level.setBlock(pos, state, 3) && !Intrinsics.areEqual(this.level.getBlockState(pos), state)) {
               String var3 = "Check failed.";
               throw new IllegalStateException(var3.toString());
            }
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
            int $i$a$_check_FarProjectileTestScenario$Run$prepare$1 = 0;
            String var16 = "Diagnostic capture unavailable";
            throw new IllegalStateException(var16.toString());
         } else {
            Integer[] serialized = new Integer[]{0, 384, 512};
            Iterator prototype = CollectionsKt.listOf(serialized).iterator();

            while (prototype.hasNext()) {
               int offset = ((Number)prototype.next()).intValue();
               this.level.getChunk(256, 6152 + offset >> 4);
            }

            if (this.level.isPositionEntityTicking(new BlockPos(4104, 220, 6664))) {
               int $i$a$_check_FarProjectileTestScenario$Run$prepare$2 = 0;
               String var14 = "Target is in native simulation";
               throw new IllegalStateException(var14.toString());
            } else {
               serialized = new Integer[]{0, 512};
               prototype = CollectionsKt.listOf(serialized).iterator();

               while (prototype.hasNext()) {
                  int offset = ((Number)prototype.next()).intValue();

                  for (int x = -5; x < 6; x++) {
                     for (int z = -5; z < 6; z++) {
                        BlockPos var40 = new BlockPos(4104 + x, 219, 6152 + offset + z);
                        BlockState var45 = Blocks.BEDROCK.defaultBlockState();
                        Intrinsics.checkNotNullExpressionValue(var45, "defaultBlockState(...)");
                        this.put(var40, var45);
                     }
                  }
               }

               if (this.wall) {
                  for (int x = -5; x < 6; x++) {
                     for (int y = -1; y < 33; y++) {
                        BlockPos var41 = new BlockPos(4104 + x, 220 + y, 6536);
                        BlockState var46 = Blocks.BEDROCK.defaultBlockState();
                        Intrinsics.checkNotNullExpressionValue(var46, "defaultBlockState(...)");
                        this.put(var41, var46);
                     }
                  }
               }

               VehicleEntity prototypex = this.vehicle(this.aircraft ? "berts_vehicle_pack:mig_19s" : "t_90a");
               if (this.aircraft && !prototypex.isFixedWingFlightVehicle()) {
                  int $i$a$_check_FarProjectileTestScenario$Run$prepare$3 = 0;
                  String var22 = "Aircraft wake test requires the fixed-wing provider";
                  throw new IllegalStateException(var22.toString());
               } else {
                  prototypex.moveTo(4104.5, 220.0, 6664.5, 180.0F, 0.0F);
                  prototypex.setNoGravity(true);
                  CompoundTag serializedx = new CompoundTag();
                  if (!prototypex.save(serializedx)) {
                     int $i$a$_check_FarProjectileTestScenario$Run$prepare$4 = 0;
                     String var29 = "Cannot serialize target";
                     throw new IllegalStateException(var29.toString());
                  } else {
                     Entity var23 = EntityType.loadEntityRecursive(serializedx, (Level)this.level, FarProjectileTestScenario.Run::prepare$lambda$7);
                     VehicleEntity var42 = var23 instanceof VehicleEntity ? (VehicleEntity)var23 : null;
                     if ((var23 instanceof VehicleEntity ? (VehicleEntity)var23 : null) == null) {
                        throw new IllegalStateException("Cannot deserialize target".toString());
                     } else {
                        this.target = var42;
                        VehicleEntity var30 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var30 = null;
                        }

                        var30.addTag("sbw_far_projectile_test");
                        Collection var17 = this.owned;
                        VehicleEntity var31 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var31 = null;
                        }

                        var17.add(var31);
                        VehicleEntity var32 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var32 = null;
                        }

                        UUID var33 = var32.getUUID();
                        Intrinsics.checkNotNullExpressionValue(var33, "getUUID(...)");
                        EliteDiagnostics.includeServerEntity(var33);
                        VehicleEntity var43 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var43 = null;
                        }

                        if (!this.level.addFreshEntity(var43)) {
                           int $i$a$_check_FarProjectileTestScenario$Run$prepare$6 = 0;
                           String var27 = "Target rejected";
                           throw new IllegalStateException(var27.toString());
                        } else {
                           String var47 = null;
                           label140: {
                              label139: {
                                 String var18 = this.kind;
                                 switch (var18.hashCode()) {
                                    case -925677868:
                                       if (var18.equals("rocket")) {
                                          var47 = "ah_6";
                                          break label140;
                                       }
                                       break;
                                    case -485251185:
                                       if (var18.equals("aircraft_tracer_remote")) {
                                          break label139;
                                       }
                                       break;
                                    case 856238662:
                                       if (var18.equals("aircraft_cannon")) {
                                          break label139;
                                       }
                                       break;
                                    case 1358235926:
                                       if (var18.equals("aircraft_tracer")) {
                                          break label139;
                                       }
                                       break;
                                    case 1367861645:
                                       if (var18.equals("aircraft_tracer_pause")) {
                                          break label139;
                                       }
                                 }

                                 var47 = "t_90a";
                                 break label140;
                              }

                              var47 = "berts_vehicle_pack:yak_3";
                           }

                           this.weapon = this.vehicle(var47);
                           VehicleEntity var34 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var34 = null;
                           }

                           var34.moveTo(4108.5, 220.0, 6152.5, 0.0F, 0.0F);
                           VehicleEntity var35 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var35 = null;
                           }

                           var35.setNoGravity(true);
                           VehicleEntity var36 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var36 = null;
                           }

                           var36.addTag("sbw_far_projectile_test");
                           var17 = this.owned;
                           VehicleEntity var37 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var37 = null;
                           }

                           var17.add(var37);
                           VehicleEntity var38 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var38 = null;
                           }

                           UUID var39 = var38.getUUID();
                           Intrinsics.checkNotNullExpressionValue(var39, "getUUID(...)");
                           EliteDiagnostics.includeServerEntity(var39);
                           VehicleEntity var44 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var44 = null;
                           }

                           if (!this.level.addFreshEntity(var44)) {
                              int $i$a$_check_FarProjectileTestScenario$Run$prepare$7 = 0;
                              String var25 = "Weapon rejected";
                              throw new IllegalStateException(var25.toString());
                           } else {
                              this.player.teleportTo(this.level, 4104.5, 220.0, 6150.5, 0.0F, 0.0F);
                              this.player.setDeltaMovement(Vec3.ZERO);
                              this.player.getAbilities().flying = true;
                              this.player.onUpdateAbilities();
                              Object[] var20 = new Object[16];
                              var20[0] = "target";
                              VehicleEntity var10004 = this.target;
                              if (this.target == null) {
                                 Intrinsics.throwUninitializedPropertyAccessException("target");
                                 var10004 = null;
                              }

                              var20[1] = var10004.getUUID();
                              var20[2] = "weapon";
                              var10004 = this.weapon;
                              if (this.weapon == null) {
                                 Intrinsics.throwUninitializedPropertyAccessException("weapon");
                                 var10004 = null;
                              }

                              var20[3] = var10004.getUUID();
                              var20[4] = "distance";
                              var20[5] = 512;
                              var20[6] = "cold_method";
                              var20[7] = "NBT_RECREATED_FULL";
                              var20[8] = "target_age";
                              var10004 = this.target;
                              if (this.target == null) {
                                 Intrinsics.throwUninitializedPropertyAccessException("target");
                                 var10004 = null;
                              }

                              var20[9] = var10004.tickCount;
                              var20[10] = "native_ticking";
                              VehicleEntity var10005 = this.target;
                              if (this.target == null) {
                                 Intrinsics.throwUninitializedPropertyAccessException("target");
                                 var10005 = null;
                              }

                              var20[11] = this.level.isPositionEntityTicking(var10005.blockPosition());
                              var20[12] = "target_position";
                              var10004 = this.target;
                              if (this.target == null) {
                                 Intrinsics.throwUninitializedPropertyAccessException("target");
                                 var10004 = null;
                              }

                              var20[13] = var10004.position();
                              var20[14] = "muzzle";
                              var20[15] = this.muzzle;
                              this.record("PREPARED", var20);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      public final void tick() {
         if (this.finishReason != null) {
            cleanup$default(this, false, 1, null);
         } else {
            int previousAge = this.ticks++;
            if (FarProjectileTestScenario.INSTANCE.allowed(this.player) && this.player.serverLevel() == this.level) {
               if (this.ticks > 1800) {
                  this.finish("TIMEOUT");
               } else if (this.firedAt < 0) {
                  boolean var51 = false;
                  boolean var53 = false;
                  VehicleEntity var48 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var48 = null;
                  }

                  previousAge = var48.tickCount;
                  VehicleEntity var10001 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10001 = null;
                  }

                  VehicleEntity current = this.resolveVehicle(var10001, "target");
                  if (current != null) {
                     this.target = current;
                  }

                  var10001 = this.weapon;
                  if (this.weapon == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("weapon");
                     var10001 = null;
                  }

                  VehicleEntity currentWeapon = this.resolveVehicle(var10001, "weapon");
                  if (currentWeapon != null) {
                     this.weapon = currentWeapon;
                  }

                  var48 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var48 = null;
                  }

                  ChunkPos chunk = var48.chunkPosition();
                  boolean full = this.level.getChunkSource().getChunkNow(chunk.x, chunk.z) != null;
                  boolean entitiesLoaded = this.level.areEntitiesLoaded(chunk.toLong());
                  FarTerrainServer var50 = FarTerrainServer.INSTANCE;
                  ServerLevel var59 = this.level;
                  Intrinsics.checkNotNullExpressionValue(this.level, "level");
                  boolean leased = var50.ownsTerrainTicket$superbwarfare(var59, chunk.toLong());
                  var10001 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10001 = null;
                  }

                  boolean nativeTicking;
                  label279: {
                     nativeTicking = this.level.isPositionEntityTicking(var10001.blockPosition());
                     if (current != null) {
                        VehicleEntity var10002 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var10002 = null;
                        }

                        if (FarTerrainServer.INSTANCE.ready(this.player, var10002)) {
                           var51 = true;
                           break label279;
                        }
                     }

                     var51 = false;
                  }

                  boolean ready = var51;
                  Object[] origin = new Object[10];
                  VehicleEntity var62 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var62 = null;
                  }

                  origin[0] = var62.isRemoved();
                  origin[1] = previousAge;
                  var62 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var62 = null;
                  }

                  origin[2] = var62.tickCount;
                  origin[3] = nativeTicking;
                  origin[4] = full;
                  origin[5] = entitiesLoaded;
                  origin[6] = leased;
                  origin[7] = current != null;
                  origin[8] = currentWeapon != null;
                  origin[9] = ready;
                  String state = CollectionsKt.joinToString(CollectionsKt.listOf(origin), ", ", "", "", -1, "...", null);
                  if (!Intrinsics.areEqual(state, this.preconditionState) || this.ticks % 100 == 0) {
                     this.preconditionState = state;
                     origin = new Object[28];
                     origin[0] = "tick";
                     origin[1] = this.ticks;
                     origin[2] = "target";
                     VehicleEntity var66 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var66 = null;
                     }

                     origin[3] = var66.getUUID();
                     origin[4] = "target_removed";
                     var66 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var66 = null;
                     }

                     origin[5] = var66.isRemoved();
                     origin[6] = "removal_reason";
                     var66 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var66 = null;
                     }

                     origin[7] = var66.removalReason;
                     origin[8] = "previous_age";
                     origin[9] = previousAge;
                     origin[10] = "target_age";
                     var66 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var66 = null;
                     }

                     origin[11] = var66.tickCount;
                     origin[12] = "native_ticking";
                     origin[13] = nativeTicking;
                     origin[14] = "full";
                     origin[15] = full;
                     origin[16] = "entities_loaded";
                     origin[17] = entitiesLoaded;
                     origin[18] = "terrain_ticket";
                     origin[19] = leased;
                     origin[20] = "target_accessible";
                     origin[21] = current != null;
                     origin[22] = "weapon_accessible";
                     origin[23] = currentWeapon != null;
                     origin[24] = "terrain_ready";
                     origin[25] = ready;
                     origin[26] = "from_disk_observed";
                     VehicleEntity var70 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var70 = null;
                     }

                     origin[27] = this.diskLoaded.contains(var70.getUUID());
                     this.record("PREFIRE_PRECONDITIONS", origin);
                  }

                  label264: {
                     if (previousAge == 0) {
                        var48 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var48 = null;
                        }

                        if (var48.tickCount == 0) {
                           var53 = true;
                           break label264;
                        }
                     }

                     var53 = false;
                  }

                  if (!var53) {
                     int $i$a$_check_FarProjectileTestScenario$Run$tick$1 = 0;
                     String var47 = "Cold target ticked before first shot";
                     throw new IllegalStateException(var47.toString());
                  } else if (nativeTicking) {
                     int $i$a$_check_FarProjectileTestScenario$Run$tick$2 = 0;
                     String var45 = "Cold target chunk entered native simulation before first shot";
                     throw new IllegalStateException(var45.toString());
                  } else if (full && entitiesLoaded && leased && current != null && currentWeapon != null && ready) {
                     if (StringsKt.startsWith(this.kind, "aircraft_tracer", false)) {
                        boolean var57 = false;
                        var48 = this.weapon;
                        if (this.weapon == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("weapon");
                           var48 = null;
                        }

                        ChunkPos originx = var48.chunkPosition();
                        var10001 = this.weapon;
                        if (this.weapon == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("weapon");
                           var10001 = null;
                        }

                        label243: {
                           if (this.level.isPositionEntityTicking(var10001.blockPosition())) {
                              Iterable $this$all$iv = (Iterable)(new IntRange(-2, 2));
                              int $i$f$all = 0;
                              boolean var56;
                              if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                                 var56 = true;
                              } else {
                                 Iterator var15 = $this$all$iv.iterator();

                                 while (true) {
                                    if (!var15.hasNext()) {
                                       var56 = true;
                                       break;
                                    }

                                    int element$iv = ((IntIterator)var15).nextInt();
                                    int dx = element$iv;
                                    int $i$a$_all_FarProjectileTestScenario$Run$tick$originReady$1 = 0;
                                    Iterable $this$all$ivx = (Iterable)(new IntRange(-2, 2));
                                    int $i$f$allx = 0;
                                    boolean var55;
                                    if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                                       var55 = true;
                                    } else {
                                       Iterator var21 = $this$all$ivx.iterator();

                                       while (true) {
                                          if (!var21.hasNext()) {
                                             var55 = true;
                                             break;
                                          }

                                          int element$ivx = ((IntIterator)var21).nextInt();
                                          int $i$a$_all_FarProjectileTestScenario$Run$tick$originReady$1$1 = 0;
                                          int x = originx.x + dx;
                                          int z = originx.z + element$ivx;
                                          if (this.level.getChunkSource().getChunkNow(x, z) == null || !this.level.areEntitiesLoaded(ChunkPos.asLong(x, z))) {
                                             var55 = false;
                                             break;
                                          }
                                       }
                                    }

                                    if (!var55) {
                                       var56 = false;
                                       break;
                                    }
                                 }
                              }

                              if (var56) {
                                 var57 = true;
                                 break label243;
                              }
                           }

                           var57 = false;
                        }

                        boolean originReady = var57;
                        if (!originReady) {
                           return;
                        }
                     }

                     this.fire();
                  }
               } else {
                  for (Projectile shot : this.shots) {
                     if (Intrinsics.areEqual(this.kind, "aircraft_tracer_pause") && !shot.isRemoved()) {
                        if (this.forcedPauseAt < 0 && shot.tickCount >= 4) {
                           this.forcedPauseAt = this.ticks;
                           shot.canUpdate(false);
                           Object[] var33 = new Object[]{"projectile", shot.getUUID()};
                           this.record("FORCED_PAUSE", var33);
                        } else if (this.forcedPauseAt >= 0 && this.ticks == this.forcedPauseAt + 20) {
                           shot.canUpdate(true);
                           Object[] far = new Object[]{"projectile", shot.getUUID()};
                           this.record("FORCED_RESUME", far);
                        }
                     }

                     boolean far = !this.level.isPositionEntityTicking(shot.blockPosition());
                     if (!shot.isRemoved() && far && shot.position().distanceToSqr(this.muzzle) > 16384.0) {
                        int element$ivx = this.farSamples++;
                     }

                     Object[] var37 = new Object[]{
                        "projectile",
                        shot.getUUID(),
                        "position",
                        shot.position(),
                        "age",
                        shot.tickCount,
                        "flight_elapsed_ticks",
                        this.ticks - this.firedAt,
                        "simulation_lag_ticks",
                        this.ticks - this.firedAt - shot.tickCount,
                        "velocity",
                        shot.getDeltaMovement(),
                        "native_ticking",
                        !far,
                        "removed",
                        shot.isRemoved(),
                        "removal_reason",
                        shot.removalReason,
                        "hull",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                     };
                     VehicleEntity var10004 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var10004 = null;
                     }

                     var37[19] = var10004.getHealth();
                     var37[20] = "target_removed";
                     var10004 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var10004 = null;
                     }

                     var37[21] = var10004.isRemoved();
                     var37[22] = "target_age";
                     var10004 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var10004 = null;
                     }

                     var37[23] = var10004.tickCount;
                     var37[24] = "target_native_ticking";
                     VehicleEntity var10005 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var10005 = null;
                     }

                     var37[25] = this.level.isPositionEntityTicking(var10005.blockPosition());
                     this.record("SHOT_STATE", var37);
                  }

                  var $this$all$ivxx = this.shots;
                  int $i$f$allxx = 0;
                  boolean var10000;
                  if ($this$all$ivxx instanceof Collection && ((Collection)$this$all$ivxx).isEmpty()) {
                     var10000 = true;
                  } else {
                     Iterator var35 = $this$all$ivxx.iterator();

                     while (true) {
                        if (!var35.hasNext()) {
                           var10000 = true;
                           break;
                        }

                        Object element$ivx = var35.next();
                        Projectile it = (Projectile)element$ivx;
                        int $i$a$_all_FarProjectileTestScenario$Run$tick$3 = 0;
                        if (!it.isRemoved()) {
                           var10000 = false;
                           break;
                        }
                     }
                  }

                  if (var10000) {
                     previousAge = this.terminalTicks++;
                  }

                  if (this.terminalTicks >= (this.aircraft ? 20 : 5) || this.ticks - this.firedAt > 2500) {
                     this.finish("OBSERVED");
                  }
               }
            } else {
               this.finish("GATE_LOST");
            }
         }
      }

      private final void fire() {
         boolean var44 = false;
         VehicleEntity var10000 = this.target;
         if (this.target == null) {
            Intrinsics.throwUninitializedPropertyAccessException("target");
            var10000 = null;
         }

         label277: {
            if (!var10000.isRemoved()) {
               var10000 = this.target;
               if (this.target == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("target");
                  var10000 = null;
               }

               if (var10000.tickCount == 0) {
                  VehicleEntity var10001 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10001 = null;
                  }

                  Entity var43 = this.level.getEntity(var10001.getUUID());
                  var10001 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10001 = null;
                  }

                  if (var43 == var10001) {
                     var10001 = this.target;
                     if (this.target == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("target");
                        var10001 = null;
                     }

                     if (!this.level.isPositionEntityTicking(var10001.blockPosition())) {
                        var44 = true;
                        break label277;
                     }
                  }
               }
            }

            var44 = false;
         }

         if (!var44) {
            int $i$a$_check_FarProjectileTestScenario$Run$fire$1 = 0;
            String var20 = "Cold target changed at first-shot boundary";
            throw new IllegalStateException(var20.toString());
         } else {
            var10000 = this.target;
            if (this.target == null) {
               Intrinsics.throwUninitializedPropertyAccessException("target");
               var10000 = null;
            }

            Iterable $this$firstOrNull$iv = var10000.getOBBs();
            int $i$f$firstOrNull = 0;
            Iterator belt = $this$firstOrNull$iv.iterator();

            OBB _bodyObb = null;
            while (true) {
               if (belt.hasNext()) {
                  Object element$iv = belt.next();
                  OBB it = (OBB)element$iv;
                  int $i$a$_firstOrNull_FarProjectileTestScenario$Run$fire$body$1 = 0;
                  if (it.part != OBB.Part.BODY) {
                     continue;
                  }

                  _bodyObb = it;
                  break;
               }

               _bodyObb = null;
               break;
            }

            OBB var47 = _bodyObb;
            if (var47 == null) {
               throw new IllegalStateException("No BODY OBB".toString());
            } else {
               OBB body = var47;
               Vec3 aim = OBB.Companion.vector3dToVec3(body.center);
               VehicleEntity var58 = this.target;
               if (this.target == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("target");
                  var58 = null;
               }

               if (!(aim.distanceToSqr(var58.position()) < 100.0)) {
                  $i$f$firstOrNull = 0;
                  String var26 = "Cold target OBB was not initialized in world space";
                  throw new IllegalStateException(var26.toString());
               } else {
                  String var48 = null;
                  Object[] var21 = new Object[16];
                  var21[0] = "target";
                  VehicleEntity var10004 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10004 = null;
                  }

                  var21[1] = var10004.getUUID();
                  var21[2] = "target_age";
                  var10004 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10004 = null;
                  }

                  var21[3] = var10004.tickCount;
                  var21[4] = "cold_method";
                  VehicleEntity var10005 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10005 = null;
                  }

                  var21[5] = this.diskLoaded.contains(var10005.getUUID()) ? "DISK_RELOADED_FULL" : "NBT_RECREATED_FULL";
                  var21[6] = "position";
                  var10004 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10004 = null;
                  }

                  var21[7] = var10004.position();
                  var21[8] = "body_center";
                  var21[9] = aim;
                  var21[10] = "obb_count";
                  var10004 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10004 = null;
                  }

                  var21[11] = var10004.getOBBs().size();
                  var21[12] = "full";
                  ServerChunkCache var66 = this.level.getChunkSource();
                  var10005 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10005 = null;
                  }

                  VehicleEntity var10006 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10006 = null;
                  }

                  var21[13] = var66.getChunkNow(var10005.chunkPosition().x, var10006.chunkPosition().z) != null;
                  var21[14] = "native_ticking";
                  var10005 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10005 = null;
                  }

                  label240: {
                     label239: {
                        var21[15] = this.level.isPositionEntityTicking(var10005.blockPosition());
                        this.record("FIRST_SHOT_GEOMETRY", var21);
                        String var23 = this.kind;
                        switch (var23.hashCode()) {
                           case -1377934078:
                              if (var23.equals("bullet")) {
                                 var48 = "MachineGun";
                                 break label240;
                              }
                              break;
                           case -1367713539:
                              if (var23.equals("cannon")) {
                                 break label239;
                              }
                              break;
                           case -485251185:
                              if (var23.equals("aircraft_tracer_remote")) {
                                 break label239;
                              }
                              break;
                           case 856238662:
                              if (var23.equals("aircraft_cannon")) {
                                 break label239;
                              }
                              break;
                           case 1358235926:
                              if (var23.equals("aircraft_tracer")) {
                                 break label239;
                              }
                              break;
                           case 1367861645:
                              if (var23.equals("aircraft_tracer_pause")) {
                                 break label239;
                              }
                        }

                        var48 = "Rocket";
                        break label240;
                     }

                     var48 = "Cannon";
                  }

                  String name = var48;
                  var10000 = this.weapon;
                  if (this.weapon == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("weapon");
                     var10000 = null;
                  }

                  var10000.modifyGunData(name, _a0 -> FarProjectileTestScenario.Run.fire$lambda$18(this, _a0));
                  var10000 = this.weapon;
                  if (this.weapon == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("weapon");
                     var10000 = null;
                  }

                  GunData var51 = var10000.getGunData(name);
                  if (var51 == null) {
                     throw new IllegalStateException(("Missing native weapon " + name).toString());
                  } else {
                     GunData data = var51;
                     ProjectileBeltResolution beltx = data.resolveProjectileBelt();
                     if (beltx.getStatus() == ProjectileBeltResolutionStatus.INVALID) {
                        int $i$a$_check_FarProjectileTestScenario$Run$fire$4 = 0;
                        String var32 = "Invalid authored belt: " + beltx.getFailure();
                        throw new IllegalStateException(var32.toString());
                     } else {
                        Object[] var28 = new Object[30];
                        var28[0] = "weapon";
                        var10004 = this.weapon;
                        if (this.weapon == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("weapon");
                           var10004 = null;
                        }

                        var28[1] = var10004.getUUID();
                        var28[2] = "weapon_name";
                        var28[3] = name;
                        var28[4] = "uses_reserve_ammo";
                        var28[5] = data.useBackpackAmmo();
                        var28[6] = "magazine";
                        var28[7] = data.get(GunProp.MAGAZINE);
                        var28[8] = "magazine_ammo";
                        var28[9] = data.ammo.get();
                        var28[10] = "virtual_ammo";
                        var28[11] = data.virtualAmmo.get();
                        var28[12] = "available_ammo";
                        var10005 = this.weapon;
                        if (this.weapon == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("weapon");
                           var10005 = null;
                        }

                        var28[13] = data.currentAvailableAmmo(var10005);
                        var28[14] = "ammo_cost";
                        var28[15] = data.get(GunProp.AMMO_COST_PER_SHOOT);
                        var28[16] = "projectile_amount";
                        var28[17] = data.get(GunProp.PROJECTILE_AMOUNT);
                        var28[18] = "reloading";
                        var28[19] = data.reloading();
                        var28[20] = "charging";
                        var28[21] = data.charging();
                        var28[22] = "bolt_needed";
                        var28[23] = data.bolt.needed.get();
                        var28[24] = "overheated";
                        var28[25] = data.overHeat.get();
                        var28[26] = "heat";
                        var28[27] = data.heat.get();
                        var28[28] = "can_shoot";
                        var10005 = this.weapon;
                        if (this.weapon == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("weapon");
                           var10005 = null;
                        }

                        var28[29] = data.canShoot(var10005);
                        this.record("WEAPON_READINESS", var28);
                        GunData var52 = beltx.getProjectileData();
                        if (var52 == null) {
                           var52 = data;
                        }

                        GunData projectileData = var52;
                        ServerLevel var59 = this.level;
                        Intrinsics.checkNotNullExpressionValue(this.level, "level");
                        double speed = NominalProjectileMotion.launchSpeed(projectileData, (Level)var59, this.muzzle);
                        double gravity = (float)projectileData.get(GunProp.GRAVITY).doubleValue();
                        Vec3 direction = this.solveAim(aim, speed, gravity);
                        var58 = this.target;
                        if (this.target == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("target");
                           var58 = null;
                        }

                        this.hullBefore = var58.getHealth();
                        var10000 = this.weapon;
                        if (this.weapon == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("weapon");
                           var10000 = null;
                        }

                        VehicleMuzzleFrame var54 = var10000.resolveMuzzleFrame(name, 1.0F);
                        if (var54 == null) {
                           throw new IllegalStateException(("No muzzle frame for weapon " + name).toString());
                        } else {
                           VehicleMuzzleFrame frame = var54;
                           ShootParameters var61;
                           VehicleEntity var10003 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var10003 = null;
                           }

                           Entity var62 = var10003;
                           Entity var68 = (Entity)this.player;
                           ServerLevel var76 = this.level;
                           Intrinsics.checkNotNullExpressionValue(this.level, "level");
                           Vec3 var78 = this.muzzle;
                           ShotFrameReference var10016 = frame.getFrameReference();
                           ProjectileBeltRound var10019 = beltx.getRound();
                           var61 = new ShootParameters(var62, var68, var76, var78, direction, data, 0.0, true, null, null, true, null, null, var10016, null, beltx.getProjectileData(), var10019 != null ? var10019.getTracer() : null);
                           ShotResult result = data.shootWithResult(var61);
                           Object[] var14 = new Object[14];
                           var14[0] = "weapon";
                           var10004 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var10004 = null;
                           }

                           var14[1] = var10004.getUUID();
                           var14[2] = "weapon_name";
                           var14[3] = name;
                           var14[4] = "accepted";
                           var14[5] = result.isAccepted();
                           var14[6] = "rejection_reason";
                           var14[7] = result.getReason();
                           var14[8] = "magazine_ammo";
                           var14[9] = data.ammo.get();
                           var14[10] = "virtual_ammo";
                           var14[11] = data.virtualAmmo.get();
                           var14[12] = "available_ammo";
                           var10005 = this.weapon;
                           if (this.weapon == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("weapon");
                              var10005 = null;
                           }

                           var14[13] = data.currentAvailableAmmo(var10005);
                           this.record("WEAPON_AFTER_SHOT", var14);
                           if (!result.isAccepted()) {
                              int $i$a$_check_FarProjectileTestScenario$Run$fire$5 = 0;
                              String var38 = "Native gun factory rejected: " + result.getReason();
                              throw new IllegalStateException(var38.toString());
                           } else {
                              for (UUID id : result.getSpawnedProjectileIds()) {
                                 Entity var18 = this.level.getEntity(id);
                                 Projectile var55 = var18 instanceof Projectile ? (Projectile)var18 : null;
                                 if ((var18 instanceof Projectile ? (Projectile)var18 : null) == null) {
                                    throw new IllegalStateException(("Factory projectile unavailable: " + id).toString());
                                 }

                                 Projectile shot = var55;
                                 this.owned.add(shot);
                                 this.shots.add(shot);
                                 EliteDiagnostics.includeServerEntity(id);
                                 if (this.denied) {
                                    shot.canUpdate(false);
                                    Object[] var17 = new Object[]{"projectile", id, "game_time", this.level.getGameTime()};
                                    this.record("UPDATE_DENIED", var17);
                                 }

                                 Object[] var39 = new Object[16];
                                 var39[0] = "projectile";
                                 var39[1] = id;
                                 var39[2] = "type";
                                 var39[3] = BuiltInRegistries.ENTITY_TYPE.getKey(shot.getType());
                                 var39[4] = "position";
                                 var39[5] = shot.position();
                                 var39[6] = "velocity";
                                 var39[7] = shot.getDeltaMovement();
                                 var39[8] = "aim";
                                 var39[9] = aim;
                                 var39[10] = "target";
                                 var10004 = this.target;
                                 if (this.target == null) {
                                    Intrinsics.throwUninitializedPropertyAccessException("target");
                                    var10004 = null;
                                 }

                                 var39[11] = var10004.getUUID();
                                 var39[12] = "hull_before";
                                 var39[13] = this.hullBefore;
                                 var39[14] = "lifetime";
                                 var39[15] = (shot instanceof FarProjectileAccess ? (FarProjectileAccess)shot : null) != null
                                    ? (shot instanceof FarProjectileAccess ? (FarProjectileAccess)shot : null).farProjectileLifetimeTicks()
                                    : null;
                                 this.record("SHOT", var39);
                                 if (!(shot.position().distanceToSqr(this.muzzle) < 0.0025) || !(shot.getDeltaMovement().normalize().dot(direction) > 0.999)) {
                                    int $i$a$_check_FarProjectileTestScenario$Run$fire$6 = 0;
                                    String var41 = "Actual launch differs from planned native factory launch";
                                    throw new IllegalStateException(var41.toString());
                                 }
                              }

                              if (Intrinsics.areEqual(this.kind, "aircraft_tracer_remote")) {
                                 this.player.teleportTo(this.level, this.muzzle.x + 400, this.muzzle.y + 4, this.muzzle.z + 256, 90.0F, 0.0F);
                                 this.player.setDeltaMovement(Vec3.ZERO);
                                 var14 = new Object[]{"position", this.player.position(), "muzzle", this.muzzle};
                                 this.record("REMOTE_OBSERVER", var14);
                              }

                              if (this.shots.size() != data.get(GunProp.PROJECTILE_AMOUNT).intValue()) {
                                 int $i$a$_check_FarProjectileTestScenario$Run$fire$7 = 0;
                                 String var36 = "Factory count differs from authored projectile amount: " + this.shots.size();
                                 throw new IllegalStateException(var36.toString());
                              } else {
                                 this.firedAt = this.ticks;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      private final Vec3 solveAim(Vec3 aim, double speed, double gravity) {
         if (Double.isInfinite(speed) || Double.isNaN(speed) || !(speed > 0.0) || Double.isInfinite(gravity) || Double.isNaN(gravity) || !(gravity >= 0.0)) {
            String var19 = "Check failed.";
            throw new IllegalStateException(var19.toString());
         } else {
            Vec3 flat = new Vec3(aim.x - this.muzzle.x, 0.0, aim.z - this.muzzle.z).normalize();
            double range = aim.subtract(this.muzzle).horizontalDistance();
            double low = 0.0;
            low = -0.4;
            double high = 0.0;
            high = 0.7;
            if (!(solveAim$arrival(speed, flat, range, this, gravity, low) < aim.y) || !(solveAim$arrival(speed, flat, range, this, gravity, high) > aim.y)) {
               int $i$a$_check_FarProjectileTestScenario$Run$solveAim$1 = 0;
               String var21 = "Target outside bounded low trajectory";
               throw new IllegalStateException(var21.toString());
            } else {
               byte var9 = 40;

               for (int var10 = 0; var10 < var9; var10++) {
                  int $i$a$_repeat_FarProjectileTestScenario$Run$solveAim$2 = 0;
                  double mid = (low + high) / 2;
                  if (solveAim$arrival(speed, flat, range, this, gravity, mid) < aim.y) {
                     low = mid;
                  } else {
                     high = mid;
                  }
               }

               Vec3 var10000 = solveAim$direction(flat, (low + high) / 2);
               Intrinsics.checkNotNullExpressionValue(var10000, "solveAim$direction(...)");
               return var10000;
            }
         }
      }

      public final void finish(@NotNull String reason) {
         Intrinsics.checkNotNullParameter(reason, "reason");
         if (FarProjectileTestScenario.active == this) {
            if (this.finishReason != null) {
               Object[] var12 = new Object[]{"reason", reason};
               this.record("CLEANUP_FAILED", var12);
               this.cleanup(true);
            } else {
               this.finishReason = reason;
               Float var14;
               if (this.target != null) {
                  VehicleEntity var10001 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var10001 = null;
                  }

                  var14 = var10001.getHealth();
               } else {
                  var14 = null;
               }

               this.terminalHull = var14;
               Boolean var16;
               if (this.target != null) {
                  VehicleEntity var15 = this.target;
                  if (this.target == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("target");
                     var15 = null;
                  }

                  var16 = var15.isRemoved();
               } else {
                  var16 = null;
               }

               this.terminalTargetRemoved = var16;
               Iterable $this$distinctBy$iv = this.owned;
               int $i$f$distinctBy = 0;
               HashSet set$iv = new HashSet();
               ArrayList list$iv = new ArrayList();

               for (Object e$iv : $this$distinctBy$iv) {
                  Entity it = (Entity)e$iv;
                  int $i$a$_distinctBy_FarProjectileTestScenario$Run$finish$1 = 0;
                  Object key$iv = it.getUUID();
                  if (set$iv.add(key$iv)) {
                     list$iv.add(e$iv);
                  }
               }

               this.cleanupPending = CollectionsKt.toMutableList(list$iv);
               Object[] var11 = new Object[]{"reason", reason, "owned_entities", this.cleanupPending.size()};
               this.record("CLEANUP_STARTED", var11);
               cleanup$default(this, false, 1, null);
            }
         }
      }

      public final void cleanup(boolean force) {
         if (FarProjectileTestScenario.active == this && this.finishReason != null) {
            int iterator = this.cleanupTicks++;
            Iterator iteratorx = this.cleanupPending.iterator();

            while (iteratorx.hasNext()) {
               Entity previous = (Entity)iteratorx.next();
               Entity current = this.level.getEntity(previous.getUUID());
               if (current == null && !previous.isRemoved()) {
                  current = previous;
               }

               if (current == null && (previous.removalReason != null ? !previous.removalReason.shouldDestroy() : true)) {
                  if (force) {
                     continue;
                  }

                  ChunkPos chunk = previous.chunkPosition();
                  this.level.getChunk(chunk.x, chunk.z);
                  current = this.level.getEntity(previous.getUUID());
                  if (current == null) {
                     if (this.cleanupTicks < 3 || !this.level.areEntitiesLoaded(chunk.toLong())) {
                        continue;
                     }

                     if (previous instanceof VehicleEntity) {
                        FarVehicleIndex.Companion var10000 = FarVehicleIndex.Companion;
                        ServerLevel var10001 = this.level;
                        Intrinsics.checkNotNullExpressionValue(this.level, "level");
                        if (var10000.get(var10001).getPositions().containsKey(((VehicleEntity)previous).getUUID())) {
                           continue;
                        }
                     }
                  }
               }

               if (current != null) {
                  if (current instanceof VehicleEntity && !((VehicleEntity)current).getTags().contains("sbw_far_projectile_test")) {
                     Object[] var25 = new Object[]{"entity", ((VehicleEntity)current).getUUID(), "reason", "fixture_tag_missing"};
                     this.record("CLEANUP_REFUSED", var25);
                     continue;
                  }

                  if (!current.isRemoved()) {
                     current.discard();
                  }
               }

               iteratorx.remove();
            }

            if (this.cleanupPending.isEmpty() || this.cleanupTicks >= 200 || force) {
               FarProjectileTestScenario.active = null;
               String var41 = this.finishReason;
               Intrinsics.checkNotNull(this.finishReason);
               String reason = var41;
               Object[] var23 = new Object[]{
                  "reason",
                  reason,
                  "ticks",
                  this.ticks,
                  "shots",
                  this.shots.size(),
                  "far_samples",
                  this.farSamples,
                  "hull_before",
                  this.hullBefore,
                  "hull_after",
                  this.terminalHull,
                  "target_removed",
                  this.terminalTargetRemoved,
                  "wall_unchanged_hull",
                  this.wall && this.firedAt >= 0 ? Intrinsics.areEqual(this.terminalHull, this.hullBefore) : null,
                  "cleanup_complete",
                  this.cleanupPending.isEmpty(),
                  "cleanup_ticks",
                  this.cleanupTicks,
                  "cleanup_pending_uuids",
                  null,
                  null,
                  null
               };
               Iterable var26 = this.cleanupPending;
               byte var17 = 21;
               String var15 = "FINISHED";
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var26, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : var26) {
                  Entity it = (Entity)item$iv$iv;
                  int $i$a$_map_FarProjectileTestScenario$Run$cleanup$1 = 0;
                  destination$iv$iv.add(it.getUUID());
               }

               List var18 = (List)destination$iv$iv;
               var23[var17] = CollectionsKt.joinToString(var18, ",", "", "", -1, "...", null);
               var23[22] = "review_required";
               var23[23] = "Verify far_projectile SIMULATED + native impact/contact/dispatch and wall block event; OBSERVED is not PASS";
               this.record(var15, var23);

               try {
                  Map $this$forEach$iv = this.saved;
                  int $i$f$forEach = 0;

                  for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)$this$forEach$iv.entrySet()) {
                     $i$f$mapTo = 0;
                     BlockPos pos = (BlockPos)element$iv.getKey();
                     BlockState state = (BlockState)element$iv.getValue();
                     this.level.setBlock(pos, state, 3);
                  }

                  this.player.teleportTo(this.level, this.oldPosition.x, this.oldPosition.y, this.oldPosition.z, this.oldYaw, this.oldPitch);
                  this.player.setDeltaMovement(this.oldVelocity);
                  this.player.getAbilities().flying = this.oldFlying;
                  this.player.onUpdateAbilities();
               } finally {
                  if (this.capture) {
                     ServerPlayer var42 = this.player;
                     EliteDiagnostics var43 = EliteDiagnostics.INSTANCE;
                     MinecraftServer var10002 = this.player.server;
                     Intrinsics.checkNotNullExpressionValue(this.player.server, "server");
                     var42.sendSystemMessage((Component)Component.literal(var43.stop(var10002)));
                  }

                  var26 = this.cleanupPending;
                  int var16 = this.farSamples;
                  ServerPlayer var14 = this.player;
                  $i$f$map = 0;
                  destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var26, 10));
                  $i$f$mapTo = 0;

                  for (Object item$iv$iv : var26) {
                     Entity var38 = (Entity)item$iv$iv;
                     int $i$a$_map_FarProjectileTestScenario$Run$cleanup$3 = 0;
                     destination$iv$iv.add(var38.getUUID());
                  }

                  List var40 = (List)destination$iv$iv;
                  var14.sendSystemMessage(
                     (Component)Component.literal(
                        "FAR_PROJECTILE finished="
                           + reason
                           + "; inspect capture for actual impact and traversal; far_samples="
                           + var16
                           + "; cleanup_pending="
                           + var40
                     )
                  );
               }
            }
         }
      }

      // $VF: synthetic method
      public static void cleanup$default(FarProjectileTestScenario.Run var0, boolean var1, int var2, Object var3) {
         if ((var2 & 1) != 0) {
            var1 = false;
         }

         var0.cleanup(var1);
      }

      private static final Entity prepare$lambda$7(Entity it) {
         return it;
      }

      private static final void fire$lambda$18(FarProjectileTestScenario.Run this$0, GunData data) {
         Intrinsics.checkNotNullParameter(this$0, "this$0");
         Intrinsics.checkNotNullParameter(data, "data");
         data.resetStatus();
         data.reload.setPendingProgressPercent(0);
         data.ammo.set(10);
         data.selectedAmmoType.set(0);
         data.projectileBeltPhase.set(StringsKt.startsWith(this$0.kind, "aircraft_tracer", false) ? 3 : 0);
         data.fireIndex.reset();
         data.virtualAmmo.set(data.useBackpackAmmo() ? data.get(GunProp.AMMO_COST_PER_SHOOT).intValue() : 0);
         data.heat.set(0.0);
         data.overHeat.set(false);
      }

      private static final Vec3 solveAim$direction(Vec3 flat, double angle) {
         return flat.scale(Math.cos(angle)).add(0.0, Math.sin(angle), 0.0);
      }

      private static final double solveAim$arrival(double $speed, Vec3 flat, double range, FarProjectileTestScenario.Run this$0, double $gravity, double angle) {
         net.minecraft.world.phys.Vec3 position = null;
         position = Vec3.ZERO;
         Object motion = null;
         motion = solveAim$direction(flat, angle).scale($speed);
         short var12 = 2400;

         for (int var13 = 0; var13 < var12; var13++) {
            int $i$a$_repeat_FarProjectileTestScenario$Run$solveAim$arrival$1 = 0;
            Vec3 next = position.add((Vec3)motion);
            if (next.horizontalDistance() >= range) {
               double t = (range - position.horizontalDistance()) / (next.horizontalDistance() - position.horizontalDistance());
               return this$0.muzzle.y + ((Vec3)position).y + (next.y - ((Vec3)position).y) * t;
            }

            position = next;
            Vec3 var10000;
            if (Intrinsics.areEqual(this$0.kind, "bullet")) {
               Intrinsics.checkNotNullExpressionValue(motion, "element");
               var10000 = NominalProjectileMotion.afterStep((Vec3)motion, $gravity);
            } else {
               Intrinsics.checkNotNullExpressionValue(motion, "element");
               var10000 = NominalProjectileMotion.afterFastThrowableAirStep((Vec3)motion, $gravity);
            }

            motion = var10000;
         }

         throw new IllegalStateException("Native trajectory cannot reach fixture".toString());
      }
   }
}
