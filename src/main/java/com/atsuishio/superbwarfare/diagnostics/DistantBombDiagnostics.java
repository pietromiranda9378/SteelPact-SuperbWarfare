package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombLauncher;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class DistantBombDiagnostics {
   @NotNull
   public static final DistantBombDiagnostics INSTANCE = new DistantBombDiagnostics();
   @Nullable
   private static DistantBombDiagnostics.Run active;

   private DistantBombDiagnostics() {
   }

   @SubscribeEvent
   public static void __sub_commands_1(@NotNull RegisterCommandsEvent event) {
      INSTANCE.commands(event);
   }

   public final void commands(@NotNull RegisterCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) {
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_distant_bomb_test").requires(DistantBombDiagnostics::commands$lambda$0))
                  .executes(DistantBombDiagnostics::commands$lambda$1)
            );
      }
   }

   @SubscribeEvent
   public static void __sub_tick_2(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         if (active != null) {
            DistantBombDiagnostics.Run run = active;

            try {
               if (run.tick()) {
                  this.finish(null);
               }
            } catch (Exception var4) {
               this.finish(var4);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_impact_3(@NotNull ProjectileImpactEvent event) {
      INSTANCE.impact(event);
   }

   public final void impact(@NotNull ProjectileImpactEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         DistantBombDiagnostics.Run run = active;
         if (event.getEntity() == run.getBomb() && event.getRayTraceResult().getType() == Type.BLOCK) {
            run.setImpact(event.getRayTraceResult().getLocation());
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stop_4(@NotNull ServerStoppingEvent event) {
      INSTANCE.stop(event);
   }

   public final void stop(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         this.finish(new IllegalStateException("Server stopped"));
      }
   }

   private final void finish(Exception error) {
      DistantBombDiagnostics.Run run = active;
      active = null;
      if (run != null) {
         run.finish(error);
      }
   }

   private static final boolean commands$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$1(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer p = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      MinecraftServer s = p.server;
      if (active == null
         && !p.isPassenger()
         && s.isDedicatedServer()
         && !s.usesAuthentication()
         && Intrinsics.areEqual(s.getLocalIp(), "127.0.0.1")
         && s.getPort() == 25579
         && s.getPlayerCount() == 1
         && Intrinsics.areEqual(p.getGameProfile().getName(), "BvpDiagnostics")
         && p.getAbilities().instabuild
         && Intrinsics.areEqual(p.level().dimension(), Level.OVERWORLD)
         && Files.isRegularFile(s.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"))) {
         Intrinsics.checkNotNull(p);
         active = new DistantBombDiagnostics.Run(p);

         try {
            DistantBombDiagnostics.Run var10000 = active;
            Intrinsics.checkNotNull(active);
            var10000.prepare();
         } catch (Exception var4) {
            INSTANCE.finish(var4);
         }

         return 1;
      } else {
         return 0;
      }
   }

         private static final class Run {
      @NotNull
      private final ServerPlayer player;
      private final ServerLevel level;
      private final Vec3 previous;
      private final float yaw;
      private final float pitch;
      @NotNull
      private final Vec3 origin;
      @NotNull
      private final JsonArray cases;
      @Nullable
      private VehicleEntity carrier;
      @Nullable
      private AerialBombEntity bomb;
      @Nullable
      private Vec3 impact;
      private int age;

      public Run(@NotNull ServerPlayer player) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         this.player = player;
         this.level = this.player.serverLevel();
         this.previous = this.player.position();
         this.yaw = this.player.getYRot();
         this.pitch = this.player.getXRot();
         this.origin = new Vec3(14336.5, 1600.0, 14336.5);
         this.cases = new JsonArray();
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      public final ServerLevel getLevel() {
         return this.level;
      }

      public final Vec3 getPrevious() {
         return this.previous;
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final float getPitch() {
         return this.pitch;
      }

      @NotNull
      public final Vec3 getOrigin() {
         return this.origin;
      }

      @NotNull
      public final JsonArray getCases() {
         return this.cases;
      }

      @Nullable
      public final VehicleEntity getCarrier() {
         return this.carrier;
      }

      public final void setCarrier(@Nullable VehicleEntity var1) {
         this.carrier = var1;
      }

      @Nullable
      public final AerialBombEntity getBomb() {
         return this.bomb;
      }

      public final void setBomb(@Nullable AerialBombEntity var1) {
         this.bomb = var1;
      }

      @Nullable
      public final Vec3 getImpact() {
         return this.impact;
      }

      public final void setImpact(@Nullable Vec3 var1) {
         this.impact = var1;
      }

      public final int getAge() {
         return this.age;
      }

      public final void setAge(int var1) {
         this.age = var1;
      }

      public final void checkCase(@NotNull String name, boolean pass) {
         Intrinsics.checkNotNullParameter(name, "name");
         JsonArray var10000 = this.cases;
         JsonObject var3 = new JsonObject();
         JsonArray var6 = var10000;
         int $i$a$_also_DistantBombDiagnostics$Run$checkCase$1 = 0;
         var3.addProperty("case", name);
         var3.addProperty("pass", pass);
         var3.addProperty("tick", this.age);
         var6.add((JsonElement)var3);
         if (!pass) {
            int $i$a$_check_DistantBombDiagnostics$Run$checkCase$2 = 0;
            throw new IllegalStateException(name.toString());
         }
      }

      public final void prepare() {
         JsonObject var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation("berts_vehicle_pack:fab_250"));
         if (var10000 == null) {
            throw new IllegalStateException("Real authored bomb missing".toString());
         } else {
            JsonObject store = var10000;
            this.player.teleportTo(this.level, this.origin.x, this.origin.y, this.origin.z, 0.0F, 85.0F);
            EntityType var19 = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("berts_vehicle_pack:su_25"));
            Entity $i$f$single = var19 != null ? var19.create((Level)this.level) : null;
            VehicleEntity var20 = $i$f$single instanceof VehicleEntity ? (VehicleEntity)$i$f$single : null;
            if (($i$f$single instanceof VehicleEntity ? (VehicleEntity)$i$f$single : null) == null) {
               throw new IllegalStateException("Carrier unavailable".toString());
            } else {
               VehicleEntity plane = var20;
               this.carrier = plane;
               plane.setPos(this.origin);
               plane.setDeltaMovement(new Vec3(0.0, 0.0, 8.0));
               this.checkCase("real carrier accepted", this.level.addFreshEntity(plane));
               this.checkCase(
                  "authored dumb bomb launched", AircraftBombLauncher.launch$default(plane, this.player, new Vec3(0.0, -2.0, 0.0), store, null, null, 48, null)
               );
               Iterable var10001 = this.level.getAllEntities();
               Intrinsics.checkNotNullExpressionValue(var10001, "getAllEntities(...)");
               Iterable $this$single$iv = var10001;
               int $i$f$filterIsInstance = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$filterIsInstanceTo = 0;

               for (Object element$iv$iv : $this$single$iv) {
                  if (element$iv$iv instanceof AerialBombEntity) {
                     destination$iv$iv.add(element$iv$iv);
                  }
               }

               $this$single$iv = (List)destination$iv$iv;
               int $i$f$singlex = 0;
               Object single$iv = null;
               boolean found$iv = false;

               for (Object element$iv : $this$single$iv) {
                  AerialBombEntity it = (AerialBombEntity)element$iv;
                  int $i$a$_single_DistantBombDiagnostics$Run$prepare$1 = 0;
                  if (it.getPersistentData().hasUUID("BvpBombAircraft")
                     && Intrinsics.areEqual(it.getPersistentData().getUUID("BvpBombAircraft"), plane.getUUID())) {
                     if (found$iv) {
                        throw new IllegalArgumentException("Collection contains more than one matching element.");
                     }

                     single$iv = element$iv;
                     found$iv = true;
                  }
               }

               if (!found$iv) {
                  throw new NoSuchElementException("Collection contains no element matching the predicate.");
               } else {
                  this.bomb = (AerialBombEntity)single$iv;
                  plane.discard();
                  AerialBombEntity var10002 = this.bomb;
                  Intrinsics.checkNotNull(this.bomb);
                  this.checkCase("bomb has authored 600-tick native life", var10002.getLife() == 600);
               }
            }
         }
      }

      public final boolean tick() {
         int shot = this.age++;
         if (this.bomb == null) {
            throw new IllegalStateException("No bomb".toString());
         } else {
            AerialBombEntity shotx = this.bomb;
            if (this.age == 145) {
               this.checkCase("bomb survives old seven-second limit", !shotx.isRemoved());
               this.checkCase("bomb advances beyond ordinary terrain loading", shotx.getZ() - this.origin.z > 450.0);
            }

            if (shotx.isRemoved()) {
               this.checkCase("real block collision observed before removal", this.impact != null);
               this.checkCase("impact occurs after seven seconds", this.age > 140);
               Vec3 var10002 = this.impact;
               Intrinsics.checkNotNull(this.impact);
               this.checkCase("impact more than 512 blocks away", var10002.subtract(this.origin).horizontalDistance() > 512.0);
               return true;
            } else if (this.age >= 580) {
               int $i$a$_check_DistantBombDiagnostics$Run$tick$1 = 0;
               String var4 = "Bomb stalled or missed its real impact before authored lifetime";
               throw new IllegalStateException(var4.toString());
            } else {
               return false;
            }
         }
      }

      public final void finish(@Nullable Exception error) {
         if (this.bomb != null) {
            AerialBombEntity it = this.bomb;
            Entity p0 = (Entity)it;
            int $i$a$_takeUnless_DistantBombDiagnostics$Run$finish$1 = 0;
            AerialBombEntity var10000 = !p0.isRemoved() ? it : null;
            if (var10000 != null) {
               var10000.discard();
            }
         }

         if (this.carrier != null) {
            VehicleEntity var9 = this.carrier;
            Entity p0 = var9;
            int $i$a$_takeUnless_DistantBombDiagnostics$Run$finish$2 = 0;
            VehicleEntity var14 = !p0.isRemoved() ? var9 : null;
            if (var14 != null) {
               var14.discard();
            }
         }

         this.player.teleportTo(this.level, this.previous.x, this.previous.y, this.previous.z, this.yaw, this.pitch);
         JsonObject var3 = new JsonObject();
         int $i$a$_also_DistantBombDiagnostics$Run$finish$out$1 = 0;
         var3.addProperty("status", error == null ? "PASS" : "FAIL");
         var3.add("cases", (JsonElement)this.cases);
         if (error != null) {
            int $i$a$_let_DistantBombDiagnostics$Run$finish$out$1$1 = 0;
            var3.addProperty("error", error.toString());
         }

         if (this.impact != null) {
            Vec3 point = this.impact;
            int $i$a$_let_DistantBombDiagnostics$Run$finish$out$1$2 = 0;
            var3.addProperty("impact", point.toString());
         }

         try {
            Files.writeString(Path.of("distant-bomb-reliability.json"), new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)var3));
         } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
         }
         this.player.sendSystemMessage((Component)Component.literal("Distant bomb reliability: " + var3.get("status").getAsString()));
      }
   }
}
