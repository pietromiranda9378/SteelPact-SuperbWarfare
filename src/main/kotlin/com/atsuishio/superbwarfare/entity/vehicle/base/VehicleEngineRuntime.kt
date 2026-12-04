package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.data.DataLoader
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.tools.JsonUtil
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer

internal class VehicleEngineRuntime(onFailure: (Exception) -> Unit) {
   private final val onFailure: (Exception) -> Unit
   private final var configurationOwner: Any?

   public final var engine: EngineInfo?
      private set

   init {
      this.onFailure = onFailure
   }

   public fun bind(owner: Any, type: EngineType, source: JsonObject, suppliedEngine: EngineInfo?): Boolean {
      if (this.configurationOwner === owner) {
         return false
      } else {
         val firstBinding: Boolean = this.configurationOwner == null
         this.configurationOwner = owner
         var var10000: VehicleEngineRuntime = this
         var var15: EngineInfo
         if (firstBinding && suppliedEngine != null) {
            var15 = suppliedEngine
         } else {
            val var10: VehicleEngineRuntime = this

            var serializer: EngineInfo
            try {
               var10000 = var10
               var var10001: KSerializer
               switch (VehicleEngineRuntime.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
                  case 1:
                     var10001 = EngineInfo.Wheel.Companion.serializer()
                     break
                  case 2:
                     var10001 = EngineInfo.Track.Companion.serializer()
                     break
                  case 3:
                     var10001 = EngineInfo.Helicopter.Companion.serializer()
                     break
                  case 4:
                     var10001 = EngineInfo.Ship.Companion.serializer()
                     break
                  case 5:
                     var10001 = EngineInfo.Aircraft.Companion.serializer()
                     break
                  case 6:
                     var10001 = EngineInfo.WheelChair.Companion.serializer()
                     break
                  case 7:
                     var10001 = EngineInfo.Tom6.Companion.serializer()
                     break
                  default:
                     var10001 = null
               }

               if (var10001 != null) {
                  var15 = DataLoader.INSTANCE.getJSON().decodeFromJsonElement(var10001 as DeserializationStrategy, JsonUtil.toKxJson(source as JsonElement)) as EngineInfo
                  var10000 = var10
               } else {
                  var15 = null
               }

               serializer = var15
            } catch (var12: Exception) {
               var10000 = this
               this.onFailure.invoke(var12)
               serializer = null
            }

            var15 = serializer
         }

         var10000.engine = var15
         return true
      }
   }
}
