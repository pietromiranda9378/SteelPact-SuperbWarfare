package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.network.message.receive.AircraftArmamentStateMessage;
import com.atsuishio.superbwarfare.network.message.send.AircraftArmamentRequestMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftArmamentNetwork {
   @NotNull
   public static final AircraftArmamentNetwork INSTANCE = new AircraftArmamentNetwork();
   public static final int MAX_REQUEST_CHARS = 16384;
   public static final int MAX_SNAPSHOT_CHARS = 786432;
   private static final long WARN_INTERVAL_NANOS = 5000000000L;
   @NotNull
   private static final Map<UUID, Long> epochs = new LinkedHashMap<>();
   @NotNull
   private static final HashMap<String, Long> lastReceiveWarnNanos = new HashMap<>();
   @Nullable
   private static Object connection;
   private static long sequence;

   private AircraftArmamentNetwork() {
   }

   @JvmStatic
   public static final void resetClient() {
      epochs.clear();
      lastReceiveWarnNanos.clear();
      connection = null;
      sequence = 0L;
   }

   private final void warnThrottled(String reasonKey, String message, Object... args) {
      long now = System.nanoTime();
      Long last = lastReceiveWarnNanos.get(reasonKey);
      if (last == null || now - last >= 5000000000L) {
         Long var7 = now;
         lastReceiveWarnNanos.put(reasonKey, var7);
         Mod.LOGGER.warn(message, Arrays.copyOf(args, args.length));
      }
   }

   @JvmStatic
   public static final boolean request(@NotNull String operation, @NotNull UUID vehicle, @NotNull JsonObject payload) {
      Intrinsics.checkNotNullParameter(operation, "operation");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(payload, "payload");
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         return false;
      } else {
         ClientLevel level = minecraft.level;
         ClientPacketListener var10000 = minecraft.getConnection();
         if (var10000 == null) {
            return false;
         } else {
            ClientPacketListener current = var10000;
            if (connection != current) {
               resetClient();
               connection = current;
            }

            String var7 = payload.toString();
            Intrinsics.checkNotNullExpressionValue(var7, "toString(...)");
            String json = var7;
            if (json.length() > 16384) {
               throw new IllegalStateException("Aircraft armament request '" + operation + "' for " + vehicle + " exceeds 16384 chars (" + json.length() + ")");
            } else {
               ResourceLocation var10003 = level.dimension().location();
               Intrinsics.checkNotNullExpressionValue(var10003, "location(...)");
               Long var10004 = epochs.get(vehicle);
               long var8 = var10004 != null ? var10004 : 0L;
               sequence++;
               MinecraftUtil.sendPacketToServer(new AircraftArmamentRequestMessage(vehicle, var10003, var8, sequence, operation, json));
               return true;
            }
         }
      }
   }

   @JvmStatic
   public static final void receive(@NotNull JsonObject payload) {
      String var19;
      label86: {
         Intrinsics.checkNotNullParameter(payload, "payload");
         JsonElement var10000 = payload.get("Vehicle");
         if (var10000 != null) {
            JsonElement current = var10000;
            int $i$a$_takeIf_AircraftArmamentNetwork$receive$rawVehicle$1 = 0;
            JsonElement var18 = current.isJsonPrimitive() && current.getAsJsonPrimitive().isString() ? current : null;
            if (var18 != null) {
               var19 = var18.getAsString();
               break label86;
            }
         }

         var19 = null;
      }

      String rawVehicle = var19;

      UUID minecraft;
      try {
         if (rawVehicle == null) {
            throw new IllegalArgumentException("missing Vehicle UUID");
         }

         minecraft = UUID.fromString(rawVehicle);
      } catch (RuntimeException var12) {
         AircraftArmamentNetwork var20 = INSTANCE;
         Object[] level = new Object[]{rawVehicle, var12.getMessage()};
         var20.warnThrottled("bad_vehicle_id", "Dropped aircraft armament reply with invalid Vehicle id '{}': {}", level);
         return;
      }

      Minecraft minecraftx = Minecraft.getInstance();
      ClientPacketListener var21 = minecraftx.getConnection();
      if (var21 != null) {
         ClientPacketListener current = var21;
         if (connection != current) {
            resetClient();
            connection = current;
         }

         if (minecraftx.level != null) {
            ClientLevel level;
            label63: {
               level = minecraftx.level;
               JsonElement var22 = payload.get("Dimension");
               if (var22 != null) {
                  JsonElement var9 = var22;
                  int $i$a$_takeIf_AircraftArmamentNetwork$receive$replyDim$1 = 0;
                  JsonElement var23 = var9.isJsonPrimitive() && var9.getAsJsonPrimitive().isString() ? var9 : null;
                  if (var23 != null) {
                     var19 = var23.getAsString();
                     break label63;
                  }
               }

               var19 = null;
            }

            String replyDim = var19;
            var19 = level.dimension().location().toString();
            Intrinsics.checkNotNullExpressionValue(var19, "toString(...)");
            String currentDim = var19;
            if (!Intrinsics.areEqual(replyDim, currentDim)) {
               AircraftArmamentNetwork var27 = INSTANCE;
               Object[] var8 = new Object[]{minecraft, replyDim, currentDim};
               var27.warnThrottled("wrong_dimension", "Dropped aircraft armament reply for {} in dimension '{}' (client is in '{}')", var8);
            } else {
               JsonElement var26 = payload.get("Epoch");
               if (var26 != null) {
                  JsonElement it = var26;
                  int $i$a$_let_AircraftArmamentNetwork$receive$1 = 0;
                  epochs.put(minecraft, it.getAsLong());
               }

               AircraftArmamentClient.receive(payload);
            }
         }
      }
   }

   @JvmStatic
   public static final void send(@NotNull ServerPlayer player, @NotNull JsonObject payload) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(payload, "payload");
      String var10000 = payload.toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      String text = var10000;
      if (text.length() > 786432) {
         int $i$a$_require_AircraftArmamentNetwork$send$1 = 0;
         String var4 = "Aircraft snapshot exceeds schema limit";
         throw new IllegalArgumentException(var4.toString());
      } else {
         MinecraftUtil.sendPacketTo((Player)player, new AircraftArmamentStateMessage(text));
      }
   }

   @Nullable
   public final JsonObject parseRequest(@NotNull String text) {
      Intrinsics.checkNotNullParameter(text, "text");
      if (text.length() > 16384) {
         return null;
      } else {
         int depth = 0;
         boolean quoted = false;
         boolean escaped = false;
         int var5 = 0;

         for (int $this$parseRequest_u24lambda_u244 = text.length(); var5 < $this$parseRequest_u24lambda_u244; var5++) {
            char char = text.charAt(var5);
            if (quoted) {
               if (escaped) {
                  escaped = false;
               } else if (char == '\\') {
                  escaped = true;
               } else if (char == '"') {
                  quoted = false;
               }
            } else if (char == '"') {
               quoted = true;
            } else if (char == '{' || char == '[') {
               if (++depth > 8) {
                  return null;
               }
            } else if (char == '}' || char == ']') {
               depth--;
            }
         }

         AircraftArmamentNetwork var10 = this;

         AircraftArmamentNetwork $this$parseRequest_u24lambda_u244x;
         try {
            $this$parseRequest_u24lambda_u244x = var10;
            int $i$a$_runCatching_AircraftArmamentNetwork$parseRequest$1 = 0;
            $this$parseRequest_u24lambda_u244x = (AircraftArmamentNetwork)Result.constructor-impl(JsonParser.parseString(text).getAsJsonObject());
         } catch (Throwable var9) {
            $this$parseRequest_u24lambda_u244x = (AircraftArmamentNetwork)Result.constructor-impl(ResultKt.createFailure(var9));
         }

         return (JsonObject)(Result.isFailure-impl($this$parseRequest_u24lambda_u244x) ? null : $this$parseRequest_u24lambda_u244x);
      }
   }
}
