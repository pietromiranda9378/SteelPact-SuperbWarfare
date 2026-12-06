package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.tools.JsonUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleEngineRuntime {
   @NotNull
   private final Function1<Exception, Unit> onFailure;
   @Nullable
   private Object configurationOwner;
   @Nullable
   private EngineInfo engine;

   public VehicleEngineRuntime(@NotNull Function1<? super Exception, Unit> onFailure) {
      super();
      Intrinsics.checkNotNullParameter(onFailure, "onFailure");
      this.onFailure = (Function1<Exception,Unit>)(Object)(Function1<Exception,Unit>)(Object)(onFailure);
   }

   @Nullable
   public final EngineInfo getEngine() {
      return this.engine;
   }

   public final boolean bind(@NotNull Object owner, @NotNull EngineType type, @NotNull JsonObject source, @Nullable EngineInfo suppliedEngine) {
      Intrinsics.checkNotNullParameter(owner, "owner");
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(source, "source");
      if (this.configurationOwner == owner) {
         return false;
      } else {
         boolean firstBinding = this.configurationOwner == null;
         this.configurationOwner = owner;
         VehicleEngineRuntime var10000 = this;
         EngineInfo var15;
         if (firstBinding && suppliedEngine != null) {
            var15 = suppliedEngine;
         } else {
            VehicleEngineRuntime var10 = this;

            EngineInfo serializer;
            try {
               var10000 = var10;
               KSerializer serializerx = switch (type) {
                  case WHEEL -> EngineInfo.Wheel.Companion.serializer();
                  case TRACK -> EngineInfo.Track.Companion.serializer();
                  case HELICOPTER -> EngineInfo.Helicopter.Companion.serializer();
                  case SHIP -> EngineInfo.Ship.Companion.serializer();
                  case AIRCRAFT -> EngineInfo.Aircraft.Companion.serializer();
                  case WHEELCHAIR -> EngineInfo.WheelChair.Companion.serializer();
                  case TOM6 -> EngineInfo.Tom6.Companion.serializer();
                  default -> null;
               };
               if (serializerx != null) {
                  int $i$a$_let_VehicleEngineRuntime$bind$1 = 0;
                  var15 = (EngineInfo)DataLoader.INSTANCE
                     .getJSON()
                     .decodeFromJsonElement((DeserializationStrategy)serializerx, JsonUtil.toKxJson((JsonElement)source));
                  var10000 = var10;
               } else {
                  var15 = null;
               }

               serializer = var15;
            } catch (Exception var12) {
               var10000 = this;
               this.onFailure.invoke(var12);
               serializer = null;
            }

            var15 = serializer;
         }

         var10000.engine = var15;
         return true;
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[EngineType.values().length];

         try {
            var0[EngineType.WHEEL.ordinal()] = 1;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[EngineType.TRACK.ordinal()] = 2;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[EngineType.HELICOPTER.ordinal()] = 3;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[EngineType.SHIP.ordinal()] = 4;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[EngineType.AIRCRAFT.ordinal()] = 5;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[EngineType.WHEELCHAIR.ordinal()] = 6;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[EngineType.TOM6.ordinal()] = 7;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
